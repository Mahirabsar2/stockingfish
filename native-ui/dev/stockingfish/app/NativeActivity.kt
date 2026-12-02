package dev.stockingfish.app

import android.content.Intent
import android.app.Activity
import android.content.Context
import android.media.projection.MediaProjectionManager
import android.media.projection.MediaProjectionConfig
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.result.ActivityResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import androidx.compose.ui.semantics.Role
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class NativeActivity : ComponentActivity() {
    private val model by viewModels<NativeModel> { NativeModel.factory(application) }
    private var tts: TextToSpeech? = null
    private var previousSpeech: String? = null
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        tts=TextToSpeech(this){ status -> if(status==TextToSpeech.SUCCESS)tts?.language=Locale.getDefault() }
        setContent { val state by model.ui.collectAsStateWithLifecycle(); StockingfishTheme(state.settings.theme) { NativeHome(model) } }
    }
    fun speakOnce(text:String,settings:NativeSettings) {
        if(!settings.speech||text==previousSpeech)return
        previousSpeech=text
        tts?.setSpeechRate(settings.speechRate)
        tts?.speak(if(settings.verbose)text else text.substringBefore('\n'),TextToSpeech.QUEUE_FLUSH,null,"position")
    }
    override fun onDestroy(){tts?.stop();tts?.shutdown();tts=null;super.onDestroy()}
}

@Composable private fun StockingfishTheme(theme: String, content: @Composable () -> Unit) {
    val selected=if(theme=="System") { if(isSystemInDarkTheme()) "Dark" else "Light" } else theme
    val scheme=when(selected){
        "AMOLED"->darkColorScheme(primary=Color(0xff8dc7e0),secondary=Color(0xffe7a871),background=Color.Black,surface=Color(0xff080a0d),surfaceVariant=Color(0xff14181d))
        "Dark"->darkColorScheme(primary=Color(0xff91c4d7),secondary=Color(0xffe2a678),background=Color(0xff101820),surface=Color(0xff18232d),surfaceVariant=Color(0xff26323c))
        else->lightColorScheme(primary=Color(0xff24546a),secondary=Color(0xffb8754e),background=Color(0xfff3f0e8),surface=Color(0xfffffcf5),surfaceVariant=Color(0xffe7e1d6))
    }
    MaterialTheme(colorScheme=scheme,typography=Typography(),content=content)
}

@Composable private fun NativeHome(model:NativeModel) {
    val state by model.ui.collectAsStateWithLifecycle()
    val context=LocalContext.current
    val activity=context as? NativeActivity
    val scope= rememberCoroutineScope()
    var showSettings by remember { mutableStateOf(false) }
    var showBoard by remember { mutableStateOf(false) }
    var positionInput by remember { mutableStateOf("") }
    var pgnText by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    var practiceConsent by remember { mutableStateOf(false) }
    var capturePrompt by remember { mutableStateOf(false) }
    val capture=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->
        if(result.resultCode==Activity.RESULT_OK&&result.data!=null) {
            model.captureSettings(state.settings)
            context.getSharedPreferences("stockingfish3",Context.MODE_PRIVATE).edit().putBoolean("bot_mode",true).apply()
            context.startForegroundService(Intent(context,OverlayService::class.java).setAction(OverlayService.BEGIN)
                .putExtra("code",result.resultCode).putExtra("data",result.data).putExtra("white_bottom",state.userWhite).putExtra("seed_pgn",model.captureSeedPgn()))
            notice="Android screen sharing started; only confirmed positions receive guidance"
        } else {model.captureStopped();notice="Screen sharing declined; nothing captured"}
    }
    LaunchedEffect(Unit){while(isActive){model.pollCapture();delay(500)}}
    val import= rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){ uri -> if(uri!=null)scope.launch {
        try { val text=context.contentResolver.openInputStream(uri)?.bufferedReader()?.use{it.readText()}?:throw IllegalArgumentException("Cannot read selected PGN")
            pgnText=text;model.loadPgn(text);notice="PGN import validated locally" } catch(e:Exception){notice="Import failed: ${e.message}"}
    } }
    val export= rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/x-chess-pgn")){uri->if(uri!=null)scope.launch {
        try{context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use{it.write(model.exportPgn())};notice="PGN exported"}catch(e:Exception){notice="Export failed: ${e.message}"}
    } }
    val backup= rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")){uri->if(uri!=null)scope.launch {
        try{val json=LocalBackup.export(LocalDatabase.get(context));context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use{it.write(json)};notice="Sanitized backup exported"}catch(e:Exception){notice="Backup failed: ${e.message}"}
    } }
    val diagnosticExport=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")){uri->if(uri!=null)scope.launch {
        try{
            withContext(Dispatchers.IO){requireNotNull(context.contentResolver.openOutputStream(uri)){"Cannot open diagnostics destination"}.bufferedWriter().use{it.write(SessionLog.json())}}
            notice="Sanitized diagnostics JSON exported; includes observed board pieces and confidence, not account names, screenshots or raw messages"
        }catch(e:Exception){notice="Diagnostics export failed: ${e.message}"}
    } }
    val restore= rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->if(uri!=null)scope.launch {
        try{val json=context.contentResolver.openInputStream(uri)?.bufferedReader()?.use{it.readText()}?:throw IllegalArgumentException("Cannot read backup");LocalBackup.restore(LocalDatabase.get(context),json);notice="Validated backup restored"}catch(e:Exception){notice="Backup rejected: ${e.message}"}
    } }
    LaunchedEffect(state.live?.fen,state.live?.move,state.status) {
        if(state.live!=null)activity?.speakOnce("${if(state.position.contains(" w "))"White" else "Black"} to move. Recommended ${state.live!!.move}. ${state.candidateReport?.classification?.label?:"Classification pending"}",state.settings)
        else if(state.uncertainty!=null)activity?.speakOnce(state.uncertainty!!,state.settings)
    }
    
    val landscape= LocalConfiguration.current.screenWidthDp>600
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).windowInsetsPadding(WindowInsets.safeDrawing)) {
        Row(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically) {
            Image(painterResource(dev.stockingfish.rebuild.R.drawable.ic_stockingfish),contentDescription=null,modifier=Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Stockingfish 4",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
                Text(if(state.workspace==Workspace.MOVE_FINDER)"Move Finder" else "Deep Game Analysis",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.SemiBold)
            }
            TextButton(onClick={showSettings=true}) { Text("Settings") }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal=16.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            WorkspaceButton("Move Finder",state.workspace==Workspace.MOVE_FINDER,Modifier.weight(1f)){model.switchWorkspace(Workspace.MOVE_FINDER)}
            WorkspaceButton("Deep Analysis",state.workspace==Workspace.DEEP_GAME_ANALYSIS,Modifier.weight(1f)){model.switchWorkspace(Workspace.DEEP_GAME_ANALYSIS)}
        }
        if(notice!=null)Text(notice!!,Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=6.dp),style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary)
        if(landscape) Row(Modifier.weight(1f).padding(14.dp),horizontalArrangement=Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(.56f).verticalScroll(rememberScrollState())) {
                ChessBoard(state,Modifier.fillMaxWidth()) { model.playUci(it) }
                BoardControls(state,model){showBoard=true}
                CaptureControls(state,{capturePrompt=true}){context.startService(Intent(context,OverlayService::class.java).setAction(OverlayService.STOP));model.captureStopped()}
            }
            Column(Modifier.weight(.44f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                StatusLine(state);EvaluationRail(state,Modifier.fillMaxWidth());WorkspaceContent(state,model,{showBoard=true},{import.launch(arrayOf("application/x-chess-pgn","text/plain"))},{export.launch("stockingfish-game.pgn")})
                if(state.workspace==Workspace.DEEP_GAME_ANALYSIS) AnalysisReports(state)
            }
        } else Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=16.dp)) {
            ChessBoard(state,Modifier.fillMaxWidth()){model.playUci(it)}
            StatusLine(state)
            EvaluationRail(state,Modifier.fillMaxWidth())
            BoardControls(state,model){showBoard=true}
            CaptureControls(state,{capturePrompt=true}){context.startService(Intent(context,OverlayService::class.java).setAction(OverlayService.STOP));model.captureStopped()}
            WorkspaceContent(state,model,{showBoard=true},{import.launch(arrayOf("application/x-chess-pgn","text/plain"))},{export.launch("stockingfish-game.pgn")})
            if(state.workspace==Workspace.DEEP_GAME_ANALYSIS)AnalysisReports(state)
        }
    }
    if(capturePrompt) AlertDialog(onDismissRequest={capturePrompt=false},title={Text("Local screen analysis")},text={Column {
        Text("Use permitted practice or post-game positions only. The current local FEN/PGN seeds capture, including a game already in progress. Load the correct position first. Screen sharing stays on-device; no recording or automatic moves.")
        SettingToggle("I will use a permitted practice position",practiceConsent){practiceConsent=it}
        TextButton(onClick={context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:${context.packageName}")))}){Text("Grant overlay permission")}
        TextButton(onClick={context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}){Text("Optional accessibility safeguard")}
    }},confirmButton={TextButton(enabled=practiceConsent&&Settings.canDrawOverlays(context),onClick={
        capturePrompt=false
        model.capturePreparing{
            val manager=context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val intent=if(Build.VERSION.SDK_INT>=34)manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay()) else manager.createScreenCaptureIntent()
            capture.launch(intent)
        }
    }){Text("Ask Android to share screen")}},dismissButton={TextButton(onClick={capturePrompt=false}){Text("Cancel")}})
    if(showBoard) AlertDialog(onDismissRequest={showBoard=false},title={Text("Position and move input")},text={Column {
        Text("Paste the current FEN or game PGN before starting capture, including games already in progress. Hidden turn/castling/en-passant state is never guessed. Stop capture to replace its seed.")
        OutlinedTextField(value=positionInput,onValueChange={positionInput=it},label={Text("FEN, PGN, SAN or UCI")},modifier=Modifier.fillMaxWidth())
    }},confirmButton={TextButton(onClick={
        val input=positionInput.trim();val fen=runCatching{ChessPosition.fromFen(input)}.getOrNull()
        if(fen!=null)model.loadFen(fen.fen())
        else if(input.contains('[')||input.contains("1."))model.loadPgn(input)
        else {val p=ChessPosition.fromFen(state.position);runCatching{p.move(input)}.onSuccess{model.playUci(it.uci())}.onFailure{notice=it.message}}
        showBoard=false
    }){Text("Load / play")}},dismissButton={TextButton(onClick={showBoard=false}){Text("Cancel")}})
    if(showSettings) SettingsSheet(state.settings,{showSettings=false},{model.saveSettings(it)},
        {backup.launch("stockingfish-backup.json")},{restore.launch(arrayOf("application/json"))},{model.clearLocalData();notice="Local games and analyses cleared"},{diagnosticExport.launch("stockingfish-diagnostics.json")})
}

@Composable private fun WorkspaceButton(label:String,active:Boolean,modifier:Modifier,onClick:()->Unit){
    val shape=RoundedCornerShape(12.dp)
    Surface(modifier=modifier.heightIn(min=48.dp).clip(shape).clickable(onClick=onClick),shape=shape,
        color=if(active)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant) {
        Box(contentAlignment=Alignment.Center,modifier=Modifier.padding(horizontal=10.dp,vertical=9.dp)){
            Text(label,color=if(active)MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,style=MaterialTheme.typography.labelLarge)
        }
    }
}

/** Canvas paints once; transparent native nodes provide per-square TalkBack actions. */
@Composable private fun ChessBoard(state:NativeUiState,modifier:Modifier,onMove:(String)->Unit) {
    val position=remember(state.position){runCatching{ChessPosition.fromFen(state.position)}.getOrNull()}
    var selected by remember(state.position){mutableStateOf<Int?>(null)}
    var promotionMoves by remember(state.position){mutableStateOf<List<ChessPosition.Move>>(emptyList())}
    val colors=MaterialTheme.colorScheme
    val choose:(Int)->Unit={sq ->
        val from=selected
        if(from==null)selected=sq else {
            val matches=position?.legalMoves()?.filter{it.from==from&&it.to==sq}?:emptyList()
            if(matches.size>1)promotionMoves=matches else matches.firstOrNull()?.let{onMove(it.uci())}
            selected=null
        }
    }
    val transition=androidx.compose.animation.core.rememberInfiniteTransition(label="recommendation")
    val phase by transition.animateFloat(initialValue=.55f,targetValue=1f,
        animationSpec=androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(900),androidx.compose.animation.core.RepeatMode.Reverse),label="arrow opacity")
    Box(modifier.aspectRatio(1f).clip(RoundedCornerShape(5.dp)).border(1.dp,colors.outline,RoundedCornerShape(5.dp))) {
        Canvas(Modifier.matchParentSize().semantics { contentDescription="Chessboard. ${if(position?.whiteToMove==true)"White" else "Black"} to move." }) {
            val pos=position?:return@Canvas;val cell=size.width/8;val board=pos.board()
            val played=state.reports.getOrNull(state.selectedPly)?.playedUci
            val recommendation=state.live?.takeIf{it.fen==state.position}?.move
            val highlighted=if(state.workspace==Workspace.DEEP_GAME_ANALYSIS)played else recommendation
            val quality=if(state.workspace==Workspace.DEEP_GAME_ANALYSIS)state.reports.getOrNull(state.selectedPly)?.classification?.color else state.candidateReport?.classification?.color
            for(row in 0..7)for(col in 0..7){
                val file=if(state.userWhite)col else 7-col;val rank=if(state.userWhite)7-row else row
                val sq=rank*8+file;val rect=Offset(col*cell,row*cell);val squareSize=Size(cell,cell)
                val light=(rank+file)%2==1
                drawRect(if(light)Color(0xffece7d9) else Color(0xff718b89),rect,squareSize)
                if(col==0)drawContext.canvas.nativeCanvas.drawText("${rank+1}",rect.x+cell*.06f,rect.y+cell*.2f,android.graphics.Paint().apply{color=if(light)0xff426363.toInt() else android.graphics.Color.WHITE;textSize=cell*.15f;isAntiAlias=true})
                if(row==7)drawContext.canvas.nativeCanvas.drawText("${('a'.code+file).toChar()}",rect.x+cell*.82f,rect.y+cell*.96f,android.graphics.Paint().apply{color=if(light)0xff426363.toInt() else android.graphics.Color.WHITE;textSize=cell*.15f;isAntiAlias=true})
                val target=highlighted?.takeIf{it.length>=4}?.substring(2,4)==ChessPosition.square(sq)
                val tint=quality?.let{Color(it.color)}?:Color(0xff81b44a)
                if(target) {
                    drawRect(tint.copy(alpha=.30f),rect,squareSize)
                    drawRect(tint,rect,squareSize,style=Stroke(AnalysisStyle.borderWidth(cell)))
                }
                val piece=board[sq]
                if(piece!='.') {
                    val paint=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply{typeface=android.graphics.Typeface.create("serif",android.graphics.Typeface.BOLD);textAlign=android.graphics.Paint.Align.CENTER;textSize=cell*.72f;color=if(piece.isUpperCase())0xfffffcf4.toInt() else 0xff182733.toInt();setShadowLayer(cell*.025f,0f,cell*.035f,if(piece.isUpperCase())0xff243543.toInt() else 0x44000000)}
                    if(target&&quality!=null)paint.color=quality.color
                    drawContext.canvas.nativeCanvas.drawText(pieceGlyph(piece),rect.x+cell*.5f,rect.y+cell*.76f,paint)
                }
                if(selected==sq)drawRect(Color(0x8854a889),rect,squareSize)
            }
            if(!state.settings.minimal&&highlighted!=null&&highlighted.length>=4){
                fun center(square:Int):Offset {val file=square%8;val rank=square/8;return Offset((if(state.userWhite)file else 7-file)*cell+cell/2,(if(state.userWhite)7-rank else rank)*cell+cell/2)}
                val a=center(ChessPosition.parseSquare(highlighted.substring(0,2)));val b=center(ChessPosition.parseSquare(highlighted.substring(2,4)))
                val delta=b-a;val length=delta.getDistance()
                if(length>0){val unit=delta/length;val end=b-unit*(cell*.16f);val arrowColor=(quality?.let{Color(it.color)}?:Color(0xff81b44a)).copy(alpha=if(state.settings.reducedMotion)1f else phase)
                    val width=state.settings.arrowWidth*cell/48f
                    drawLine(arrowColor,a,end,width,cap=androidx.compose.ui.graphics.StrokeCap.Round)
                    val side=Offset(-unit.y,unit.x);val head=cell*.21f
                    drawLine(arrowColor,end,end-unit*head+side*head*.55f,width,cap=androidx.compose.ui.graphics.StrokeCap.Round)
                    drawLine(arrowColor,end,end-unit*head-side*head*.55f,width,cap=androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
        }
        Column(Modifier.matchParentSize()) { for(row in 0..7) Row(Modifier.weight(1f).fillMaxWidth()) { for(col in 0..7) {
            val file=if(state.userWhite)col else 7-col;val rank=if(state.userWhite)7-row else row;val sq=rank*8+file
            val piece=position?.board()?.get(sq)?:'.'
            SquareAction(ChessPosition.square(sq),if(piece=='.')"Empty" else pieceName(piece),selected==sq,Modifier.weight(1f).fillMaxHeight()){choose(sq)}
        } } }
    }
    if(promotionMoves.isNotEmpty())AlertDialog(onDismissRequest={promotionMoves=emptyList()},title={Text("Choose promotion")},text={Column{promotionMoves.forEach{move->TextButton(onClick={onMove(move.uci());promotionMoves=emptyList()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(pieceName(if(position?.whiteToMove==true)move.promotion.uppercaseChar() else move.promotion))}}}},confirmButton={TextButton(onClick={promotionMoves=emptyList()}){Text("Cancel")}})
}
@Composable private fun SquareAction(square:String,piece:String,selected:Boolean,modifier:Modifier,onClick:()->Unit) {
    Box(modifier.clickable(role=Role.Button,onClickLabel=if(selected)"Deselect $square" else "Select $square",onClick=onClick).semantics { contentDescription="$piece, $square${if(selected)", selected" else ""}" })
}
private fun pieceGlyph(p:Char)=when(p.lowercaseChar()){'k'->"♚";'q'->"♛";'r'->"♜";'b'->"♝";'n'->"♞";'p'->"♟";else->"?"}
private fun pieceName(p:Char)=when(p.lowercaseChar()){'k'->"${if(p.isUpperCase())"White" else "Black"} king";'q'->"${if(p.isUpperCase())"White" else "Black"} queen";'r'->"${if(p.isUpperCase())"White" else "Black"} rook";'b'->"${if(p.isUpperCase())"White" else "Black"} bishop";'n'->"${if(p.isUpperCase())"White" else "Black"} knight";'p'->"${if(p.isUpperCase())"White" else "Black"} pawn";else->"Piece"}

@Composable private fun StatusLine(state:NativeUiState) {
    Row(Modifier.fillMaxWidth().padding(top=9.dp,bottom=6.dp),verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).background(if(state.uncertainty==null)Color(0xff25c3a3) else Color(0xfffb412e),CircleShape))
        Text(state.status,Modifier.weight(1f).padding(start=8.dp),style=MaterialTheme.typography.bodySmall)
        if(state.busy)CircularProgressIndicator(Modifier.size(20.dp),strokeWidth=2.dp)
    }
    if(state.uncertainty!=null && !state.uncertainty!!.trimStart().startsWith("{"))
        Text(state.uncertainty!!,Modifier.fillMaxWidth().padding(bottom=6.dp),color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
}

@Composable private fun EvaluationRail(state:NativeUiState,modifier:Modifier) {
    val result=state.live
    val score=result?.score
    val white=score?.whiteCp?:0
    val moverWhite=remember(state.position){runCatching{ChessPosition.fromFen(state.position).whiteToMove}.getOrDefault(true)}
    val report=state.candidateReport
    val ep=report?.epBefore?:result?.principal()?.let{DeepAnalysis.expected(it,moverWhite)}
    val predicted=report?.epAfter
    Column(modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xff17232c)).padding(8.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Text("WHITE SCORE",color=Color(0xffa7b6bb),style=MaterialTheme.typography.labelSmall)
        Box(Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xfff0eadd))) {
            Box(Modifier.fillMaxWidth().fillMaxHeight((.5f-(white/1200f).coerceIn(-.48f,.48f))).align(Alignment.TopCenter).background(Color(0xff273540)))
            Text(score?.label?:"Unavailable",Modifier.align(Alignment.Center).background(Color(0xff17232c)).padding(horizontal=5.dp,vertical=2.dp),color=Color.White,fontFamily=FontFamily.Monospace,style=MaterialTheme.typography.labelLarge)
        }
        val san=result?.let{runCatching{ChessPosition.fromFen(it.fen).san(ChessPosition.fromFen(it.fen).move(it.move))}.getOrDefault("Unavailable")}
        Text("Best · ${san?:"Unavailable"}",color=Color(0xff9bce7b),style=MaterialTheme.typography.labelMedium)
        Text("UCI · ${result?.move?:"Unavailable"}",color=Color(0xffcbd8d6),style=MaterialTheme.typography.labelSmall)
        Text(report?.let{"Candidate · ${it.classification.label}${if(it.uncertain)" · uncertain" else ""}"}?:"Candidate classification: Not yet analyzed",color=Color(0xffcbd8d6),style=MaterialTheme.typography.labelSmall)
        Text("Predicted after move · ${report?.afterScore?:"Unavailable"}",color=Color.White,style=MaterialTheme.typography.labelSmall)
        Text("Mover EP estimate · ${ep?.let{String.format(Locale.US,"%.3f",it)}?:"Unavailable"}",color=Color(0xffcbd8d6),style=MaterialTheme.typography.labelSmall)
        Text("EP change · ${if(ep!=null&&predicted!=null)String.format(Locale.US,"%+.3f",predicted-ep) else "Unavailable"}",color=Color(0xffcbd8d6),style=MaterialTheme.typography.labelSmall)
        Text(DeepAnalysis.statistics(result?.principal()),color=Color(0xffa7b6bb),style=MaterialTheme.typography.labelSmall,fontFamily=FontFamily.Monospace)
        Text("PV · ${result?.principal()?.pv?:"Unavailable"}",color=Color(0xffcbd8d6),style=MaterialTheme.typography.labelSmall)
        Text("Scores are measured. EP is an estimate; short searches remain uncertain.",color=Color(0xffa7b6bb),style=MaterialTheme.typography.labelSmall)
    }
}

@Composable private fun CaptureControls(state:NativeUiState,onStart:()->Unit,onStop:()->Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical=4.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        if(state.captureActive) {
            Text("Live deep analysis",Modifier.weight(1f).align(Alignment.CenterVertically),style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
            OutlinedButton(onClick=onStop,modifier=Modifier.heightIn(min=48.dp)){Text("Stop scan")}
        } else FilledTonalButton(onClick=onStart,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("Start screen analysis")}
    }
}

@Composable private fun BoardControls(state:NativeUiState,model:NativeModel,onOpen:()->Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical=8.dp)) {
        Row(horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically) {
            OutlinedButton(onClick={model.setUserSide(true)},modifier=Modifier.weight(1f).heightIn(min=44.dp)){Text("White bottom")}
            OutlinedButton(onClick={model.setUserSide(false)},modifier=Modifier.weight(1f).heightIn(min=44.dp)){Text("Black bottom")}
            OutlinedButton(onClick=onOpen,modifier=Modifier.weight(.7f).heightIn(min=44.dp)){Text("Resync")}
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
            Text("${if(ChessPosition.fromFen(state.position).whiteToMove)"White" else "Black"} to move · user at bottom",style=MaterialTheme.typography.labelMedium)
            TextButton(onClick={model.refreshLive()},enabled=!state.busy){Text("Re-search")}
        }
    }
}

@Composable private fun WorkspaceContent(state:NativeUiState,model:NativeModel,onBoard:()->Unit,onImport:()->Unit,onExport:()->Unit) {
    var text by remember { mutableStateOf("") }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        FilledTonalButton(onClick=onImport,modifier=Modifier.weight(1f).heightIn(min=44.dp)){Text("Import PGN")}
        OutlinedButton(onClick=onExport,modifier=Modifier.weight(1f).heightIn(min=44.dp)){Text("Export PGN")}
    }
    if(state.workspace==Workspace.MOVE_FINDER) {
        Row(Modifier.fillMaxWidth().padding(vertical=8.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick={model.selectPly((state.selectedPly-1).coerceAtLeast(0))},modifier=Modifier.weight(1f)){Text("Undo / back")}
            OutlinedButton(onClick={model.selectPly((state.selectedPly+1).coerceAtMost(state.plyCount))},modifier=Modifier.weight(1f)){Text("Forward")}
            FilledTonalButton(onClick=onBoard,modifier=Modifier.weight(1f)){Text("Board view")}
        }
    } else {
        OutlinedTextField(value=text,onValueChange={text=it},modifier=Modifier.fillMaxWidth().heightIn(min=90.dp),label={Text("Custom FEN or starting position")},supportingText={Text("Six-field FEN; Chess960 file-letter castling rights supported")})
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick={runCatching{model.loadFen(text)}}){Text("Load FEN")}
            OutlinedButton(onClick=onBoard){Text("Board")}
        }
        if(state.captureActive)Text("Live deep engine classifies both players' recorded moves. Stop capture to replay or analyze longer.",style=MaterialTheme.typography.bodySmall)
        else Button(onClick=model::analyzeGame,enabled=!state.busy,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(state.busy)"Analyzing every move…" else "Analyze complete game")}
    }
}

@Composable private fun AnalysisReports(state:NativeUiState) {
    Column(Modifier.fillMaxWidth().padding(top=10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text("Deep Game Analysis · player-perspective Expected Points",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
        if(state.reports.isEmpty())Text("Import or play a game. Each played move gets its own independent pre-move, played-move and best-move analysis. Rating unknown unless PGN supplies it.",style=MaterialTheme.typography.bodySmall)
        state.reports.forEachIndexed { index,r ->
            Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),shape=RoundedCornerShape(12.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("${r.moveNumber}${if(r.player=="White")"." else "…"} ${r.playedSan}",fontWeight=FontWeight.SemiBold);Text(r.classification.label,color=Color(r.classification.color.color))}
                    Text("${r.player} · rating ${r.rating} · ${r.ratingSystem} · ${r.timeControl}",style=MaterialTheme.typography.bodySmall)
                    Text("Before ${r.beforeScore} / after ${r.afterScore} / best ${r.bestScore}",style=MaterialTheme.typography.bodySmall,fontFamily=FontFamily.Monospace)
                    Text(String.format(Locale.US,"EP before %.3f · after %.3f · best %.3f · lost %.3f",r.epBefore,r.epAfter,r.epBest,r.loss),style=MaterialTheme.typography.bodySmall)
                    Text("Played ${r.playedSan} (${r.playedUci}) · best ${r.bestSan} (${r.bestUci}) · response ${r.response}",style=MaterialTheme.typography.bodySmall,fontFamily=FontFamily.Monospace)
                    Text(r.reason,style=MaterialTheme.typography.bodySmall)
                    Text("Missed opportunity · ${r.missed}",style=MaterialTheme.typography.bodySmall)
                    Text("Best continuation · ${r.continuation}",style=MaterialTheme.typography.bodySmall,fontFamily=FontFamily.Monospace)
                    if(r.uncertain)Text("Search uncertain",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.error)
                    Text(r.model,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(DeepAnalysis.statistics(r.stats),style=MaterialTheme.typography.labelSmall,fontFamily=FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable private fun NavigationRail(state:NativeUiState,model:NativeModel) {
    NavigationBar(containerColor=MaterialTheme.colorScheme.surface) {
        NavigationBarItem(selected=state.workspace==Workspace.MOVE_FINDER,onClick={model.switchWorkspace(Workspace.MOVE_FINDER)},icon={Text("♟")},label={Text("Move Finder")})
        NavigationBarItem(selected=state.workspace==Workspace.DEEP_GAME_ANALYSIS,onClick={model.switchWorkspace(Workspace.DEEP_GAME_ANALYSIS)},icon={Text("⌕")},label={Text("Deep Analysis")})
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun SettingsSheet(settings:NativeSettings,onClose:()->Unit,onSave:(NativeSettings)->Unit,onBackup:()->Unit,onRestore:()->Unit,onClear:()->Unit,onDiagnostics:()->Unit) {
    var s by remember(settings){mutableStateOf(settings)}
    ModalBottomSheet(onDismissRequest=onClose) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=20.dp).padding(bottom=26.dp)) {
            Text("Settings",style=MaterialTheme.typography.headlineSmall)
            Text("Two independent FULL Stockfish development processes · identical build and NNUE · no Elo or depth limit",style=MaterialTheme.typography.bodySmall)
            Text("Move Finder maximum · ${s.liveMs} ms",style=MaterialTheme.typography.titleSmall)
            Text("Adaptive 0.5 seconds to this maximum. Branching, captures, promotions and check receive more time; normal target 1 second.",style=MaterialTheme.typography.bodySmall)
            Slider(s.liveMs.toFloat(),{s=s.copy(liveMs=it.toInt().coerceIn(500,2000))},valueRange=500f..2000f,steps=2)
            Text("Deep Analysis · ${s.deepMs/1000}s per position",style=MaterialTheme.typography.titleSmall)
            Slider(s.deepMs.toFloat(),{s=s.copy(deepMs=it.toInt().coerceIn(500,120000))},valueRange=500f..120000f)
            Text("Requested hash per engine · ${s.hashMb} MB (reduced only for memory safety)",style=MaterialTheme.typography.titleSmall)
            Slider(s.hashMb.toFloat(),{s=s.copy(hashMb=it.toInt())},valueRange=32f..256f,steps=6)
            Text("Threads per engine · ${s.threads}",style=MaterialTheme.typography.titleSmall)
            Slider(s.threads.toFloat(),{s=s.copy(threads=it.toInt())},valueRange=1f..4f,steps=2)
            ThemePicker(s.theme){s=s.copy(theme=it)}
            SettingToggle("Screen reader announcements",s.speech){s=s.copy(speech=it)}
            SettingToggle("Detailed speech",s.verbose){s=s.copy(verbose=it)}
            Slider(s.speechRate,{s=s.copy(speechRate=it)},valueRange=.5f..2f)
            SettingToggle("Minimal highlights",s.minimal){s=s.copy(minimal=it)}
            SettingToggle("Reduced motion",s.reducedMotion){s=s.copy(reducedMotion=it)}
            SettingToggle("Save local diagnostics",s.diagnostics){s=s.copy(diagnostics=it)}
            Text("Arrow thickness · ${s.arrowWidth.toInt()} px");Slider(s.arrowWidth,{s=s.copy(arrowWidth=it)},valueRange=1f..12f)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { OutlinedButton(onClick=onBackup){Text("Export backup")};OutlinedButton(onClick=onRestore){Text("Restore backup")} }
            OutlinedButton(onClick=onDiagnostics,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("Export sanitized diagnostics JSON")}
            Text("Diagnostics include observed board pieces, square confidence, recovery events and genuine engine measurements. Screenshots, account names and raw messages are excluded.",style=MaterialTheme.typography.bodySmall)
            var confirmClear by remember { mutableStateOf(false) }
            OutlinedButton(onClick={confirmClear=true},modifier=Modifier.fillMaxWidth()){Text("Clear local games and analyses")}
            if(confirmClear) AlertDialog(onDismissRequest={confirmClear=false},title={Text("Delete local game data?")},text={Text("Games and saved analyses will be deleted. Export a backup first. Preferences remain unchanged.")},confirmButton={TextButton(onClick={confirmClear=false;onClear()}){Text("Delete local data")}},dismissButton={TextButton(onClick={confirmClear=false}){Text("Cancel")}})
            Button(onClick={onSave(s);onClose()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("Save settings")}
            TextButton(onClick=onClose){Text("Close")}
        }
    }
}
@Composable private fun ThemePicker(value:String,onSelect:(String)->Unit) {
    Row(horizontalArrangement=Arrangement.spacedBy(4.dp)) { listOf("System","Light","Dark","AMOLED").forEach { FilterChip(selected=value==it,onClick={onSelect(it)},label={Text(it)}) } }
}
@Composable private fun SettingToggle(label:String,value:Boolean,onChange:(Boolean)->Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically){Text(label,Modifier.weight(1f));Switch(value,onChange)}
}
