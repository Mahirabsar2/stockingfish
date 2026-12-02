from pathlib import Path
import unittest
R=Path(__file__).resolve().parents[1]
class NativeWiring(unittest.TestCase):
 def test_no_fabricated_presentation(self):
  t=(R/'native-ui/dev/stockingfish/app/NativeActivity.kt').read_text()
  for fake in ['"+0.25"','"NEXT +0.38"','"e2e4" else "0.02"']: self.assertNotIn(fake,t)
  for actual in ['collectAsState','DeepAnalysis.statistics','rememberLauncherForActivityResult','semantics']: self.assertIn(actual,t)
 def test_persistent_model(self):
  t=(R/'native-ui/dev/stockingfish/app/NativeModel.kt').read_text()
  for s in ['AndroidViewModel','viewModelScope','DeepAnalysis(','dao()','cancel()','generation','SettingsStore','game.position']: self.assertIn(s,t)
 def test_complete_report_visible_and_saved(self):
  ui=(R/'native-ui/dev/stockingfish/app/NativeActivity.kt').read_text()
  for field in ['r.bestSan','r.missed','r.continuation','r.model']: self.assertTrue(field in ui, 'Missing visible report field '+field)
  model=(R/'native-ui/dev/stockingfish/app/NativeModel.kt').read_text()
  self.assertIn('JSONObject(r.data())',model);self.assertIn('dao.saveReport(',model)
 def test_kotlin_room_compiler(self):
  t=(R/'app/build.gradle').read_text();self.assertIn("id 'org.jetbrains.kotlin.kapt'",t);self.assertIn("kapt 'androidx.room:room-compiler",t)
 def test_capture_only_guides_confirmed_user_turn(self):
  service=(R/'src/dev/stockingfish/app/OverlayService.java').read_text()
  self.assertTrue('UciEngine.shouldGuide' in service, 'Capture must suppress opponent-turn recommendations')
  uncertain=service.split('private void softUncertain(String text){',1)[1].split('private void hardInvalidate',1)[0]
  self.assertIn('hasConfirmed=false',uncertain);self.assertIn('cancelEngine()',uncertain)
 def test_adaptive_live_budget_is_wired_to_both_frontends(self):
  model=(R/'native-ui/dev/stockingfish/app/NativeModel.kt').read_text()
  coordinator=(R/'src/dev/stockingfish/app/DualEngineAnalysis.java').read_text()
  self.assertIn('LiveSearchBudget.millis',model)
  self.assertIn('LiveSearchBudget.millis',coordinator)
  self.assertIn('settings.deepMs',model) # independent deep budget must remain unchanged
 def test_confidence_diagnostics_are_wired(self):
  service=(R/'src/dev/stockingfish/app/OverlayService.java').read_text()
  model=(R/'native-ui/dev/stockingfish/app/NativeModel.kt').read_text()
  ui=(R/'native-ui/dev/stockingfish/app/NativeActivity.kt').read_text()
  recognizer=(R/'src/dev/stockingfish/app/BoardRecognizer.java').read_text()
  for term,text in [('SessionLog.recognition',service),('SessionLog.performance',service),('SessionLog.performance',model),('SessionLog.json()',ui),('squareConfidence[square] = confidence',recognizer)]:
   self.assertTrue(term in text, 'Missing production diagnostics wiring: '+term)
 def test_live_game_uses_second_engine_and_explicit_seed(self):
  service=(R/'src/dev/stockingfish/app/OverlayService.java').read_text()
  model=(R/'native-ui/dev/stockingfish/app/NativeModel.kt').read_text()
  ui=(R/'native-ui/dev/stockingfish/app/NativeActivity.kt').read_text()
  for term in ['seed_pgn','tracker.seed(', 'liveGame.accept(', 'current.classify(', 'LiveSessionStore.save(', 'engine_deep_ms', 'publicReports', 'publicGamePgn']:
   self.assertIn(term,service)
  for term in ['OverlayService.publicReports','OverlayService.publicGamePgn','captureSeedPgn','engine_deep_ms']:
   self.assertIn(term,model)
  self.assertIn('model.captureSeedPgn()',ui)
  self.assertIn('Candidate classification: Not yet analyzed',ui)
 def test_local_move_finder_only_guides_the_selected_side(self):
  model=(R/'native-ui/dev/stockingfish/app/NativeModel.kt').read_text()
  refresh=model.split('fun refreshLive() {',1)[1].split('fun analyzeGame()',1)[0]
  gate=refresh.index('UciEngine.shouldGuide') if 'UciEngine.shouldGuide' in refresh else -1
  search=refresh.index('engine.search(')
  self.assertGreaterEqual(gate,0,'Local Move Finder must reject an opponent-turn position before searching')
  self.assertLess(gate,search)
  self.assertIn("Opponent's turn",refresh)
 def test_native_release(self):
  t=(R/'.github/workflows/build.yml').read_text()
  for s in ['release/4.0.0','build-400.sh','assembleRelease','stockingfish-4.0.0-arm64.apk']: self.assertIn(s,t)
if __name__=='__main__':unittest.main()
