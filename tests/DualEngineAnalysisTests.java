package dev.stockingfish.app;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CancellationException;

/** Scripted process boundaries; real full/Lite binaries are tested separately. */
public final class DualEngineAnalysisTests {
    private static int checks;
    private static final ChessPosition POSITION = CoreTests.play(ChessPosition.start(), "e2e4", "e7e5", "g1f3", "b8c6");
    private static final String FEN = POSITION.fen();
    private static void check(boolean ok, String why) { checks++; if (!ok) throw new AssertionError(why); }
    private static UciEngine.Info info(String move, int cp, int depth, int rank) {
        return new UciEngine.Info(rank, depth, move, new UciEngine.Score(cp, "score " + cp));
    }
    private static UciEngine.Result result(String fen, String move, int cp, int depth, UciEngine.Info... lines) {
        return new UciEngine.Result(fen, move, new UciEngine.Score(cp, "score " + cp), depth,
                Arrays.asList(lines), AnalysisStyle.Quality.BEST);
    }
    private static final class Script implements DualEngineAnalysis.Engine {
        final String name; final Queue<UciEngine.Result> answers = new ArrayDeque<>();
        final List<String> calls = new ArrayList<>(); Runnable onSearch; boolean closed;
        Script(String name, UciEngine.Result... values) { this.name = name; answers.addAll(Arrays.asList(values)); }
        public UciEngine.Result search(String fen, int depth, int millis, String rootMove) throws Exception {
            calls.add(fen + "|" + depth + "|" + rootMove);
            if (onSearch != null) onSearch.run();
            if (answers.isEmpty()) throw new IOException("scripted engine failure");
            return answers.remove();
        }
        public String identity() { return name; }
        public void cancel() { }
        public void close() { closed = true; }
    }
    private static Script full() { return new Script("Stockfish 19", result(FEN, "f1c4", 80, 14, info("f1c4", 80, 14, 1))); }
    private static Script lite(UciEngine.Result... results) { return new Script("Stockfish 19", results); }
    private static void fails(DualEngineAnalysis analysis, String why) throws Exception {
        try { analysis.analyze(FEN, 16, 900); throw new AssertionError(why); }
        catch (IOException | CancellationException expected) { check(true, why); }
    }
    public static void main(String[] args) throws Exception {
        Script primary = full();
        Script verifier = lite(result(FEN, "f1b5", 50, 12, info("f1b5", 50, 12, 1), info("f1c4", 35, 12, 2)));
        try (DualEngineAnalysis dual = new DualEngineAnalysis(primary, verifier)) {
            UciEngine.Result out = dual.analyze(FEN, 16, 900);
            check(out.move.equals("f1c4"), "never replace Full's recommendation with Lite's preferred move");
            check(out.score.whiteCp == 35 && out.recommendationScore.whiteCp == 80, "candidate-specific Lite eval; Full eval retained separately");
            check(out.quality == AnalysisStyle.Quality.GOOD, "EP classification uses mover-perspective expected points");
            check(out.verification != null && out.verification.lossCp == 15, "same-depth Lite loss stored");
            check(primary.calls.get(0).contains("|16|null"), "Full never Elo-limited");
            check(verifier.calls.size() == 1 && verifier.calls.get(0).contains("|16|null"), "Lite maximum strength, same FEN");
        }
        check(primary.closed && verifier.closed, "close both processes");
        Script forced = lite(result(FEN, "f1b5", 50, 12, info("f1b5", 50, 12, 1)),
                result(FEN, "f1c4", 20, 12, info("f1c4", 20, 12, 1)));
        UciEngine.Result out = new DualEngineAnalysis(full(), forced).analyze(FEN, 16, 900);
        check(out.verification.forced && forced.calls.get(1).endsWith("|12|f1c4"), "force exact candidate at baseline depth");
        check(out.score.whiteCp == 20 && out.verification.lossCp == 30 && out.quality == AnalysisStyle.Quality.INACCURACY, "forced candidate grade and eval");
        fails(new DualEngineAnalysis(full(), lite()), "Lite failure cannot publish unverified Full result");
        fails(new DualEngineAnalysis(full(), lite(result(ChessPosition.START_FEN, "e2e4", 20, 12))), "mismatched FEN rejected");
        UciEngine.Result differentDepth = new DualEngineAnalysis(full(), lite(result(FEN, "f1b5", 50, 12, info("f1b5", 50, 12, 1)),
                result(FEN, "f1c4", 20, 11, info("f1c4", 20, 11, 1)))).analyze(FEN, 16, 900);
        check(differentDepth.depth == 11, "time-only forced search reports actual depth without imposing a depth cap");
        fails(new DualEngineAnalysis(full(), new Script("Stockfish 19 Dev 20261130-1214", result(FEN, "f1c4", 20, 12))), "wrong verifier identity rejected");
        fails(new DualEngineAnalysis(new Script("Stockfish 19 Lite", result(FEN, "f1c4", 20, 12, info("f1c4", 20, 12, 1))), lite()), "Lite cannot impersonate Full");
        fails(new DualEngineAnalysis(full(), lite(result(FEN, "f1b5", 999, 12, info("f1b5", 50, 12, 1)))), "baseline score must belong to its chosen move");
        Script canceled = full(); Script unused = lite(); DualEngineAnalysis dual = new DualEngineAnalysis(canceled, unused);
        canceled.onSearch = dual::cancel; fails(dual, "cancellation between stages rejected");
        check(unused.calls.isEmpty(), "cancel prevents verifier startup");
        Script canceledLite = lite(result(FEN, "f1c4", 50, 12, info("f1c4", 50, 12, 1)));
        DualEngineAnalysis duringLite = new DualEngineAnalysis(full(), canceledLite);
        canceledLite.onSearch = duringLite::cancel; fails(duringLite, "cancellation during Lite cannot publish");
        ChessPosition black = CoreTests.play(POSITION, "f1c4");
        Script blackFull = new Script("Stockfish 19", result(black.fen(), "g8f6", -80, 14, info("g8f6", -80, 14, 1)));
        Script blackLite = lite(result(black.fen(), "f8c5", -50, 12, info("f8c5", -50, 12, 1), info("g8f6", -35, 12, 2)));
        out = new DualEngineAnalysis(blackFull, blackLite).analyze(black.fen(), 16, 900);
        check(out.score.whiteCp == -35 && out.verification.lossCp == 15 && out.quality == AnalysisStyle.Quality.GOOD, "Black perspective converted exactly once into EP");
        out = new DualEngineAnalysis(full(), lite(result(FEN, "f1c4", 150, 12, info("f1c4", 150, 12, 1)))).analyze(FEN, 16, 900);
        check(out.quality == AnalysisStyle.Quality.BEST, "exact equality remains Best without special evidence");
        out = new DualEngineAnalysis(full(), lite(result(FEN, "f1c4", 150, 12, info("f1c4", 150, 12, 1), info("f1b5", 0, 12, 2)))).analyze(FEN, 16, 900);
        check(out.quality == AnalysisStyle.Quality.BEST, "ordinary EP classification does not manufacture Great");
        check(AnalysisStyle.verified(POSITION, "f1c4", "f1c4", "f1c4", 150, 150, 0, 10) == AnalysisStyle.Quality.GREAT, "top move, large searched gap");
        check(AnalysisStyle.verified(POSITION, "f1c4", "f1c4", "f1c4", 50, -250, 0, 12) == AnalysisStyle.Quality.BLUNDER, "poor candidates never Brilliant");
        check(AnalysisStyle.verified(POSITION, "f1c4", "f1c4", "f1c4", 0, -50, 0, 12) == AnalysisStyle.Quality.GOOD, "50 cp boundary");
        check(AnalysisStyle.verified(POSITION, "f1c4", "f1c4", "f1c4", 0, -100, 0, 12) == AnalysisStyle.Quality.INACCURACY, "100 cp boundary");
        check(AnalysisStyle.verified(POSITION, "f1c4", "f1c4", "f1c4", 0, -150, 0, 12) == AnalysisStyle.Quality.MISTAKE, "150 cp boundary");
        check(AnalysisStyle.verified(black, "g8f6", "f8c5", "g8f6", -50, -35, -10, 12) == AnalysisStyle.Quality.EXCELLENT, "Black non-top candidate");
        ChessPosition sacrifice = ChessPosition.fromFen("4k3/8/5p2/4p3/8/5N2/8/4K3 w - - 0 1");
        String sacrificePv = "f3e5 f6e5 e1e2 e8e7";
        check(AnalysisStyle.verified(sacrifice, "f3e5", "f3e5", sacrificePv, 50, 50, 0, 12) == AnalysisStyle.Quality.BRILLIANT, "searched non-losing sacrifice, depth and alternative gap");
        check(AnalysisStyle.verified(sacrifice, "e1d2", "e1d2", sacrificePv, 50, 50, 0, 12) == AnalysisStyle.Quality.BEST, "another move's sacrifice PV cannot earn Brilliant");
        System.out.println("PASS " + checks + " dual-engine assertions");
    }
}
