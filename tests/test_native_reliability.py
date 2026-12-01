"""Structural guards complement executable engine, Room and legal-state tests."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]

class NativeReliability(unittest.TestCase):
    def test_cancellation_removes_guidance_and_prediction(self):
        text = (ROOT / 'native-ui/dev/stockingfish/app/NativeModel.kt').read_text()
        body = text.split('private fun cancelSearch()', 1)[1].split('\n    ', 1)[0]
        self.assertIn('live=null', body)
        self.assertIn('forecast=null', body)

    def test_publication_rechecks_generation_on_main_thread(self):
        text = (ROOT / 'native-ui/dev/stockingfish/app/NativeModel.kt').read_text()
        self.assertIn('withContext(Dispatchers.Main) {\n                        if(token==generation.get()', text)

    def test_legacy_capture_uses_native_settings(self):
        text = (ROOT / 'native-ui/dev/stockingfish/app/NativeActivity.kt').read_text()
        self.assertIn('captureSettings(state.settings)', text)
        service = (ROOT / 'src/dev/stockingfish/app/OverlayService.java').read_text()
        self.assertIn('engine_hash_mb', service)
        self.assertIn('engine_threads', service)

    def test_live_stats_and_prediction_are_distinct(self):
        text = (ROOT / 'native-ui/dev/stockingfish/app/NativeActivity.kt').read_text()
        self.assertIn('Predicted after move', text)
        self.assertIn('EP change', text)
        self.assertIn('DeepAnalysis.statistics(result?.principal())', text)

if __name__ == '__main__':
    unittest.main()
