package dev.stockingfish.app

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.preferencesDataStore by preferencesDataStore(name = "stockingfish-settings-v4")

@Entity(tableName = "games")
data class GameEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val pgn: String, val variant: String, val updatedAt: Long)
@Entity(tableName = "analyses", indices = [Index("gameId")])
data class AnalysisEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val gameId: Long, val ply: Int, val reportJson: String)
@Dao
interface LocalDao {
    @Query("SELECT * FROM games ORDER BY updatedAt DESC") suspend fun games(): List<GameEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addGame(game: GameEntity): Long
    @Query("SELECT * FROM analyses WHERE gameId=:id ORDER BY ply") suspend fun reports(id: Long): List<AnalysisEntity>
    @Insert suspend fun addReports(rows: List<AnalysisEntity>)
    @Query("DELETE FROM analyses WHERE gameId=:id") suspend fun deleteReports(id: Long)
    @Query("DELETE FROM games") suspend fun deleteGames()
    @Query("DELETE FROM analyses") suspend fun deleteAnalyses()
    @Transaction suspend fun replaceReports(id: Long, rows: List<AnalysisEntity>) { deleteReports(id); addReports(rows) }
    @Transaction suspend fun clearLocalData() { deleteAnalyses(); deleteGames() }
}
@Database(entities = [GameEntity::class, AnalysisEntity::class], version = 2, exportSchema = true)
abstract class LocalDatabase : RoomDatabase() {
    abstract fun dao(): LocalDao
    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) { db.execSQL("CREATE INDEX IF NOT EXISTS index_analyses_gameId ON analyses(gameId)") }
        }
        @Volatile private var instance: LocalDatabase? = null
        fun get(context: Context): LocalDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, LocalDatabase::class.java, "stockingfish-v4.db")
                .addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}

data class NativeSettings(
    val liveMs: Int = 1000, val deepMs: Int = 5000, val threads: Int = 2, val hashMb: Int = 128,
    val theme: String = "System", val speech: Boolean = false, val speechRate: Float = 1f,
    val verbose: Boolean = false, val minimal: Boolean = false, val arrowWidth: Float = 4f,
    val reducedMotion: Boolean = false, val diagnostics: Boolean = true
)
class SettingsStore(private val context: Context) {
    private val data get() = context.preferencesDataStore
    val flow: Flow<NativeSettings> = data.data.map { p ->
        NativeSettings(p[intPreferencesKey("move_finder_ms")] ?: 1000, p[intPreferencesKey("deep_analysis_ms")] ?: 5000,
            p[intPreferencesKey("threads")] ?: 2, p[intPreferencesKey("hash_mb")] ?: 128,
            p[stringPreferencesKey("theme")] ?: "System", p[booleanPreferencesKey("speech")] ?: false,
            p[floatPreferencesKey("speech_rate")] ?: 1f, p[booleanPreferencesKey("verbose")] ?: false,
            p[booleanPreferencesKey("minimal")] ?: false, p[floatPreferencesKey("arrow_width")] ?: 4f,
            p[booleanPreferencesKey("reduced_motion")] ?: false, p[booleanPreferencesKey("diagnostics")] ?: true)
    }
    suspend fun save(s: NativeSettings) {
        data.edit { p ->
            p[intPreferencesKey("move_finder_ms")] = s.liveMs.coerceIn(500,2000)
            p[intPreferencesKey("deep_analysis_ms")] = s.deepMs.coerceIn(500,600000)
            p[intPreferencesKey("threads")] = s.threads.coerceIn(1,8)
            p[intPreferencesKey("hash_mb")] = s.hashMb.coerceIn(16,256)
            p[stringPreferencesKey("theme")] = s.theme
            p[booleanPreferencesKey("speech")] = s.speech; p[floatPreferencesKey("speech_rate")] = s.speechRate.coerceIn(.5f,2f)
            p[booleanPreferencesKey("verbose")] = s.verbose; p[booleanPreferencesKey("minimal")] = s.minimal
            p[floatPreferencesKey("arrow_width")] = s.arrowWidth.coerceIn(1f,12f)
            p[booleanPreferencesKey("reduced_motion")] = s.reducedMotion; p[booleanPreferencesKey("diagnostics")] = s.diagnostics
        }
        // Capture's existing preference listener is an integration adapter; DataStore is authoritative.
        context.getSharedPreferences("stockingfish3",Context.MODE_PRIVATE).edit()
            .putInt("engine_time_ms",s.liveMs).putInt("threads",s.threads).putInt("hash_mb",s.hashMb)
            .putBoolean("reduce_motion",s.reducedMotion).putBoolean("minimal_highlights",s.minimal)
            .putBoolean("diagnostics",s.diagnostics).apply()
    }
    suspend fun migrate() {
        val migrated=booleanPreferencesKey("legacy_migrated")
        if(data.data.first()[migrated] == true) return
        val old=context.getSharedPreferences("stockingfish3",Context.MODE_PRIVATE)
        save(NativeSettings(liveMs=old.getInt("engine_time_ms",1000).coerceIn(500,2000)))
        data.edit { it[migrated]=true }
    }
}

/** Versioned, explicit user export. No screenshots, device identifiers, files, accounts or unrelated logs. */
object LocalBackup {
    suspend fun export(db: LocalDatabase): String {
        val games=JSONArray()
        for(g in db.dao().games()) {
            val reports=JSONArray()
            for(r in db.dao().reports(g.id)) reports.put(JSONObject(r.reportJson))
            games.put(JSONObject().put("pgn",g.pgn).put("variant",g.variant).put("reports",reports))
        }
        return JSONObject().put("format","stockingfish-local").put("version",1).put("games",games).toString(2)
    }
    suspend fun restore(db: LocalDatabase, text: String) {
        require(text.length<=5_000_000) { "Backup limit: 5 MB" }
        val root=JSONObject(text)
        require(root.getString("format")=="stockingfish-local" && root.getInt("version")==1) { "Unsupported backup" }
        val rows=root.getJSONArray("games"); require(rows.length()<=500) { "Backup limit: 500 games" }
        val validated=(0 until rows.length()).map { index ->
            val row=rows.getJSONObject(index); val game=PgnGame.parse(row.getString("pgn"))
            GameEntity(pgn=game.export(),variant=if(game.position(0).chess960) "Chess960" else "Standard",updatedAt=System.currentTimeMillis())
        }
        // Validate the complete import before appending; existing games are never silently deleted.
        db.withTransaction { validated.forEach { db.dao().addGame(it) } }
    }
}
