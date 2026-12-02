package dev.stockingfish.app;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicLong;

/** Two independent FULL Stockfish 19 processes: recommender and deep analyst. */
final class DualEngineAnalysis implements AutoCloseable {
 enum Role { FULL_RECOMMENDER, FULL_ANALYST }
 interface Progress {void stage(Role role);}
 interface Engine extends AutoCloseable {UciEngine.Result search(String fen,int depth,int millis,String rootMove)throws Exception;String identity();void cancel();void close();}
 static final class Verification {
  final int baselineMoverCp,candidateMoverCp,lossCp,depth,fullDepth;final String analystMove;final boolean topMove,forced;
  Verification(int baseline,int candidate,int loss,int d,int fd,String move,boolean top,boolean forced){baselineMoverCp=baseline;candidateMoverCp=candidate;lossCp=loss;depth=d;fullDepth=fd;analystMove=move;topMove=top;this.forced=forced;}
  String fullMove(){return analystMove;}
 }
 private final Engine recommender,analyst;private final AtomicLong generation=new AtomicLong();private volatile boolean closed;
 DualEngineAnalysis(Engine a,Engine b){recommender=a;analyst=b;}
 String identity(Role role){return (role==Role.FULL_RECOMMENDER?recommender:analyst).identity();}
 UciEngine.Result find(String fen,int millis)throws Exception {
  if(closed)throw new IOException("Engines closed");long token=generation.incrementAndGet();
  UciEngine.Result result=recommender.search(fen,0,LiveSearchBudget.millis(ChessPosition.fromFen(fen),millis),null);
  check(token);requireIdentity(recommender);if(!result.move.isEmpty())requireResult(result,fen,ChessPosition.fromFen(fen),"Move Finder");return result;
 }
 UciEngine.Result analyze(String fen,int depth,int millis)throws Exception{return analyze(fen,depth,millis,r->{});}
 UciEngine.Result analyze(String fen,int depth,int millis,Progress progress)throws Exception{
  if(closed)throw new IOException("Dual engines closed");long token=generation.incrementAndGet();ChessPosition p=ChessPosition.fromFen(fen);
  progress.stage(Role.FULL_RECOMMENDER);check(token);UciEngine.Result recommendation=recommender.search(fen,depth,Math.max(500,Math.min(2000,millis)),null);check(token);requireIdentity(recommender);requireResult(recommendation,fen,p,"Full recommender");
  progress.stage(Role.FULL_ANALYST);check(token);UciEngine.Result baseline=analyst.search(fen,depth,millis,null);check(token);requireIdentity(analyst);requireResult(baseline,fen,p,"Full analyst");
  UciEngine.Info candidateLine=null;Integer runner=null;for(UciEngine.Info i:baseline.candidates){if(i==null||i.depth!=baseline.depth||i.score==null||!legal(p,i.move))continue;if(i.move.equals(recommendation.move))candidateLine=i;if(i.rank==2&&!i.move.equals(baseline.move))runner=i.score.whiteCp;}
  boolean forced=candidateLine==null;UciEngine.Result candidate;
  if(!forced)candidate=new UciEngine.Result(fen,candidateLine.move,candidateLine.score,candidateLine.depth,Collections.singletonList(candidateLine),AnalysisStyle.Quality.BEST);
  else{candidate=analyst.search(fen,baseline.depth,millis,recommendation.move);check(token);requireIdentity(analyst);requireResult(candidate,fen,p,"Full candidate");if(!candidate.move.equals(recommendation.move))throw new IOException("Analyst cannot verify recommender root");}
  int sign=p.whiteToMove?1:-1,before=baseline.score.whiteCp*sign,after=candidate.score.whiteCp*sign,loss=Math.max(0,before-after);String pv=candidate.principal()==null?candidate.move:candidate.principal().pv;
  AnalysisStyle.Quality quality=DeepAnalysis.ordinary(Math.max(0,DeepAnalysis.outcome(baseline,p.whiteToMove)-DeepAnalysis.outcome(candidate,p.whiteToMove))).color;
  Verification v=new Verification(before,after,loss,baseline.depth,recommendation.depth,baseline.move,baseline.move.equals(recommendation.move),forced);check(token);
  return new UciEngine.Result(fen,recommendation.move,candidate.score,candidate.depth,recommendation.candidates,quality,recommendation.score,v);
 }
 DeepAnalysis.Report classify(PgnGame game,int ply,int millis,DeepAnalysis.Report previous)throws Exception {
  if(closed)throw new IOException("Engines closed");long token=generation.get();
  DeepAnalysis.Report report=new DeepAnalysis(analyst,()->!closed&&generation.get()==token).analyze(game,ply,millis,previous);
  check(token);requireIdentity(analyst);return report;
 }
 private void requireIdentity(Engine e)throws IOException{String id=e.identity();if(id==null||id.contains("Lite")||!(id.equals("Stockfish 19")||id.equals("Stockfish dev-20261130-39a2bc72")))throw new IOException("Expected FULL Stockfish 19; got "+id);}
 private static void requireResult(UciEngine.Result r,String fen,ChessPosition p,String name)throws IOException{if(r==null||!fen.equals(r.fen)||r.score==null||r.depth<1||!legal(p,r.move))throw new IOException(name+" invalid, incomplete or stale");for(UciEngine.Info i:r.candidates)if(i!=null&&i.rank==1&&i.depth==r.depth&&i.move.equals(r.move)&&i.score!=null&&i.score.whiteCp==r.score.whiteCp)return;throw new IOException(name+" missing exact principal score");}
 private static boolean legal(ChessPosition p,String move){if(!UciEngine.validMove(move))return false;for(ChessPosition.Move m:p.legalMoves())if(m.uci().equals(move))return true;return false;}
 private void check(long token){if(closed||generation.get()!=token)throw new CancellationException("Position changed during dual analysis");}
 void cancel(){generation.incrementAndGet();recommender.cancel();analyst.cancel();}
 public void close(){if(closed)return;closed=true;cancel();recommender.close();analyst.close();}
}
