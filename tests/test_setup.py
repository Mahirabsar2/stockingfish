#!/usr/bin/env python3
"""Disposable tests for the project-local continuity/vault setup utility."""
from pathlib import Path
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[1]
TOOL = ROOT / "tools" / "vault_tool.py"


def run(*args):
    return subprocess.run(
        [sys.executable, str(TOOL), *args],
        cwd=ROOT,
        text=True,
        capture_output=True,
    )


def main():
    assert TOOL.is_file(), "vault_tool.py is not materialized yet"
    with tempfile.TemporaryDirectory(prefix="stockingfish-vault-test-") as raw:
        vault = Path(raw) / "vault"
        made = run("make", str(vault), "--name", "Stockingfish Test", "--preset", "project")
        assert made.returncode == 0, made.stderr + made.stdout
        lint = run("lint", str(vault))
        assert lint.returncode == 0, lint.stderr + lint.stdout
        assert "problems" in lint.stdout and lint.stdout.rstrip().endswith("0 problems")

        readme = vault / "00-meta" / "README.md"
        original = readme.read_text()
        second = run("make", str(vault), "--name", "Changed Must Not Overwrite", "--preset", "project")
        assert second.returncode == 0, second.stderr + second.stdout
        assert readme.read_text() == original, "make must not overwrite an existing note"

        bad = vault / "30-modules" / "broken.md"
        bad.write_text("---\ntype: module\nstatus: draft\ncreated: 2026-12-01\n---\n# Broken\n\n[[does-not-exist]]\n")
        broken = run("lint", str(vault))
        assert broken.returncode != 0, "lint must reject a broken link"
        assert "BROKEN" in broken.stdout

        bad.unlink()
        orphan = vault / "30-modules" / "orphan.md"
        orphan.write_text("---\ntype: module\nstatus: draft\ncreated: 2026-12-01\n---\n# Orphan\n")
        orphan_result = run("lint", str(vault))
        assert orphan_result.returncode != 0, "lint must reject an orphan note"
        assert "ORPHAN" in orphan_result.stdout

    print("PASS setup vault fixture: make, idempotence, broken-link and orphan checks")


if __name__ == "__main__":
    main()
