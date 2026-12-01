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
 def test_kotlin_room_compiler(self):
  t=(R/'app/build.gradle').read_text();self.assertIn("id 'org.jetbrains.kotlin.kapt'",t);self.assertIn("kapt 'androidx.room:room-compiler",t)
 def test_native_release(self):
  t=(R/'.github/workflows/build.yml').read_text()
  for s in ['release/4.0.0','build-400.sh','assembleRelease','stockingfish-4.0.0-arm64.apk']: self.assertIn(s,t)
if __name__=='__main__':unittest.main()
