package dev.stockingfish.app;
import java.util.*;
import java.util.concurrent.CancellationException;
/** Runs the exact ARM64 binary, with optional actual JNI transport on the Android-hosted JDK. */
public final class Full400IntegrationTests {
 static int checks;static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
 static void valid(UciEngine.Result r,ChessPosition p){check(r.fen.equals(p.fen()),"exact FEN");p.move(r.move);check(r.principal()!=null&&r.principal().nodes>0&&r.principal().nps>0&&r.principal().millis>=0,"genuine UCI telemetry");}
 public static void main(String[] args)throws Exception {
  try(UciEngine first=new UciEngine(args[0]);UciEngine second=new UciEngine(args[0])) {
   first.configure(2,64,1);second.configure(2,64,3);
   ChessPosition p=ChessPosition.start();UciEngine.Result a=first.search(p.fen(),1,500,null);valid(a,p);
   check(a.depth>1,"requested legacy depth does not cap search");check(a.candidates.size()==1,"Move Finder MultiPV 1");
   UciEngine.Result b=second.search(p.fen(),1,500,null);valid(b,p);
   check(b.candidates.size()==3,"independent full analyst MultiPV 3");check(first.identity().equals(second.identity())&&first.identity().equals("Stockfish dev-20261130-39a2bc72"),"same pinned actual identity");
   ChessPosition next=p.apply(p.move(a.move));valid(first.search(next.fen(),0,500,null),next);
   PgnGame game=PgnGame.parse("1. e4 e5 *");DeepAnalysis.Report r=new DeepAnalysis(second).analyze(game,0,500,null);
   check(r.playedUci.equals("e2e4")&&Double.isFinite(r.epAfter)&&r.stats.nodes>0,"analyst owns actual played-move pipeline");
   Thread cancel=new Thread(()->{try{Thread.sleep(150);first.cancel();}catch(InterruptedException ignored){}});cancel.start();
   try{first.search(p.fen(),0,30000,null);throw new AssertionError("cancellation ignored");}catch(CancellationException expected){checks++;}finally{cancel.join();}
   valid(first.search(p.fen(),0,500,null),p);
   ChessPosition frc=ChessPosition.fromFen("4k3/8/8/8/8/8/8/R1K4R w HA - 0 1");valid(first.search(frc.fen(),0,500,null),frc);
   System.out.println("PASS "+checks+" real FULL 4.0.0 assertions; native transport="+Boolean.getBoolean("stockingfish.native"));
  }
 }
}
