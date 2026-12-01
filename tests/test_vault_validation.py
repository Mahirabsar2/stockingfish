#!/usr/bin/env python3
"""Regression tests for validation gaps in the supplied vault generator."""
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

TOOL = Path(__file__).resolve().parents[1] / "tools" / "vault_tool.py"


def invoke(*args):
    return subprocess.run([sys.executable, str(TOOL), *map(str, args)], text=True,
                          capture_output=True, timeout=20)


def note(title, links="", updated=True):
    metadata = "---\ntype: module\nstatus: active\ncreated: 2026-12-01\n"
    if updated:
        metadata += "updated: 2026-12-01\n"
    return metadata + "---\n# " + title + "\n\n" + links + "\n"


class VaultValidationTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory(prefix="stockingfish-vault-validation-")
        self.root = Path(self.tmp.name) / "vault"
        result = invoke("make", self.root, "--preset", "project")
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)

    def tearDown(self):
        self.tmp.cleanup()

    def write(self, relative, content):
        path = self.root / relative
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content)
        return path

    def test_missing_updated_is_rejected(self):
        self.write("30-modules/Node.md", note("Node", "[[Architecture MOC]]", updated=False))
        with (self.root / "_maps/Architecture MOC.md").open("a") as out:
            out.write("\n[[Node]]\n")
        result = invoke("lint", self.root)
        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("FRONTMATTER", result.stdout)

    def test_duplicate_basenames_are_not_silently_overwritten(self):
        self.write("10-architecture/Node.md", note("Node", "[[Architecture MOC]]"))
        self.write("30-modules/Node.md", note("Node", "[[Modules MOC]]"))
        with (self.root / "_maps/Architecture MOC.md").open("a") as out:
            out.write("\n[[Node]]\n")
        result = invoke("lint", self.root)
        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("DUPLICATE", result.stdout)

    def test_relative_path_does_not_resolve_wrong_folder(self):
        self.write("30-modules/Node.md", note("Node", "[[Architecture MOC]]"))
        with (self.root / "_maps/Architecture MOC.md").open("a") as out:
            out.write("\n[[missing-folder/Node]]\n")
        result = invoke("lint", self.root)
        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("BROKEN", result.stdout)

    def test_linked_note_needs_outbound_link(self):
        self.write("30-modules/Node.md", note("Node"))
        with (self.root / "_maps/Modules MOC.md").open("a") as out:
            out.write("\n[[Node]]\n")
        result = invoke("lint", self.root)
        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("UNLINKED", result.stdout)

    def test_nonexistent_vault_fails(self):
        result = invoke("lint", self.root / "absent")
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_invalid_status_fails(self):
        self.write("30-modules/Node.md", note("Node", "[[Modules MOC]]").replace("status: active", "status: invented"))
        with (self.root / "_maps/Modules MOC.md").open("a") as out:
            out.write("\n[[Node]]\n")
        result = invoke("lint", self.root)
        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertIn("FRONTMATTER", result.stdout)

    def test_generated_vault_rules_have_frontmatter(self):
        rules = (self.root / "00-meta/CLAUDE.md").read_text()
        self.assertTrue(rules.startswith("---\ntype: meta\n"), rules[:100])

    def test_custom_folder_cannot_escape_vault(self):
        spec = Path(self.tmp.name) / "spec.json"
        spec.write_text(json.dumps({"folders": {"../escaped": "Escape"}}))
        result = invoke("make", self.root, "--preset", "project", "--spec", spec)
        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertFalse((self.root.parent / "escaped").exists())

    def test_custom_template_cannot_escape_vault(self):
        spec = Path(self.tmp.name) / "spec.json"
        spec.write_text(json.dumps({"types": ["../../escaped"]}))
        result = invoke("make", self.root, "--preset", "project", "--spec", spec)
        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertFalse((self.root.parent / "escaped.md").exists())

    def test_valid_folder_qualified_link_passes(self):
        self.write("30-modules/Node.md", note("Node", "[[Modules MOC]]"))
        with (self.root / "_maps/Modules MOC.md").open("a") as out:
            out.write("\n[[30-modules/Node|Node]]\n")
        result = invoke("lint", self.root)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)


if __name__ == "__main__":
    unittest.main()
