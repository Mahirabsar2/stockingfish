package dev.stockingfish.app

import android.graphics.RectF
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Android JSON and recognition data boundaries; not a physical capture test. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DiagnosticsTest {
    @Before fun start() { SessionLog.initialize(null); SessionLog.clear(); SessionLog.enabled(true) }
    @After fun stop() { SessionLog.clear(); SessionLog.enabled(true) }

    @Test fun observedConfidenceExportsAsValidSanitizedJson() {
        val board = ChessPosition.start().board()
        val probabilities = FloatArray(64) { .875f }
        board[0] = '?'
        val observation = RecognitionConfidence(board, probabilities, "ONNX")
        val detection = BoardRecognizer.Detection(board, RectF(0f, 0f, 256f, 256f), .875f, .875f, observation)
        board[1] = '?'
        assertEquals('N', detection.canonical[1])
        SessionLog.add("ERROR", "private/account/path and raw screen text")
        SessionLog.recognition(detection.confidence, false, true, false)
        val text = SessionLog.json()
        val json = JSONObject(text)
        assertEquals(1, json.getInt("schema"))
        val squares = json.getJSONArray("recognition").getJSONObject(0).getJSONArray("squares")
        assertEquals(64, squares.length())
        assertEquals("h8", squares.getJSONObject(0).getString("square"))
        assertTrue(squares.getJSONObject(0).isNull("confidence"))
        assertEquals(.875, squares.getJSONObject(1).getDouble("confidence"), .000001)
        assertFalse(text.contains("private/account/path"))
        assertFalse(text.contains("raw screen text"))
        assertFalse(json.getJSONArray("recognition").getJSONObject(0).getBoolean("accepted"))
    }

    @Test fun missingStatsAndMateNeverBecomeInventedMeasurements() {
        val info = UciEngine.Info(1, 21, -1, -1, -1, -1, "e2e4", UciEngine.Score(10000, "M+3"), null)
        SessionLog.performance(info)
        val json = JSONObject(SessionLog.json()).getJSONArray("performance").getJSONObject(0)
        for (name in listOf("seldepth", "nodes", "nps", "knps", "timeMs", "scoreWhiteCp")) assertTrue(name, json.isNull(name))
        assertEquals(3, json.getInt("mateWhite"))
        assertEquals(21, json.getInt("depth"))
        SessionLog.enabled(false)
        val before = SessionLog.json()
        SessionLog.performance(info)
        assertEquals(before, SessionLog.json())
    }
}
