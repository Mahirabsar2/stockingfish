"""Version-aware aapt2 artifact checks must not reject a valid modern SDK label."""
from pathlib import Path
import importlib.util
import unittest

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location("artifact_verifier", ROOT / "tools/verify-400-artifacts.py")
verifier = importlib.util.module_from_spec(spec)
spec.loader.exec_module(verifier)

BASE = """package: name='dev.stockingfish.rebuild' versionCode='40000' versionName='4.0.0'
minSdkVersion:'26'
targetSdkVersion:'35'
launchable-activity: name='dev.stockingfish.app.NativeActivity'
"""


class ArtifactBadging(unittest.TestCase):
    def test_modern_min_sdk_label(self):
        verifier.validate_badging(BASE)

    def test_legacy_sdk_label(self):
        verifier.validate_badging(BASE.replace("minSdkVersion:", "sdkVersion:"))

    def test_release_contract_is_not_weakened(self):
        for text in (BASE.replace("'26'", "'25'"), BASE.replace("'35'", "'34'"),
                     BASE.replace("'40000'", "'30200'"), BASE.replace("'4.0.0'", "'3.2.0'"),
                     BASE.replace("NativeActivity", "MainActivity"),
                     BASE.replace("minSdkVersion:'26'\n", ""),
                     BASE + "application-debuggable\n",
                     BASE + "uses-permission: name='android.permission.INTERNET'\n",
                     BASE + "uses-permission: name='android.permission.MANAGE_EXTERNAL_STORAGE'\n"):
            with self.subTest(text=text), self.assertRaises(AssertionError):
                verifier.validate_badging(text)


if __name__ == "__main__":
    unittest.main()
