package dev.stockingfish.app

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.json.JSONObject

/** Java capture worker bridge. Room work never runs on the Android main thread. */
internal object LiveSessionStore {
    @JvmStatic fun save(context: Context, id: Long, pgn: String, report: DeepAnalysis.Report?): Long =
        runBlocking(Dispatchers.IO) { save(LocalDatabase.get(context), id, pgn, report) }

    internal suspend fun save(db: LocalDatabase, id: Long, pgn: String, report: DeepAnalysis.Report?): Long {
        val game = PgnGame.parse(pgn)
        if (report != null) {
            require(report.ply in game.moves.indices && game.moves[report.ply] == report.playedUci) {
                "Captured report does not match the recorded game"
            }
        }
        return db.withTransaction {
            val gameId = db.dao().addGame(GameEntity(id = id, pgn = game.export(),
                variant = if (game.position(0).chess960) "Chess960" else "Standard", updatedAt = System.currentTimeMillis()))
            if (report != null) db.dao().saveReport(AnalysisEntity(gameId = gameId, ply = report.ply,
                reportJson = JSONObject(report.data()).toString()))
            gameId
        }
    }
}
