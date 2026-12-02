"""Structural release contract, plus optional actual APK/source-archive checks."""
import hashlib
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
        self.assertEqual(manifest.attrib[A + 'versionName'], '4.0.0')
        self.assertEqual(manifest.attrib[A + 'versionCode'], '40000')
        self.assertGreaterEqual(int(manifest.attrib[A + 'versionCode']), 30001)
        permissions = {p.attrib[A + 'name'] for p in manifest.findall('uses-permission')}
        self.assertNotIn('android.permission.INTERNET', permissions)
        self.assertNotIn('android.permission.MANAGE_EXTERNAL_STORAGE', permissions)
        self.assertIn('android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION', permissions)
        # Gradle assigns debuggability per build variant; hardcoding it fails release lint.
        self.assertNotIn(A + 'debuggable', manifest.find('application').attrib)

    def test_preserve_old_logo_with_native_android_mask(self):
        artwork = ROOT / 'res/drawable/ic_stockingfish.xml'
        self.assertEqual(hashlib.sha256(artwork.read_bytes()).hexdigest(),
                         '4b249efb3d6a572feef68863e48c940992c36bfa1cdb4dd39cc1b693e8bf0d8e')
        for name in ['ic_launcher', 'ic_launcher_round']:
            adaptive = ET.parse(ROOT / f'res/mipmap-anydpi-v26/{name}.xml').getroot()
            self.assertEqual(adaptive.tag, 'adaptive-icon')
            self.assertEqual(adaptive.find('foreground').attrib[A + 'drawable'], '@drawable/ic_stockingfish')
        colors = ET.parse(ROOT / 'res/values/native_colors.xml').getroot()
        self.assertEqual(colors.find("color[@name='launcher_background']").text, '#101612')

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

    def test_dual_engine_roles_are_packaged(self):
        build = (ROOT / 'tools/build.sh').read_text()
        service = (ROOT / 'src/dev/stockingfish/app/OverlayService.java').read_text()
        self.assertIn('libstockfish.so', build)
        self.assertIn('libstockfish-lite.so', build)
        self.assertIn('DualEngineAnalysis', service)
        self.assertIn('FULL_RECOMMENDER', service)
        self.assertIn('FULL_ANALYST', service)
        self.assertTrue((ROOT / 'tools/build-full-engine.sh').is_file())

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
        self.assertIn('path: build/stockingfish-4.0.0-arm64.apk', workflow)
        self.assertNotIn('path: build/stockingfish-4.0.0-arm64-unsigned.apk', workflow)
        self.assertIn('node tests/js/theme-recognition.cjs', workflow)
        self.assertIn('bash tools/build-400.sh', workflow)
        self.assertNotIn('bash tools/build-engine.sh lite', workflow)
        self.assertLess(workflow.index('APKSIGNER" sign'), workflow.index('Upload APK only'))
        self.assertIn('path: dist/stockingfish-4.0.0-source.zip', workflow)
        self.assertEqual(workflow.count('actions/upload-artifact@v4'), 2)
        build = (ROOT / 'tools/build.sh').read_text()
        self.assertIn('libstockfish.so', build)
        self.assertIn('libstockfish-lite.so', build)
        self.assertIn('Stockfish-Full-PROVENANCE.txt', (ROOT / 'THIRD_PARTY_NOTICES.md').read_text())
        self.assertIn('Stockfish-Lite-PROVENANCE.txt', (ROOT / 'THIRD_PARTY_NOTICES.md').read_text())
        self.assertIn('USE_LITE_NET', (ROOT / 'tools/build-engine.sh').read_text())

    def test_persistent_overlay_and_offline_controls(self):
        service = (ROOT / 'src/dev/stockingfish/app/OverlayService.java').read_text()
        self.assertNotIn('panel.setVisibility(View.INVISIBLE)', service)
        self.assertNotIn('panel.setVisibility(View.GONE)', service)
        self.assertNotIn('engine_elo', service)
        self.assertIn('cache.principal()!=null', service)
        bridge = (ROOT / 'src/dev/stockingfish/app/ControlPanel.java').read_text()
        self.assertIn('setBlockNetworkLoads(true)', bridge)
        self.assertIn('setAllowFileAccess(false)', bridge)
        html = (ROOT / 'assets/ui/engine.html').read_text()
        self.assertIn('prefers-reduced-motion', html)
        self.assertIn('100,250,500,750,1000,1500,2000,3000,4000,5000', html)
        self.assertIn('EngineControls.set', html)
        self.assertNotIn('id="elo"', html)
        self.assertIn('Maximum strength', html)
        self.assertIn('Stockfish 19 Lite', html)
        self.assertNotIn('UCI_Elo value', (ROOT / 'src/dev/stockingfish/app/UciEngine.java').read_text())
        activity = (ROOT / 'src/dev/stockingfish/app/MainActivity.java').read_text()
        self.assertIn('DualEngineAnalysis', activity)
        self.assertIn('libstockfish.so', activity)
        self.assertIn('verification', activity)

    def test_explicit_session_calibration_and_occlusion(self):
        service = (ROOT / 'src/dev/stockingfish/app/OverlayService.java').read_text()
        recognizer = (ROOT / 'src/dev/stockingfish/app/BoardRecognizer.java').read_text()
        overlay = (ROOT / 'src/dev/stockingfish/app/OverlayViews.java').read_text()
        self.assertIn('Learn theme', service)
        self.assertIn('untouched standard starting position', service)
        self.assertIn('TYPE_APPLICATION_OVERLAY', service)
        self.assertIn('notification()', service)
        self.assertIn('publicResult=show?cache:null;publicConfidence=show?confidence:0;', service)
        self.assertNotIn('setVisibility(cleanCapture?View.INVISIBLE:View.VISIBLE)', service)
        self.assertNotIn('highlights.setVisibility(View.INVISIBLE)', service)
        self.assertIn('acquireLatestImage()', service)
        self.assertIn('OverlayCompositor.restore', service)
        self.assertIn('beginLearning(whiteBottom)', service)
        self.assertNotIn('panelBounds', service)
        self.assertIn('LiveDisplayState', service)
        self.assertIn('liveDisplay.evaluationVisible(now)', service)
        self.assertNotIn('retainedUntil', service)
        self.assertIn('processing.compareAndSet(false,true)', service)
        self.assertIn('RectF.intersects', recognizer)
        self.assertIn('ThemeTemplates.learn', recognizer)
        self.assertIn('lastGeometry', recognizer)
        self.assertNotIn('FileOutputStream', (ROOT / 'src/dev/stockingfish/app/ThemeTemplates.java').read_text())

    def test_redesigned_session_first_ui(self):
        activity = (ROOT / 'src/dev/stockingfish/app/MainActivity.java').read_text()
        bridge = (ROOT / 'src/dev/stockingfish/app/ControlPanel.java').read_text()
        self.assertIn('Analysis desk', activity)
        self.assertIn('Session setup', activity)
        self.assertIn('Engine room', activity)
        self.assertNotIn('dp(1100)', activity)
        self.assertIn('contentHeight', bridge)
        self.assertIn('publicEvaluation', activity)
        html = (ROOT / 'assets/ui/engine.html').read_text()
        self.assertIn('ResizeObserver', html)
        self.assertIn('aria-label="Search budget presets"', html)

    def test_full_engine_source(self):
        import hashlib
        base = ROOT / 'vendor/stockfish-lite'
        for name in ['src/main.cpp', 'src/Makefile', 'src/nn-61e7af4bb97d.nnue', 'src/nnue/features/p_hm.cpp', 'Copying.txt', 'AUTHORS']:
            self.assertTrue((base / name).is_file(), name)
        self.assertEqual(hashlib.sha256((base / 'src/nn-61e7af4bb97d.nnue').read_bytes()).hexdigest(),
                         '61e7af4bb97d51eeeb25d322916f86513b5cd3a827ce189c98c6e31946f99e5b')
        full = ROOT / 'vendor/stockfish/stockfish'
        for name in ['src/main.cpp', 'src/Makefile', 'src/nn-1a298aa575a0.nnue', 'src/nnue/features/half_ka_v2_hm.cpp', 'Copying.txt', 'AUTHORS']:
            self.assertTrue((full / name).is_file(), name)
        self.assertEqual(hashlib.sha256((full / 'src/nn-1a298aa575a0.nnue').read_bytes()).hexdigest(),
                         '1a298aa575a085434d29027978dc36867fe9c5bcea9376654b7a8eba1e52dfc2')
        workflow = (ROOT / '.github/workflows/build.yml').read_text()
        self.assertIn('bash tools/build-400.sh', workflow)
        script = (ROOT / 'tools/build-engine.sh').read_text()
        self.assertIn('-DUSE_LITE_NET', script)
        self.assertIn('libstockfish-lite.so', script)
        full_build = (ROOT / 'tools/build-full-engine.sh').read_text()
        self.assertIn('bash tools/build-engine.sh full', full_build)
        self.assertIn('Full Stockfish 19', (ROOT / 'README.md').read_text())
        self.assertIn('libstockfish.so', script)
        self.assertIn("role==DualEngineAnalysis.Role.FULL_RECOMMENDER", (ROOT / 'src/dev/stockingfish/app/UciEngine.java').read_text())

    def test_neon_highlights_and_real_bar(self):
        service = (ROOT / 'src/dev/stockingfish/app/OverlayService.java').read_text()
        overlay = (ROOT / 'src/dev/stockingfish/app/OverlayViews.java').read_text()
        activity = (ROOT / 'src/dev/stockingfish/app/MainActivity.java').read_text()
        self.assertIn('class HighlightLayer', overlay)
        self.assertIn('ClassificationRaster.square(', overlay)
        self.assertIn('ClassificationRaster.piece(', overlay)
        raster = (ROOT / 'src/dev/stockingfish/app/ClassificationRaster.java').read_text()
        self.assertIn('else if(destination)alpha=.30;', raster)
        self.assertIn('getLocationOnScreen(origin)', overlay)
        self.assertIn('drawEvaluation(drawing)', overlay)
        self.assertNotIn('AnalysisPanel', service)
        self.assertNotIn('ArrowLayer', overlay)
        self.assertNotIn('cleanCapture', service)
        self.assertIn('OverlayCompositor.WINDOW_ALPHA', service)
        self.assertIn('AnalysisStyle.square', overlay)
        self.assertIn('windowAlpha,hidden', overlay)
        self.assertIn('beginLearning', (ROOT / 'src/dev/stockingfish/app/BoardRecognizer.java').read_text())
        self.assertIn('PieceSilhouette.extract', (ROOT / 'src/dev/stockingfish/app/BoardRecognizer.java').read_text())
        self.assertIn('MemoryPolicy.pressure(level)', service)
        self.assertIn('"Logs"', activity)
        self.assertIn('onboarding', activity)
        self.assertIn('SessionLog', activity)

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
                     'lib/arm64-v8a/libstockfish.so', 'lib/arm64-v8a/libstockfish-lite.so',
                     'assets/Stockfish-Full-PROVENANCE.txt', 'lib/arm64-v8a/libc++_shared.so',
                     'lib/arm64-v8a/libonnxruntime.so', 'lib/arm64-v8a/libonnxruntime4j_jni.so']:
            assert path in names, path
        assert 'assets/stockfish' not in names, 'duplicate engine asset'
        assert 'lib/arm64-v8a/libstockfish.so' in names and 'lib/arm64-v8a/libstockfish-lite.so' in names
        full = package.read('lib/arm64-v8a/libstockfish.so')
        lite = package.read('lib/arm64-v8a/libstockfish-lite.so')
        assert len(full) > 95_000_000 and len(lite) < 10_000_000, 'full and Lite must be distinct networks'
        assert full[:4] == lite[:4] == b'\x7fELF', 'actual native engines required'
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
        assert any(n.endswith('vendor/stockfish/stockfish/src/nn-1a298aa575a0.nnue') for n in names)
        assert any(n.endswith('src/dev/stockingfish/app/DualEngineAnalysis.java') for n in names)
        assert any(n.endswith('vendor/stockfish-lite/src/main.cpp') for n in names)
        assert any(n.endswith('vendor/stockfish-lite/src/nn-61e7af4bb97d.nnue') for n in names)
        assert any(n.endswith('assets/Stockfish-Lite-PROVENANCE.txt') for n in names)
        revisions = [n for n in names if n.endswith('/SOURCE_REVISION.txt')]
        assert len(revisions) == 1
        assert archive.testzip() is None
        for path, digest in [('vendor/stockfish/stockfish/src/nn-1a298aa575a0.nnue',
                              '1a298aa575a085434d29027978dc36867fe9c5bcea9376654b7a8eba1e52dfc2'),
                             ('vendor/stockfish-lite/src/nn-61e7af4bb97d.nnue',
                              '61e7af4bb97d51eeeb25d322916f86513b5cd3a827ce189c98c6e31946f99e5b')]:
            matches = [n for n in names if n.endswith('/' + path)]
            assert len(matches) == 1 and hashlib.sha256(archive.read(matches[0])).hexdigest() == digest, path
    print('PASS APK contents, both engine libraries, source NNUE hashes, archive exclusions and ZIP integrity')


if __name__ == '__main__':
    if len(sys.argv) == 3:
        inspect_artifacts(*sys.argv[1:])
    else:
        unittest.main()
