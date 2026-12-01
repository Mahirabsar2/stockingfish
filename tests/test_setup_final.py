#!/usr/bin/env python3
"""Final setup scope and coverage contracts."""
from pathlib import Path
import hashlib
import json
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class FinalSetupTests(unittest.TestCase):
    def test_required_records_and_evidence_exist(self):
        required = ["SETUP_REPORT.md", "INSTALL_LOG.md", "prompts.md", "uncompleted.md", "completed.md",
                    "docs/setup/PHASE_B_RESULTS.md", "docs/setup/MANUAL_CODE_MAP.md",
                    "docs/setup/MANUAL_CODE_MAP.json", "docs/setup/NAVIGATION_PILOT.json",
                    "knowledge/INDEX.md", "knowledge/clean/compose-semantics.md",
                    "knowledge/compose-semantics.source.json"]
        for relative in required:
            path = ROOT / relative
            self.assertTrue(path.is_file(), relative)
            self.assertTrue(path.read_bytes().endswith(b"\n"), relative)

    def test_task_coverage_mentions_each_major_requirement(self):
        prompt = (ROOT / "prompts.md").read_text()
        pending = (ROOT / "uncompleted.md").read_text()
        completed = (ROOT / "completed.md").read_text()
        for marker in ("Move Finder", "Deep Game Analysis", "FULL Stockfish 19", "Chess960", "TalkBack",
                       "Room", "DataStore", "Rust", "source-only archive", "Expected Points", "obstructed"):
            self.assertIn(marker, prompt)
            self.assertIn(marker, pending)
        self.assertIn("No 4.0.0 product code", completed)
        self.assertNotIn("4.0.0 APK", completed.split("## Explicit non-results", 1)[0])

    def test_no_private_setup_content_is_tracked_or_archived_by_policy(self):
        result = subprocess.run(["git", "check-ignore", "--no-index",
                                 ".setup/backups/probe", ".env.local", "secrets/probe", "*.apk"],
                                cwd=ROOT, text=True, capture_output=True)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        for item in (".setup/backups/probe", ".env.local", "secrets/probe", "*.apk"):
            self.assertIn(item, result.stdout)

    def test_manual_map_is_current(self):
        result = subprocess.run(["python3", "tools/code_map.py", "--check"], cwd=ROOT,
                                text=True, capture_output=True)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)

    def test_backup_hashes_are_verified_in_disposable_restore(self):
        manifest_path = ROOT / ".setup/backups/20261201T125814Z/MANIFEST.json"
        data = json.loads(manifest_path.read_text())
        self.assertEqual(len(data["files"]), 6)
        with tempfile.TemporaryDirectory(prefix="stockingfish-final-restore-") as raw:
            for item in data["files"]:
                source = ROOT / ".setup/backups/20261201T125814Z" / item["path"]
                self.assertEqual(len(source.read_bytes()), item["bytes"])
                self.assertEqual(hashlib.sha256(source.read_bytes()).hexdigest(), item["sha256"])
                target = Path(raw) / item["path"]
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(source.read_bytes())
                self.assertEqual(hashlib.sha256(target.read_bytes()).hexdigest(), item["sha256"])

    def test_archive_script_contains_atomic_and_private_guards(self):
        text = (ROOT / "tools/source-archive.py").read_text()
        for marker in ("os.replace", "temporary", "is_private_or_generated", ".setup", ".env", ".pyc", ".pem"):
            self.assertIn(marker, text)


if __name__ == "__main__":
    unittest.main()
