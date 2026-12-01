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

    def test_storage_restores_analysis_rows_and_baseline(self):
        text = (ROOT / 'native-ui/dev/stockingfish/app/LocalStore.kt').read_text()
        restore = text.split('suspend fun restore(', 1)[1]
        self.assertTrue('addReports' in restore, 'restore must retain analysis rows')
        self.assertTrue('val hashMb: Int = 256' in text, 'requested 256 MB baseline')

    def test_canvas_exposes_individual_accessible_square_actions(self):
        text = (ROOT / 'native-ui/dev/stockingfish/app/NativeActivity.kt').read_text()
        for marker in ['SquareAction', 'Role.Button', 'promotionMoves', 'drawLine', 'reducedMotion']:
            self.assertTrue(marker in text, marker)

if __name__ == '__main__':
    unittest.main()
