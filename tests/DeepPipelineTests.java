package dev.stockingfish.app;
import java.util.*;
public final class DeepPipelineTests {
 static int checks; static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
 static final class Fake implements DualEngineAnalysis.Engine {
  final List<String> calls=new ArrayList<>(); Runnable onSearch;
  public String identity(){return "Stockfish dev-20261130-39a2bc72";}
  public void cancel(){} public void close(){}
  public UciEngine.Result search(String fen,int depth,int ms,String root){
   calls.add(fen);if(onSearch!=null)onSearch.run();ChessPosition p=ChessPosition.fromFen(fen);
   if(p.legalMoves().isEmpty())return new UciEngine.Result(fen,"",null,0,Collections.emptyList(),AnalysisStyle.Quality.BEST);
   String move=root==null?p.legalMoves().get(0).uci():root;
   UciEngine.Score score=new UciEngine.Score(0,"+0.00");
   UciEngine.Info info=new UciEngine.Info(1,24,32,100000,200000,500,move,score,new int[]{100,800,100});
   return new UciEngine.Result(fen,move,score,24,Collections.singletonList(info),AnalysisStyle.Quality.BEST);
  }
 }
 public static void main(String[] args)throws Exception{
  Fake engine=new Fake();DeepAnalysis pipeline=new DeepAnalysis(engine);
  PgnGame game=PgnGame.parse("[WhiteElo \"1800\"]\n[Site \"https://lichess.org/test\"]\n1. e4 e5 *");
  DeepAnalysis.Report report=pipeline.analyze(game,0,500,null);
  check(engine.calls.size()==3,"before, actual-after and best-after searched by analyst itself");
  check(engine.calls.get(1).equals(game.position(1).fen()),"actual resulting position searched");
  check(report.player.equals("White")&&report.playedSan.equals("e4")&&report.playedUci.equals("e2e4"),"played move and perspective");
  check(report.rating.equals("1800")&&report.ratingSystem.equals("Lichess"),"actual PGN rating provenance");
  check(report.epBefore==.5&&report.epAfter==.5&&report.epBest==.5&&report.loss==0,"same-perspective EP");
  check(report.stats.depth==24&&report.stats.nodes==100000,"measured analyst statistics retained");
  check(report.model.contains("approximation"),"honest EP approximation label");
  Map<String,Object> stored=report.data();
  for(String key:Arrays.asList("ply","moveNumber","player","rating","ratingSystem","timeControl","move","uci","bestSan","bestUci","evaluationBefore","evaluationAfter","evaluationBest","before","after","best","loss","classification","reason","missedOpportunity","continuation","response","model","uncertain","text","statisticsBefore","statisticsAfter","statisticsBest"))check(stored.containsKey(key),"stored report field "+key);
  check(((Map<?,?>)stored.get("statisticsBefore")).get("knps").equals(200.0),"stored genuine kNPS");
  check(report.uncertain,"shallow or short search reports uncertainty");
  check(DeepAnalysis.ratingSystem("FIDE","").equals("FIDE"),"FIDE explicit provenance");
  check(DeepAnalysis.ratingSystem("","https://lichess.org.evil.test").equals("Unknown"),"no spoofed platform detection");
  check(DeepAnalysis.ratingValue("?").equals("Not provided"),"rating never invented");
  check(DeepAnalysis.ratingValue("1800?").equals("Not provided"),"unreliable rating rejected");
  Fake finder=new Fake(), analyst=new Fake();
  try(DualEngineAnalysis dual=new DualEngineAnalysis(finder,analyst)) {
   dual.classify(game,0,2500,null);
   check(finder.calls.isEmpty(),"Move Finder never receives played-move classification searches");
   check(analyst.calls.size()==3,"the second FULL engine owns all classification comparisons");
  }
  java.util.concurrent.atomic.AtomicBoolean valid=new java.util.concurrent.atomic.AtomicBoolean(true);
  Fake stale=new Fake();stale.onSearch=()->valid.set(false);
  try { new DeepAnalysis(stale,valid::get).analyze(game,0,2500,null);throw new AssertionError("stale pipeline continued"); }
  catch(java.util.concurrent.CancellationException expected) { checks++; }
  check(stale.calls.size()==1,"position invalidation between comparisons stops further engine searches");
  try(java.io.InputStream input=new java.io.FileInputStream("assets/openings-v4.tsv")){OpeningReference.load(input);}
  DeepAnalysis.Report opening=new DeepAnalysis(new Fake()).analyze(game,0,2500,null);
  check(opening.classification.label.equals("Book"),"actual referenced opening move is Book, not default Best");
  check(opening.reason.contains("Recognized opening reference"),"Book includes reference provenance");
  System.out.println("PASS "+checks+" deep pipeline assertions");
 }
}
