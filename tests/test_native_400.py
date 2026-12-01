"""4.0.0 native architecture/release boundary contracts."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
R=Path(__file__).resolve().parents[1]
A='{http://schemas.android.com/apk/res/android}'
class Native400(unittest.TestCase):
 def test_native_build(self):
  text=(R/'app/build.gradle').read_text()
  for s in ['compose true','40000',"'4.0.0'",'room-runtime','datastore-preferences','activity-compose']:self.assertIn(s,text)
 def test_two_full_runtime(self):
  text=(R/'tools/build-400.sh').read_text();self.assertNotIn('stockfish-lite',text);self.assertIn('libenginepipe.so',text)
  m=ET.parse(R/'AndroidManifest.xml').getroot();self.assertEqual(m.attrib[A+'versionName'],'4.0.0');self.assertEqual(m.find('application/activity').attrib[A+'name'],'dev.stockingfish.app.NativeActivity')
 def test_primary_native_ui(self):
  t=(R/'native-ui/dev/stockingfish/app/NativeActivity.kt').read_text()
  for s in ['setContent','Move Finder','Deep Game Analysis','Canvas','contentDescription']:self.assertIn(s,t)
  self.assertNotIn('WebView',t)
 def test_storage(self):
  t=(R/'native-ui/dev/stockingfish/app/LocalStore.kt').read_text()
  for s in ['RoomDatabase','Migration','preferencesDataStore']:self.assertIn(s,t)
  self.assertIn('Not provided',(R/'src/dev/stockingfish/app/DeepAnalysis.java').read_text())
 def test_full_provenance(self):
  t=(R/'assets/Stockfish-400-PROVENANCE.txt').read_text();self.assertIn('39a2bc72f9aee59900c6cb8c37c5c7868517e99b',t);self.assertIn('nn-684d0e60e71d.nnue',t)
if __name__=='__main__':unittest.main()
