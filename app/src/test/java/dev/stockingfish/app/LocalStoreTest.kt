package dev.stockingfish.app

import androidx.room.Room
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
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

    @Test fun versionOneMigrationPreservesExistingRows() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val path = context.getDatabasePath("migration-1-2-test.db")
        path.parentFile!!.mkdirs()
        android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
            old.execSQL("CREATE TABLE games (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, pgn TEXT NOT NULL, variant TEXT NOT NULL, updatedAt INTEGER NOT NULL)")
            old.execSQL("CREATE TABLE analyses (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, gameId INTEGER NOT NULL, ply INTEGER NOT NULL, reportJson TEXT NOT NULL)")
            old.execSQL("INSERT INTO games VALUES (1, '*', 'Standard', 1234)")
            old.version = 1
        }
        val migrated = Room.databaseBuilder(context, LocalDatabase::class.java, path.name)
            .addMigrations(LocalDatabase.MIGRATION_1_2).allowMainThreadQueries().build()
        try {
            assertEquals(1L, migrated.dao().games().single().id)
            val cursor = migrated.openHelper.readableDatabase.query("PRAGMA index_list(analyses)")
            cursor.use { assertTrue(it.moveToFirst()); assertEquals("index_analyses_gameId", it.getString(1)) }
        } finally { migrated.close(); context.deleteDatabase(path.name) }
    }

    @Test fun settingsMigrationDoesNotOverwriteNativeValues() = runBlocking {
        val settings = SettingsStore(RuntimeEnvironment.getApplication(), test = true)
        settings.save(NativeSettings(liveMs = 1750, deepMs = 12000, hashMb = 64, threads = 1, theme = "AMOLED"))
        settings.migrate()
        val actual = settings.flow.first()
        assertEquals(12000, actual.deepMs)
        assertEquals(64, actual.hashMb)
        assertEquals("AMOLED", actual.theme)
    }

    @Test fun replacingReportForSamePlyDoesNotDuplicate() = runBlocking {
        val id = db.dao().addGame(GameEntity(pgn=PgnGame.parse("1. e4 *").export(),variant="Standard",updatedAt=1))
        db.dao().saveReport(AnalysisEntity(gameId=id,ply=0,reportJson="first"))
        db.dao().saveReport(AnalysisEntity(gameId=id,ply=0,reportJson="replacement"))
        assertEquals("replacement", db.dao().reports(id).single().reportJson)
    }

    @Test fun completeReportExportIncludesRequiredFields() {
        val p = ChessPosition.start()
        fun result(position: ChessPosition): UciEngine.Result {
            val move=position.legalMoves().first().uci()
            val score=UciEngine.Score(0,"+0.00")
            val info=UciEngine.Info(1,20,28,100000L,200000L,500L,move,score,intArrayOf(100,800,100))
            return UciEngine.Result(position.fen(),move,score,20,listOf(info),AnalysisStyle.Quality.BEST)
        }
        val before=result(p)
        val after=result(p.apply(p.move(before.move)))
        val report=DeepAnalysis.Report(0,p,before.move,before.move,"Not provided","Unknown","Unavailable",
            before,after,after,DeepAnalysis.BEST,"Test reason","No established miss",true)
        val json=JSONObject(report.data())
        for(key in listOf("ply","moveNumber","player","rating","ratingSystem","timeControl","move","uci",
            "bestSan","bestUci","evaluationBefore","evaluationAfter","evaluationBest","before","after","best","loss",
            "classification","reason","missedOpportunity","continuation","response","model","uncertain","text"))
            assertTrue("Missing $key",json.has(key))
        for(key in listOf("statisticsBefore","statisticsAfter","statisticsBest")) {
            val statistics=json.getJSONObject(key)
            assertEquals(500L,statistics.getLong("thinkingTimeMs"))
            assertEquals(200.0,statistics.getDouble("knps"),0.0)
        }
    }

    @Test fun capturedGameAndInternalReportPersistTogether() = runBlocking {
        val game=PgnGame.parse("1. e4 e5 *")
        fun result(p:ChessPosition):UciEngine.Result {
            val move=p.legalMoves().first().uci();val score=UciEngine.Score(0,"+0.00")
            val info=UciEngine.Info(1,20,28,100000L,200000L,500L,move,score,intArrayOf(100,800,100))
            return UciEngine.Result(p.fen(),move,score,20,listOf(info),AnalysisStyle.Quality.BEST)
        }
        val before=result(game.position(0));val after=result(game.position(1))
        val bestAfter=result(game.position(0).apply(game.position(0).move(before.move)))
        val report=DeepAnalysis.Report(0,game.position(0),"e2e4",before.move,"Not provided","Unknown","Unavailable",
            before,after,bestAfter,DeepAnalysis.BEST,"Internal comparison","Unavailable",true)
        val id=LiveSessionStore.save(db,0,game.export(),report)
        assertTrue(id>0)
        assertEquals(id,LiveSessionStore.save(db,id,game.export(),report))
        assertEquals(1,db.dao().games().size)
        assertEquals("e2e4",JSONObject(db.dao().reports(id).single().reportJson).getString("uci"))
        game.play("Nf3")
        LiveSessionStore.save(db,id,game.export(),null)
        assertEquals(3,PgnGame.parse(db.dao().games().single().pgn).moves.size)
        assertEquals(1,db.dao().reports(id).size)
        try {
            LiveSessionStore.save(db,id,PgnGame.parse("1. d4 *").export(),report)
            fail("Mismatched captured report accepted")
        } catch(expected:IllegalArgumentException) { }
        assertEquals(3,PgnGame.parse(db.dao().games().single().pgn).moves.size)
    }

    @Test fun nativeDefaultsUseRequestedBaseline() {
        assertEquals(1000, NativeSettings().liveMs)
        assertEquals(5000, NativeSettings().deepMs)
        assertEquals(256, NativeSettings().hashMb)
        assertEquals(2, NativeSettings().threads)
    }
}
