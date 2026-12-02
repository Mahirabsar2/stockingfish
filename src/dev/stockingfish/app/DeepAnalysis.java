package dev.stockingfish.app;

import java.net.URI;
import java.util.*;
import java.util.concurrent.CancellationException;

/** The deep analyst owns searching, mover normalization, EP comparison and classification. */
final class DeepAnalysis {
    static final class Grade {
        final String label; final AnalysisStyle.Quality color;
        Grade(String label, AnalysisStyle.Quality color) { this.label=label; this.color=color; }
    }
    static final Grade BEST=grade(AnalysisStyle.Quality.BEST), EXCELLENT=grade(AnalysisStyle.Quality.EXCELLENT),
            GOOD=grade(AnalysisStyle.Quality.GOOD), INACCURACY=grade(AnalysisStyle.Quality.INACCURACY),
            MISTAKE=grade(AnalysisStyle.Quality.MISTAKE), BLUNDER=grade(AnalysisStyle.Quality.BLUNDER);
    private static Grade grade(AnalysisStyle.Quality q) { return new Grade(q.label,q); }
    /** Shared boundaries belong to the less severe interval; only exact zero is Best. */
    static Grade ordinary(double loss) {
        if(!Double.isFinite(loss)||loss<0) throw new IllegalArgumentException("Invalid EP loss");
        if(loss==0)return BEST; if(loss<=.02)return EXCELLENT; if(loss<=.05)return GOOD;
        if(loss<=.10)return INACCURACY; if(loss<=.20)return MISTAKE; return BLUNDER;
    }
    static double expected(int cp) { if(cp>=10000)return 1; if(cp<=-10000)return 0; return 1/(1+Math.exp(-cp/120.0)); }
    static double expected(UciEngine.Info i,boolean white) {
        if(i==null||i.score==null)return Double.NaN;
        if(i.wdl!=null)return ((white?i.wdl[0]:i.wdl[2])+.5*i.wdl[1])/1000.0;
        return expected(i.score.whiteCp*(white?1:-1));
    }
    static String ratingValue(String value) {
        if(value!=null&&value.matches("[1-9][0-9]{1,3}")) { int n=Integer.parseInt(value); if(n<=4000)return value; }
        return "Not provided";
    }
    static String ratingSystem(String explicit,String site) {
        if(explicit!=null)for(String s:new String[]{"Chess.com","FIDE","Lichess","Other"})if(s.equalsIgnoreCase(explicit.trim()))return s;
        try { String host=new URI(site==null?"":site).getHost();
            if(host!=null) {host=host.toLowerCase(Locale.ROOT);if(host.equals("lichess.org")||host.endsWith(".lichess.org"))return "Lichess";
                if(host.equals("chess.com")||host.endsWith(".chess.com"))return "Chess.com";}
        } catch(Exception ignored) { }
        return "Unknown";
    }
    /** Explicit, uncalibrated rating-aware approximation. Platforms are not converted to one another. */
    static double ratingAdjusted(double ep,String rating,String system) {
        if(rating.equals("Not provided")||system.equals("Unknown")||system.equals("Other"))return ep;
        if(ep<=0||ep>=1)return ep;
        double reference=system.equals("Lichess")?2000:system.equals("Chess.com")?1800:2000;
        double slope=Math.max(.65,Math.min(1.35,Integer.parseInt(rating)/reference));
        return 1/(1+Math.exp(-Math.log(ep/(1-ep))*slope));
    }
    static final class Report {
        final int ply,moveNumber; final String player,rating,ratingSystem,timeControl,playedSan,playedUci,bestSan,bestUci;
        final String beforeScore,afterScore,bestScore,reason,missed,continuation,response,model;
        final double epBefore,epAfter,epBest,loss; final Grade classification; final UciEngine.Info stats,afterStats,bestStats;
        final boolean uncertain;
        Report(int ply,ChessPosition position,String played,String best,String rating,String system,String timeControl,
               UciEngine.Result before,UciEngine.Result after,UciEngine.Result bestAfter,Grade classification,String reason,String missed,boolean uncertain) {
            this.ply=ply;moveNumber=position.fullmove;player=position.whiteToMove?"White":"Black";
            this.rating=rating;ratingSystem=system;this.timeControl=timeControl;playedUci=played;bestUci=best;
            playedSan=position.san(position.move(played));bestSan=position.san(position.move(best));
            boolean white=position.whiteToMove;stats=before.principal();afterStats=after.principal();bestStats=bestAfter.principal();
            epBefore=ratingAdjusted(outcome(before,white),rating,system);epAfter=ratingAdjusted(outcome(after,white),rating,system);
            epBest=ratingAdjusted(outcome(bestAfter,white),rating,system);loss=Math.max(0,epBefore-epAfter);
            beforeScore=label(before,white);afterScore=label(after,white);bestScore=label(bestAfter,white);
            this.classification=classification;this.reason=reason;this.missed=missed;this.uncertain=uncertain;
            continuation=stats==null?"Unavailable":stats.pv;response=after.move.isEmpty()?"None (terminal position)":after.move;
            model=rating.equals("Not provided")||system.equals("Unknown")||system.equals("Other")
                    ?"Stockfish WDL EP; fallback logistic approximation; no exact Chess.com parity"
                    :"Rating-aware EP approximation (uncalibrated "+system+" scale); no exact Chess.com parity";
        }
        /** Complete, versionable local report; all measurements come from the owned searches. */
        Map<String,Object> data() {
            Map<String,Object> row=new LinkedHashMap<>();
            row.put("ply",ply);row.put("moveNumber",moveNumber);row.put("player",player);
            row.put("rating",rating);row.put("ratingSystem",ratingSystem);row.put("timeControl",timeControl);
            row.put("move",playedSan);row.put("uci",playedUci);row.put("bestSan",bestSan);row.put("bestUci",bestUci);
            row.put("evaluationBefore",beforeScore);row.put("evaluationAfter",afterScore);row.put("evaluationBest",bestScore);
            row.put("before",epBefore);row.put("after",epAfter);row.put("best",epBest);row.put("loss",loss);
            row.put("classification",classification.label);row.put("reason",reason);row.put("missedOpportunity",missed);
            row.put("continuation",continuation);row.put("response",response);row.put("model",model);row.put("uncertain",uncertain);
            row.put("statisticsBefore",statisticsData(stats));row.put("statisticsAfter",statisticsData(afterStats));row.put("statisticsBest",statisticsData(bestStats));
            row.put("text",text());return row;
        }
        private static Map<String,Object> statisticsData(UciEngine.Info info) {
            Map<String,Object> data=new LinkedHashMap<>();
            data.put("depth",info==null?null:info.depth);data.put("seldepth",info==null||info.seldepth<0?null:info.seldepth);
            data.put("nodes",info==null||info.nodes<0?null:info.nodes);data.put("nps",info==null||info.nps<0?null:info.nps);
            data.put("knps",info==null||info.nps<0?null:info.nps/1000.0);
            data.put("thinkingTimeMs",info==null||info.millis<0?null:info.millis);data.put("pv",info==null?null:info.pv);return data;
        }
        String text() {
            return "Move number: "+moveNumber+"\nPlayer: "+player+"\nPlayer rating: "+rating+"\nRating system: "+ratingSystem
                    +"\nTime control: "+timeControl+"\nPlayed move: "+playedSan+" ("+playedUci+")\nEngine's best move: "+bestSan+" ("+bestUci+")"
                    +"\nEvaluation before: "+beforeScore+"\nEvaluation after: "+afterScore+"\nEvaluation after best: "+bestScore
                    +String.format(Locale.US,"\nExpected Points before: %.4f\nExpected Points after: %.4f\nExpected Points after best move: %.4f\nExpected Points lost: %.4f",epBefore,epAfter,epBest,loss)
                    +"\nClassification: "+classification.label+"\nReason: "+reason+"\nMissed opportunity: "+missed
                    +"\nBest continuation (UCI): "+continuation+"\nOpponent's best response (UCI): "+response
                    +"\n"+model+"\n"+(uncertain?"Uncertain: short or inconsistent search; increase analysis time.":"Engine comparison completed; special tactical labels remain conservative.")
                    +"\nBefore: "+statistics(stats)+"\nAfter: "+statistics(afterStats)+"\nBest outcome: "+statistics(bestStats);
        }
    }
    private final DualEngineAnalysis.Engine engine;
    private final java.util.function.BooleanSupplier current;
    DeepAnalysis(DualEngineAnalysis.Engine engine) { this(engine,()->true); }
    DeepAnalysis(DualEngineAnalysis.Engine engine,java.util.function.BooleanSupplier current) {
        this.engine=Objects.requireNonNull(engine);this.current=Objects.requireNonNull(current);
    }
    private void checkCurrent() {
        if(Thread.currentThread().isInterrupted()||!current.getAsBoolean())throw new CancellationException("Position changed during deep comparison");
    }
    Report analyze(PgnGame game,int ply,int millis,Report previous)throws Exception {
        if(ply<0||ply>=game.moves.size())throw new IllegalArgumentException("No played move at ply");
        ChessPosition p=game.position(ply);String played=game.moves.get(ply);
        checkCurrent();
        if(engine instanceof UciEngine)((UciEngine)engine).setMultiPv(3);
        UciEngine.Result before=search(p,millis);
        if(engine instanceof UciEngine)((UciEngine)engine).setMultiPv(1);
        UciEngine.Result after=search(p.apply(p.move(played)),millis);
        UciEngine.Result bestAfter=played.equals(before.move)?after:search(p.apply(p.move(before.move)),millis);
        // The same outcome can be reused only when the legal played and best move are identical.
        String rating=ratingValue(game.tags.get(p.whiteToMove?"WhiteElo":"BlackElo"));
        String system=ratingSystem(game.tags.getOrDefault(p.whiteToMove?"WhiteRatingSystem":"BlackRatingSystem",game.tags.get("RatingSystem")),game.tags.get("Site"));
        double x=ratingAdjusted(outcome(before,p.whiteToMove),rating,system),y=ratingAdjusted(outcome(after,p.whiteToMove),rating,system);
        double z=ratingAdjusted(outcome(bestAfter,p.whiteToMove),rating,system),loss=Math.max(0,x-y);
        Grade g=ordinary(loss);boolean unstable=millis<2000||before.depth<14||Math.abs(x-z)>.08;
        String reason="EP loss "+String.format(Locale.US,"%.4f",loss)+" from the mover's perspective; deterministic (lower, upper] intervals.";
        String opening=OpeningReference.lookup(p,played);
        if(opening!=null) {g=grade(AnalysisStyle.Quality.BOOK);reason="Recognized opening reference: "+opening+". Evaluation comparison retained.";}
        else if(!unstable&&loss<=.02&&x<.95&&y>=.45&&soundSacrifice(p,played,after)) {
            g=grade(AnalysisStyle.Quality.BRILLIANT);reason="Near-best move offers a meaningful non-pawn sacrifice; the analyst's strongest response and continuation retain a viable position.";
        } else if(!unstable&&played.equals(before.move)&&loss<=.02&&onlyResource(before,p.whiteToMove,x)) {
            g=grade(AnalysisStyle.Quality.GREAT);reason="Only analyzed resource preserving at least equality; other MultiPV alternatives lose at least 0.20 EP.";
        } else if(previous!=null&&previous.loss>=.10&&x>=.75&&z>=.75&&y<=.55&&loss>=.10) {
            g=grade(AnalysisStyle.Quality.MISS);reason="After the opponent's significant error, a winning opportunity was available but the played move returned to equality or worse.";
        }
        return new Report(ply,p,played,before.move,rating,system,game.tags.getOrDefault("TimeControl","Unavailable"),before,after,bestAfter,g,reason,
                loss>.02?"Play "+p.san(p.move(before.move))+"; continuation: "+(before.principal()==null?"Unavailable":before.principal().pv):"No significant missed opportunity established",unstable);
    }
    private UciEngine.Result search(ChessPosition p,int millis)throws Exception {
        checkCurrent();
        UciEngine.Result r=engine.search(p.fen(),0,millis,null);
        checkCurrent();
        if(r==null||!p.fen().equals(r.fen))throw new IllegalStateException("Stale analyst result");
        if(!r.move.isEmpty())p.move(r.move);
        return r;
    }
    private static boolean onlyResource(UciEngine.Result r,boolean white,double x) {
        if(x<.45||r.candidates.size()<2)return false;
        for(int n=1;n<r.candidates.size();n++)if(expected(r.candidates.get(n),white)>.25)return false;
        return true;
    }
    private static boolean soundSacrifice(ChessPosition p,String move,UciEngine.Result after) {
        ChessPosition.Move played=p.move(move);char piece=p.board()[played.from];
        if("NBRQnbrq".indexOf(piece)<0||after.move.isEmpty()||after.principal()==null)return false;
        ChessPosition q=p.apply(played);ChessPosition.Move reply=q.move(after.move);
        if(reply.to!=played.to||value(q.board()[reply.to])-value(p.board()[played.to])<2)return false;
        // Require the offered piece to disappear in the strongest response, not just a material drop in a speculative PV.
        return q.apply(reply).board()[played.to]!=(p.whiteToMove?Character.toUpperCase(piece):Character.toLowerCase(piece));
    }
    private static int value(char c) {switch(Character.toLowerCase(c)){case 'p':return 1;case 'n':case 'b':return 3;case 'r':return 5;case 'q':return 9;default:return 0;}}
    static double outcome(UciEngine.Result r,boolean white) {
        if(r.score!=null)return r.principal()!=null?expected(r.principal(),white):expected(r.score.whiteCp*(white?1:-1));
        ChessPosition p=ChessPosition.fromFen(r.fen);
        return p.inCheck(p.whiteToMove)?(p.whiteToMove==white?0:1):.5;
    }
    static String label(UciEngine.Result r,boolean white) {
        if(r.score==null)return ChessPosition.fromFen(r.fen).inCheck(ChessPosition.fromFen(r.fen).whiteToMove)?"Checkmate":"Draw";
        if(r.score.label.startsWith("M")) {int n=Integer.parseInt(r.score.label.substring(1))*(white?1:-1);return "Mate "+(n>0?"+":"")+n;}
        return String.format(Locale.US,"%+.2f",r.score.whiteCp*(white?1:-1)/100.0);
    }
    static String statistics(UciEngine.Info i) {
        if(i==null)return "Depth / seldepth / nodes / NPS / kNPS / time: Unavailable";
        return "Depth "+i.depth+" · seldepth "+number(i.seldepth)+" · nodes "+number(i.nodes)+" · NPS "+number(i.nps)
                +" · kNPS "+(i.nps<0?"Unavailable":String.format(Locale.US,"%.3f",i.nps/1000.0))+" · time "+number(i.millis)+" ms";
    }
    private static String number(long n){return n<0?"Unavailable":Long.toString(n);}
    // Compatibility shape for earlier focused EP tests; production classification uses analyze above.
    static final class MoveReport {final double before,after,afterBest,loss;final Grade grade;MoveReport(double x,double y,double z,Grade g){before=x;after=y;afterBest=z;loss=Math.max(0,x-y);grade=g;}}
    static MoveReport compare(String played,String best,String response,UciEngine.Info before,UciEngine.Info after,UciEngine.Info bestAfter,boolean white,String opening,boolean brilliant,boolean great,boolean missed){double x=expected(before,white),y=expected(after,white),z=expected(bestAfter,white);return new MoveReport(x,y,z,ordinary(Math.max(0,x-y)));}
}
