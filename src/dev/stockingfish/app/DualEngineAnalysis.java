package dev.stockingfish.app;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicLong;

/** Full Stockfish recommends; Lite independently verifies that exact move before publication. */
final class DualEngineAnalysis implements AutoCloseable {
    enum Role { FULL_RECOMMENDER, LITE_VERIFIER }
    interface Progress { void stage(Role role); }
    interface Engine extends AutoCloseable {
        UciEngine.Result search(String fen, int depth, int millis, String rootMove) throws Exception;
        String identity();
        void cancel();
        @Override void close();
    }
    static final class Verification {
        final int baselineMoverCp, candidateMoverCp, lossCp, depth, fullDepth;
        final String liteMove;
        final boolean topMove, forced;
        Verification(int baseline, int candidate, int loss, int depth, int fullDepth,
                     String liteMove, boolean topMove, boolean forced) {
            this.baselineMoverCp = baseline; this.candidateMoverCp = candidate; this.lossCp = loss;
            this.depth = depth; this.fullDepth = fullDepth; this.liteMove = liteMove;
            this.topMove = topMove; this.forced = forced;
        }
    }
    private final Engine full, lite;
    private final AtomicLong generation = new AtomicLong();
    private volatile boolean closed;
    DualEngineAnalysis(Engine full, Engine lite) { this.full = full; this.lite = lite; }
    String identity(Role role) { return (role == Role.FULL_RECOMMENDER ? full : lite).identity(); }

    UciEngine.Result analyze(String fen, int depth, int millis) throws Exception {
        return analyze(fen, depth, millis, role -> { });
    }
    UciEngine.Result analyze(String fen, int depth, int millis, Progress progress) throws Exception {
        if (closed) throw new IOException("Dual engines closed");
        long token = generation.incrementAndGet();
        ChessPosition position = ChessPosition.fromFen(fen);
        progress.stage(Role.FULL_RECOMMENDER);
        checkCurrent(token);
        UciEngine.Result recommendation = full.search(fen, depth, millis, null);
        checkCurrent(token);
        requireIdentity(full, "Stockfish 19");
        requireResult(recommendation, fen, position, "Full Stockfish recommendation");

        progress.stage(Role.LITE_VERIFIER);
        checkCurrent(token);
        UciEngine.Result baseline = lite.search(fen, depth, millis, null);
        checkCurrent(token);
        requireIdentity(lite, "Stockfish 19 Lite");
        requireResult(baseline, fen, position, "Lite baseline");
        UciEngine.Info verifiedLine = null;
        Integer runnerWhiteCp = null;
        for (UciEngine.Info line : baseline.candidates) {
            if (line.depth != baseline.depth || line.score == null || !legal(position, line.move)) continue;
            if (line.move.equals(recommendation.move)) verifiedLine = line;
            if (line.rank == 2 && !line.move.equals(baseline.move)) runnerWhiteCp = line.score.whiteCp;
        }
        boolean forced = verifiedLine == null;
        UciEngine.Result candidate;
        if (!forced) {
            candidate = new UciEngine.Result(fen, verifiedLine.move, verifiedLine.score, verifiedLine.depth,
                    Collections.singletonList(verifiedLine), AnalysisStyle.Quality.BEST);
        } else {
            // Same root position, same depth, same maximum-strength policy; never substitute Lite's move.
            candidate = lite.search(fen, baseline.depth, millis, recommendation.move);
            checkCurrent(token);
            requireIdentity(lite, "Stockfish 19 Lite");
            requireResult(candidate, fen, position, "Lite candidate verification");
            if (!candidate.move.equals(recommendation.move) || candidate.depth != baseline.depth)
                throw new IOException("Lite could not verify candidate at baseline depth; increase think time");
        }
        int sign = position.whiteToMove ? 1 : -1;
        int before = baseline.score.whiteCp * sign, after = candidate.score.whiteCp * sign;
        int loss = Math.max(0, before - after);
        String pv = candidate.candidates.get(0).pv;
        AnalysisStyle.Quality quality = AnalysisStyle.verified(position, recommendation.move, baseline.move, pv,
                baseline.score.whiteCp, candidate.score.whiteCp, runnerWhiteCp, baseline.depth);
        Verification verification = new Verification(before, after, loss, baseline.depth, recommendation.depth,
                baseline.move, baseline.move.equals(recommendation.move), forced);
        checkCurrent(token);
        return new UciEngine.Result(fen, recommendation.move, candidate.score, candidate.depth,
                recommendation.candidates, quality, recommendation.score, verification);
    }
    private static void requireIdentity(Engine engine, String expected) throws IOException {
        if (!expected.equals(engine.identity())) throw new IOException("Expected " + expected + "; got " + engine.identity());
    }
    private static void requireResult(UciEngine.Result result, String fen, ChessPosition position, String label) throws IOException {
        if (result == null || !fen.equals(result.fen) || result.score == null || result.depth < 1 || !legal(position, result.move))
            throw new IOException(label + " invalid, incomplete or from another FEN");
        for (UciEngine.Info line : result.candidates)
            if (line.rank == 1 && line.depth == result.depth && line.move.equals(result.move) && line.score != null
                    && line.score.whiteCp == result.score.whiteCp && line.score.label.equals(result.score.label)) return;
        throw new IOException(label + " has no matching exact principal score");
    }
    private static boolean legal(ChessPosition pos, String move) {
        if (!UciEngine.validMove(move)) return false;
        for (ChessPosition.Move m : pos.legalMoves()) if (m.uci().equals(move)) return true;
        return false;
    }
    private void checkCurrent(long token) {
        if (closed || generation.get() != token) throw new CancellationException("Position changed during dual verification");
    }
    void cancel() { generation.incrementAndGet(); full.cancel(); lite.cancel(); }
    @Override public void close() { if (closed) return; closed = true; cancel(); full.close(); lite.close(); }
}
