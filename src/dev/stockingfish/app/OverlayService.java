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

/** Single-use projection consent, bounded sampling, fail-closed recognition and latest-FEN-only analysis. */
public final class OverlayService extends Service {
    static final String BEGIN="dev.stockingfish.app.BEGIN",STOP="dev.stockingfish.app.STOP",TARGET="dev.stockingfish.app.TARGET";
    static volatile boolean running=false;
    static volatile String publicStatus="Stopped · start a new screen-share session";
    static final String LEARN="dev.stockingfish.app.LEARN",PAUSE="dev.stockingfish.app.PAUSE";
    static volatile UciEngine.Result publicResult;
    static volatile float publicConfidence;
    private boolean paused,cleanCapture;
    private UciEngine.Result previousAnalysis;
    private String observedMove="",lastLoggedStatus="";
    private static final String CHANNEL="stockingfish_capture";
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService visionWorker=Executors.newSingleThreadExecutor();
    private final ExecutorService engineWorker=Executors.newSingleThreadExecutor();
    private final AtomicBoolean processing=new AtomicBoolean();
    private final SessionState session=new SessionState();
    private final StableGate stability=new StableGate();
    private GameTracker tracker=new GameTracker();
    private HandlerThread captureThread;private Handler captureHandler;
    private MediaProjection projection;private MediaProjection.Callback projectionCallback;private VirtualDisplay display;private volatile ImageReader reader;
    private DisplayManager displays;private DisplayManager.DisplayListener displayListener;
    private WindowManager windows;private HighlightLayer highlights;private WindowManager.LayoutParams highlightLP;
    private BoardRecognizer recognizer;private volatile DualEngineAnalysis engine;
    private SharedPreferences prefs;private SharedPreferences.OnSharedPreferenceChangeListener prefListener;
    private volatile boolean takeFrame=false;private volatile long hiddenAfterNs=0;private volatile long epoch=0;
    private volatile boolean stopping=false,calibrationPrompt=false;private boolean hasConfirmed=false,target=true;
    private AlertDialog learningDialog;private int screenW,screenH,frameW,frameH,dpi;
    private String fen="",status="Preparing capture",engineStatus="Not started";private UciEngine.Result cache;
    private RectF board;private Bitmap latestFrame;private long latestFrameAtNs;
    private boolean whiteBottom=true;private float confidence=0;private long lastCapture=0;
    private final Runnable restore=()->{cleanCapture=false;if(running&&!stopping)publish();};
    private final Runnable captureTimeout=()->{takeFrame=false;cleanCapture=false;if(!stopping){uncertain("Waiting for a clean screen frame — keep the board visible");}};
    private final Runnable tick=new Runnable(){@Override public void run(){
        if(stopping||!running)return;
        if(SystemClock.elapsedRealtime()-lastCapture>3500&&hasConfirmed)uncertain("Capture interrupted — recommendations hidden");
        if(allowed()&&!processing.get()&&!takeFrame&&!cleanCapture&&reader!=null){
            // Screen capture includes overlay pixels. Wait for a new compositor frame
            // after clearing highlights; never classify our own destination fill.
            cleanCapture=true;
            boolean drawn=highlights!=null&&highlights.hasAnalysis();
            if(drawn){highlights.setVisibility(View.INVISIBLE);hiddenAfterNs=System.nanoTime();}
            main.postDelayed(()->{if(stopping)return;takeFrame=true;captureHandler.post(()->{ImageReader current=reader;if(current!=null)onFrame(current);});},drawn?80:0);
            main.postDelayed(captureTimeout,500);
        }
        main.postDelayed(this,650);
    }};
    @Override public void onCreate(){super.onCreate();SessionLog.initialize(new File(getFilesDir(),"analysis-events.log"));windows=(WindowManager)getSystemService(WINDOW_SERVICE);displays=(DisplayManager)getSystemService(DISPLAY_SERVICE);prefs=getSharedPreferences(MainActivity.PREFS,MODE_PRIVATE);prefListener=(p,key)->{if("bot_mode".equals(key)){epoch++;hiddenAfterNs=System.nanoTime();stability.reset();session.practice=p.getBoolean("bot_mode",false);if(!session.practice)uncertain("Bot / Practice Mode is OFF");else{status="Practice mode enabled — looking for board";publish();}}else if(key!=null&&key.startsWith("engine_")){cache=null;uncertain("Engine settings changed — refreshing position");}};prefs.registerOnSharedPreferenceChangeListener(prefListener);NotificationChannel channel=new NotificationChannel(CHANNEL,"Local board analysis",NotificationManager.IMPORTANCE_LOW);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(channel);}
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null){stopSelf();return START_NOT_STICKY;}
        if(STOP.equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
        if(LEARN.equals(intent.getAction())){if(running)learnTheme();else stopSelf();return START_NOT_STICKY;}
        if(PAUSE.equals(intent.getAction())){if(running){paused=!paused;epoch++;stability.reset();uncertain(paused?"Paused — use notification Resume":"Resuming — keep the board still");((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).notify(519,notification());}else stopSelf();return START_NOT_STICKY;}
        if(TARGET.equals(intent.getAction())){epoch++;hiddenAfterNs=System.nanoTime();stability.reset();target=intent.getBooleanExtra("active",false);if(!target){uncertain("Scan paused — open Chess.com app or a supported browser");}else{status="Chess.com foreground — looking for board";publish();}return START_NOT_STICKY;}
        if(!BEGIN.equals(intent.getAction())||running)return START_NOT_STICKY;
        if(!Settings.canDrawOverlays(this)){publicStatus="Overlay permission missing";stopSelf();return START_NOT_STICKY;}
        Notification n=notification();if(Build.VERSION.SDK_INT>=29)startForeground(519,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);else startForeground(519,n);
        Intent data=Build.VERSION.SDK_INT>=33?intent.getParcelableExtra("data",Intent.class):intent.getParcelableExtra("data");int code=intent.getIntExtra("code",0);
        if(data==null||code!=Activity.RESULT_OK){publicStatus="Fresh Android screen-share consent required";stopSelf();return START_NOT_STICKY;}
        try{session.practice=prefs.getBoolean("bot_mode",false);projection=((MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE)).getMediaProjection(code,data);projectionCallback=new MediaProjection.Callback(){@Override public void onStop(){publicStatus="Screen share stopped by Android — tap Start and approve again";stopSelf();}@Override public void onCapturedContentResize(int w,int h){resizeCapture();}};projection.registerCallback(projectionCallback,main);
            captureThread=new HandlerThread("SF-screen");captureThread.start();captureHandler=new Handler(captureThread.getLooper());dimensions();reader=newReader(frameW,frameH);display=projection.createVirtualDisplay("StockingFish local",frameW,frameH,dpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,captureHandler);
            displayListener=new DisplayManager.DisplayListener(){public void onDisplayAdded(int id){}public void onDisplayRemoved(int id){}public void onDisplayChanged(int id){main.post(()->resizeCapture());}};displays.registerDisplayListener(displayListener,main);
            running=true;lastCapture=SystemClock.elapsedRealtime();target=!ChessBotAccessibilityService.connected||ChessBotAccessibilityService.chessForeground;status="Looking for a standard Chess.com board";publicResult=null;SessionLog.add("INFO","Capture started; Full Stockfish 19 recommends, Stockfish 19 Lite verifies; both maximum strength");ensureOverlay();if(intent.getBooleanExtra("fresh_theme",false))startLearning(intent.getBooleanExtra("white_bottom",true));publish();main.post(tick);
        }catch(Exception e){Log.e("StockingFish","Capture start failed",e);publicStatus="Capture error: "+shortError(e);stopSelf();}
        // Android cannot legally reuse a projection token after process death. Require visible fresh consent.
        return START_NOT_STICKY;
    }
    private boolean allowed(){return running&&!stopping&&!paused&&!calibrationPrompt&&session.practice&&(!ChessBotAccessibilityService.connected||target);}
    private PendingIntent command(int request,String action){return PendingIntent.getService(this,request,new Intent(this,OverlayService.class).setAction(action),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    private Notification notification(){
        PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this,CHANNEL).setSmallIcon(dev.stockingfish.rebuild.R.drawable.ic_scan)
                .setContentTitle(paused?"Stockingfish · paused":"Stockingfish · Full + Lite")
                .setContentText("Square highlights + evaluation · offline · practice only").setContentIntent(open)
                .addAction(new Notification.Action.Builder(null,paused?"Resume":"Pause",command(3,PAUSE)).build())
                .addAction(new Notification.Action.Builder(null,"Learn theme",command(4,LEARN)).build())
                .addAction(new Notification.Action.Builder(null,"Stop",command(2,STOP)).build())
                .setOngoing(true).setOnlyAlertOnce(true).build();
    }
    private void dimensions(){DisplayMetrics m=new DisplayMetrics();windows.getDefaultDisplay().getRealMetrics(m);screenW=m.widthPixels;screenH=m.heightPixels;dpi=m.densityDpi;float s=Math.min(1f,1000f/Math.max(screenW,screenH));frameW=Math.max(1,Math.round(screenW*s));frameH=Math.max(1,Math.round(screenH*s));}
    private ImageReader newReader(int w,int h){ImageReader r=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,3);r.setOnImageAvailableListener(this::onFrame,captureHandler);return r;}
    private void resizeCapture(){if(stopping||display==null)return;int oldW=screenW,oldH=screenH;dimensions();if(screenW==oldW&&screenH==oldH)return;epoch++;uncertain("Display rotated — reacquiring board");stability.reset();ImageReader old=reader;try{ImageReader next=newReader(frameW,frameH);display.resize(frameW,frameH,dpi);display.setSurface(next.getSurface());reader=next;if(old!=null){old.setOnImageAvailableListener(null,null);old.close();}publish();}catch(Exception e){publicStatus="Rotation capture failed — restart screen share";Log.e("StockingFish","Resize failed",e);stopSelf();}}
    @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);resizeCapture();}
    private void onFrame(ImageReader source){
        if(source!=reader||!takeFrame||!allowed()||!processing.compareAndSet(false,true))return;
        Image image=null;Bitmap pending=null;
        try{
            takeFrame=false;long frameEpoch=epoch;int sw=screenW,sh=screenH;
            image=source.acquireLatestImage();
            if(image!=null){
                if(image.getTimestamp()<hiddenAfterNs||System.nanoTime()-image.getTimestamp()>3500000000L){processing.set(false);takeFrame=true;return;}
                Bitmap next=bitmap(image);if(latestFrame!=null)latestFrame.recycle();latestFrame=next;latestFrameAtNs=image.getTimestamp();
            }
            // A static projection need not produce new buffers. Re-read the last image,
            // but only reuse buffers captured while our highlight layer was cleared.
            if(latestFrame==null||latestFrameAtNs<hiddenAfterNs||latestFrame.getWidth()!=frameW||latestFrame.getHeight()!=frameH){processing.set(false);takeFrame=true;return;}
            if(System.nanoTime()-latestFrameAtNs>3500000000L){processing.set(false);main.post(()->{if(!stopping)uncertain("No fresh capture buffer — waiting for screen update");});return;}
            pending=latestFrame.copy(Bitmap.Config.ARGB_8888,false);
            final Bitmap shot=pending;pending=null;final int shotW=shot.getWidth(),shotH=shot.getHeight();
            main.post(()->{main.removeCallbacks(captureTimeout);restore.run();});
            visionWorker.execute(()->{
                List<BoardRecognizer.Detection> reads=null;Exception failure=null;RectF geometry=null;String detail="No confident board";
                try{android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);if(recognizer==null)recognizer=new BoardRecognizer(this);reads=recognizer.detect(shot,null);geometry=recognizer.lastGeometry;detail=recognizer.diagnostic;}
                catch(Exception e){failure=e;}catch(OutOfMemoryError e){failure=new IllegalStateException("Low memory — stop and retry",e);}finally{shot.recycle();}
                final List<BoardRecognizer.Detection> found=reads;final Exception error=failure;final RectF grid=geometry;final String message=detail;
                main.post(()->{processing.set(false);restore.run();if(stopping||epoch!=frameEpoch||!allowed())return;lastCapture=SystemClock.elapsedRealtime();if(error!=null){Log.e("StockingFish","Recognition failed",error);SessionLog.add("ERROR","Recognition: "+shortError(error));uncertain("Recognition error: "+shortError(error));return;}accept(found,sw/(float)shotW,sh/(float)shotH,grid,message);});
            });
        }catch(Exception e){processing.set(false);main.post(()->{restore.run();uncertain("Capture frame unavailable — retrying");});}
        finally{if(pending!=null)pending.recycle();if(image!=null)image.close();}
    }
    private static Bitmap bitmap(Image image){Image.Plane plane=image.getPlanes()[0];ByteBuffer b=plane.getBuffer();int w=image.getWidth(),h=image.getHeight(),stride=plane.getRowStride(),pixel=plane.getPixelStride(),base=b.position();if(pixel<4)throw new IllegalStateException("Unsupported screen pixel stride");int[] out=new int[w*h];for(int y=0;y<h;y++)for(int x=0;x<w;x++){int i=base+y*stride+x*pixel;int r=b.get(i)&255,g=b.get(i+1)&255,bl=b.get(i+2)&255;out[y*w+x]=0xff000000|(r<<16)|(g<<8)|bl;}return Bitmap.createBitmap(out,w,h,Bitmap.Config.ARGB_8888);}
    private void accept(List<BoardRecognizer.Detection> reads,float sx,float sy,RectF grid,String detail){
        if(grid!=null){
            RectF mapped=new RectF(grid.left*sx,grid.top*sy,grid.right*sx,grid.bottom*sy);
            if(board!=null&&(Math.abs(board.left-mapped.left)>5||Math.abs(board.top-mapped.top)>5||Math.abs(board.width()-mapped.width())>5))stability.reset();
            board=mapped;
        }
        if(reads==null||reads.isEmpty()){stability.reset();confidence=0;uncertain(detail);return;}
        BoardRecognizer.Detection d=reads.get(0);confidence=d.mean;RectF mapped=new RectF(d.bounds.left*sx,d.bounds.top*sy,d.bounds.right*sx,d.bounds.bottom*sy);
        String key=GameTracker.toPlacement(d.canonical);boolean movedBoard=board!=null&&(Math.abs(mapped.left-board.left)>5||Math.abs(mapped.top-board.top)>5||Math.abs(mapped.width()-board.width())>5);if(movedBoard)stability.reset();board=mapped;
        if(!stability.accept(key,SystemClock.elapsedRealtime(),d.min>=.7f)){uncertain("Board settling — waiting for animation to finish");return;}
        GameTracker.State state=tracker.observeBoth(d.canonical,d.min,SystemClock.elapsedRealtime());if(!state.confirmed){uncertain(state.reason);return;}
        whiteBottom=state.whiteBottom;String next=state.position.fen();boolean changed=!fen.equals(next);if(changed){previousAnalysis=cache;observedMove=state.move;if(!observedMove.isEmpty())SessionLog.add("MOVE","Played "+observedMove); }boolean need=!hasConfirmed||changed;fen=next;hasConfirmed=true;status="Confirmed · "+(state.position.whiteToMove?"White":"Black")+" to move";
        if(need){long token=session.confirm(fen);cancelEngine();if(cache!=null&&cache.verification!=null&&cache.fen.equals(fen)){engineStatus="Full Stockfish 19 + Lite · verified current FEN (cached)";}else{cache=null;engineStatus="Full Stockfish 19 · recommending; Lite verification pending";analyze(fen,token);}}
        publish();
    }
    private void learnTheme(){
        if(stopping||!running||learningDialog!=null)return;
        calibrationPrompt=true;
        uncertain("Confirm starting board before learning a theme");
        AlertDialog dialog=new AlertDialog.Builder(this)
                .setTitle("Learn this piece theme")
                .setMessage("Confirm an untouched standard starting position: all 32 pieces on their original squares, before any moves. Keep the entire board visible; there is no floating control panel. Only use a permitted bot/practice game.\n\nChoose which side is nearest the bottom. Samples stay in memory for this screen-share session only. A moved board cannot be safely labelled as a starting position.")
                .setPositiveButton("White at bottom",(d,w)->startLearning(true))
                .setNegativeButton("Black at bottom",(d,w)->startLearning(false))
                .setNeutralButton("Cancel",(d,w)->{})
                .create();
        learningDialog=dialog;
        dialog.setOnDismissListener(d->{calibrationPrompt=false;learningDialog=null;});
        if(dialog.getWindow()!=null)dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
        try{dialog.show();}catch(Exception error){calibrationPrompt=false;learningDialog=null;uncertain("Cannot show theme confirmation — restart capture");}
    }
    private void startLearning(boolean whiteBottom){
        epoch++;stability.reset();tracker=new GameTracker();cache=null;fen="";previousAnalysis=null;observedMove="";
        SessionLog.add("INFO","Learning fresh starting theme; "+(whiteBottom?"White":"Black")+" at bottom");
        uncertain("Learning theme — keep the untouched starting board still");
        try{visionWorker.execute(()->{try{if(recognizer==null)recognizer=new BoardRecognizer(this);recognizer.beginLearning(whiteBottom);}catch(Exception error){main.post(()->uncertain("Theme learning unavailable: "+shortError(error)));}});}catch(RejectedExecutionException ignored){}
    }
    private void uncertain(String text){hasConfirmed=false;session.invalidate();cancelEngine();status=text;if(!text.equals(lastLoggedStatus)){SessionLog.add("SCAN",text);lastLoggedStatus=text;}publish();}
    private void cancelEngine(){DualEngineAnalysis u=engine;if(u!=null)u.cancel();}
    private void analyze(String requested,long token){
        final int depth=UiState.depth(prefs.getInt("engine_depth",12));
        final int millis=UiState.thinkMillis(prefs.getInt("engine_time_ms",900));
        try{engineWorker.execute(()->{
            try{
                if(!session.canPublish(token,requested))return;
                if(engine==null){
                    File directory=new File(getApplicationInfo().nativeLibraryDir);
                    engine=new DualEngineAnalysis(new UciEngine(directory,DualEngineAnalysis.Role.FULL_RECOMMENDER),
                            new UciEngine(directory,DualEngineAnalysis.Role.LITE_VERIFIER));
                }
                final DualEngineAnalysis current=engine;
                UciEngine.Result result=current.analyze(requested,depth,millis,role->main.post(()->{
                    if(!session.canPublish(token,requested))return;
                    engineStatus=role==DualEngineAnalysis.Role.FULL_RECOMMENDER
                            ?"Full Stockfish 19 · recommending at maximum strength"
                            :"Stockfish 19 Lite · verifying Full's move before publication";
                    publish();
                }));
                main.post(()->{
                    if(session.canPublish(token,requested)&&hasConfirmed&&requested.equals(fen)&&result.verification!=null){
                        cache=result;engineStatus="Stockfish 19 d"+result.verification.fullDepth+" + Stockfish 19 Lite d"+result.depth+" · verified";
                        SessionLog.add("ANALYSIS",current.identity(DualEngineAnalysis.Role.FULL_RECOMMENDER)+" recommends "+result.move
                                +" | Full White "+result.recommendationScore.label+" | "+current.identity(DualEngineAnalysis.Role.LITE_VERIFIER)
                                +" verified White "+result.score.label+" | "+result.quality.label+" (local estimate) | loss "+result.verification.lossCp
                                +" cp | "+(result.verification.forced?"exact-root search":"same-depth MultiPV"));
                        logPlayed(result);publish();
                    }
                });
            }catch(CancellationException ignored){}
            catch(Exception e){
                Log.e("StockingFish","Dual-engine analysis failed",e);SessionLog.add("ERROR","Dual engines: "+shortError(e));
                main.post(()->{if(session.canPublish(token,requested)){cache=null;engineStatus="Verification failed — no recommendation: "+shortError(e);publish();}});
            }
        });}catch(RejectedExecutionException ignored){}
    }
    private void logPlayed(UciEngine.Result after){
        UciEngine.Result before=previousAnalysis;String played=observedMove;previousAnalysis=null;observedMove="";
        if(before==null||before.score==null||after.score==null||!UciEngine.validMove(played))return;
        try{ChessPosition p=ChessPosition.fromFen(before.fen);ChessPosition expected=null;for(ChessPosition.Move m:p.legalMoves())if(m.uci().equals(played))expected=p.apply(m);
            if(expected==null||!expected.fen().equals(after.fen))return;
            if(played.equals(before.move)&&before.verification!=null)
                SessionLog.add("MOVE",before.quality.label+" "+played+" | verified before play | local estimate | loss "+before.verification.lossCp+" cp");
            else SessionLog.add("MOVE",played+" | not verified before play; no inferred grade");
        }catch(IllegalArgumentException ignored){}
    }
    private String shortError(Throwable e){String s=e.getMessage();if(s==null)s=e.getClass().getSimpleName();return s.length()>100?s.substring(0,100):s;}
    private void publish(){
        publicStatus=status+"\n"+engineStatus;
        boolean show=allowed()&&hasConfirmed&&cache!=null&&cache.verification!=null&&cache.fen.equals(fen);
        publicResult=show?cache:null;publicConfidence=show?confidence:0;
        if(!running||stopping)return;
        ensureOverlay();
        if(highlights!=null){highlights.update(board,show?cache:null,whiteBottom,show);highlights.setVisibility(cleanCapture?View.INVISIBLE:View.VISIBLE);}
    }
    private void ensureOverlay(){
        if(stopping||!running||!Settings.canDrawOverlays(this)||highlights!=null)return;
        try{
            int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    |WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            highlights=new HighlightLayer(this);
            highlightLP=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,flags,PixelFormat.TRANSLUCENT);
            highlightLP.gravity=Gravity.TOP|Gravity.START;
            // Android 12+ blocks touches beneath overly opaque untrusted overlays.
            highlightLP.alpha=.79f;
            windows.addView(highlights,highlightLP);
        }catch(Exception error){SessionLog.add("ERROR","Overlay: "+shortError(error));publicStatus="Overlay unavailable: allow Display over other apps";removeOverlay();stopSelf();}
    }
    private void removeOverlay(){if(highlights!=null)try{windows.removeView(highlights);}catch(Exception ignored){}highlights=null;}
    @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=TRIM_MEMORY_RUNNING_LOW){uncertain("Low memory — scan throttled; stop capture if needed");if(level>=TRIM_MEMORY_COMPLETE)stopSelf();}}
    @Override public void onDestroy(){stopping=true;if(learningDialog!=null)learningDialog.dismiss();running=false;epoch++;takeFrame=false;session.stop();cancelEngine();main.removeCallbacksAndMessages(null);prefs.unregisterOnSharedPreferenceChangeListener(prefListener);if(displayListener!=null)displays.unregisterDisplayListener(displayListener);if(display!=null){display.release();display=null;}ImageReader r=reader;reader=null;if(r!=null){r.setOnImageAvailableListener(null,null);r.close();}if(projection!=null){projection.unregisterCallback(projectionCallback);projection.stop();projection=null;}if(captureHandler!=null)captureHandler.post(()->{if(latestFrame!=null){latestFrame.recycle();latestFrame=null;}});if(captureThread!=null)captureThread.quitSafely();removeOverlay();visionWorker.execute(()->{if(recognizer!=null)recognizer.close();});visionWorker.shutdown();engineWorker.execute(()->{if(engine!=null)engine.close();});engineWorker.shutdown();stopForeground(STOP_FOREGROUND_REMOVE);if(publicStatus.startsWith("Confirmed")||publicStatus.startsWith("Looking"))publicStatus="Stopped — fresh screen-share consent required to resume";super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
