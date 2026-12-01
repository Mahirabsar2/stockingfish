package dev.stockingfish.app;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
/** Rebuild the offline position/move ECO index from its pinned CC0 TSV sources. */
public final class OpeningCompiler {
 public static void main(String[] args)throws Exception {
  Map<String,String> entries=new TreeMap<>();int lines=0;
  for(String file:new String[]{"a","b","c","d","e"}) {
   for(String row:Files.readAllLines(Paths.get(args[0],file+".tsv"),StandardCharsets.UTF_8)) {
    if(row.startsWith("eco\t"))continue;String[] fields=row.split("\t",3);if(fields.length!=3)continue;
    PgnGame game=PgnGame.parse(fields[2]);lines++;
    for(int ply=0;ply<game.moves.size();ply++)entries.putIfAbsent(OpeningReference.key(game.position(ply),game.moves.get(ply)),fields[0]+" · "+fields[1]);
   }
  }
  StringBuilder out=new StringBuilder();for(Map.Entry<String,String> entry:entries.entrySet())out.append(entry.getKey()).append('\t').append(entry.getValue()).append('\n');
  Files.write(Paths.get(args[1]),out.toString().getBytes(StandardCharsets.UTF_8));System.out.println("Indexed "+entries.size()+" legal position/move references from "+lines+" ECO lines");
 }
}
