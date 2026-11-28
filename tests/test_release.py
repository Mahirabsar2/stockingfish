"""Structural release contract, plus optional actual APK/source-archive checks."""
import pathlib
import sys
import unittest
import xml.etree.ElementTree as ET
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
A = '{http://schemas.android.com/apk/res/android}'


class SourceContract(unittest.TestCase):
    def test_version_and_privacy(self):
        manifest = ET.parse(ROOT / 'AndroidManifest.xml').getroot()
        self.assertEqual(manifest.attrib['package'], 'dev.stockingfish.rebuild')
        self.assertEqual(manifest.attrib[A + 'versionName'], '3.0.0-preview.1')
        self.assertGreaterEqual(int(manifest.attrib[A + 'versionCode']), 30001)
        permissions = {p.attrib[A + 'name'] for p in manifest.findall('uses-permission')}
        self.assertNotIn('android.permission.INTERNET', permissions)
        self.assertNotIn('android.permission.MANAGE_EXTERNAL_STORAGE', permissions)
        self.assertIn('android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION', permissions)
        self.assertEqual(manifest.find('application').attrib[A + 'debuggable'], 'false')

    def test_accessibility_scope(self):
        config = ET.parse(ROOT / 'res/xml/chessbot_accessibility.xml').getroot()
        for name in ['canRetrieveWindowContent', 'canPerformGestures', 'canTakeScreenshot']:
            self.assertEqual(config.attrib[A + name], 'false')

    def test_native_ui_and_build_inputs(self):
        for name in ['MainActivity', 'UiKit', 'UiState', 'BoardPreview', 'OverlayViews']:
            self.assertTrue((ROOT / 'src/dev/stockingfish/app' / (name + '.java')).is_file(), name)
        for name in ['res/values/styles.xml', 'res/drawable/ic_stockingfish.xml',
                     'tools/build.sh', 'tools/fetch-deps.sh', 'tools/source-archive.py',
                     'tools/test.sh', '.github/workflows/build.yml', 'THIRD_PARTY_NOTICES.md']:
            self.assertTrue((ROOT / name).is_file(), name)

    def test_signing_password_reuse(self):
        script = (ROOT / 'tools/build.sh').read_text()
        self.assertIn('--ks-pass env:KS_PASS --key-pass env:KS_PASS', script)
        self.assertNotIn('--key-pass "file:$KS_PASS_FILE"', script)

    def test_ci_signs_before_uploading(self):
        workflow = (ROOT / '.github/workflows/build.yml').read_text()
        self.assertIn('name: Sign release APK', workflow)
        self.assertIn('secrets.STOCKINGFISH_KEYSTORE_B64', workflow)
        self.assertIn('secrets.STOCKINGFISH_KEYSTORE_PASSWORD', workflow)
        self.assertIn('secrets.STOCKINGFISH_KEY_ALIAS', workflow)
        self.assertIn('APKSIGNER=$(find', workflow)
        self.assertIn('APKSIGNER" sign', workflow)
        self.assertIn('path: build/stockingfish-3.0.0-preview.1-arm64.apk', workflow)
        self.assertNotIn('path: build/stockingfish-3.0.0-preview.1-arm64-unsigned.apk', workflow)

    def test_full_engine_source(self):
        base = ROOT / 'vendor/stockfish/stockfish'
        for name in ['src/main.cpp', 'src/Makefile', 'src/nn-1a298aa575a0.nnue', 'Copying.txt']:
            self.assertTrue((base / name).is_file(), name)

    def test_no_committed_private_outputs(self):
        import subprocess
        paths = subprocess.check_output(['git', 'ls-files'], cwd=ROOT, text=True).splitlines()
        for name in paths:
            self.assertFalse(name.endswith(('.apk', '.jks', '.keystore', '.pass')), name)
            self.assertNotIn('node_modules/', name)


def inspect_artifacts(apk, source):
    with zipfile.ZipFile(apk) as package:
        names = set(package.namelist())
        for path in ['AndroidManifest.xml', 'classes.dex', 'assets/models/chess-tiles-v2.onnx',
                     'lib/arm64-v8a/libstockfish.so', 'lib/arm64-v8a/libc++_shared.so',
                     'lib/arm64-v8a/libonnxruntime.so', 'lib/arm64-v8a/libonnxruntime4j_jni.so']:
            assert path in names, path
        assert 'assets/stockfish' not in names, 'duplicate engine asset'
        assert package.testzip() is None
    with zipfile.ZipFile(source) as archive:
        names = archive.namelist()
        for name in names:
            path = pathlib.PurePosixPath(name)
            assert not path.is_absolute() and '..' not in path.parts, name
            assert not name.endswith(('.apk', '.jks', '.keystore', '.pass', '.class', '.dex', '.so')), name
            assert not any(p in path.parts for p in ['.git', '.harness', 'node_modules', '.deps', 'build']), name
        assert any(n.endswith('src/dev/stockingfish/app/MainActivity.java') for n in names)
        assert any(n.endswith('vendor/stockfish/stockfish/src/main.cpp') for n in names)
        assert archive.testzip() is None
    print('PASS APK contents, source archive exclusions and ZIP integrity')


if __name__ == '__main__':
    if len(sys.argv) == 3:
        inspect_artifacts(*sys.argv[1:])
    else:
        unittest.main()
