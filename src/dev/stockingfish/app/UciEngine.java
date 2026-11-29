package dev.stockingfish.app;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.*;

/** One persistent subprocess; a reader thread + bounded polls make timeouts real even when the engine is silent. */
final class UciEngine implements AutoCloseable {
    static final class Score {final int whiteCp;final String label;Score(int c,String l){whiteCp=c;label=l;}}
    static final class Result {final String fen,move;final Score score;Result(String f,String m,Score s){fen=f;move=m;score=s;}}
    private final String executable;
    private Process process;private BufferedWriter writer;private Thread reader;
    private final BlockingQueue<String> lines=new LinkedBlockingQueue<>(8192);
    private volatile boolean cancelled, closed;
    private static final String EOF="\u0000EOF";
    String identity="Not started";
    UciEngine(String path){executable=path;}
    private void start() throws Exception {
        if(closed)throw new IOException("Engine closed");
        if(process!=null&&process.isAlive())return;
        lines.clear();process=new ProcessBuilder(executable).redirectErrorStream(true).start();
        writer=new BufferedWriter(new OutputStreamWriter(process.getOutputStream(),StandardCharsets.UTF_8));
        final Process p=process;
        reader=new Thread(()->{try(BufferedReader in=new BufferedReader(new InputStreamReader(p.getInputStream(),StandardCharsets.UTF_8))){String line;while((line=in.readLine())!=null){if(!lines.offer(line)){p.destroy();break;}}}catch(IOException ignored){}finally{lines.offer(EOF);}},"SF19-UCI-reader");reader.setDaemon(true);reader.start();
        send("uci");long deadline=deadline(10000);boolean verified=false;
        for(;;){String line=read(deadline);if(line.startsWith("id name ")){identity=line.substring(8);verified=identity.equals("Stockfish 19")||identity.startsWith("Stockfish 19 ");}if(line.equals("uciok"))break;}
        if(!verified)throw new IOException("Expected official Stockfish 19; got "+identity);
        send("setoption name Threads value 1\nsetoption name Hash value 16\nsetoption name MultiPV value 1\nsetoption name UCI_Chess960 value false\nisready");
        until("readyok",deadline(10000));
    }
    synchronized Result analyze(String fen,int depth,int millis) throws Exception { return analyze(fen,depth,millis,0); }
    synchronized Result analyze(String fen,int depth,int millis,int elo) throws Exception {
        ChessPosition pos=ChessPosition.fromFen(fen);
        try {
            start();cancelled=false;
            // Drain the previous search before issuing a new position.
            int strength=UiState.elo(elo);
            send("setoption name Skill Level value 20\nsetoption name UCI_LimitStrength value "+(strength>0));
            if(strength>0)send("setoption name UCI_Elo value "+strength);
            send("isready");until("readyok",deadline(3000));
            send("position fen "+fen+"\ngo depth "+Math.max(4,Math.min(20,depth))+" movetime "+UiState.thinkMillis(millis));
            Score score=null;long end=deadline(UiState.thinkMillis(millis)+4000);
            for(;;){String line=read(end);if(line.contains("CRITICAL ERROR")||line.contains("ERROR: NNUE"))throw new IOException(line);
                Score s=parseScore(line,pos.whiteToMove);if(s!=null)score=s;
                if(line.startsWith("bestmove ")){if(cancelled)throw new CancellationException("Position changed");String[] tok=line.split("\\s+");String move=tok.length>1?tok[1]:"";
                    if(move.equals("(none)")||move.equals("0000")){if(!pos.legalMoves().isEmpty())throw new IOException("Engine returned no move for a non-terminal position");return new Result(fen,"",score);}
                    boolean legal=false;for(ChessPosition.Move m:pos.legalMoves())if(m.uci().equals(move))legal=true;
                    if(!validMove(move)||!legal||score==null)throw new IOException("Invalid/unevaluated engine response");return new Result(fen,move,score);
                }
            }
        }catch(CancellationException e){throw e;}catch(Exception e){destroy();throw e;}
    }
    void cancel(){cancelled=true;try{send("stop");}catch(Exception ignored){}}
    private synchronized void destroy(){if(process!=null){process.destroy();if(process.isAlive())process.destroyForcibly();}process=null;writer=null;lines.clear();}
    private void send(String cmd)throws IOException {BufferedWriter out=writer;if(out==null)throw new IOException("Engine not running");synchronized(out){out.write(cmd);out.write('\n');out.flush();}}
    private String read(long end)throws Exception {long wait=end-System.nanoTime();if(wait<=0)throw new TimeoutException("Stockfish response timed out");String s=lines.poll(wait,TimeUnit.NANOSECONDS);if(s==null)throw new TimeoutException("Stockfish response timed out");if(s.equals(EOF))throw new EOFException("Stockfish exited: "+identity);return s;}
    private void until(String marker,long end)throws Exception {while(!read(end).equals(marker)){} }
    private static long deadline(int ms){return System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(ms);}
    static boolean validMove(String s){return s!=null&&s.matches("[a-h][1-8][a-h][1-8][qrbn]?");}
    static Score parseScore(String line,boolean white){if(!line.startsWith("info ")||line.contains("lowerbound")||line.contains("upperbound"))return null;String[] t=line.split("\\s+");for(int i=0;i+2<t.length;i++)if(t[i].equals("score")){try{int n=Integer.parseInt(t[i+2])*(white?1:-1);if(t[i+1].equals("cp"))return new Score(n,String.format(Locale.US,"%+.2f",n/100.0));if(t[i+1].equals("mate"))return new Score(n>=0?10000:-10000,"M"+(n>0?"+":"")+n);}catch(NumberFormatException ignored){}}return null;}
    @Override public void close(){closed=true;cancel();destroy();}
}
