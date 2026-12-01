package dev.stockingfish.app;
import java.util.*;
import java.util.regex.*;

/** Bounded mainline PGN with legal SAN replay; variations/comments never become played moves. */
final class PgnGame {
 final Map<String,String> tags=new LinkedHashMap<>();
 final List<String> moves=new ArrayList<>();
 final List<ChessPosition> positions=new ArrayList<>();
 String result="*";
 PgnGame(){this(ChessPosition.start());}
 PgnGame(ChessPosition initial){positions.add(initial);tags.put("Event","Local analysis");if(!initial.fen().equals(ChessPosition.START_FEN)){tags.put("SetUp","1");tags.put("FEN",initial.fen());}if(initial.chess960)tags.put("Variant","Chess960");}
 ChessPosition position(int ply){if(ply<0||ply>=positions.size())throw new IllegalArgumentException("Invalid ply");return positions.get(ply);}
 void play(String move){ChessPosition p=position(moves.size());ChessPosition.Move m=p.move(move);moves.add(m.uci());positions.add(p.apply(m));}
 void truncate(int ply){while(moves.size()>ply)moves.remove(moves.size()-1);while(positions.size()>ply+1)positions.remove(positions.size()-1);result="*";}
 static PgnGame parse(String input){
  if(input==null||input.length()>1000000)throw new IllegalArgumentException("PGN limit: 1 MB");
  Map<String,String> tags=new LinkedHashMap<>();Matcher h=Pattern.compile("(?m)^\\s*\\[([A-Za-z0-9_]+)\\s+\"((?:\\\\.|[^\"\\\\])*)\"\\s*\\]\\s*$").matcher(input);
  StringBuffer text=new StringBuffer();while(h.find()){tags.put(h.group(1),h.group(2).replace("\\\"","\"").replace("\\\\","\\"));h.appendReplacement(text,"");}h.appendTail(text);
  PgnGame game=new PgnGame(tags.containsKey("FEN")?ChessPosition.fromFen(tags.get("FEN")):ChessPosition.start());game.tags.putAll(tags);
  StringBuilder main=new StringBuilder();int depth=0;boolean comment=false,line=false;
  for(char c:text.toString().toCharArray()){if(line){if(c=='\n')line=false;continue;}if(comment){if(c=='}')comment=false;continue;}if(c=='{'){comment=true;main.append(' ');continue;}if(c==';'){line=true;continue;}if(c=='('){if(++depth>64)throw new IllegalArgumentException("PGN variation nesting");continue;}if(c==')'){if(depth==0)throw new IllegalArgumentException("Unbalanced PGN variation");depth--;continue;}if(depth==0)main.append(c);}
  if(depth!=0||comment)throw new IllegalArgumentException("Unclosed PGN comment/variation");
  String clean=main.toString().replaceAll("\\$[0-9]+"," ").replaceAll("\\d+\\.(?:\\.\\.)?"," ");
  for(String token:clean.trim().split("\\s+")){if(token.isEmpty()||token.equals("e.p."))continue;if(token.matches("1-0|0-1|1/2-1/2|\\*")){game.result=token;break;}if(game.moves.size()>=2000)throw new IllegalArgumentException("PGN limit: 2000 plies");game.play(token);}
  return game;
 }
 String export(){StringBuilder out=new StringBuilder();for(Map.Entry<String,String> e:tags.entrySet())if(e.getKey().matches("[A-Za-z0-9_]+")&&!e.getKey().equals("Result"))out.append('[').append(e.getKey()).append(" \"").append(e.getValue().replace("\\","\\\\").replace("\"","\\\"").replace('\n',' ')).append("\"]\n");out.append("[Result \"").append(result).append("\"]\n\n");for(int i=0;i<moves.size();i++){ChessPosition p=position(i);if(p.whiteToMove)out.append(p.fullmove).append(". ");else if(i==0)out.append(p.fullmove).append("... ");out.append(p.san(p.move(moves.get(i)))).append(' ');}return out.append(result).append('\n').toString();}
}
