#!/usr/bin/env python3
"""Build a deterministic, bounded manual source map; never claim to be a call graph."""
from __future__ import annotations

import argparse
import hashlib
import json
import re
from pathlib import Path

SCOPE = Path("src/dev/stockingfish/app")
EXCLUDED_PARTS = {".git", ".harness", ".setup", "build", "dist", "tests", "vendor"}
JAVA = re.compile(r"\b(?:class|interface|enum|record)\s+([A-Za-z_$][\w$]*)")
IDENT = re.compile(r"\b[A-Za-z_$][\w$]*\b")
KEYWORDS = {
    "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
    "const", "continue", "default", "do", "double", "else", "enum", "extends", "final",
    "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int",
    "interface", "long", "native", "new", "package", "private", "protected", "public",
    "record", "return", "short", "static", "strictfp", "super", "switch", "synchronized",
    "this", "throw", "throws", "transient", "try", "void", "volatile", "while", "true",
    "false", "null", "var", "sealed", "permits", "non-sealed", "when", "instanceof",
}


def strip_comments_and_strings(text: str) -> str:
    out = []
    i = 0
    state = "code"
    while i < len(text):
        c = text[i]
        n = text[i + 1] if i + 1 < len(text) else ""
        if state == "code":
            if c == "/" and n == "/":
                out.extend("  "); i += 2; state = "line"; continue
            if c == "/" and n == "*":
                out.extend("  "); i += 2; state = "block"; continue
            if c == '"':
                out.append(" "); i += 1; state = "string"; continue
            if c == "'":
                out.append(" "); i += 1; state = "char"; continue
            out.append(c); i += 1; continue
        if state == "line":
            if c == "\n":
                out.append("\n"); state = "code"
            else:
                out.append(" ")
            i += 1; continue
        if state == "block":
            if c == "*" and n == "/":
                out.extend("  "); i += 2; state = "code"
            else:
                out.append("\n" if c == "\n" else " "); i += 1
            continue
        if state in ("string", "char"):
            if c == "\\":
                out.append("  "); i += 2; continue
            if (state == "string" and c == '"') or (state == "char" and c == "'"):
                out.append(" "); i += 1; state = "code"
            else:
                out.append("\n" if c == "\n" else " "); i += 1
    return "".join(out)


def _files(root: Path) -> list[Path]:
    scope = root / SCOPE
    if not scope.is_dir():
        raise ValueError(f"missing bounded source scope: {SCOPE}")
    files = []
    for path in sorted(scope.rglob("*.java")):
        if EXCLUDED_PARTS.intersection(path.parts):
            continue
        files.append(path)
    if not files:
        raise ValueError(f"empty bounded source scope: {SCOPE}")
    return files


def build_map(root: Path) -> dict:
    root = Path(root).resolve()
    files = _files(root)
    nodes = []
    file_clean = {}
    digest = hashlib.sha256()
    for path in files:
        relative = path.relative_to(root).as_posix()
        raw = path.read_bytes()
        digest.update(relative.encode() + b"\0" + raw)
        clean = strip_comments_and_strings(raw.decode("utf-8", "replace"))
        file_clean[path] = clean
        matches = list(JAVA.finditer(clean))
        if not matches:
            continue
        name = matches[0].group(1)
        line = clean.count("\n", 0, matches[0].start()) + 1
        nodes.append({"name": name, "path": relative, "line": line})
    nodes.sort(key=lambda node: node["name"])
    by_name = {node["name"]: node for node in nodes}
    edges = []
    for node in nodes:
        path = root / node["path"]
        clean = file_clean[path]
        own = node["name"]
        for line_no, line in enumerate(clean.splitlines(), 1):
            declaration = re.search(r"\b(?:class|interface|enum|record)\s+([A-Za-z_$][\w$]*)", line)
            identifiers = set(IDENT.findall(line))
            if declaration:
                identifiers.discard(declaration.group(1))
            for target in sorted(identifiers & set(by_name) - {own}):
                edges.append({"from": own, "to": target, "path": node["path"], "lines": [line_no],
                              "evidence": "identifier-reference-not-proven-call"})
    edges.sort(key=lambda edge: (edge["from"], edge["to"], edge["path"], edge["lines"]))
    return {
        "kind": "manual-lexical-map-not-graphify",
        "scope": SCOPE.as_posix(),
        "source_fingerprint": digest.hexdigest(),
        "nodes": nodes,
        "edges": edges,
        "limits": [
            "Manual deterministic map, not a Graphify graph.",
            "Edges are identifier references only; not call, control-flow, inheritance or runtime-dependency proof.",
            "Generated, vendored, test and binary trees are excluded.",
        ],
    }


def render_markdown(data: dict) -> str:
    lines = [
        "# Stockingfish 4.0.0 manual code map", "",
        "Status: deterministic manual map; **not a Graphify graph**.",
        f"Scope: `{data['scope']}`", f"Source fingerprint: `{data['source_fingerprint']}`", "",
        "## Refresh", "",
        "```sh", "python3 tools/code_map.py --write", "python3 tools/code_map.py --check", "```", "",
        "## Limits", "", *[f"- {item}" for item in data["limits"]], "",
        "## Nodes", "", "| Type | Name | Path | Line |", "|---|---|---|---:|",
    ]
    lines.extend(f"| Java type | `{n['name']}` | `{n['path']}` | {n['line']} |" for n in data["nodes"])
    lines += ["", "## Identifier-reference edges", "", "| From | To | Evidence | Location |", "|---|---|---|---|"]
    lines.extend(f"| `{e['from']}` | `{e['to']}` | {e['evidence']} | `{e['path']}:{','.join(map(str,e['lines']))}` |" for e in data["edges"])
    lines += ["", "This map is a navigation aid. It is not a call graph, dependency proof, security audit or runtime behavior model.", ""]
    return "\n".join(lines)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--output", type=Path, default=None)
    parser.add_argument("--write", action="store_true")
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    data = build_map(args.root)
    output = args.output or args.root / "docs/setup/MANUAL_CODE_MAP.md"
    rendered = render_markdown(data)
    if args.check:
        if not output.is_file() or output.read_text() != rendered:
            raise SystemExit(f"STALE manual map: {output}")
        print(f"PASS manual map current: {output}")
        return
    if args.write:
        output.parent.mkdir(parents=True, exist_ok=True)
        output.write_text(rendered)
        (output.with_suffix(".json")).write_text(json.dumps(data, indent=2) + "\n")
        print(f"WROTE {output} and {output.with_suffix('.json')}")
        return
    print(rendered, end="")


if __name__ == "__main__":
    main()
