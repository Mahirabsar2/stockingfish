package dev.stockingfish.app;

import java.io.File;

/** Pure regression tests for the new overlay and local analysis metadata. */
public final class AnalysisTests {
    private static int checks;
    private static void check(boolean ok, String why) {
        checks++;
        if (!ok) throw new AssertionError(why);
    }
    private static void near(float actual, float expected, String why) {
        check(Math.abs(actual - expected) < .001f, why + ": " + actual);
    }
    public static void main(String[] args) throws Exception {
        float[] e2 = AnalysisStyle.square(11, 73, 640, ChessPosition.parseSquare("e2"), true);
        near(e2[0], 331, "e2 left"); near(e2[1], 553, "e2 top");
        near(e2[2], 411, "e2 right"); near(e2[3], 633, "e2 bottom");
        float[] e4 = AnalysisStyle.square(11, 73, 640, ChessPosition.parseSquare("e4"), true);
        near(e4[0], 331, "e4 left"); near(e4[1], 393, "e4 top");
        float[] black = AnalysisStyle.square(11, 73, 640, ChessPosition.parseSquare("e2"), false);
        near(black[0], 251, "rotated file"); near(black[1], 153, "rotated rank");
        float[] fractional = AnalysisStyle.square(3.5f, 87.25f, 641.5f, 63, true);
        near(fractional[2], 645, "no early rounding"); near(fractional[1], 87.25f, "top rank");
        check(AnalysisStyle.square(0, 0, 0, 0, true) == null, "invalid size hidden");
        check(AnalysisStyle.square(0, 0, 400, -1, true) == null, "invalid square hidden");
        check(AnalysisStyle.referenceScale(384) == 2, "effect scaling derives from 192px reference");
        check(AnalysisStyle.borderWidth(384) == 6, "border width scales from reference");
        check(AnalysisStyle.primaryGlow(384) == 24, "primary glow scales from reference");
        check(AnalysisStyle.secondaryGlow(384) == 44, "secondary glow scales from reference");
        check(AnalysisStyle.Quality.EXCELLENT.color == 0xff80b64b, "excellent exact supplied lime");
        check(AnalysisStyle.Quality.BEST.color == 0xff81b44a, "best exact supplied green");
        check(AnalysisStyle.Quality.GREAT.color == 0xff749abf, "great exact supplied steel blue");
        check(AnalysisStyle.Quality.BRILLIANT.color == 0xff25c3a3, "brilliant exact supplied turquoise");
        check(AnalysisStyle.Quality.BOOK.color == 0xffd4a37d, "book exact beige");
        check(AnalysisStyle.Quality.GOOD.color == 0xff95b775, "good exact sage");
        check(AnalysisStyle.Quality.INACCURACY.color == 0xfff8c530, "inaccuracy exact yellow");
        check(AnalysisStyle.Quality.MISTAKE.color == 0xffffa558, "mistake exact orange");
        check(AnalysisStyle.Quality.MISS.color == 0xfffe786a, "miss exact coral");
        check(AnalysisStyle.Quality.BLUNDER.color == 0xfffb412e, "blunder exact red");
        java.util.Set<Integer> distinct = new java.util.HashSet<>();
        for (AnalysisStyle.Quality q : AnalysisStyle.Quality.values()) distinct.add(q.color);
        check(distinct.size() == 10, "all ten supplied colors remain distinct");
        near(AnalysisStyle.whiteShare(0), .5f, "equal evaluation");
        check(AnalysisStyle.whiteShare(200) > .5f, "positive favors White");
        check(AnalysisStyle.whiteShare(-200) < .5f, "negative favors Black");
        near(AnalysisStyle.whiteShare(10000), 1, "White mate");
        near(AnalysisStyle.whiteShare(-10000), 0, "Black mate");
        check(AnalysisStyle.loss(200, -150, true) == 350, "White loss");
        check(AnalysisStyle.loss(-200, 150, false) == 350, "Black loss");
        check(AnalysisStyle.played(false, 0, 35, 0) == AnalysisStyle.Quality.EXCELLENT, "excellent small loss");
        check(AnalysisStyle.played(false, 0, 400, 0) == AnalysisStyle.Quality.BLUNDER, "blunder large loss");
        check(AnalysisStyle.played(false, 250, 250, 0) == AnalysisStyle.Quality.MISS, "missed winning position");
        check(AnalysisStyle.played(true, 0, 0, 0) == AnalysisStyle.Quality.BEST, "observed engine move");
        check(AnalysisStyle.recommendation(ChessPosition.start(), "e2e4", "e2e4 e7e5", 20, 15, 12)
                == AnalysisStyle.Quality.BOOK, "explicit opening line");
        ChessPosition middle = CoreTests.play(ChessPosition.start(), "e2e4", "e7e5", "g1f3", "b8c6");
        check(AnalysisStyle.recommendation(middle, "f1c4", "f1c4 g8f6", 30, 15, 5)
                == AnalysisStyle.Quality.BEST, "no speculative brilliant at shallow depth");
        UciEngine.SearchOutput fullPv = new UciEngine.SearchOutput(1);
        fullPv.add(UciEngine.parseInfo("info depth 2 multipv 1 score cp 18 pv e2e4", true));
        UciEngine.Result fullResult = fullPv.finish(ChessPosition.START_FEN, "e2e4", null);
        check(fullResult.candidates.size() == 1 && fullResult.move.equals("e2e4"), "single-PV full engine accepts exact score");
        UciEngine.SearchOutput forcedPv = new UciEngine.SearchOutput(1);
        forcedPv.add(UciEngine.parseInfo("info depth 2 multipv 1 score cp 18 pv e2e4", true));
        forcedPv.add(UciEngine.parseInfo("info depth 3 multipv 1 score cp 25 pv e2e4", true));
        UciEngine.Result forcedResult = forcedPv.finish(ChessPosition.START_FEN, "e2e4", "e2e4");
        check(forcedResult.depth == 3 && forcedResult.score.whiteCp == 25, "forced single-root search exact result");
        check(UciEngine.parseInfo("info depth 12 multipv 2 score cp 43 nodes 100 pv d2d4 d7d5", true).rank == 2,
                "MultiPV rank parsed");
        check(UciEngine.parseInfo("info depth 12 multipv 2 score cp 43 nodes 100 pv d2d4 d7d5", false).score.whiteCp == -43,
                "MultiPV score perspective");
        check(UciEngine.parseInfo("info depth 12 score cp 40 lowerbound pv e2e4", true) == null, "bound excluded");
        SessionLog.clear();
        for (int i = 0; i < 350; i++) SessionLog.add("MOVE", "e2e4 " + i);
        check(SessionLog.size() == 300, "bounded log");
        check(!SessionLog.text("MOVE").contains("e2e4 0\n"), "old logs evicted");
        check(SessionLog.text("ERROR").isEmpty(), "log filter");
        SessionLog.add("ERROR", "Recognition unavailable");
        check(SessionLog.text("ERROR").contains("Recognition unavailable"), "errors visible");
        SessionLog.enabled(false);
        int countBefore = SessionLog.size();
        SessionLog.add("INFO", "Must not be retained");
        check(SessionLog.size() == countBefore, "disabled diagnostics collect nothing");
        SessionLog.enabled(true);
        File file = File.createTempFile("stockingfish-events", ".log");
        try {
            SessionLog.initialize(file);
            SessionLog.add("INFO", "Persisted locally");
            check(file.length() > 0 && file.length() < 100000, "bounded private metadata persistence");
            SessionLog.clear();
        } finally { file.delete(); }
        System.out.println("PASS " + checks + " analysis/highlight/log assertions");
    }
}
