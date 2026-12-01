#!/usr/bin/env python3
"""Contracts for the bounded, deterministic manual navigation map."""
import importlib.util
from pathlib import Path
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class CodeMapTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        spec = importlib.util.spec_from_file_location("code_map", ROOT / "tools/code_map.py")
        cls.module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(cls.module)

    def setUp(self):
        self.temp = tempfile.TemporaryDirectory(prefix="stockingfish-map-")
        self.root = Path(self.temp.name)
        self.source = self.root / "src/dev/stockingfish/app"
        self.source.mkdir(parents=True)

    def tearDown(self):
        self.temp.cleanup()

    def put(self, name, text):
        (self.source / name).write_text(text)

    def test_sorted_deterministic_and_explicitly_not_graphify(self):
        self.put("Z.java", "class Z { A a; }\n")
        self.put("A.java", "class A {}\n")
        first = self.module.build_map(self.root)
        self.assertEqual(first, self.module.build_map(self.root))
        self.assertEqual(first["kind"], "manual-lexical-map-not-graphify")
        self.assertEqual([n["name"] for n in first["nodes"]], ["A", "Z"])
        self.assertEqual(first["edges"][0]["from"], "Z")
        self.assertEqual(first["edges"][0]["to"], "A")

    def test_comments_and_string_literals_are_not_edges(self):
        self.put("A.java", 'class A { String s = "B"; /* B */ // B\n}\n')
        self.put("B.java", "class B {}\n")
        self.assertEqual(self.module.build_map(self.root)["edges"], [])

    def test_vendor_tests_and_private_state_are_not_scanned(self):
        self.put("A.java", "class A {}\n")
        for part in ("vendor", "tests", ".setup", ".harness"):
            folder = self.root / part
            folder.mkdir()
            (folder / "Secret.java").write_text("class Secret { A a; }\n")
        self.assertEqual(len(self.module.build_map(self.root)["nodes"]), 1)

    def test_byte_change_invalidates_fingerprint(self):
        self.put("A.java", "class A {}\n")
        first = self.module.build_map(self.root)["source_fingerprint"]
        self.put("A.java", "class A { int value; }\n")
        self.assertNotEqual(first, self.module.build_map(self.root)["source_fingerprint"])

    def test_edges_have_real_one_based_lines(self):
        self.put("A.java", "class A {\n B b;\n}\n")
        self.put("B.java", "class B {}\n")
        edge = self.module.build_map(self.root)["edges"][0]
        self.assertEqual(edge["lines"], [2])
        self.assertEqual(edge["evidence"], "identifier-reference-not-proven-call")

    def test_missing_scope_fails_instead_of_reporting_empty_success(self):
        with tempfile.TemporaryDirectory() as other:
            with self.assertRaises(ValueError):
                self.module.build_map(Path(other))

    def test_render_declares_limits_and_refresh_command(self):
        self.put("A.java", "class A {}\n")
        rendered = self.module.render_markdown(self.module.build_map(self.root))
        self.assertIn("not a Graphify graph", rendered)
        self.assertIn("python3 tools/code_map.py --check", rendered)
        self.assertIn("not a call graph", rendered)


if __name__ == "__main__":
    unittest.main()
