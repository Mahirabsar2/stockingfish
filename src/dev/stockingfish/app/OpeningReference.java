package dev.stockingfish.app;
import java.io.*;
import java.util.*;

/** Offline ECO references generated from the CC0 lichess-org/chess-openings dataset. */
final class OpeningReference {
    private static volatile Map<String,String> entries=Collections.emptyMap();
    static String key(ChessPosition position,String move) {
        String[] fields=position.fen().split(" ");
        return fields[0]+" "+fields[1]+" "+fields[2]+" "+fields[3]+"|"+move;
    }
    static void load(InputStream stream)throws IOException {
        Map<String,String> next=new HashMap<>();
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(stream,"UTF-8"))) {
            String line;while((line=reader.readLine())!=null) {
                String[] fields=line.split("\t",2);
                if(fields.length!=2||fields[0].length()>170||fields[1].length()>300)throw new IOException("Invalid opening reference");
                next.put(fields[0],fields[1]);
            }
        }
        entries=Collections.unmodifiableMap(next);
    }
    static String lookup(ChessPosition position,String move) { return entries.get(key(position,move)); }
    private OpeningReference() { }
}
