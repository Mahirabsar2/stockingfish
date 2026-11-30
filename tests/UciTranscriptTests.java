package dev.stockingfish.app;

import java.io.IOException;

/** Real parser tests for interrupted MultiPV iterations and score/move ownership. */
public final class UciTranscriptTests {
    private static int checks;
    private static void check(boolean ok, String why) { checks++; if (!ok) throw new AssertionError(why); }
    private static void add(UciEngine.SearchOutput out, int depth, int rank, String move, int cp) {
        out.add(UciEngine.parseInfo("info depth " + depth + " multipv " + rank + " score cp " + cp + " pv " + move, true));
    }
    public static void main(String[] args) throws Exception {
        UciEngine.SearchOutput out = new UciEngine.SearchOutput(3);
        add(out, 8, 1, "e2e4", 40); add(out, 8, 2, "d2d4", 30); add(out, 8, 3, "g1f3", 20);
        add(out, 9, 1, "e2e4", 200); // Time cap during an incomplete iteration.
        UciEngine.Result result = out.finish(ChessPosition.START_FEN, "e2e4", null);
        check(result.depth == 8 && result.score.whiteCp == 40, "never mix depths or fabricate alternative gaps");
        check(result.candidates.size() == 3 && result.candidates.get(1).score.whiteCp == 30, "retain complete iteration");
        add(out, 9, 2, "d2d4", 25); add(out, 9, 3, "g1f3", 15);
        result = out.finish(ChessPosition.START_FEN, "e2e4", null);
        check(result.depth == 9 && result.score.whiteCp == 200, "latest complete score belongs to chosen move");
        try { out.finish(ChessPosition.START_FEN, "a2a3", null); throw new AssertionError("unevaluated bestmove accepted"); }
        catch (IOException expected) { check(true, "unevaluated bestmove rejected"); }
        UciEngine.SearchOutput forced = new UciEngine.SearchOutput(1);
        add(forced, 2, 1, "d2d4", 10);
        result = forced.finish(ChessPosition.START_FEN, "d2d4", "d2d4");
        check(result.depth == 2, "forced root supports shallow baseline depth");
        try { forced.finish(ChessPosition.START_FEN, "d2d4", "e2e4"); throw new AssertionError("wrong root accepted"); }
        catch (IOException expected) { check(true, "wrong forced root rejected"); }
        UciEngine.SearchOutput duplicate = new UciEngine.SearchOutput(3);
        add(duplicate, 5, 1, "e2e4", 30); add(duplicate, 5, 2, "e2e4", 20); add(duplicate, 5, 3, "g1f3", 10);
        try { duplicate.finish(ChessPosition.START_FEN, "e2e4", null); throw new AssertionError("duplicate root accepted"); }
        catch (IOException expected) { check(true, "duplicate roots cannot form a comparison"); }
        check(UciEngine.parseInfo("info depth 8 score cp 200 upperbound pv e2e4", true) == null, "bounded scores not exact");
        System.out.println("PASS " + checks + " UCI transcript assertions");
    }
}
