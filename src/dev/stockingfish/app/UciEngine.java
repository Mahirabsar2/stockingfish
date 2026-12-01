package dev.stockingfish.app;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/** One independently owned FULL Stockfish process. Search depth is never capped. */
final class UciEngine implements DualEngineAnalysis.Engine {
 static final class Score {final int whiteCp;final String label;Score(int c,String l){whiteCp=c;label=l;}}
 static final class Info {
  final int rank,depth,seldepth;final long nodes,nps,millis;final String move,pv;final Score score;final int[] wdl;
  Info(int r,int d,String p,Score s){this(r,d,-1,-1,-1,-1,p,s,null);}
  Info(int r,int d,int sd,long n,long speed,long ms,String p,Score s,int[] w){rank=r;depth=d;seldepth=sd;nodes=n;nps=speed;millis=ms;pv=p;move=p.split(" ")[0];score=s;wdl=w==null?null:w.clone();}
  double ep(boolean white){return DeepAnalysis.expected(this,white);}
 }
 static final class Result {
  final String fen,move;final Score score,recommendationScore;final int depth;final List<Info> candidates;final AnalysisStyle.Quality quality;final DualEngineAnalysis.Verification verification;
  Result(String f,String m,Score s,int d,List<Info> c,AnalysisStyle.Quality q){this(f,m,s,d,c,q,s,null);}
  Result(String f,String m,Score s,int d,List<Info> c,AnalysisStyle.Quality q,Score rs,DualEngineAnalysis.Verification v){fen=f;move=m;score=s;depth=d;candidates=Collections.unmodifiableList(new ArrayList<>(c));quality=q;recommendationScore=rs;verification=v;}
  Info principal(){return candidates.isEmpty()?null:candidates.get(0);}
 }
 static final class SearchOutput {
  private final int count;private final NavigableMap<Integer,Info[]> iterations=new TreeMap<>();
  SearchOutput(int n){count=n;}
  void add(Info i){if(i==null||i.depth<1||i.rank<1||i.rank>count)return;iterations.computeIfAbsent(i.depth,k->new Info[count])[i.rank-1]=i;while(iterations.size()>16)iterations.pollFirstEntry();}
  Result finish(String fen,String move,String root)throws IOException{ChessPosition p=ChessPosition.fromFen(fen);Set<String> legal=new HashSet<>();for(ChessPosition.Move m:p.legalMoves())legal.add(m.uci());if(!validMove(move)||!legal.contains(move)||root!=null&&!root.equals(move))throw new IOException("Invalid or stale bestmove/root");for(Info[] a:iterations.descendingMap().values()){if(a[0]==null||!a[0].move.equals(move))continue;Set<String> seen=new HashSet<>();boolean complete=true;for(Info i:a)if(i==null||i.score==null||!legal.contains(i.move)||!seen.add(i.move))complete=false;if(complete)return new Result(fen,move,a[0].score,a[0].depth,Arrays.asList(a),AnalysisStyle.Quality.BEST);}throw new IOException("No complete exact-score iteration for bestmove");}
 }
 private final String executable,expectedIdentity;private final int rolePv; private final DualEngineAnalysis.Role role;
 private volatile NativeEnginePipe pipe;private final BlockingQueue<String> lines=new LinkedBlockingQueue<>(8192);private volatile boolean closed,cancelled;private long serial;
 volatile String identity="Not started";int threads=2,hashMb=256,multiPv=1;
 private static final String EOF="\u0000EOF";
 UciEngine(String path){this(path,"Stockfish dev-20261130-39a2bc72");}
 UciEngine(String path,String expected){executable=path;expectedIdentity=expected;rolePv=1;role=null;}
 UciEngine(File dir,DualEngineAnalysis.Role role){executable=new File(dir,"libstockfish.so").getAbsolutePath();expectedIdentity="Stockfish dev-20261130-39a2bc72";rolePv=role==DualEngineAnalysis.Role.FULL_RECOMMENDER?1:3;multiPv=rolePv;this.role=role;}
 public String identity(){return identity;}
 static boolean shouldGuide(boolean whiteToMove,boolean whiteBottom){return whiteToMove==whiteBottom;}
 static String maximumStrengthCommand(){return "setoption name Skill Level value 20\nsetoption name UCI_LimitStrength value false\nsetoption name Ponder value false";}
 static String goCommand(int ms){return "go movetime "+Math.max(50,Math.min(600000,ms));}
 static String goCommand(int ms,String root){return goCommand(ms)+(root==null?"":" searchmoves "+root);}
 synchronized void setMultiPv(int pv){multiPv=Math.max(1,Math.min(3,pv));}
 synchronized void configure(int t,int h,int pv){threads=Math.max(1,Math.min(8,t));hashMb=Math.max(16,Math.min(512,h));multiPv=Math.max(1,Math.min(3,pv));}
 private void start()throws Exception{
  if(closed)throw new IOException("Engine closed");if(pipe!=null&&pipe.alive())return;lines.clear();NativeEnginePipe current=new NativeEnginePipe(executable);pipe=current;long epoch=++serial;
  Thread reader=new Thread(()->{try{String line;while((line=current.readLine())!=null){if(serial!=epoch)break;if(!lines.offer(line)){current.close();break;}}}catch(Exception ignored){}finally{if(serial==epoch)lines.offer(EOF);}},"Stockfish-UCI");reader.setDaemon(true);reader.start();send("uci");long end=deadline(15000);boolean valid=false;for(;;){String line=read(end);if(line.startsWith("id name ")){identity=line.substring(8);valid=identity.startsWith(expectedIdentity)&&!identity.contains("Lite");}if(line.equals("uciok"))break;}if(!valid)throw new IOException("Unexpected FULL engine identity: "+identity);
 }
 public Result search(String fen,int ignoredDepth,int ms,String root)throws Exception{return analyze(fen,ignoredDepth,ms,root);}
 synchronized Result analyze(String fen,int ignoredDepth,int ms)throws Exception{return analyze(fen,ignoredDepth,ms,null);}
 synchronized Result analyze(String fen,int ignoredDepth,int ms,String root)throws Exception{
  ChessPosition p=ChessPosition.fromFen(fen);if(root!=null)p.move(root);cancelled=false;
  try{start();if(cancelled||closed)throw new CancellationException("Cancelled during engine startup");send(maximumStrengthCommand()+"\nsetoption name Threads value "+threads+"\nsetoption name Hash value "+hashMb+"\nsetoption name MultiPV value "+(root!=null?1:multiPv)+"\nsetoption name UCI_ShowWDL value true\nsetoption name UCI_Chess960 value "+p.chess960+"\nisready");until("readyok",deadline(15000));
   int count=root!=null?1:Math.min(multiPv,p.legalMoves().size());send("position fen "+fen+"\n"+goCommand(ms,root));SearchOutput out=new SearchOutput(count);long end=deadline(Math.max(50,Math.min(600000,ms))+7000);for(;;){String line=read(end);if(cancelled||closed)throw new CancellationException("Position changed");if(line.contains("CRITICAL ERROR")||line.contains("ERROR: NNUE"))throw new IOException(line);out.add(parseInfo(line,p.whiteToMove));if(!line.startsWith("bestmove "))continue;String[] t=line.split("\\s+");String move=t.length>1?t[1]:"";if((move.equals("(none)")||move.equals("0000"))&&p.legalMoves().isEmpty())return new Result(fen,"",null,0,Collections.emptyList(),AnalysisStyle.Quality.BEST);return out.finish(fen,move,root);}
  }catch(Exception e){destroy();throw e;}
 }
 public void cancel(){cancelled=true;NativeEnginePipe p=pipe;if(p!=null)try{p.send("stop");}catch(Exception ignored){}}
 private void destroy(){NativeEnginePipe p=pipe;pipe=null;serial++;if(p!=null)p.close();lines.clear();}
 private void send(String s)throws IOException{NativeEnginePipe p=pipe;if(p==null)throw new IOException("Engine not running");p.send(s);}
 private String read(long end)throws Exception{long wait=end-System.nanoTime();if(wait<=0)throw new TimeoutException("Stockfish timed out");String line=lines.poll(wait,TimeUnit.NANOSECONDS);if(line==null)throw new TimeoutException("Stockfish timed out");if(line.equals(EOF))throw new EOFException("Stockfish exited: "+identity);return line;}
 private void until(String marker,long end)throws Exception{while(!read(end).equals(marker)){} }
 private static long deadline(int ms){return System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(ms);}
 static boolean validMove(String s){return s!=null&&s.matches("[a-h][1-8][a-h][1-8][qrbn]?");}
 static Info parseInfo(String line,boolean white){Score s=parseScore(line,white);if(s==null)return null;String[] t=line.trim().split("\\s+");int depth=0,rank=1,sd=-1,pv=-1;long nodes=-1,nps=-1,ms=-1;int[] wdl=null;try{for(int i=1;i<t.length;i++){switch(t[i]){case "depth":depth=Integer.parseInt(t[++i]);break;case "seldepth":sd=Integer.parseInt(t[++i]);break;case "multipv":rank=Integer.parseInt(t[++i]);break;case "nodes":nodes=Long.parseLong(t[++i]);break;case "nps":nps=Long.parseLong(t[++i]);break;case "time":ms=Long.parseLong(t[++i]);break;case "wdl":wdl=new int[]{Integer.parseInt(t[++i]),Integer.parseInt(t[++i]),Integer.parseInt(t[++i])};if(!white){int a=wdl[0];wdl[0]=wdl[2];wdl[2]=a;}if(wdl[0]<0||wdl[1]<0||wdl[2]<0||wdl[0]+wdl[1]+wdl[2]!=1000)wdl=null;break;case "pv":pv=i+1;i=t.length;break;default:break;}}}catch(RuntimeException e){return null;}if(pv<0||pv>=t.length||!validMove(t[pv]))return null;StringBuilder moves=new StringBuilder();for(int i=pv;i<t.length&&validMove(t[i]);i++){if(moves.length()>0)moves.append(' ');moves.append(t[i]);}return new Info(rank,depth,sd,nodes,nps,ms,moves.toString(),s,wdl);}
 static Score parseScore(String line,boolean white){if(line==null||!line.startsWith("info ")||line.contains("lowerbound")||line.contains("upperbound"))return null;String[] t=line.split("\\s+");for(int i=0;i+2<t.length;i++)if(t[i].equals("score"))try{int n=Integer.parseInt(t[i+2])*(white?1:-1);if(t[i+1].equals("cp"))return new Score(n,String.format(Locale.US,"%+.2f",n/100.0));if(t[i+1].equals("mate"))return new Score(n>=0?10000:-10000,"M"+(n>0?"+":"")+n);}catch(NumberFormatException ignored){}return null;}
 public synchronized void close(){closed=true;cancel();destroy();}
}
