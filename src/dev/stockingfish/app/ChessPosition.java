package dev.stockingfish.app;

import java.util.ArrayList;
import java.util.List;

/** Small standard-chess rules engine for exact move replay, never a vision classifier. Squares are a1=0..h8=63. */
final class ChessPosition {
    static final String START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private final char[] board;
    final boolean whiteToMove;
    final int rights, ep, halfmove, fullmove;
    private ChessPosition(char[] b, boolean w, int c, int e, int h, int f) { board=b.clone(); whiteToMove=w; rights=c; ep=e; halfmove=h; fullmove=f; }
    static ChessPosition start() { return fromFen(START_FEN); }
    char[] board() { return board.clone(); }
    String placement() {
        StringBuilder s=new StringBuilder();
        for(int r=7;r>=0;r--){ int empty=0; for(int f=0;f<8;f++){char p=board[r*8+f]; if(p=='.') empty++; else {if(empty>0){s.append(empty);empty=0;} s.append(p);}} if(empty>0)s.append(empty); if(r>0)s.append('/'); }
        return s.toString();
    }
    String fen() { return fullFen(); }
    String fullFen() { String cr=(rights&1)!=0?"K":"";cr+=(rights&2)!=0?"Q":"";cr+=(rights&4)!=0?"k":"";cr+=(rights&8)!=0?"q":"";return placement()+" "+(whiteToMove?"w":"b")+" "+(cr.isEmpty()?"-":cr)+" "+(ep<0?"-":square(ep))+" "+halfmove+" "+fullmove; }
    static ChessPosition fromFen(String fen) {
        if(fen==null) throw new IllegalArgumentException("FEN is empty"); String[] a=fen.trim().split("\\s+"); if(a.length!=6||!(a[1].equals("w")||a[1].equals("b")))throw new IllegalArgumentException("FEN must have six fields");
        String[] ranks=a[0].split("/",-1); if(ranks.length!=8)throw new IllegalArgumentException("FEN needs 8 ranks"); char[] b=new char[64]; java.util.Arrays.fill(b,'.'); int wk=0,bk=0,wp=0,bp=0;
        for(int ri=0;ri<8;ri++){int f=0;for(char ch:ranks[ri].toCharArray()){if(ch>='1'&&ch<='8')f+=ch-'0';else if("pnbrqkPNBRQK".indexOf(ch)>=0){if(f>=8)throw new IllegalArgumentException("rank overflow");int sq=(7-ri)*8+f++;b[sq]=ch;if(ch=='K')wk++;if(ch=='k')bk++;if(ch=='P')wp++;if(ch=='p')bp++;if(Character.toLowerCase(ch)=='p'&&((sq>>3)==7||(sq>>3)==0))throw new IllegalArgumentException("pawn on promotion rank");}else throw new IllegalArgumentException("bad piece");}if(f!=8)throw new IllegalArgumentException("rank width");}
        if(wk!=1||bk!=1||wp>8||bp>8)throw new IllegalArgumentException("invalid king or pawn count"); int rights=0;if(!a[2].equals("-"))for(char c:a[2].toCharArray()){int bit=c=='K'?1:c=='Q'?2:c=='k'?4:c=='q'?8:0;if(bit==0||(rights&bit)!=0)throw new IllegalArgumentException("invalid castling field");rights|=bit;}
        int ep=-1;if(!a[3].equals("-")){ep=parseSquare(a[3]);if(ep<0||((ep>>3)!=(a[1].equals("w")?5:2))||b[ep]!='.')throw new IllegalArgumentException("invalid en passant square");int behind=ep+(a[1].equals("w")?-8:8);if(behind<0||behind>=64||Character.toLowerCase(b[behind])!='p'||Character.isUpperCase(b[behind])==a[1].equals("w"))throw new IllegalArgumentException("en passant pawn missing");}
        int hm, fm;try{hm=Integer.parseInt(a[4]);fm=Integer.parseInt(a[5]);}catch(NumberFormatException e){throw new IllegalArgumentException("invalid clocks");}if(hm<0||fm<1)throw new IllegalArgumentException("invalid clocks");
        if(((rights&1)!=0&&(b[4]!='K'||b[7]!='R'))||((rights&2)!=0&&(b[4]!='K'||b[0]!='R'))||((rights&4)!=0&&(b[60]!='k'||b[63]!='r'))||((rights&8)!=0&&(b[60]!='k'||b[56]!='r')))throw new IllegalArgumentException("castling right without king/rook");
        ChessPosition p=new ChessPosition(b,a[1].equals("w"),rights,ep,hm,fm); if(p.inCheck(!p.whiteToMove))throw new IllegalArgumentException("side not to move is in check");return p;
    }
    static int parseSquare(String s){if(s==null||s.length()!=2||s.charAt(0)<'a'||s.charAt(0)>'h'||s.charAt(1)<'1'||s.charAt(1)>'8')return -1;return (s.charAt(1)-'1')*8+s.charAt(0)-'a';}
    static String square(int s){return ""+(char)('a'+(s&7))+(char)('1'+(s>>3));}
    static final class Move {final int from,to;final char promotion;final boolean ep,castle; Move(int f,int t,char p,boolean e,boolean c){from=f;to=t;promotion=p;ep=e;castle=c;} String uci(){return square(from)+square(to)+(promotion==0?"":String.valueOf(promotion));}}
    List<Move> legalMoves(){List<Move> out=new ArrayList<>();for(int from=0;from<64;from++){char p=board[from];if(p=='.'||Character.isUpperCase(p)!=whiteToMove)continue; pseudo(from,p,out);}List<Move> safe=new ArrayList<>();for(Move m:out){ChessPosition n=apply(m);if(!n.inCheck(whiteToMove))safe.add(m);}return safe;}
    private void add(int f,int t,List<Move> out){if(t<0||t>=64||f==t)return;char q=board[t],p=board[f];if(q!='.'&&(Character.isUpperCase(q)==Character.isUpperCase(p)||Character.toLowerCase(q)=='k'))return;boolean pawn=Character.toLowerCase(p)=='p';if(pawn&&((p=='P'&&(t>>3)==7)||(p=='p'&&(t>>3)==0))){for(char c:new char[]{'q','r','b','n'})out.add(new Move(f,t,c,false,false));}else out.add(new Move(f,t,(char)0,pawn&&t==ep&&q=='.'&&(f&7)!=(t&7),Character.toLowerCase(p)=='k'&&Math.abs((f&7)-(t&7))==2));}
    private void pseudo(int s,char p,List<Move> out){int f=s&7,r=s>>3,sign=Character.isUpperCase(p)?1:-1;char kind=Character.toLowerCase(p);
        if(kind=='p'){int one=s+8*sign;if(one>=0&&one<64&&board[one]=='.'){add(s,one,out);int two=s+16*sign;if((r==(sign>0?1:6))&&board[two]=='.')add(s,two,out);}for(int df:new int[]{-1,1}){int nf=f+df,t=s+8*sign+df;if(nf>=0&&nf<8&&t>=0&&t<64&&(board[t]!='.'||t==ep))add(s,t,out);}return;}
        if(kind=='n'||kind=='k'){int[][] d=kind=='n'?new int[][]{{1,2},{2,1},{-1,2},{-2,1},{1,-2},{2,-1},{-1,-2},{-2,-1}}:new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};for(int[] v:d){int x=f+v[0],y=r+v[1];if(x>=0&&x<8&&y>=0&&y<8)add(s,y*8+x,out);}if(kind=='k')castle(s,p,out);return;}
        int[][] dirs=kind=='b'?new int[][]{{1,1},{1,-1},{-1,1},{-1,-1}}:kind=='r'?new int[][]{{1,0},{-1,0},{0,1},{0,-1}}:new int[][]{{1,1},{1,-1},{-1,1},{-1,-1},{1,0},{-1,0},{0,1},{0,-1}};for(int[] v:dirs){int x=f+v[0],y=r+v[1];while(x>=0&&x<8&&y>=0&&y<8){int t=y*8+x;if(board[t]=='.'){add(s,t,out);}else{add(s,t,out);break;}x+=v[0];y+=v[1];}}
    }
    private void castle(int s,char p,List<Move> o){boolean w=p=='K';int home=w?4:60;if(s!=home||inCheck(w))return;int k=w?1:4,q=w?2:8,rook=w?'R':'r';boolean enemy=!w;if((rights&k)!=0&&board[home+3]==rook&&board[home+1]=='.'&&board[home+2]=='.'&&!attacked(home+1,enemy)&&!attacked(home+2,enemy))o.add(new Move(home,home+2,(char)0,false,true));if((rights&q)!=0&&board[home-4]==rook&&board[home-1]=='.'&&board[home-2]=='.'&&board[home-3]=='.'&&!attacked(home-1,enemy)&&!attacked(home-2,enemy))o.add(new Move(home,home-2,(char)0,false,true));}
    ChessPosition apply(Move m){char[] b=board.clone();char p=b[m.from];boolean capture=b[m.to]!='.'||m.ep;b[m.from]='.';if(m.ep)b[m.to+(Character.isUpperCase(p)?-8:8)]='.';b[m.to]=m.promotion==0?p:(Character.isUpperCase(p)?Character.toUpperCase(m.promotion):m.promotion);if(m.castle){if(m.to>m.from){b[m.from+1]=b[m.from+3];b[m.from+3]='.';}else{b[m.from-1]=b[m.from-4];b[m.from-4]='.';}}
        int cr=rights;if(p=='K')cr&=~3;if(p=='k')cr&=~12;if(m.from==0||m.to==0)cr&=~2;if(m.from==7||m.to==7)cr&=~1;if(m.from==56||m.to==56)cr&=~8;if(m.from==63||m.to==63)cr&=~4;int nextEp=Character.toLowerCase(p)=='p'&&Math.abs(m.to-m.from)==16?(m.from+m.to)/2:-1;return new ChessPosition(b,!whiteToMove,cr,nextEp,Character.toLowerCase(p)=='p'||capture?0:halfmove+1,fullmove+(whiteToMove?0:1));}
    private boolean inCheck(boolean white){int king=-1;char k=white?'K':'k';for(int i=0;i<64;i++)if(board[i]==k){king=i;break;}return king<0||attacked(king,!white);}
    private boolean attacked(int sq,boolean byWhite){int x=sq&7,y=sq>>3;int py=y+(byWhite?-1:1);for(int dx:new int[]{-1,1})if(x+dx>=0&&x+dx<8&&py>=0&&py<8&&board[py*8+x+dx]==(byWhite?'P':'p'))return true;int[][] nd={{1,2},{2,1},{-1,2},{-2,1},{1,-2},{2,-1},{-1,-2},{-2,-1}};for(int[] d:nd){int a=x+d[0],b=y+d[1];if(a>=0&&a<8&&b>=0&&b<8&&board[b*8+a]==(byWhite?'N':'n'))return true;}int[][] dirs={{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};for(int i=0;i<8;i++){int a=x+dirs[i][0],b=y+dirs[i][1],dist=1;while(a>=0&&a<8&&b>=0&&b<8){char p=board[b*8+a];if(p!='.'){if(Character.isUpperCase(p)==byWhite){char z=Character.toLowerCase(p);if(z=='q'||dist==1&&z=='k'||(i<4&&z=='r')||(i>=4&&z=='b'))return true;}break;}a+=dirs[i][0];b+=dirs[i][1];dist++;}}return false;}
    boolean sameBoard(char[] candidate){return candidate!=null&&java.util.Arrays.equals(board,candidate);}
}
