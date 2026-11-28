package dev.stockingfish.app;

import java.util.*;

/** Fail-closed temporal tracker. Hidden FEN fields come only from legal replay from a known start. */
final class GameTracker {
    static final class State {
        final boolean confirmed,whiteBottom; final String reason,move; final ChessPosition position;
        State(boolean c, ChessPosition p, boolean w, String r, String m){confirmed=c;position=p;whiteBottom=w;reason=r;move=m;}
    }
    private ChessPosition position;
    private boolean orientation=true;
    private String lastMove="";
    ChessPosition position(){return position;}
    boolean whiteBottom(){return orientation;}
    static String toPlacement(char[] board){
        StringBuilder s=new StringBuilder();
        for(int rank=7;rank>=0;rank--){int empty=0;for(int file=0;file<8;file++){char p=board[rank*8+file];if(p=='.')empty++;else{if(empty>0){s.append(empty);empty=0;}s.append(p);}}if(empty>0)s.append(empty);if(rank>0)s.append('/');}
        return s.toString();
    }
    State observe(char[] canonical, boolean whiteBottom, float minimumConfidence, long time){
        if(minimumConfidence<.7f)return new State(false,position,orientation,"Uncertain square — preserving last valid position","");
        List<Match> matches=reachable(canonical);
        if(matches.size()!=1)return new State(false,position,orientation,position==null?"Start a fresh standard bot game; move history is unknown":"Position mismatch — waiting for legal continuation or new game","");
        Match m=matches.get(0);position=m.p;orientation=whiteBottom;lastMove=m.move;return new State(true,position,orientation,"Confirmed",lastMove);
    }
    State observeBoth(char[] bottomLeft, float confidence, long time){
        char[] rotated=new char[64];for(int i=0;i<64;i++)rotated[63-i]=bottomLeft[i];
        List<Match> a=reachable(bottomLeft),b=reachable(rotated);
        if(a.size()+b.size()!=1)return new State(false,position,orientation,position==null?"History/orientation unknown — open a new standard bot game":"Board uncertain or missed moves — preserving last valid FEN","");
        return observe(a.size()==1?bottomLeft:rotated,a.size()==1,confidence,time);
    }
    private static final class Match {final ChessPosition p;final String move;Match(ChessPosition p,String m){this.p=p;move=m;}}
    private List<Match> reachable(char[] target){
        LinkedHashMap<String,Match> out=new LinkedHashMap<>();if(target==null||target.length!=64)return new ArrayList<>();
        ChessPosition root=position==null?ChessPosition.start():position;
        if(root.sameBoard(target))out.put(root.fen(),new Match(root,""));
        // A newly visible start position is a safe game boundary. Never infer rights from piece locations.
        ChessPosition start=ChessPosition.start();if(start.sameBoard(target))out.put(start.fen(),new Match(start,""));
        matchChildren(root,target,out,2,"");return new ArrayList<>(out.values());
    }
    private void matchChildren(ChessPosition p,char[] target,Map<String,Match> out,int remaining,String path){
        if(remaining==0)return;for(ChessPosition.Move m:p.legalMoves()){
            ChessPosition n=p.apply(m);String moves=path.isEmpty()?m.uci():path+" "+m.uci();
            if(n.sameBoard(target))out.put(n.fen(),new Match(n,moves));
            // With two plies left, reject positions more than 8 changed squares away (castling moves four).
            if(remaining>1){int diff=0;char[] b=n.board();for(int i=0;i<64;i++)if(b[i]!=target[i])diff++;if(diff<=4)matchChildren(n,target,out,remaining-1,moves);}
        }
    }
}
