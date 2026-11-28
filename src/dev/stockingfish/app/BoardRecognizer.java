package dev.stockingfish.app;

import ai.onnxruntime.*;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.RectF;
import java.io.*;
import java.nio.FloatBuffer;
import java.util.*;

/** On-device lattice geometry + Fenshot MIT tile CNN. May abstain; never fills unread squares. */
final class BoardRecognizer implements AutoCloseable {
    static final float MIN_CONFIDENCE=.70f;
    static final class Detection {
        final char[] canonical;final RectF bounds;final float min,mean;final String status;
        Detection(char[] b,BoardGeometry.Box box,float min,float mean){canonical=b;bounds=new RectF(box.x,box.y,box.x+box.size,box.y+box.size);this.min=min;this.mean=mean;status="Board candidate";}
    }
    private static final char[] LABELS={'\0','K','Q','R','B','N','P','k','q','r','b','n','p'};
    private final OrtEnvironment env;private final OrtSession session;private final String input;
    private BoardGeometry.Box prior;private int oldW=-1,oldH=-1;private boolean closed;
    BoardRecognizer(Context context)throws Exception{
        env=OrtEnvironment.getEnvironment();File dir=new File(context.getFilesDir(),"models");if(!dir.exists()&&!dir.mkdirs())throw new IOException("Cannot create local model directory");File model=new File(dir,"chess-tiles-v2.onnx");copy(context,"models/chess-tiles-v2.onnx",model);
        OrtSession.SessionOptions options=new OrtSession.SessionOptions();options.setIntraOpNumThreads(2);options.setInterOpNumThreads(1);options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT);session=env.createSession(model.getAbsolutePath(),options);input=session.getInputNames().iterator().next();
        if(session.getNumInputs()!=1||session.getNumOutputs()!=1)throw new IOException("Unexpected chess model input/output contract");
    }
    private static void copy(Context c,String asset,File dst)throws Exception{if(dst.isFile()&&dst.length()>500000)return;try(InputStream in=c.getAssets().open(asset);FileOutputStream out=new FileOutputStream(dst)){byte[] b=new byte[65536];int n;while((n=in.read(b))>0)out.write(b,0,n);out.getFD().sync();}if(dst.length()<500000)throw new IOException("Chess recognition model is incomplete");}
    synchronized List<Detection> detect(Bitmap source)throws Exception{
        if(closed)throw new IOException("Recognizer closed");if(source==null||source.getWidth()<240||source.getHeight()<240)return Collections.emptyList();
        int w=source.getWidth(),h=source.getHeight();float scale=Math.min(1f,1000f/Math.max(w,h));int sw=Math.max(1,Math.round(w*scale)),sh=Math.max(1,Math.round(h*scale));Bitmap b=scale==1?source:Bitmap.createScaledBitmap(source,sw,sh,true);int[] pixels=new int[sw*sh];b.getPixels(pixels,0,sw,0,0,sw,sh);if(b!=source)b.recycle();
        BoardGeometry.Box seed=null;if(prior!=null&&oldW==sw&&oldH==sh)seed=prior;List<BoardGeometry.Box> boxes=BoardGeometry.find(pixels,sw,sh,seed);List<Detection> out=new ArrayList<>();float inv=1/scale;
        for(BoardGeometry.Box box:boxes){float[] data=FrameTiles.extract(pixels,sw,sh,box.x,box.y,box.size);try(OnnxTensor t=OnnxTensor.createTensor(env,FloatBuffer.wrap(data),new long[]{64,1024});OrtSession.Result r=session.run(Collections.singletonMap(input,t))){Object v=r.get(0).getValue();if(!(v instanceof float[][]))continue;float[][] probs=(float[][])v;if(probs.length!=64)continue;char[] board=new char[64];float min=1,sum=0;boolean valid=true;
            for(int sq=0;sq<64;sq++){if(probs[sq].length!=13){valid=false;break;}int best=0;float conf=-1;for(int j=0;j<13;j++)if(probs[sq][j]>conf){conf=probs[sq][j];best=j;}if(!Float.isFinite(conf)||conf<0){valid=false;break;}board[sq]=LABELS[best]==0?'.':LABELS[best];sum+=conf;min=Math.min(min,conf);}
            if(!valid||!plausible(board))continue;float mean=sum/64f;if(min<MIN_CONFIDENCE||mean<.80f)continue;
            int wk=0,bk=0;for(char p:board){if(p=='K')wk++;if(p=='k')bk++;}if(wk!=1||bk!=1)continue;
            BoardGeometry.Box original=new BoardGeometry.Box(Math.round(box.x*inv),Math.round(box.y*inv),Math.round(box.size*inv),box.score);Detection d=new Detection(board,original,min,mean);boolean duplicate=false;for(Detection old:out)if(Arrays.equals(old.canonical,board)&&Math.abs(old.bounds.left-d.bounds.left)<4&&Math.abs(old.bounds.top-d.bounds.top)<4){duplicate=true;break;}if(!duplicate){out.add(d);if(prior==null||prior.score<box.score){prior=box;oldW=sw;oldH=sh;}}
        }if(out.size()>=4)break;}
        out.sort((a,c)->Float.compare(c.mean,a.mean));if(out.size()>1&&out.get(0).mean-out.get(1).mean<.03f&&!Arrays.equals(out.get(0).canonical,out.get(1).canonical))return Collections.emptyList();return out;
    }
    private static boolean plausible(char[] b){int wk=0,bk=0,wp=0,bp=0,w=0,bl=0;for(char p:b){if(p=='K')wk++;if(p=='k')bk++;if(p=='P')wp++;if(p=='p')bp++;if(p>='A'&&p<='Z')w++;if(p>='a'&&p<='z')bl++;if(".KQRBNPkqrbnp".indexOf(p)<0)return false;}return wk==1&&bk==1&&wp<=8&&bp<=8&&w<=16&&bl<=16;}
    void clear(){prior=null;oldW=oldH=-1;}
    @Override public synchronized void close(){closed=true;try{session.close();}catch(Exception ignored){}}
}
