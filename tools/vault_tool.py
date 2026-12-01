#!/usr/bin/env python3
"""vault_tool.py - make and lint Obsidian vaults for any subject.
  python3 vault_tool.py make <path> --name "My Vault" --preset project [--spec spec.json] [--git]
  python3 vault_tool.py lint <path>
Presets: generic, project, worldbuilding, research, ops, learning, personal.
A --spec JSON may override/extend: {"folders": {"20-things": "Things"}, "types": ["thing"]}
"""
import argparse, json, re, subprocess, sys
from datetime import date
from pathlib import Path

CORE = {"00-meta": "Meta", "_inbox": "Inbox", "_templates": "Templates",
        "_attachments": "Attachments", "_archive": "Archive", "_maps": "Maps"}
PRESETS = {
 "generic":      {"folders": {"10-notes": "Notes", "20-sources": "Sources"}, "types": ["note", "source", "decision"]},
 "project":      {"folders": {"10-architecture": "Architecture", "20-decisions": "Decisions (ADRs)", "30-modules": "Modules",
                              "40-runbooks": "Runbooks", "50-research": "Research", "60-changelog": "Changelog"},
                  "types": ["module", "decision", "runbook", "research", "changelog", "bug"]},
 "worldbuilding":{"folders": {"10-canon-rules": "Canon Rules", "20-timeline": "Timeline", "30-people": "People",
                              "40-factions": "Factions", "50-places": "Places", "60-events": "Events",
                              "70-technology": "Technology", "80-open-questions": "Open Questions"},
                  "types": ["rule", "person", "faction", "place", "event", "tech", "question"]},
 "research":     {"folders": {"10-sources": "Sources", "20-claims": "Claims", "30-concepts": "Concepts",
                              "40-syntheses": "Syntheses", "50-questions": "Questions"},
                  "types": ["source", "claim", "concept", "synthesis", "question"]},
 "ops":          {"folders": {"10-systems": "Systems", "20-runbooks": "Runbooks", "30-incidents": "Incidents",
                              "40-configs": "Config Notes", "50-checklists": "Checklists"},
                  "types": ["system", "runbook", "incident", "config", "checklist"]},
 "learning":     {"folders": {"10-courses": "Courses", "20-concepts": "Concepts", "30-exercises": "Exercises",
                              "40-reviews": "Reviews"}, "types": ["course", "concept", "exercise", "review"]},
 "personal":     {"folders": {"10-areas": "Areas", "20-projects": "Projects", "30-people": "People",
                              "40-journal": "Journal", "50-reference": "Reference"},
                  "types": ["area", "project", "person", "journal", "reference"]},
}
FM = """---
type: {type}
status: draft        # draft | active | stable | archived
created: {{{{date}}}}
updated: {{{{date}}}}
tags: []
source:              # URL, file path, or "own"
related: []          # [[wikilinks]]
---
# {{{{title}}}}

## Summary

## Details

## Links
"""
GITIGNORE = ".obsidian/workspace.json\n.obsidian/workspace-mobile.json\n.obsidian/plugins/*/data.json\n.trash/\n*.sync-conflict-*\n"
APP = {"newFileLocation": "folder", "newFileFolderPath": "_inbox", "attachmentFolderPath": "_attachments",
       "useMarkdownLinks": False, "alwaysUpdateLinks": True}

def w(p: Path, text: str, force=False):
    if p.exists() and not force: return
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(text.rstrip("\n") + "\n", encoding="utf-8")

def make(a):
    root = Path(a.path).expanduser(); cfg = PRESETS[a.preset]
    folders = {**CORE, **cfg["folders"]}; types = list(cfg["types"])
    if a.spec:
        s = json.load(open(a.spec)); folders.update(s.get("folders", {})); types += s.get("types", [])
    # Validate the entire custom specification before creating any files.
    # Folder paths and generated map/template names must stay inside the vault.
    resolved = root.resolve()
    for folder, title in folders.items():
        if (not isinstance(folder, str) or not folder or "\\" in folder
                or Path(folder).is_absolute() or ".." in Path(folder).parts
                or not (root / folder).resolve().is_relative_to(resolved)):
            raise SystemExit("Invalid vault folder: " + str(folder))
        if (not isinstance(title, str) or not title or "/" in title or "\\" in title
                or title in (".", "..")):
            raise SystemExit("Invalid map title: " + str(title))
    for kind in types:
        if not isinstance(kind, str) or not re.fullmatch(r"[a-z0-9][a-z0-9_-]*", kind):
            raise SystemExit("Invalid template type: " + str(kind))
    today = date.today().isoformat()
    for f in folders: (root / f).mkdir(parents=True, exist_ok=True)
    for t in types: w(root / "_templates" / f"{t}.md", FM.format(type=t))
    for f, title in folders.items():
        if f.startswith("_") or f == "00-meta": continue
        w(root / "_maps" / f"{title} MOC.md",
          f"---\ntype: moc\nstatus: active\ncreated: {today}\nupdated: {today}\ntags: [moc]\n---\n# {title} MOC\n\nFolder: `{f}/`\n\n## Notes\n- (link notes here; keep this list curated)\n")
    w(root / "00-meta" / "README.md", f"---\ntype: meta\nstatus: active\ncreated: {today}\nupdated: {today}\ntags: []\n---\n# {a.name}\n\nPreset: {a.preset}. Created {today}.\nStart at [[hot]]. Rules: [[CLAUDE]]. Schema: [[schema]].\n")
    w(root / "00-meta" / "hot.md", f"---\ntype: meta\nstatus: active\ncreated: {today}\nupdated: {today}\ntags: []\n---\n# Hot (read first, keep under ~500 words)\n\n## Current priorities\n\n## Recent decisions\n\n## Open questions\n")
    w(root / "00-meta" / "CLAUDE.md", f"""---
type: meta
status: active
created: {today}
updated: {today}
tags: []
---
# Vault rules for AI agents
- Read [[hot]] first, then the relevant MOC in `_maps/`.
- Every note needs frontmatter: type, status, created, updated. Use templates in `_templates/`.
- One idea per note. Filename = clear title. Link with wikilinks (double square brackets); every note links to at least one other note or MOC.
- New material goes to `_inbox/`; file it into a folder and link it from a MOC within the same session.
- Never delete: move stale notes to `_archive/`. Never overwrite a note without reading it first.
- Record the source (URL/path) in `source:`. Copy no more than needed from licensed material.
- After edits, update `updated:` and run: python3 vault_tool.py lint .
""")
    w(root / "00-meta" / "schema.md", "---\ntype: meta\nstatus: active\ncreated: %s\nupdated: %s\ntags: []\n---\n# Schema\n\nNote types: %s\n\nStatus values: draft, active, stable, archived.\nTags: lowercase, hierarchical (area/topic). Keep the tag list short.\n" % (today, today, ", ".join(types)))
    w(root / "00-meta" / "changelog.md", f"---\ntype: meta\nstatus: active\ncreated: {today}\nupdated: {today}\ntags: []\n---\n# Changelog\n\n- {today}: vault created ({a.preset}).\n")
    w(root / ".obsidian" / "app.json", json.dumps(APP, indent=2))
    w(root / ".gitignore", GITIGNORE)
    if a.git and not (root / ".git").exists():
        subprocess.run(["git", "init", "-q"], cwd=root); subprocess.run(["git", "add", "."], cwd=root)
        subprocess.run(["git", "-c", "user.name=vault", "-c", "user.email=vault@local", "commit", "-qm", "init vault"], cwd=root)
    print(f"vault ready: {root}  ({len(types)} templates, {len(folders)} folders)")

LINK = re.compile(r"\[\[([^\]|#]+)(?:#[^\]|]*)?(?:\|[^\]]*)?\]\]")
def lint(a):
    root = Path(a.path).expanduser()
    if not root.is_dir():
        print("MISSING     " + str(root))
        raise SystemExit(1)
    notes = {}
    paths = {}
    stems = {}
    problems = 0
    for p in sorted(root.rglob("*.md")):
        rel = p.relative_to(root)
        if any(x in (".obsidian", "_templates", ".trash", ".git") for x in rel.parts):
            continue
        notes[p] = rel
        paths[rel.with_suffix("").as_posix().lower()] = p
        stems.setdefault(p.stem.lower(), []).append(p)
    for stem, matches in stems.items():
        if len(matches) > 1:
            print("DUPLICATE   " + ", ".join(str(notes[p]) for p in matches))
            problems += 1
    inbound = {p: 0 for p in notes}
    outbound = {p: 0 for p in notes}
    for p, rel in notes.items():
        text = p.read_text(encoding="utf-8", errors="replace")
        frontmatter = re.match(r"---\n(.*?)\n---", text, re.S)
        fields = {}
        if frontmatter:
            for field in ("type", "status", "created", "updated"):
                match = re.search(rf"^{field}:[ \t]*([^\n#]*)", frontmatter.group(1), re.M)
                if match:
                    fields[field] = match.group(1).strip()
        if (not all(fields.get(field) for field in ("type", "status", "created", "updated"))
                or fields.get("status") not in ("draft", "active", "stable", "archived")):
            print(f"FRONTMATTER {rel}")
            problems += 1
        for link in LINK.findall(text):
            target = link.strip()
            if target.lower().endswith(".md"):
                target = target[:-3]
            key = target.lower()
            matches = [paths[key]] if key in paths else ([] if "/" in key else stems.get(key, []))
            if len(matches) == 1:
                other = matches[0]
                if other != p:
                    inbound[other] += 1
                    outbound[p] += 1
            else:
                label = "AMBIGUOUS" if len(matches) > 1 else "BROKEN"
                print(f"{label:11} {rel} -> [[{link}]]")
                problems += 1
    for p, rel in notes.items():
        if rel.parts[0] not in ("_maps", "00-meta"):
            if not inbound[p]:
                print(f"ORPHAN      {rel}")
                problems += 1
            if not outbound[p]:
                print(f"UNLINKED    {rel}")
                problems += 1
    print(f"{len(notes)} notes, {problems} problems")
    raise SystemExit(1 if problems else 0)

if __name__ == "__main__":
    ap = argparse.ArgumentParser(); sp = ap.add_subparsers(dest="cmd", required=True)
    m = sp.add_parser("make"); m.add_argument("path"); m.add_argument("--name", default="Vault")
    m.add_argument("--preset", default="generic", choices=PRESETS); m.add_argument("--spec"); m.add_argument("--git", action="store_true")
    l = sp.add_parser("lint"); l.add_argument("path")
    a = ap.parse_args(); make(a) if a.cmd == "make" else lint(a)
