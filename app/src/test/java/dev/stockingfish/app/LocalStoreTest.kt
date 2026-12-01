package dev.stockingfish.app

import androidx.room.Room
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Executable Room/JSON regressions; these do not substitute for physical-device testing. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LocalStoreTest {
    private lateinit var db: LocalDatabase
    @Before fun create() {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), LocalDatabase::class.java)
            .allowMainThreadQueries().build()
    }
    @After fun close() { db.close() }

    @Test fun backupRoundTripPreservesAnalyses() = runBlocking {
        val game = GameEntity(pgn = PgnGame.parse("1. e4 e5 *").export(), variant = "Standard", updatedAt = 1234)
        val id = db.dao().addGame(game)
        val report = JSONObject().put("ply", 0).put("uci", "e2e4").put("classification", "Best")
            .put("before", .5).put("after", .5).put("best", .5).put("loss", 0).toString()
        db.dao().addReports(listOf(AnalysisEntity(gameId = id, ply = 0, reportJson = report)))
        val exported = LocalBackup.export(db)
        db.dao().clearLocalData()
        LocalBackup.restore(db, exported)
        val restored = db.dao().games().single()
        assertEquals(game.pgn, restored.pgn)
        val analysis = db.dao().reports(restored.id).single()
        assertEquals(0, analysis.ply)
        assertEquals("e2e4", JSONObject(analysis.reportJson).getString("uci"))
    }

    @Test fun corruptLaterGameLeavesDatabaseUnchanged() = runBlocking {
        db.dao().addGame(GameEntity(pgn = "*", variant = "Standard", updatedAt = 1))
        val corrupt = """{"format":"stockingfish-local","version":1,"games":[{"pgn":"1. e4 *","reports":[]},{"pgn":"1. Qz9 *","reports":[]}]}"""
        try { LocalBackup.restore(db, corrupt); fail("Invalid game accepted") } catch (_: IllegalArgumentException) { }
        assertEquals(1, db.dao().games().size)
    }

    @Test fun invalidAnalysisDoesNotCreateAnyGames() = runBlocking {
        val corrupt = """{"format":"stockingfish-local","version":1,"games":[{"pgn":"1. e4 *","reports":[{"ply":20,"uci":"e2e4"}]}]}"""
        try { LocalBackup.restore(db, corrupt); fail("Invalid report accepted") } catch (_: IllegalArgumentException) { }
        assertTrue(db.dao().games().isEmpty())
    }

    @Test fun nativeDefaultsUseRequestedBaseline() {
        assertEquals(1000, NativeSettings().liveMs)
        assertEquals(5000, NativeSettings().deepMs)
        assertEquals(256, NativeSettings().hashMb)
        assertEquals(2, NativeSettings().threads)
    }
}
