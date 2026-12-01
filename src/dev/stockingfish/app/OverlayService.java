package dev.stockingfish.app;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.content.res.Configuration;
import android.graphics.*;
import android.hardware.display.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.*;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Latest-frame live capture, bounded inference and independently verified, current-FEN analysis. */
public final class OverlayService extends Service {
    static final String BEGIN="dev.stockingfish.app.BEGIN", STOP="dev.stockingfish.app.STOP", TARGET="dev.stockingfish.app.TARGET";
    static final String LEARN="dev.stockingfish.app.LEARN", PAUSE="dev.stockingfish.app.PAUSE";
    static volatile boolean running;
    static volatile String publicStatus="Stopped · start a new screen-share session";
    static volatile UciEngine.Result publicResult, publicEvaluation;
    static volatile String publicFen="";
    static volatile boolean publicWhiteBottom=true;
    static volatile float publicConfidence;
    private static final String CHANNEL="stockingfish_capture";
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService visionWorker=Executors.newSingleThreadExecutor();
    private final ExecutorService engineWorker=Executors.newSingleThreadExecutor();
    private final AtomicBoolean processing=new AtomicBoolean();
    private final SessionState session=new SessionState();
    private final StableGate stability=new StableGate();
    private final LiveDisplayState liveDisplay=new LiveDisplayState();
    private volatile GameTracker tracker=new GameTracker();
    private HandlerThread captureThread;
    private Handler captureHandler;
    private MediaProjection projection;
    private MediaProjection.Callback projectionCallback;
    private VirtualDisplay display;
    private volatile ImageReader reader;
    private DisplayManager displays;
    private DisplayManager.DisplayListener displayListener;
    private WindowManager windows;
    private HighlightLayer highlights;
    private WindowManager overlayWindows;
    private Context overlayOwner;
    private byte[][] pieceMasks;
    private char[] maskPlacement;
    private boolean trustedOverlay;
    private WindowManager.LayoutParams highlightLP;
    private volatile OverlayCompositor.Stamp[] paintHistory=new OverlayCompositor.Stamp[0];
    private BoardRecognizer recognizer;
    private volatile DualEngineAnalysis engine;
    private static final String FULL_ANALYST_LABEL = "FULL_ANALYST";
    private SharedPreferences prefs;
    private SharedPreferences.OnSharedPreferenceChangeListener prefListener;
    private volatile boolean stopping, paused, calibrationPrompt, target=true;
    private volatile long epoch;
    private boolean hasConfirmed;
    private AlertDialog learningDialog;
    private int screenW,screenH,frameW,frameH,dpi;
    private String fen="", analyzingFen="", observedPlacement="", status="Preparing capture", engineStatus="Not started", observedMove="",lastLoggedStatus="";
    private UciEngine.Result cache,retainedAnalysis,previousAnalysis;
    private RectF board;
    private boolean whiteBottom=true;
    private float confidence;
    // Capture-thread-owned mailbox. Exactly one pending Image, even while inference is busy.
    private Image pendingImage;
    private int[] lastPixels;
    private int lastPixelW,lastPixelH;
    private long lastPixelEpoch,lastDispatch;
    private boolean staticRecheck;
    private final Runnable pump=this::dispatchLatest;
    private final Runnable health=new Runnable(){@Override public void run(){
        if(stopping||!running)return;
        publish();
        main.postDelayed(this,250);
    }};

    @Override public void onCreate(){
        super.onCreate();
        SessionLog.initialize(new File(getFilesDir(),"analysis-events.log"));
        windows=(WindowManager)getSystemService(WINDOW_SERVICE);
        displays=(DisplayManager)getSystemService(DISPLAY_SERVICE);
        prefs=getSharedPreferences(MainActivity.PREFS,MODE_PRIVATE);
        SessionLog.enabled(prefs.getBoolean("diagnostics",true));
        prefListener=(p,key)->{
            if("bot_mode".equals(key)){
                epoch++;stability.reset();session.practice=p.getBoolean("bot_mode",false);
                hardInvalidate(session.practice?"Practice mode enabled — looking for board":"Bot / Practice Mode is OFF");
            }else if("diagnostics".equals(key)){
                SessionLog.enabled(p.getBoolean("diagnostics",true));
            }else if(key!=null&&key.startsWith("engine_")){
                epoch++;cache=null;hardInvalidate("Engine settings changed — refreshing position");
            }
        };
        prefs.registerOnSharedPreferenceChangeListener(prefListener);
        NotificationChannel channel=new NotificationChannel(CHANNEL,"Local board analysis",NotificationManager.IMPORTANCE_LOW);
        ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(channel);
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null){stopSelf();return START_NOT_STICKY;}
        String action=intent.getAction();
        if(STOP.equals(action)){stopSelf();return START_NOT_STICKY;}
        if(LEARN.equals(action)){if(running)learnTheme();else stopSelf();return START_NOT_STICKY;}
        if(PAUSE.equals(action)){
            if(running){paused=!paused;epoch++;stability.reset();hardInvalidate(paused?"Paused — use notification Resume":"Resuming — keep the board still");
                ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).notify(519,notification());}
            else stopSelf();
            return START_NOT_STICKY;
        }
        if(TARGET.equals(action)){
            boolean next=intent.getBooleanExtra("active",false);
            if(target!=next){target=next;epoch++;stability.reset();hardInvalidate(target?"Chess.com foreground — looking for board":"Scan paused — open Chess.com app or a supported browser");}
            return START_NOT_STICKY;
        }
        if(!BEGIN.equals(action)||running)return START_NOT_STICKY;
        if(!Settings.canDrawOverlays(this)){publicStatus="Overlay permission missing";stopSelf();return START_NOT_STICKY;}
        if(Build.VERSION.SDK_INT>=29)startForeground(519,notification(),ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        else startForeground(519,notification());
        Intent data=Build.VERSION.SDK_INT>=33?intent.getParcelableExtra("data",Intent.class):intent.getParcelableExtra("data");
        int code=intent.getIntExtra("code",0);
        if(data==null||code!=Activity.RESULT_OK){publicStatus="Fresh Android screen-share consent required";stopSelf();return START_NOT_STICKY;}
        try{
            session.practice=prefs.getBoolean("bot_mode",false);
            projection=((MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE)).getMediaProjection(code,data);
            projectionCallback=new MediaProjection.Callback(){
                @Override public void onStop(){publicStatus="Screen share stopped by Android — tap Start and approve again";stopSelf();}
                @Override public void onCapturedContentResize(int w,int h){resizeCapture();}
            };
            projection.registerCallback(projectionCallback,main);
            captureThread=new HandlerThread("SF-screen");captureThread.start();captureHandler=new Handler(captureThread.getLooper());
            dimensions();reader=newReader(frameW,frameH);
            display=projection.createVirtualDisplay("StockingFish local",frameW,frameH,dpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,captureHandler);
            displayListener=new DisplayManager.DisplayListener(){
                public void onDisplayAdded(int id){} public void onDisplayRemoved(int id){}
                public void onDisplayChanged(int id){main.post(()->resizeCapture());}
            };
            displays.registerDisplayListener(displayListener,main);
            running=true;target=!ChessBotAccessibilityService.connected||ChessBotAccessibilityService.chessForeground;
            status="Looking for a standard Chess.com board";publicResult=null;
            SessionLog.add("INFO","Live capture started; Pinned FULL Stockfish development build; two independent full-strength roles, no Lite");
            ensureOverlay();
            if(intent.getBooleanExtra("fresh_theme",false))startLearning(intent.getBooleanExtra("white_bottom",true));
            publish();main.post(health);
        }catch(Exception error){Log.e("StockingFish","Capture start failed",error);publicStatus="Capture error: "+shortError(error);stopSelf();}
        // Projection consent is single-use. Never silently restart after process death.
        return START_NOT_STICKY;
    }
    private boolean allowed(){return running&&!stopping&&!paused&&!calibrationPrompt&&session.practice&&(!ChessBotAccessibilityService.connected||target);}
    private PendingIntent command(int request,String action){
        return PendingIntent.getService(this,request,new Intent(this,OverlayService.class).setAction(action),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    private Notification notification(){
        PendingIntent open=PendingIntent.getActivity(this,1,new Intent().setClassName(this,"dev.stockingfish.app.NativeActivity"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this,CHANNEL).setSmallIcon(dev.stockingfish.rebuild.R.drawable.ic_scan)
                .setContentTitle(paused?"Stockingfish · paused":"Stockingfish · live analysis")
                .setContentText("Two Full Stockfish 19 engines · offline · practice only").setContentIntent(open)
                .addAction(new Notification.Action.Builder(null,paused?"Resume":"Pause",command(3,PAUSE)).build())
                .addAction(new Notification.Action.Builder(null,"Learn theme",command(4,LEARN)).build())
                .addAction(new Notification.Action.Builder(null,"Stop",command(2,STOP)).build())
                .setOngoing(true).setOnlyAlertOnce(true).build();
    }
    private void dimensions(){
        DisplayMetrics metrics=new DisplayMetrics();windows.getDefaultDisplay().getRealMetrics(metrics);
        screenW=metrics.widthPixels;screenH=metrics.heightPixels;dpi=metrics.densityDpi;
        // Capture at physical resolution. Only model inference is resized; overlay paint must
        // stay pixel-identical for alpha reconstruction and correctly aligned square borders.
        frameW=screenW;frameH=screenH;
    }
    private ImageReader newReader(int w,int h){
        ImageReader next=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,3);
        next.setOnImageAvailableListener(this::onFrame,captureHandler);return next;
    }
    private void resizeCapture(){
        if(stopping||display==null)return;
        int oldW=screenW,oldH=screenH;dimensions();
        if(screenW==oldW&&screenH==oldH)return;
        epoch++;stability.reset();board=null;paintHistory=new OverlayCompositor.Stamp[0];
        hardInvalidate("Display rotated — reacquiring board");
        final int w=frameW,h=frameH,density=dpi;
        captureHandler.post(()->{
            if(stopping||display==null)return;
            ImageReader old=reader;
            try{
                clearMailbox();
                ImageReader next=newReader(w,h);reader=next;
                display.resize(w,h,density);display.setSurface(next.getSurface());
                if(old!=null){old.setOnImageAvailableListener(null,null);old.close();}
            }catch(Exception error){main.post(()->{publicStatus="Rotation capture failed — restart screen share";stopSelf();});}
        });
        if(highlights!=null){highlightLP.width=screenW;highlightLP.height=screenH;overlayWindows.updateViewLayout(highlights,highlightLP);highlights.configure(screenW,screenH);}
    }
    @Override public void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);resizeCapture();}
    private void onFrame(ImageReader source){
        Image image=null;
        try{
            // Always drain ImageReader, including when the worker is busy or practice is paused.
            image=source.acquireLatestImage();
            if(image==null||source!=reader||!allowed())return;
            if(pendingImage!=null)pendingImage.close();
            pendingImage=image;image=null;
            captureHandler.removeCallbacks(pump);
            captureHandler.postDelayed(pump,Math.max(0,220-(SystemClock.elapsedRealtime()-lastDispatch)));
        }catch(IllegalStateException ignored){/* A resized reader may finish an old callback. */}
        finally{if(image!=null)image.close();}
    }
    private void dispatchLatest(){
        if(!allowed()||!processing.compareAndSet(false,true))return;
        final long frameEpoch=epoch;
        final int sw=screenW,sh=screenH;
        try{
            if(pendingImage!=null){
                Image image=pendingImage;pendingImage=null;
                try{lastPixelW=image.getWidth();lastPixelH=image.getHeight();lastPixels=pixels(image);lastPixelEpoch=frameEpoch;staticRecheck=true;}
                finally{image.close();}
            }else if(!staticRecheck||lastPixels==null||lastPixelEpoch!=frameEpoch){processing.set(false);return;}
            else if(SystemClock.elapsedRealtime()-lastDispatch<750){
                processing.set(false);captureHandler.postDelayed(pump,750-(SystemClock.elapsedRealtime()-lastDispatch));return;
            }
            lastDispatch=SystemClock.elapsedRealtime();
            final int w=lastPixelW,h=lastPixelH;
            final int[] current=lastPixels.clone();
            final HighlightLayer layer=highlights;
            final OverlayCompositor.Stamp[] paints=layer==null?paintHistory:layer.snapshots();
            final GameTracker activeTracker=tracker;
            visionWorker.execute(()->{
                List<BoardRecognizer.Detection> reads=null;RectF geometry=null;String detail="No confident board";Exception failure=null;GameTracker.State tracked=null;
                Bitmap shot=null;
                try{
                    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                    OverlayCompositor.Stamp stamp=OverlayCompositor.matched(current,w,h,paints);
                    RectF hidden=null;
                    if(stamp!=null&&stamp.hiddenSquare!=null){float[] b=stamp.hiddenSquare;hidden=new RectF(b[0],b[1],b[2],b[3]);}
                    OverlayCompositor.restore(current,w,h,paints);
                    shot=Bitmap.createBitmap(current,w,h,Bitmap.Config.ARGB_8888);
                    if(recognizer==null)recognizer=new BoardRecognizer(this);
                    reads=recognizer.detect(shot,null,hidden);geometry=recognizer.lastGeometry;detail=recognizer.diagnostic;
                    if(reads!=null&&!reads.isEmpty()){
                        BoardRecognizer.Detection read=reads.get(0);
                        GameTracker.State preview=activeTracker.previewBoth(read.canonical,read.min);
                        if(preview.confirmed){
                            read.resolvedCanonical=preview.position.board();
                            if(!preview.whiteBottom){char[] rotated=read.resolvedCanonical.clone();for(int i=0;i<64;i++)read.resolvedCanonical[63-i]=rotated[i];}
                        }
                        String key=preview.confirmed?preview.position.fen():GameTracker.toPlacement(read.canonical);
                        if(stability.accept(key,SystemClock.elapsedRealtime(),read.min>=.7f))
                            tracked=activeTracker.observeBoth(read.canonical,read.min,SystemClock.elapsedRealtime());
                    }else stability.reset();
                }catch(Exception error){failure=error;}
                catch(OutOfMemoryError error){failure=new IllegalStateException("Low memory — pause capture, close other apps, then resume",error);}
                finally{if(shot!=null)shot.recycle();}
                final List<BoardRecognizer.Detection> found=reads;final RectF grid=geometry;final String message=detail;
                final Exception error=failure;final GameTracker.State state=tracked;
                main.post(()->{
                    try{
                        if(stopping||epoch!=frameEpoch||!allowed())return;
                        if(error!=null){SessionLog.add("ERROR","Recognition: "+shortError(error));softUncertain("Recognition retry — "+shortError(error));}
                        else accept(found,sw/(float)w,sh/(float)h,grid,message,state);
                    }finally{
                        processing.set(false);
                        if(captureHandler!=null&&!stopping)captureHandler.postDelayed(pump,220);
                    }
                });
            });
        }catch(Exception error){processing.set(false);main.post(()->softUncertain("Capture frame unavailable — retrying"));}
    }
    private static int[] pixels(Image image){
        Image.Plane plane=image.getPlanes()[0];ByteBuffer buffer=plane.getBuffer();
        int w=image.getWidth(),h=image.getHeight(),stride=plane.getRowStride(),pixel=plane.getPixelStride(),base=buffer.position();
        if(pixel<4)throw new IllegalStateException("Unsupported screen pixel stride");
        int[] out=new int[w*h];
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int i=base+y*stride+x*pixel;
            out[y*w+x]=0xff000000|((buffer.get(i)&255)<<16)|((buffer.get(i+1)&255)<<8)|(buffer.get(i+2)&255);
        }
        return out;
    }
    private void accept(List<BoardRecognizer.Detection> reads,float sx,float sy,RectF grid,String detail,GameTracker.State state){
        if(reads==null||reads.isEmpty()){
            stability.reset();confidence=0;softUncertain(detail);return;
        }
        BoardRecognizer.Detection detection=reads.get(0);
        RectF mapped=new RectF(detection.bounds.left*sx,detection.bounds.top*sy,detection.bounds.right*sx,detection.bounds.bottom*sy);
        boolean movedBoard=board!=null&&(Math.abs(board.left-mapped.left)>3||Math.abs(board.top-mapped.top)>3||Math.abs(board.width()-mapped.width())>3);
        if(movedBoard){stability.reset();liveDisplay.changed();}
        board=mapped;confidence=detection.mean;
        char[] visible=detection.resolvedCanonical==null?detection.canonical:detection.resolvedCanonical;
        String placement=GameTracker.toPlacement(visible);
        if(!observedPlacement.isEmpty()&&!observedPlacement.equals(placement)){liveDisplay.changed();hasConfirmed=false;}
        observedPlacement=placement;
        if(state==null||!state.confirmed){softUncertain(state==null?"Board settling — tracking the next position":state.reason);return;}
        whiteBottom=state.whiteBottom;
        char[] confirmed=state.position.board();
        byte[][] nextMasks=new byte[64][];
        for(int square=0;square<64;square++){
            int visual=whiteBottom?square:63-square;
            if(confirmed[square]!='.'){
                nextMasks[square]=detection.silhouettes==null?null:detection.silhouettes[visual];
                if(nextMasks[square]==null&&detection.canonical[visual]=='?'&&maskPlacement!=null
                        &&maskPlacement[square]==confirmed[square]&&pieceMasks!=null)nextMasks[square]=pieceMasks[square];
            }
        }
        pieceMasks=nextMasks;maskPlacement=confirmed;
        String next=state.position.fen();boolean changed=!fen.equals(next);
        if(changed){previousAnalysis=cache;observedMove=state.move;if(!observedMove.isEmpty())SessionLog.add("MOVE","Played "+observedMove);}
        boolean need=changed||!analyzingFen.equals(next);
        fen=next;hasConfirmed=true;liveDisplay.confirm(SystemClock.elapsedRealtime());
        status="Confirmed · "+(state.position.whiteToMove?"White":"Black")+" to move";
        if(!UciEngine.shouldGuide(state.position.whiteToMove,whiteBottom)) {
            session.invalidate();cancelEngine();analyzingFen="";
            if(cache!=null)retainedAnalysis=cache;
            cache=null;engineStatus="Opponent's turn · tracking silently";
        } else if(need){
            long token=session.confirm(fen);cancelEngine();analyzingFen=fen;
            if(cache!=null&&cache.principal()!=null&&cache.fen.equals(fen))engineStatus="Two Full Stockfish 19 engines · verified current position";
            else{if(cache!=null)retainedAnalysis=cache;cache=null;engineStatus="Full Stockfish 19 · recommending; second Full analysis pending";analyze(fen,token);}
        }
        publish();
    }
    private void learnTheme(){
        if(stopping||!running||learningDialog!=null)return;
        calibrationPrompt=true;epoch++;hardInvalidate("Confirm starting board before learning a theme");
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Learn this piece theme")
                .setMessage("Confirm an untouched standard starting position: all 32 pieces on their original squares, before any moves. Keep the whole board visible. Only use a permitted bot/practice game.\n\nChoose the side nearest the bottom. Samples stay in memory for this screen-share session only.")
                .setPositiveButton("White at bottom",(d,w)->startLearning(true))
                .setNegativeButton("Black at bottom",(d,w)->startLearning(false))
                .setNeutralButton("Cancel",null).create();
        learningDialog=dialog;dialog.setOnDismissListener(d->{calibrationPrompt=false;learningDialog=null;});
        if(dialog.getWindow()!=null)dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
        try{dialog.show();}catch(Exception error){calibrationPrompt=false;learningDialog=null;hardInvalidate("Theme confirmation unavailable — restart capture");}
    }
    private void startLearning(boolean whiteBottom){
        epoch++;stability.reset();tracker=new GameTracker();cache=null;fen="";observedPlacement="";previousAnalysis=null;observedMove="";
        hardInvalidate("Learning theme — keep the untouched starting board still");
        SessionLog.add("INFO","Learning fresh starting theme; "+(whiteBottom?"White":"Black")+" at bottom");
        try{visionWorker.execute(()->{try{if(recognizer==null)recognizer=new BoardRecognizer(this);recognizer.beginLearning(whiteBottom);}
            catch(Exception error){main.post(()->softUncertain("Theme learning unavailable: "+shortError(error)));}});}catch(RejectedExecutionException ignored){}
    }
    private void softUncertain(String text){
        // Keep legal history for recovery, never a current recommendation on an uncertain frame.
        hasConfirmed=false;analyzingFen="";liveDisplay.changed();session.invalidate();cancelEngine();status=text;
        if(!text.equals(lastLoggedStatus)){SessionLog.add("SCAN",text);lastLoggedStatus=text;}
        publish();
    }
    private void hardInvalidate(String text){
        hasConfirmed=false;analyzingFen="";liveDisplay.clear();retainedAnalysis=null;session.invalidate();cancelEngine();
        if(captureHandler!=null)captureHandler.post(this::clearMailbox);
        status=text;publish();
    }
    private void cancelEngine(){DualEngineAnalysis current=engine;if(current!=null)current.cancel();}
    private void analyze(String requested,long token){
        final int depth=UiState.depth(prefs.getInt("engine_depth",12)),millis=UiState.thinkMillis(prefs.getInt("engine_time_ms",900));
        try{engineWorker.execute(()->{
            try{
                if(!session.canPublish(token,requested))return;
                if(engine==null){File directory=new File(getApplicationInfo().nativeLibraryDir);
                    UciEngine finder=new UciEngine(directory,DualEngineAnalysis.Role.FULL_RECOMMENDER);
                    UciEngine analyst=new UciEngine(directory,DualEngineAnalysis.Role.FULL_ANALYST);
                    int threads=Math.min(Runtime.getRuntime().availableProcessors(),prefs.getInt("engine_threads",2));
                    android.app.ActivityManager.MemoryInfo memory=new android.app.ActivityManager.MemoryInfo();
                    ((android.app.ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(memory);
                    int safeHash=Math.min(prefs.getInt("engine_hash_mb",256),memory.lowMemory||memory.availMem<1000000000L?32:memory.availMem<1800000000L?128:256);
                    finder.configure(threads,safeHash,1);analyst.configure(threads,safeHash,3);
                    engine=new DualEngineAnalysis(finder,analyst);}
                final DualEngineAnalysis current=engine;
                UciEngine.Result result=current.find(requested,Math.max(500,Math.min(2000,millis)));
                main.post(()->{
                    if(session.canPublish(token,requested)&&requested.equals(fen)&&result.principal()!=null){
                        cache=result;retainedAnalysis=result;
                        engineStatus=current.identity(DualEngineAnalysis.Role.FULL_RECOMMENDER)+" · "+DeepAnalysis.statistics(result.principal());
                        SessionLog.add("ANALYSIS","Move Finder "+result.move+" | "+engineStatus);
                        logPlayed(result);publish();
                    }
                });
            }catch(CancellationException ignored){}
            catch(Exception error){SessionLog.add("ERROR","Dual engines: "+shortError(error));main.post(()->{
                if(session.canPublish(token,requested)){cache=null;analyzingFen="";engineStatus="Verification failed — no recommendation: "+shortError(error);publish();}
            });}
        });}catch(RejectedExecutionException ignored){}
    }
    private void logPlayed(UciEngine.Result after){
        UciEngine.Result before=previousAnalysis;String played=observedMove;previousAnalysis=null;observedMove="";
        if(before==null||before.score==null||after.score==null||!UciEngine.validMove(played))return;
        try{
            ChessPosition p=ChessPosition.fromFen(before.fen),expected=null;
            for(ChessPosition.Move move:p.legalMoves())if(move.uci().equals(played))expected=p.apply(move);
            if(expected==null||!expected.fen().equals(after.fen))return;
            if(played.equals(before.move)&&before.verification!=null)SessionLog.add("MOVE",before.quality.label+" "+played+" | verified before play | local estimate | loss "+before.verification.lossCp+" cp");
            else SessionLog.add("MOVE",played+" | not verified before play; no inferred grade");
        }catch(IllegalArgumentException ignored){}
    }
    private String shortError(Throwable error){String message=error.getMessage();if(message==null)message=error.getClass().getSimpleName();return message.length()>100?message.substring(0,100):message;}
    private void publish(){
        long now=SystemClock.elapsedRealtime();
        boolean userTurn=hasConfirmed&&UciEngine.shouldGuide(ChessPosition.fromFen(fen).whiteToMove,whiteBottom);
        boolean show=allowed()&&hasConfirmed&&userTurn&&liveDisplay.moveVisible(now)&&cache!=null&&cache.principal()!=null&&cache.fen.equals(fen);
        publicStatus=status+"\n"+engineStatus+(prefs!=null&&prefs.getBoolean("exact_colors",false)&&!trustedOverlay?"\nExact colors need the optional accessibility service":"");
        publicResult=show?cache:null;publicConfidence=show?confidence:0;
        publicFen=allowed()&&hasConfirmed?fen:"";publicWhiteBottom=whiteBottom;
        if(!running||stopping)return;
        ensureOverlay();
        UciEngine.Result displayResult=allowed()&&liveDisplay.evaluationVisible(now)?(cache!=null?cache:retainedAnalysis):null;
        publicEvaluation=displayResult;
        if(highlights!=null){
            highlights.update(board,displayResult,whiteBottom,show,!show,pieceMasks);
            paintHistory=highlights.snapshots();
        }
    }
    private void ensureOverlay(){
        if(stopping||!running)return;
        Context trusted=prefs.getBoolean("exact_colors",false)?ChessBotAccessibilityService.overlayContext():null;
        boolean exact=trusted!=null;
        Context owner=exact?trusted:this;
        if(highlights!=null&&(trustedOverlay!=exact||overlayOwner!=owner))removeOverlay();
        if(highlights!=null||(!exact&&!Settings.canDrawOverlays(this)))return;
        try{
            int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            overlayOwner=owner;trustedOverlay=exact;overlayWindows=(WindowManager)owner.getSystemService(WINDOW_SERVICE);
            highlights=new HighlightLayer(owner);highlights.configure(screenW,screenH);
            int type=exact?WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY:WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
            highlightLP=new WindowManager.LayoutParams(screenW,screenH,type,flags,PixelFormat.TRANSLUCENT);
            highlightLP.gravity=Gravity.TOP|Gravity.START;
            if(Build.VERSION.SDK_INT>=28)highlightLP.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            // Android 12+ requires a touch-through overlay's combined opacity <= .8.
            highlightLP.alpha=exact?1f:OverlayCompositor.WINDOW_ALPHA;
            highlights.windowAlpha(highlightLP.alpha);
            overlayWindows.addView(highlights,highlightLP);
            SessionLog.add("OVERLAY",exact?"Exact solid colors · trusted accessibility overlay":"Ordinary touch-through overlay · Android limits visible opacity to 79%");
        }catch(Exception error){SessionLog.add("ERROR","Overlay: "+shortError(error));publicStatus="Overlay unavailable: allow Display over other apps";removeOverlay();stopSelf();}
    }
    private void clearMailbox(){
        if(pendingImage!=null){pendingImage.close();pendingImage=null;}
        lastPixels=null;staticRecheck=false;
    }
    private void removeOverlay(){if(highlights!=null)try{overlayWindows.removeView(highlights);}catch(Exception ignored){}highlights=null;overlayOwner=null;overlayWindows=null;}
    @Override public void onTrimMemory(int level){
        super.onTrimMemory(level);
        if(MemoryPolicy.pressure(level)){
            SessionLog.add("MEMORY","Android trim level "+level+"; clearing temporary rendering caches");
            if(highlights!=null)highlights.trimRaster();
            if(level==TRIM_MEMORY_RUNNING_CRITICAL||level>=TRIM_MEMORY_COMPLETE){
                epoch++;hardInvalidate("Memory pressure — reacquiring; close unused apps if it persists");
            }
        }
    }
    @Override public void onDestroy(){
        stopping=true;running=false;epoch++;session.stop();cancelEngine();liveDisplay.clear();publicResult=null;publicEvaluation=null;publicConfidence=0;
        if(learningDialog!=null)learningDialog.dismiss();main.removeCallbacksAndMessages(null);
        if(prefs!=null&&prefListener!=null)prefs.unregisterOnSharedPreferenceChangeListener(prefListener);
        if(displayListener!=null)displays.unregisterDisplayListener(displayListener);
        if(display!=null){display.release();display=null;}
        ImageReader old=reader;reader=null;
        if(captureHandler!=null){captureHandler.removeCallbacksAndMessages(null);captureHandler.post(()->{
            clearMailbox();if(old!=null){old.setOnImageAvailableListener(null,null);old.close();}
        });}else if(old!=null)old.close();
        if(projection!=null){projection.unregisterCallback(projectionCallback);projection.stop();projection=null;}
        if(captureThread!=null)captureThread.quitSafely();removeOverlay();paintHistory=new OverlayCompositor.Stamp[0];
        visionWorker.execute(()->{if(recognizer!=null)recognizer.close();});visionWorker.shutdown();
        engineWorker.execute(()->{if(engine!=null)engine.close();});engineWorker.shutdown();
        stopForeground(STOP_FOREGROUND_REMOVE);
        if(!publicStatus.startsWith("Screen share stopped")&&!publicStatus.startsWith("Capture error"))publicStatus="Stopped — fresh screen-share consent required to resume";
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){return null;}
}
