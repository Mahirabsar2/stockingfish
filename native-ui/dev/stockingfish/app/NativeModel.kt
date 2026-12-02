package dev.stockingfish.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicLong

internal enum class Workspace { MOVE_FINDER, DEEP_GAME_ANALYSIS }
internal data class NativeUiState(
    val workspace: Workspace = Workspace.MOVE_FINDER,
    val position: String = ChessPosition.START_FEN,
    val userWhite: Boolean = true,
    val status: String = "Move Finder · confirming a local chess position",
    val live: UciEngine.Result? = null,
    val forecast: UciEngine.Result? = null,
    val candidateReport: DeepAnalysis.Report? = null,
    val captureActive: Boolean = false,
    val reports: List<DeepAnalysis.Report> = emptyList(),
    val selectedPly: Int = 0,
    val gameCount: Int = 0,
    val plyCount: Int = 0,
    val savedGames: List<GameEntity> = emptyList(),
    val busy: Boolean = false,
    val settings: NativeSettings = NativeSettings(),
    val uncertainty: String? = null
)

/** Owns both independent FULL engine processes, one confirmed game and all native UI state. */
internal class NativeModel(application: Application) : AndroidViewModel(application) {
    private val database = LocalDatabase.get(application)
    private val settingsStore = SettingsStore(application)
    private val operation = Mutex() // separate engine processes/configuration; serialize CPU-heavy searches
    private val generation = AtomicLong()
    private val state = MutableStateFlow(NativeUiState())
    val ui: StateFlow<NativeUiState> = state.asStateFlow()
    private var game = PgnGame()
    private val storage = Mutex()
    private val gameIds = java.util.concurrent.ConcurrentHashMap<PgnGame,Long>()
    @Volatile private var captureOwner=false
    private var finder: UciEngine? = null
    private var analyst: UciEngine? = null
    private var activeJob: Job? = null
    private var reportCache = mutableListOf<DeepAnalysis.Report>()
    private var capturePgn = ""
    private val lib get() = File(getApplication<Application>().applicationInfo.nativeLibraryDir,"libstockfish.so").absolutePath

    init {
        viewModelScope.launch {
            settingsStore.migrate()
            val settings = settingsStore.flow.first()
            withContext(Dispatchers.IO){SessionLog.initialize(File(getApplication<Application>().filesDir,"analysis-events.log"))}
            val games=database.dao().games()
            state.value = state.value.copy(settings=settings,gameCount=games.size,savedGames=games)
            withContext(Dispatchers.IO){getApplication<Application>().assets.open("openings-v4.tsv").use{OpeningReference.load(it)}}
            captureSettings(settings)
            refreshLive()
        }
    }
    fun switchWorkspace(workspace: Workspace) {
        cancelSearch(); state.value=state.value.copy(workspace=workspace,status=if(workspace==Workspace.MOVE_FINDER) "Move Finder · local analysis" else "Deep Game Analysis · local classification",busy=false)
        if(captureOwner||OverlayService.running)pollCapture() else if(workspace==Workspace.MOVE_FINDER) refreshLive()
    }
    fun setUserSide(white: Boolean) { cancelSearch(); state.value=state.value.copy(userWhite=white); refreshLive() }
    fun selectPly(ply: Int) {
        if(captureOwner||OverlayService.running)return
        if(ply !in game.positions.indices)return
        cancelSearch(); state.value=state.value.copy(position=game.position(ply).fen(),selectedPly=ply,live=null,uncertainty=null)
        if(state.value.workspace==Workspace.MOVE_FINDER)refreshLive()
    }
    fun playUci(uci: String) {
        if(captureOwner || OverlayService.running) return
        val p=try{ChessPosition.fromFen(state.value.position)}catch(_:Exception){return}
        val move=try{p.move(uci)}catch(_:Exception){return}
        cancelSearch();
        if(state.value.selectedPly<game.moves.size) { game.truncate(state.value.selectedPly); reportCache=reportCache.take(state.value.selectedPly).toMutableList() }
        game.play(move.uci())
        val ply=game.moves.size; val fen=game.position(ply).fen()
        state.value=state.value.copy(position=fen,selectedPly=ply,plyCount=ply,live=null,reports=reportCache.toList(),uncertainty=null,status="Position confirmed · ${if(game.position(ply).whiteToMove)"White" else "Black"} to move")
        persistGame(); if(state.value.workspace==Workspace.MOVE_FINDER)refreshLive()
    }
    fun loadPgn(text: String, existingId: Long = 0) {
        if(captureOwner || OverlayService.running) { state.value=state.value.copy(uncertainty="Stop screen capture before loading a local game"); return }
        cancelSearch()
        try {
            require(text.length<=1_000_000){"PGN exceeds 1 MB"}
            val parsed=PgnGame.parse(text);game=parsed;reportCache.clear();if(existingId>0)gameIds[parsed]=existingId
            state.value=state.value.copy(position=parsed.position(0).fen(),selectedPly=0,plyCount=parsed.moves.size,reports=emptyList(),live=null,uncertainty=null,
                status="PGN validated · ${parsed.moves.size} half-moves · ${if(parsed.position(0).chess960)"Chess960" else "Standard"}")
            persistGame();if(state.value.workspace==Workspace.MOVE_FINDER)refreshLive()
        } catch(error: Exception) { state.value=state.value.copy(uncertainty="PGN rejected: ${error.message ?: "invalid notation"}",status="No position changed") }
    }
    fun loadFen(fen: String) { loadPgn(PgnGame(ChessPosition.fromFen(fen)).export()) }
    fun captureSettings(settings: NativeSettings) {
        getApplication<Application>().getSharedPreferences("stockingfish3",android.content.Context.MODE_PRIVATE).edit()
            .putInt("engine_time_ms",settings.liveMs).putInt("engine_deep_ms",settings.deepMs).putInt("engine_hash_mb",safeHash(settings))
            .putInt("engine_threads",settings.threads).putBoolean("diagnostics",settings.diagnostics).apply()
        SessionLog.enabled(settings.diagnostics)
    }
    fun exportPgn(): String = game.export()
    fun captureSeedPgn(): String = PgnGame.parse(game.export()).also { it.truncate(state.value.selectedPly.coerceIn(0,it.moves.size)) }.export()
    fun moveHistory(): List<String> = game.moves.toList()

    fun refreshLive() {
        if(captureOwner||OverlayService.running)return
        cancelSearch()
        val snapshot=state.value.position;val token=generation.incrementAndGet()
        if (!UciEngine.shouldGuide(ChessPosition.fromFen(snapshot).whiteToMove,state.value.userWhite)) {
            state.value=state.value.copy(busy=false,status="Opponent's turn · tracking without a recommendation",uncertainty=null)
            return
        }
        val candidateGame=PgnGame.parse(captureSeedPgn())
        state.value=state.value.copy(busy=true,live=null,status="Move Finder · searching confirmed position",uncertainty=null)
        activeJob=viewModelScope.launch(Dispatchers.IO) {
            try {
                operation.withLock {
                    val s=settingsStore.flow.first();val engine=getFinder(s)
                    val budget=LiveSearchBudget.millis(ChessPosition.fromFen(snapshot),s.liveMs)
                    val result=try{engine.search(snapshot,0,budget,null)}catch(e:Exception){if(token!=generation.get()||e is CancellationException)throw e;engine.search(snapshot,0,budget,null)}
                    SessionLog.performance(result.principal())
                    withContext(Dispatchers.Main) {
                        if(token==generation.get() && snapshot==state.value.position) state.value=state.value.copy(live=result,busy=false,status="Confirmed position · FULL Stockfish development build",uncertainty=null)
                    }
                    if(token==generation.get() && result.move.isNotEmpty()) {
                        candidateGame.play(result.move)
                        val report=DeepAnalysis(getAnalyst(s), { token==generation.get() }).analyze(candidateGame,candidateGame.moves.size-1,s.deepMs,reportCache.lastOrNull { it.ply==candidateGame.moves.size-2 })
                        SessionLog.performance(report.stats);SessionLog.performance(report.afterStats);SessionLog.performance(report.bestStats)
                        withContext(Dispatchers.Main) {
                            if(token==generation.get() && snapshot==state.value.position) state.value=state.value.copy(candidateReport=report)
                        }
                    }
                }
            } catch(e: CancellationException) { }
            catch(e: Exception) { if(token==generation.get())withContext(Dispatchers.Main){
                val measured=state.value.live?.takeIf{it.fen==snapshot}
                state.value=state.value.copy(busy=false,live=measured,candidateReport=null,
                    uncertainty=if(measured==null)"Search failed: ${e.message ?: e.javaClass.simpleName}" else "Deep candidate comparison unavailable: ${e.message ?: e.javaClass.simpleName}",
                    status=if(measured==null)"No recommendation · retry after confirmation" else "Move Finder complete · no candidate grade inferred")
            } }
        }
    }
    fun analyzeGame() {
        if(game.moves.isEmpty()){state.value=state.value.copy(uncertainty="Import or play a game before deep analysis");return}
        if(captureOwner||OverlayService.running){state.value=state.value.copy(uncertainty="Stop screen capture before post-game analysis");return}
        cancelSearch();val token=generation.incrementAndGet();val snapshot=PgnGame.parse(game.export());val target=game
        state.value=state.value.copy(workspace=Workspace.DEEP_GAME_ANALYSIS,busy=true,reports=reportCache.toList(),uncertainty=null,status="Deep analysis · internal Expected Points classification")
        activeJob=viewModelScope.launch(Dispatchers.IO) {
            try {
                operation.withLock {
                    val settings=settingsStore.flow.first();val engine=getAnalyst(settings);val deep=DeepAnalysis(engine, { token==generation.get() });var prior:DeepAnalysis.Report?=reportCache.lastOrNull()
                    for(ply in reportCache.size until snapshot.moves.size) {
                        if(token!=generation.get())throw CancellationException("Game changed")
                        val report=deep.analyze(snapshot,ply,settings.deepMs,prior)
                        SessionLog.performance(report.stats)
                        SessionLog.performance(report.afterStats)
                        SessionLog.performance(report.bestStats)
                        if(token!=generation.get())throw CancellationException("Game changed")
                        reportCache.add(report);prior=report
                        val list=reportCache.toList()
                        withContext(Dispatchers.Main) {
                            if(token==generation.get())state.value=state.value.copy(position=snapshot.position(ply).fen(),selectedPly=ply,reports=list,busy=true,
                                status="Deep analysis · ${ply+1} / ${snapshot.moves.size} · ${report.classification.label}${if(report.uncertain)" · uncertain" else ""}")
                        }
                        persistReport(target,report)
                    }
                    withContext(Dispatchers.Main) { if(token==generation.get())state.value=state.value.copy(busy=false,status="Deep analysis complete · ${reportCache.size} moves; uncertainty remains labelled") }
                }
            } catch(e: CancellationException) { }
            catch(e: Exception) { if(token==generation.get())withContext(Dispatchers.Main){state.value=state.value.copy(busy=false,uncertainty="Deep analysis stopped: ${e.message ?: e.javaClass.simpleName}",status="Saved analyses preserved") } }
        }
    }
    fun saveSettings(settings: NativeSettings) {
        cancelSearch()
        viewModelScope.launch(Dispatchers.IO) {
            operation.withLock {
                settingsStore.save(settings);captureSettings(settings)
                finder?.close();analyst?.close();finder=null;analyst=null
            }
            withContext(Dispatchers.Main){state.value=state.value.copy(settings=settings,status="Settings saved locally; both engines will restart with separate hash tables")}
        }
    }
    fun localExport() { viewModelScope.launch(Dispatchers.IO) { try { val json=LocalBackup.export(database);withContext(Dispatchers.Main){state.value=state.value.copy(status="Sanitized local JSON backup ready",uncertainty=json)} }catch(e:Exception){withContext(Dispatchers.Main){state.value=state.value.copy(uncertainty="Export failed: ${e.message}")} } } }
    fun restoreBackup(json:String) { viewModelScope.launch(Dispatchers.IO){try{LocalBackup.restore(database,json);withContext(Dispatchers.Main){state.value=state.value.copy(gameCount=database.dao().games().size,status="Validated local backup restored")}}catch(e:Exception){withContext(Dispatchers.Main){state.value=state.value.copy(uncertainty="Backup rejected: ${e.message}")} } } }
    fun clearLocalData() {
        cancelSearch()
        viewModelScope.launch(Dispatchers.IO) { storage.withLock {
            database.withTransaction{database.dao().clearLocalData()};gameIds.clear()
            withContext(Dispatchers.Main) { game=PgnGame();reportCache=mutableListOf();state.value=state.value.copy(gameCount=0,savedGames=emptyList(),reports=emptyList(),plyCount=0,live=null,forecast=null,position=ChessPosition.START_FEN,selectedPly=0,status="Local games and analyses cleared",uncertainty=null) }
        } }
    }

    private fun safeHash(s:NativeSettings):Int {
        val manager=getApplication<Application>().getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val memory=android.app.ActivityManager.MemoryInfo();manager.getMemoryInfo(memory)
        return s.hashMb.coerceAtMost(if(memory.lowMemory||memory.availMem<1_000_000_000L)32 else if(memory.availMem<1_800_000_000L)128 else 256)
    }
    private fun getFinder(s:NativeSettings):UciEngine { finder?.let{return it};return UciEngine(lib).also{it.configure(s.threads.coerceAtMost(Runtime.getRuntime().availableProcessors()),safeHash(s),1);finder=it} }
    private fun getAnalyst(s:NativeSettings):UciEngine { analyst?.let{return it};return UciEngine(File(getApplication<Application>().applicationInfo.nativeLibraryDir),DualEngineAnalysis.Role.FULL_ANALYST).also{it.configure(s.threads.coerceAtMost(Runtime.getRuntime().availableProcessors()),safeHash(s),3);analyst=it} }
    private fun cancelSearch() { generation.incrementAndGet();activeJob?.cancel();finder?.cancel();analyst?.cancel();state.value=state.value.copy(busy=false,live=null,forecast=null,candidateReport=null) }
    private fun persistGame() { val target=game;val text=target.export();viewModelScope.launch(Dispatchers.IO){try{storage.withLock{
        val id=database.dao().addGame(GameEntity(id=gameIds[target]?:0,pgn=text,variant=if(target.position(0).chess960)"Chess960" else "Standard",updatedAt=System.currentTimeMillis()));gameIds[target]=id
        val rows=database.dao().games();withContext(Dispatchers.Main){state.value=state.value.copy(gameCount=rows.size,savedGames=rows)}
    }}catch(e:Exception){withContext(Dispatchers.Main){state.value=state.value.copy(uncertainty="Game save failed: ${e.message}")}}} }
    private suspend fun persistReport(g:PgnGame,r:DeepAnalysis.Report) { storage.withLock {
        val dao=database.dao();val id=gameIds[g]?:dao.addGame(GameEntity(pgn=g.export(),variant=if(g.position(0).chess960)"Chess960" else "Standard",updatedAt=System.currentTimeMillis())).also{gameIds[g]=it}
        val json=JSONObject(r.data()).toString()
        dao.saveReport(AnalysisEntity(gameId=id,ply=r.ply,reportJson=json))
    } }
    fun capturePreparing(ready:()->Unit) {
        captureOwner=true;cancelSearch()
        viewModelScope.launch(Dispatchers.IO){operation.withLock{finder?.close();analyst?.close();finder=null;analyst=null};withContext(Dispatchers.Main){ready()}}
    }
    fun captureStopped(){
        captureOwner=false
        state.value=state.value.copy(captureActive=false,live=null,forecast=null,candidateReport=null,position=game.position(game.moves.size).fen(),selectedPly=game.moves.size,
            status="Capture stopped · recorded game retained for replay and deep analysis",uncertainty=null)
    }
    fun pollCapture() {
        if(!captureOwner&&!OverlayService.running)return
        val pgn=OverlayService.publicGamePgn
        if(pgn.isNotEmpty()&&pgn!=capturePgn){
            runCatching { PgnGame.parse(pgn) }.onSuccess { recorded ->
                game=recorded;capturePgn=pgn
                if(OverlayService.publicGameId>0)gameIds[recorded]=OverlayService.publicGameId
            }
        }
        if(OverlayService.publicGameId>0)gameIds[game]=OverlayService.publicGameId
        val reports=OverlayService.publicReports.toList();reportCache=reports.toMutableList()
        val result=OverlayService.publicResult
        val fen=OverlayService.publicFen
        val confirmed=fen.isNotEmpty()
        val position=if(confirmed)fen else state.value.position
        if(!OverlayService.running&&state.value.captureActive)captureOwner=false
        state.value=state.value.copy(position=position,live=if(result?.fen==fen&&confirmed)result else null,
            candidateReport=OverlayService.publicCandidateReport.takeIf{confirmed&&result!=null},captureActive=OverlayService.running,
            reports=reports,plyCount=game.moves.size,selectedPly=game.moves.size,busy=false,userWhite=OverlayService.publicWhiteBottom,
            status=OverlayService.publicStatus+"\n"+OverlayService.publicDeepStatus,
            uncertainty=if(!confirmed)"Board not confirmed; last confirmed board retained without guidance" else null)
    }
    override fun onCleared() { cancelSearch();finder?.close();analyst?.close();super.onCleared() }
    companion object { fun factory(application:Application)=object:androidx.lifecycle.ViewModelProvider.Factory { @Suppress("UNCHECKED_CAST") override fun <T:androidx.lifecycle.ViewModel> create(modelClass:Class<T>):T=NativeModel(application) as T } }
}
