#!/usr/bin/env python3
"""Verify project-local continuity contracts and non-destructive backup recovery."""
from pathlib import Path
import hashlib
import json
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
BACKUP = ROOT / ".setup/backups/20261201T114849Z"


class ContinuityTests(unittest.TestCase):
    def test_portable_rules_are_bounded_and_project_scoped(self):
        text = (ROOT / "CLAUDE.md").read_text()
        self.assertLessEqual(len(text.splitlines()), 120)
        for marker in ("release/4.0.0", "No global", ".claude/context.md", "No Lite", "tools/test.sh"):
            self.assertIn(marker, text)

    def test_context_is_bounded_and_has_resume_state(self):
        text = (ROOT / ".claude/context.md").read_text()
        self.assertLessEqual(len(text.splitlines()), 150)
        for marker in ("Phase B", "18f4170", "403", "126", "Next action", "not installed"):
            self.assertIn(marker, text)

    def test_commands_are_portable_documents_not_fake_host_registration(self):
        for name in ("handoff", "resume", "interview", "refactor-plan", "make-vault", "reference-scan"):
            text = (ROOT / ".claude/commands" / (name + ".md")).read_text()
            self.assertIn("description:", text)
            self.assertNotIn("curl | bash", text)
        guide = (ROOT / "docs/setup/CONTINUITY.md").read_text()
        self.assertIn("not registered", guide)
        self.assertIn("manual", guide)

    def test_latest_handoff_is_present_and_specific(self):
        files = sorted((ROOT / ".claude/handoffs").glob("*.md"))
        self.assertTrue(files)
        text = files[-1].read_text()
        for section in ("Objective", "Verified", "Next action", "Failed", "Open decisions"):
            self.assertIn(section, text)

    def test_backup_manifest_and_disposable_restore(self):
        manifest = json.loads((BACKUP / "MANIFEST.json").read_text())
        self.assertGreaterEqual(len(manifest["files"]), 3)
        with tempfile.TemporaryDirectory(prefix="stockingfish-backup-restore-") as raw:
            for item in manifest["files"]:
                original = (BACKUP / item["path"]).read_bytes()
                self.assertEqual(hashlib.sha256(original).hexdigest(), item["sha256"])
                target = Path(raw) / item["path"]
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(b"disposable mutation\n")
                target.write_bytes(original)
                self.assertEqual(hashlib.sha256(target.read_bytes()).hexdigest(), item["sha256"])

    def test_sensitive_and_generated_paths_are_ignored(self):
        paths = [".setup/backups/probe.json", "tools/__pycache__/probe.pyc", ".env",
                 ".env.local", "secrets/probe.txt", ".claude/settings.local.json",
                 "vault/.obsidian/plugins/probe/data.json"]
        result = subprocess.run(["git", "check-ignore", "--no-index", *paths], cwd=ROOT,
                                text=True, capture_output=True)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(set(result.stdout.splitlines()), set(paths))

    def test_user_requested_public_notes_are_not_blanket_ignored(self):
        paths = ["CLAUDE.md", ".claude/context.md", ".claude/handoffs/session.md",
                 "vault/00-meta/hot.md", "prompts.md", "uncompleted.md", "completed.md"]
        result = subprocess.run(["git", "check-ignore", "--no-index", *paths], cwd=ROOT,
                                text=True, capture_output=True)
        self.assertEqual(result.returncode, 1, result.stdout + result.stderr)
        self.assertFalse(result.stdout)


if __name__ == "__main__":
    unittest.main()
