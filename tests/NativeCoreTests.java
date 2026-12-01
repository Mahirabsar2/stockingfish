package dev.stockingfish.app;
import java.util.*;
public final class NativeCoreTests {
 static int checks;static void check(boolean b,String s){checks++;if(!b)throw new AssertionError(s);}
 static ChessPosition.Move find(ChessPosition p,String u){for(ChessPosition.Move m:p.legalMoves())if(m.uci().equals(u))return m;throw new AssertionError("Missing move "+u+" "+p.fen());}
 public static void main(String[] args)throws Exception{
  Set<String> starts=new HashSet<>();
  for(int n=0;n<960;n++){ChessPosition p=ChessPosition.chess960(n);starts.add(p.placement());char[] b=p.board();int k=-1,l=-1,r=-1;for(int f=0;f<8;f++){if(b[f]=='K')k=f;if(b[f]=='R'){if(l<0)l=f;else r=f;}}check(l<k&&k<r,"king between rooks");check(p.legalMoves().size()>=18,"960 legal start");check(ChessPosition.fromFen(p.fen()).fen().equals(p.fen()),"960 rights roundtrip");}
  check(starts.size()==960,"all 960 unique");
  ChessPosition p=ChessPosition.fromFen("4k3/8/8/8/8/8/8/R1K4R w HA - 0 1");
  ChessPosition q=p.apply(find(p,"c1a1"));check(q.board()[2]=='K'&&q.board()[3]=='R'&&q.board()[0]=='.',"stationary king castle");
  q=p.apply(find(p,"c1h1"));check(q.board()[6]=='K'&&q.board()[5]=='R',"960 kingside");
  p=ChessPosition.fromFen("4k3/8/8/8/8/8/8/5KR1 w G - 0 1");q=p.apply(find(p,"f1g1"));check(q.board()[6]=='K'&&q.board()[5]=='R',"king rook swap");
  p=ChessPosition.start();check(p.san(find(p,"e2e4")).equals("e4"),"SAN pawn");
  PgnGame game=PgnGame.parse("[Event \"Test\"]\n1. e4 {hi} e5 2. Nf3 (2. Bc4) Nc6 *");
  check(game.moves.size()==4,"PGN mainline");check(PgnGame.parse(game.export()).position(4).fen().equals(game.position(4).fen()),"PGN roundtrip");
  for(double[] v:new double[][]{{0,0},{.02,1},{.05,2},{.10,3},{.20,4},{1,5}}){String[] labels={"Best","Excellent","Good","Inaccuracy","Mistake","Blunder"};check(DeepAnalysis.ordinary(v[0]).label.equals(labels[(int)v[1]]),"EP threshold "+v[0]);}
  check(Math.abs(DeepAnalysis.expected(0)-.5)<1e-12,"EP neutral");check(DeepAnalysis.expected(200)>.5,"EP positive");
  UciEngine.Info i=UciEngine.parseInfo("info depth 42 seldepth 57 score cp 35 wdl 350 600 50 nodes 900000 nps 450000 time 2000 multipv 1 pv e2e4 e7e5",true);
  check(i.depth==42&&i.seldepth==57&&i.nodes==900000&&i.nps==450000&&i.millis==2000,"real stats");check(Math.abs(i.ep(true)-.65)<1e-9,"WDL expected points");
  UciEngine.SearchOutput out=new UciEngine.SearchOutput(1);out.add(i);check(out.finish(ChessPosition.START_FEN,"e2e4",null).depth==42,"no artificial depth ceiling");
  check(!UciEngine.goCommand(900,null).contains("depth"),"time only search");
  check(UciEngine.shouldGuide(true,true)&&!UciEngine.shouldGuide(true,false)&&!UciEngine.shouldGuide(false,true),"user only guide");
  System.out.println("PASS "+checks+" native core assertions");
 }
}
