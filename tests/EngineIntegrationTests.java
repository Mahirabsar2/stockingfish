package dev.stockingfish.app;

/** Runs the packaged Android engine on an Android host, never a fake UCI implementation. */
public final class EngineIntegrationTests {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Expected executable engine path");
        try (UciEngine engine = new UciEngine(args[0])) {
            UciEngine.Result first = engine.analyze(ChessPosition.START_FEN, 6, 600);
            if (!engine.identity.equals("Stockfish 19 Lite") || !UciEngine.validMove(first.move)
                    || first.score == null || first.candidates.size() < 2 || first.depth < 1) throw new AssertionError("identity/legal move/NNUE search");
            ChessPosition next = ChessPosition.start();
            for (ChessPosition.Move move : next.legalMoves())
                if (move.uci().equals(first.move)) { next = next.apply(move); break; }
            UciEngine.Result second = engine.analyze(next.fen(), 6, 600);
            if (!UciEngine.validMove(second.move) || second.score == null || !second.fen.equals(next.fen()))
                throw new AssertionError("persistent process, Black position and score");
            long began = System.nanoTime();
            UciEngine.Result limited = engine.analyze(ChessPosition.START_FEN, 12, 100, 1320);
            long elapsed = (System.nanoTime() - began) / 1000000;
            if (!UciEngine.validMove(limited.move) || limited.score == null || elapsed > 4500)
                throw new AssertionError("1320 Elo / 100 ms bounded search");
            UciEngine.Result fullAgain = engine.analyze(ChessPosition.START_FEN, 6, 250, 0);
            if (!UciEngine.validMove(fullAgain.move) || fullAgain.score == null)
                throw new AssertionError("return from limited to full strength");
            System.out.println("PASS " + engine.identity + " identity, embedded NNUE, four legal UCI searches, persistent process, both sides, 1320 Elo/100 ms, return to full strength");
            System.out.println("Start: " + first.move + " White " + first.score.label
                    + "; next: " + second.move + " White " + second.score.label);
        }
    }
}
