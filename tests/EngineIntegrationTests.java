package dev.stockingfish.app;

import java.util.concurrent.CancellationException;

/** Executes the exact Android full/Lite ELF binaries, including those extracted from the CI APK. */
public final class EngineIntegrationTests {
    private static int checks;
    private static void check(boolean ok, String why) { checks++; if (!ok) throw new AssertionError(why); }
    private static void legal(UciEngine.Result result, ChessPosition position) {
        boolean found = false;
        for (ChessPosition.Move move : position.legalMoves()) if (move.uci().equals(result.move)) found = true;
        check(found && result.score != null && result.depth > 0 && result.fen.equals(position.fen()), "exact FEN, legal move and score");
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Expected Full and Lite executable paths");
        try (UciEngine full = new UciEngine(args[0], "Stockfish 19");
             UciEngine lite = new UciEngine(args[1], "Stockfish 19 Lite");
             DualEngineAnalysis dual = new DualEngineAnalysis(full, lite)) {
            UciEngine.Result first = full.analyze(ChessPosition.START_FEN, 6, 1000);
            legal(first, ChessPosition.start());
            check(full.identity().equals("Stockfish 19") && first.candidates.size() == 1, "Full identity and single-PV maximum-strength recommendation");
            UciEngine.Result baseline = lite.analyze(ChessPosition.START_FEN, 6, 1000);
            legal(baseline, ChessPosition.start());
            check(lite.identity().equals("Stockfish 19 Lite") && baseline.candidates.size() == 3, "independent Lite NNUE and complete MultiPV");
            UciEngine.Result verified = dual.analyze(ChessPosition.START_FEN, 6, 1000);
            legal(verified, ChessPosition.start());
            check(verified.verification != null && verified.recommendationScore != null, "pre-play candidate verification completed");
            ChessPosition next = CoreTests.play(ChessPosition.start(), verified.move);
            UciEngine.Result black = dual.analyze(next.fen(), 6, 1000);
            legal(black, next);
            check(black.verification != null && !next.whiteToMove, "persistent processes verify Black-to-move result");
            ChessPosition middle = CoreTests.play(ChessPosition.start(), "e2e4", "e7e5", "g1f3", "b8c6");
            UciEngine.Result candidate = lite.search(middle.fen(), 6, 1000, "f1c4");
            legal(candidate, middle);
            check(candidate.move.equals("f1c4") && candidate.depth == 6, "UCI searchmoves evaluates exact candidate at required depth");
            long began = System.nanoTime();
            UciEngine.Result shortSearch = full.analyze(middle.fen(), 12, 100);
            legal(shortSearch, middle);
            check((System.nanoTime() - began) / 1_000_000 < 4500, "100 ms requested cap has bounded response wait");
            Thread cancel = new Thread(() -> {
                try { Thread.sleep(150); full.cancel(); } catch (InterruptedException error) { Thread.currentThread().interrupt(); }
            });
            cancel.start();
            try { full.analyze(middle.fen(), 20, 5000); throw new AssertionError("cancellation ignored"); }
            catch (CancellationException expected) { checks++; }
            finally { cancel.join(); }
            legal(full.analyze(middle.fen(), 4, 1000), middle);
            System.out.println("PASS " + checks + " native full/Lite assertions: identities, embedded NNUEs, dual verification, both sides, forced root, time cap, cancellation and recovery");
            System.out.println("Full + Lite verified: " + verified.move + " | Full White " + verified.recommendationScore.label
                    + " | Lite White " + verified.score.label + " | " + verified.quality.label + " (local estimate)");
        }
    }
}
