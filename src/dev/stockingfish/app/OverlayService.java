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
public final class OverlayService extends Service implements AnalysisPanel.Host {
    static final String BEGIN="dev.stockingfish.app.BEGIN",STOP="dev.stockingfish.app.STOP",TARGET="dev.stockingfish.app.TARGET";
    static volatile boolean running=false;
    static volatile String publicStatus="Stopped · start a new screen-share session";
    private static final String CHANNEL="stockingfish_capture";
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService visionWorker=Executors.newSingleThreadExecutor();
    private final ExecutorService engineWorker=Executors.newSingleThreadExecutor();
    private final AtomicBoolean processing=new AtomicBoolean();
    private final SessionState session=new SessionState();
    private final StableGate stability=new StableGate();
    private final GameTracker tracker=new GameTracker();
    private HandlerThread captureThread;private Handler captureHandler;
    private MediaProjection projection;private MediaProjection.Callback projectionCallback;private VirtualDisplay display;private volatile ImageReader reader;
    private DisplayManager displays;private DisplayManager.DisplayListener displayListener;
    private WindowManager windows;private ArrowLayer arrow;private AnalysisPanel panel;private WindowManager.LayoutParams arrowLP,panelLP;
    private BoardRecognizer recognizer;private volatile UciEngine engine;
    private SharedPreferences prefs;private SharedPreferences.OnSharedPreferenceChangeListener prefListener;
    private volatile boolean takeFrame=false;private volatile long hiddenAfterNs=0;private volatile long epoch=0;
    private boolean stopping=false,hasConfirmed=false,target=true;private int screenW,screenH,frameW,frameH,dpi;
    private String fen="",status="Preparing capture",engineStatus="Not started";private UciEngine.Result cache;
    private RectF board;private boolean whiteBottom=true;private float confidence=0;private long lastCapture=0;
    private float downX,downY,lastX,lastY;private boolean moved,resize;
    private final Runnable restore=()->{if(!running||stopping||(ChessBotAccessibilityService.connected&&!target))return;if(panel!=null)panel.setVisibility(View.VISIBLE);if(arrow!=null)arrow.setVisibility(View.VISIBLE);};
    private final Runnable tick=new Runnable(){@Override public void run(){
        if(stopping||!running)return;
        if(SystemClock.elapsedRealtime()-lastCapture>3500&&hasConfirmed)uncertain("Capture interrupted — recommendations hidden");
        if(allowed()&&!processing.get()&&reader!=null){
            // Exclude our own pixels without FLAG_SECURE blacking out the underlying chessboard.
            if(panel!=null)panel.setVisibility(View.INVISIBLE);if(arrow!=null)arrow.setVisibility(View.INVISIBLE);
            takeFrame=false;hiddenAfterNs=System.nanoTime();
            main.postDelayed(()->{if(running&&!stopping){takeFrame=true;}},110);
            main.postDelayed(restore,400);
        }
        main.postDelayed(this,900);
    }};
    @Override public void onCreate(){super.onCreate();windows=(WindowManager)getSystemService(WINDOW_SERVICE);displays=(DisplayManager)getSystemService(DISPLAY_SERVICE);prefs=getSharedPreferences(MainActivity.PREFS,MODE_PRIVATE);prefListener=(p,key)->{if("bot_mode".equals(key)){session.practice=p.getBoolean("bot_mode",false);if(!session.practice)uncertain("Bot / Practice Mode is OFF");else{status="Practice mode enabled — looking for board";publish();}}};prefs.registerOnSharedPreferenceChangeListener(prefListener);NotificationChannel channel=new NotificationChannel(CHANNEL,"Local board analysis",NotificationManager.IMPORTANCE_LOW);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(channel);}
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null){stopSelf();return START_NOT_STICKY;}
        if(STOP.equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
        if(TARGET.equals(intent.getAction())){target=intent.getBooleanExtra("active",false);if(!target){uncertain("Away from Chess.com — scan paused");if(panel!=null)panel.setVisibility(View.GONE);if(arrow!=null)arrow.setVisibility(View.GONE);}else{status="Chess.com foreground — looking for board";publish();}return START_NOT_STICKY;}
        if(!BEGIN.equals(intent.getAction())||running)return START_NOT_STICKY;
        if(!Settings.canDrawOverlays(this)){publicStatus="Overlay permission missing";stopSelf();return START_NOT_STICKY;}
        Notification n=notification();if(Build.VERSION.SDK_INT>=29)startForeground(519,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);else startForeground(519,n);
        Intent data=Build.VERSION.SDK_INT>=33?intent.getParcelableExtra("data",Intent.class):intent.getParcelableExtra("data");int code=intent.getIntExtra("code",0);
        if(data==null||code!=Activity.RESULT_OK){publicStatus="Fresh Android screen-share consent required";stopSelf();return START_NOT_STICKY;}
        try{session.practice=prefs.getBoolean("bot_mode",false);projection=((MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE)).getMediaProjection(code,data);projectionCallback=new MediaProjection.Callback(){@Override public void onStop(){publicStatus="Screen share stopped by Android — tap Start and approve again";stopSelf();}@Override public void onCapturedContentResize(int w,int h){resizeCapture();}};projection.registerCallback(projectionCallback,main);
            captureThread=new HandlerThread("SF-screen");captureThread.start();captureHandler=new Handler(captureThread.getLooper());dimensions();reader=newReader(frameW,frameH);display=projection.createVirtualDisplay("StockingFish local",frameW,frameH,dpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,captureHandler);
            displayListener=new DisplayManager.DisplayListener(){public void onDisplayAdded(int id){}public void onDisplayRemoved(int id){}public void onDisplayChanged(int id){main.post(()->resizeCapture());}};displays.registerDisplayListener(displayListener,main);
            running=true;lastCapture=SystemClock.elapsedRealtime();target=!ChessBotAccessibilityService.connected||ChessBotAccessibilityService.chessForeground;status="Looking for a standard Chess.com board";ensureOverlay();publish();main.post(tick);
        }catch(Exception e){Log.e("StockingFish","Capture start failed",e);publicStatus="Capture error: "+shortError(e);stopSelf();}
        // Android cannot legally reuse a projection token after process death. Require visible fresh consent.
        return START_NOT_STICKY;
    }
    private boolean allowed(){return running&&!stopping&&session.practice&&(!ChessBotAccessibilityService.connected||target);}
    private Notification notification(){PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,OverlayService.class).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);return new Notification.Builder(this,CHANNEL).setSmallIcon(dev.stockingfish.rebuild.R.drawable.ic_scan).setContentTitle("Stockingfish · local screen analysis").setContentText("No uploads · Practice Mode controls recommendations").setContentIntent(open).addAction(new Notification.Action.Builder(null,"Stop screen capture",stop).build()).setOngoing(true).build();}
    private void dimensions(){DisplayMetrics m=new DisplayMetrics();windows.getDefaultDisplay().getRealMetrics(m);screenW=m.widthPixels;screenH=m.heightPixels;dpi=m.densityDpi;float s=Math.min(1f,1600f/Math.max(screenW,screenH));frameW=Math.max(1,Math.round(screenW*s));frameH=Math.max(1,Math.round(screenH*s));}
    private ImageReader newReader(int w,int h){ImageReader r=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,3);r.setOnImageAvailableListener(this::onFrame,captureHandler);return r;}
    private void resizeCapture(){if(stopping||display==null)return;int oldW=screenW,oldH=screenH;dimensions();if(screenW==oldW&&screenH==oldH)return;epoch++;uncertain("Display rotated — reacquiring board");stability.reset();ImageReader old=reader;try{ImageReader next=newReader(frameW,frameH);display.resize(frameW,frameH,dpi);display.setSurface(next.getSurface());reader=next;if(old!=null){old.setOnImageAvailableListener(null,null);old.close();}clampPanel();publish();}catch(Exception e){publicStatus="Rotation capture failed — restart screen share";Log.e("StockingFish","Resize failed",e);stopSelf();}}
    @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);resizeCapture();}
    private void onFrame(ImageReader source){Image image=null;Bitmap bitmap=null;try{image=source.acquireLatestImage();if(image==null||source!=reader||!takeFrame||!allowed()||image.getTimestamp()<hiddenAfterNs||!processing.compareAndSet(false,true))return;takeFrame=false;long frameEpoch=epoch;int sw=screenW,sh=screenH;bitmap=bitmap(image);final Bitmap shot=bitmap;final int shotW=shot.getWidth(),shotH=shot.getHeight();bitmap=null;visionWorker.execute(()->{
            List<BoardRecognizer.Detection> reads=null;Exception failure=null;
            try{android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);if(recognizer==null)recognizer=new BoardRecognizer(this);reads=recognizer.detect(shot);}catch(Exception e){failure=e;}catch(OutOfMemoryError e){failure=new IllegalStateException("Low memory — stop and retry",e);}finally{shot.recycle();}
            final List<BoardRecognizer.Detection> found=reads;final Exception error=failure;main.post(()->{processing.set(false);restore.run();if(stopping||epoch!=frameEpoch||!allowed())return;lastCapture=SystemClock.elapsedRealtime();if(error!=null){Log.e("StockingFish","Recognition failed",error);uncertain("Recognition error: "+shortError(error));return;}accept(found,sw/(float)shotW,sh/(float)shotH);});
        });main.post(restore);
        }catch(Exception e){processing.set(false);main.post(()->{restore.run();uncertain("Capture frame unavailable — retrying");});}finally{if(bitmap!=null)bitmap.recycle();if(image!=null)image.close();}}
    private static Bitmap bitmap(Image image){Image.Plane plane=image.getPlanes()[0];ByteBuffer b=plane.getBuffer();int w=image.getWidth(),h=image.getHeight(),stride=plane.getRowStride(),pixel=plane.getPixelStride(),base=b.position();if(pixel<4)throw new IllegalStateException("Unsupported screen pixel stride");int[] out=new int[w*h];for(int y=0;y<h;y++)for(int x=0;x<w;x++){int i=base+y*stride+x*pixel;int r=b.get(i)&255,g=b.get(i+1)&255,bl=b.get(i+2)&255;out[y*w+x]=0xff000000|(r<<16)|(g<<8)|bl;}return Bitmap.createBitmap(out,w,h,Bitmap.Config.ARGB_8888);}
    private void accept(List<BoardRecognizer.Detection> reads,float sx,float sy){
        if(reads==null||reads.isEmpty()){stability.reset();confidence=0;uncertain("No confident board — waiting for clear pieces");return;}
        BoardRecognizer.Detection d=reads.get(0);confidence=d.mean;RectF mapped=new RectF(d.bounds.left*sx,d.bounds.top*sy,d.bounds.right*sx,d.bounds.bottom*sy);
        String key=GameTracker.toPlacement(d.canonical);boolean movedBoard=board!=null&&(Math.abs(mapped.left-board.left)>5||Math.abs(mapped.top-board.top)>5||Math.abs(mapped.width()-board.width())>5);if(movedBoard)stability.reset();board=mapped;
        if(!stability.accept(key,SystemClock.elapsedRealtime(),d.min>=.7f)){uncertain("Board settling — waiting for animation to finish");return;}
        GameTracker.State state=tracker.observeBoth(d.canonical,d.min,SystemClock.elapsedRealtime());if(!state.confirmed){uncertain(state.reason);return;}
        whiteBottom=state.whiteBottom;String next=state.position.fen();boolean need=!hasConfirmed||!fen.equals(next);fen=next;hasConfirmed=true;status="Confirmed · "+(state.position.whiteToMove?"White":"Black")+" to move";
        if(need){long token=session.confirm(fen);cancelEngine();if(cache!=null&&cache.fen.equals(fen)){engineStatus="Stockfish 19 · cached current FEN";}else{cache=null;engineStatus="Stockfish 19 · thinking";analyze(fen,token);}}
        publish();
    }
    private void uncertain(String text){hasConfirmed=false;session.invalidate();cancelEngine();status=text;publish();}
    private void cancelEngine(){UciEngine u=engine;if(u!=null)u.cancel();}
    private void analyze(String requested,long token){try{engineWorker.execute(()->{try{if(!session.canPublish(token,requested))return;if(engine==null)engine=new UciEngine(new File(getApplicationInfo().nativeLibraryDir,"libstockfish.so").getAbsolutePath());UciEngine.Result result=engine.analyze(requested,UiState.depth(prefs.getInt("engine_depth",12)),UiState.thinkMillis(prefs.getInt("engine_time_ms",900)));main.post(()->{if(session.canPublish(token,requested)&&hasConfirmed&&requested.equals(fen)){cache=result;engineStatus=engine.identity+" · ready";publish();}});}catch(CancellationException ignored){}catch(Exception e){Log.e("StockingFish","UCI failed",e);main.post(()->{if(session.canPublish(token,requested)){engineStatus="Engine error: "+shortError(e);publicStatus=engineStatus;publish();}});}});}catch(RejectedExecutionException ignored){}}
    private String shortError(Throwable e){String s=e.getMessage();if(s==null)s=e.getClass().getSimpleName();return s.length()>100?s.substring(0,100):s;}
    private void publish(){publicStatus=status+"\n"+engineStatus;if(!running||stopping)return;if(ChessBotAccessibilityService.connected&&!target){if(panel!=null)panel.setVisibility(View.GONE);if(arrow!=null)arrow.setVisibility(View.GONE);return;}ensureOverlay();boolean show=allowed()&&hasConfirmed&&cache!=null&&cache.fen.equals(fen);String move=show?cache.move:"",eval=show&&cache.score!=null?cache.score.label:"—";float cp=show&&cache.score!=null?cache.score.whiteCp:0;if(panel!=null){panel.setVisibility(View.VISIBLE);panel.update(status,move,eval,cp,confidence,engineStatus,board,whiteBottom);}if(arrow!=null){arrow.setVisibility(View.VISIBLE);arrow.update(board,move,whiteBottom,cp,show);}}
    private void ensureOverlay(){if(stopping||!running||!Settings.canDrawOverlays(this)||panel!=null)return;try{int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;arrow=new ArrowLayer(this);arrowLP=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT);arrowLP.gravity=Gravity.TOP|Gravity.START;arrowLP.alpha=.75f;windows.addView(arrow,arrowLP);panel=new AnalysisPanel(this);panelLP=new WindowManager.LayoutParams(panel.wantedWidth(),panel.wantedHeight(),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,flags|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);panelLP.gravity=Gravity.TOP|Gravity.START;panelLP.x=dp(12);panelLP.y=dp(70);panel.attach(this,panelLP);windows.addView(panel,panelLP);}catch(Exception e){Log.e("StockingFish","Overlay add failed",e);publicStatus="Overlay unavailable: allow Display over other apps";removeOverlay();stopSelf();}}
    private void removeOverlay(){if(panel!=null)try{windows.removeView(panel);}catch(Exception ignored){}if(arrow!=null)try{windows.removeView(arrow);}catch(Exception ignored){}panel=null;arrow=null;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public void toggle(){if(panel==null)return;panel.setExpanded(!panel.expanded());if(panel.expanded()&&board!=null){int height=panelLP.height;panelLP.y=board.bottom+height<screenH?(int)board.bottom+dp(8):Math.max(dp(24),(int)board.top-height-dp(8));}clampPanel();}
    @Override public void opacity(){if(panel==null)return;float a=panel.opacity();panel.setOpacity(a>.9f?.72f:a>.7f?.5f:.96f);}
    @Override public void invalidate(){clampPanel();}
    private void clampPanel(){if(panel==null)return;panelLP.width=Math.min(panelLP.width,Math.max(dp(84),screenW));panelLP.height=Math.min(panelLP.height,Math.max(dp(48),screenH-dp(24)));panelLP.x=Math.max(0,Math.min(panelLP.x,screenW-panelLP.width));panelLP.y=Math.max(dp(24),Math.min(panelLP.y,screenH-panelLP.height));try{windows.updateViewLayout(panel,panelLP);}catch(Exception e){Log.w("StockingFish","Panel layout",e);}}
    @Override public void layout(AnalysisPanel view,MotionEvent e){if(view!=panel)return;switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:downX=lastX=e.getRawX();downY=lastY=e.getRawY();moved=false;resize=view.expanded()&&e.getX()>view.getWidth()-dp(44)&&e.getY()>view.getHeight()-dp(44);break;case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-lastX,dy=e.getRawY()-lastY;if(Math.abs(e.getRawX()-downX)+Math.abs(e.getRawY()-downY)>dp(5))moved=true;if(resize){panelLP.width=Math.max(dp(280),Math.min(dp(480),panelLP.width+(int)dx));panelLP.height=Math.max(dp(240),Math.min(dp(520),panelLP.height+(int)dy));}else{panelLP.x+=(int)dx;panelLP.y+=(int)dy;}lastX=e.getRawX();lastY=e.getRawY();clampPanel();break;case MotionEvent.ACTION_UP:if(!moved&&!view.expanded())toggle();moved=false;resize=false;view.performClick();break;case MotionEvent.ACTION_CANCEL:moved=false;resize=false;}}
    @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=TRIM_MEMORY_RUNNING_LOW){uncertain("Low memory — scan throttled; stop capture if needed");if(level>=TRIM_MEMORY_COMPLETE)stopSelf();}}
    @Override public void onDestroy(){stopping=true;running=false;epoch++;takeFrame=false;session.stop();cancelEngine();main.removeCallbacksAndMessages(null);prefs.unregisterOnSharedPreferenceChangeListener(prefListener);if(displayListener!=null)displays.unregisterDisplayListener(displayListener);if(display!=null){display.release();display=null;}ImageReader r=reader;reader=null;if(r!=null){r.setOnImageAvailableListener(null,null);r.close();}if(projection!=null){projection.unregisterCallback(projectionCallback);projection.stop();projection=null;}if(captureThread!=null)captureThread.quitSafely();removeOverlay();visionWorker.execute(()->{if(recognizer!=null)recognizer.close();});visionWorker.shutdown();engineWorker.execute(()->{if(engine!=null)engine.close();});engineWorker.shutdown();stopForeground(STOP_FOREGROUND_REMOVE);if(publicStatus.startsWith("Confirmed")||publicStatus.startsWith("Looking"))publicStatus="Stopped — fresh screen-share consent required to resume";super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
