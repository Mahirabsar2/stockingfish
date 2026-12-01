#!/usr/bin/env python3
"""Exercise real source-archive publication policy in disposable Git repositories."""
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
import zipfile

ROOT = Path(__file__).resolve().parents[1]


class PublicationTests(unittest.TestCase):
    def create_archive(self, names):
        self.temp = tempfile.TemporaryDirectory(prefix="stockingfish-publication-")
        self.addCleanup(self.temp.cleanup)
        root = Path(self.temp.name)
        (root / "tools").mkdir()
        shutil.copyfile(ROOT / "tools/source-archive.py", root / "tools/source-archive.py")
        for name in names:
            target = root / name
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_text("disposable nonsecret fixture\n")
        for command in (["git", "init", "-q"], ["git", "add", "."],
                        ["git", "-c", "user.name=Fixture", "-c", "user.email=fixture@example.invalid",
                         "commit", "-qm", "Disposable publication fixture"]):
            subprocess.run(command, cwd=root, check=True, capture_output=True)
        out = root / "archive.zip"
        result = subprocess.run([sys.executable, "tools/source-archive.py", str(out)], cwd=root,
                                text=True, capture_output=True, timeout=20)
        return result, out

    def test_public_project_notes_remain_in_source(self):
        names = ["CLAUDE.md", "prompts.md", "uncompleted.md", "completed.md",
                 ".claude/context.md", "vault/00-meta/hot.md", "knowledge/INDEX.md"]
        result, out = self.create_archive(names)
        self.assertEqual(result.returncode, 0, result.stderr)
        with zipfile.ZipFile(out) as archive:
            entries = archive.namelist()
        for name in names:
            self.assertTrue(any(entry.endswith("/" + name) for entry in entries), name)

    def test_setup_backups_rejected_even_if_accidentally_tracked(self):
        result, _ = self.create_archive([".setup/backups/fixture.txt"])
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_env_values_rejected_even_if_accidentally_tracked(self):
        result, _ = self.create_archive([".env.local"])
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_private_claude_settings_rejected(self):
        result, _ = self.create_archive([".claude/settings.local.json"])
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_obsidian_private_state_rejected(self):
        result, _ = self.create_archive(["vault/.obsidian/workspace-mobile.json"])
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_explicit_secret_directory_rejected(self):
        result, _ = self.create_archive(["secrets/fixture.txt"])
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_apk_rejected(self):
        result, _ = self.create_archive(["unrelated/fixture.apk"])
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_generated_python_cache_rejected(self):
        result, _ = self.create_archive(["tools/__pycache__/fixture.pyc"])
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_private_key_file_rejected(self):
        result, _ = self.create_archive(["fixtures/signing.pem"])
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_obsidian_plugin_runtime_rejected(self):
        result, _ = self.create_archive(["vault/.obsidian/plugins/fixture/data.json"])
        self.assertNotEqual(result.returncode, 0, result.stdout)

    def test_failed_validation_preserves_previous_archive(self):
        _, out = self.create_archive([".env.local"])
        out.write_bytes(b"previous verified artifact placeholder")
        result = subprocess.run([sys.executable, "tools/source-archive.py", str(out)],
                                cwd=out.parent, text=True, capture_output=True, timeout=20)
        self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertEqual(out.read_bytes(), b"previous verified artifact placeholder")

    def test_working_tree_changes_are_not_archived(self):
        result, out = self.create_archive(["public.md"])
        self.assertEqual(result.returncode, 0, result.stderr)
        root = Path(self.temp.name)
        (root / "public.md").write_text("uncommitted change\n")
        second = subprocess.run([sys.executable, "tools/source-archive.py", str(out)], cwd=root,
                                text=True, capture_output=True, timeout=20)
        self.assertEqual(second.returncode, 0, second.stderr)
        with zipfile.ZipFile(out) as archive:
            entry = next(n for n in archive.namelist() if n.endswith("/public.md"))
            self.assertEqual(archive.read(entry), b"disposable nonsecret fixture\n")


if __name__ == "__main__":
    unittest.main()
