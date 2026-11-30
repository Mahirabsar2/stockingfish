package dev.stockingfish.app;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

/** Native full/Lite Stockfish processes; maximum strength, bounded waits and exact score ownership. */
final class UciEngine implements DualEngineAnalysis.Engine {
    static final class Score {
        final int whiteCp;
        final String label;
        Score(int cp, String label) { whiteCp = cp; this.label = label; }
    }
    static final class Info {
        final int rank, depth;
        final String move, pv;
        final Score score;
        Info(int rank, int depth, String pv, Score score) {
            this.rank = rank; this.depth = depth; this.pv = pv; this.score = score;
            this.move = pv.split(" ")[0];
        }
    }
    static final class Result {
        final String fen, move;
        final Score score;
        final int depth;
        final List<Info> candidates;
        final AnalysisStyle.Quality quality;
        final Score recommendationScore;
        final DualEngineAnalysis.Verification verification;
        Result(String fen, String move, Score score, int depth, List<Info> candidates,
               AnalysisStyle.Quality quality) {
            this(fen, move, score, depth, candidates, quality, score, null);
        }
        Result(String fen, String move, Score score, int depth, List<Info> candidates,
               AnalysisStyle.Quality quality, Score recommendationScore,
               DualEngineAnalysis.Verification verification) {
            this.fen = fen; this.move = move; this.score = score; this.depth = depth;
            this.candidates = Collections.unmodifiableList(new ArrayList<>(candidates));
            this.quality = quality; this.recommendationScore = recommendationScore;
            this.verification = verification;
        }
    }
    /** A time cap may interrupt MultiPV output. Compare only a complete, single-depth iteration. */
    static final class SearchOutput {
        private final int expectedLines;
        private final NavigableMap<Integer, Info[]> iterations = new TreeMap<>();
        SearchOutput(int expectedLines) { this.expectedLines = expectedLines; }
        void add(Info info) {
            if (info == null || info.depth < 1 || info.depth > 20 || info.rank < 1 || info.rank > expectedLines) return;
            iterations.computeIfAbsent(info.depth, key -> new Info[expectedLines])[info.rank - 1] = info;
        }
        Result finish(String fen, String move, String rootMove) throws IOException {
            ChessPosition pos = ChessPosition.fromFen(fen);
            Set<String> legal = new HashSet<>();
            for (ChessPosition.Move m : pos.legalMoves()) legal.add(m.uci());
            if (!validMove(move) || !legal.contains(move) || (rootMove != null && !rootMove.equals(move)))
                throw new IOException("Invalid engine bestmove or forced root");
            for (Info[] iteration : iterations.descendingMap().values()) {
                if (iteration[0] == null || !move.equals(iteration[0].move)) continue;
                Set<String> seen = new HashSet<>();
                boolean complete = true;
                for (Info line : iteration)
                    if (line == null || line.score == null || !legal.contains(line.move) || !seen.add(line.move)) { complete = false; break; }
                if (complete) return new Result(fen, move, iteration[0].score, iteration[0].depth,
                        Arrays.asList(iteration), AnalysisStyle.Quality.BEST);
            }
            throw new IOException("No complete exact-score iteration for bestmove; increase think time");
        }
    }
    private final String executable;
    private final String expectedIdentity;
    private volatile Process process;
    private volatile BufferedWriter writer;
    private final BlockingQueue<String> lines = new LinkedBlockingQueue<>(8192);
    private volatile boolean cancelled, closed;
    private static final String EOF = "\u0000EOF";
    volatile String identity = "Not started";
    static String maximumStrengthCommand() {
        return "setoption name Skill Level value 20\nsetoption name UCI_LimitStrength value false";
    }

    UciEngine(String path) { this(path, "Stockfish 19 Lite"); }
    UciEngine(File nativeDirectory, DualEngineAnalysis.Role role) {
        this(new File(nativeDirectory, role == DualEngineAnalysis.Role.FULL_RECOMMENDER
                ? "libstockfish.so" : "libstockfish-lite.so").getAbsolutePath(),
                role == DualEngineAnalysis.Role.FULL_RECOMMENDER ? "Stockfish 19" : "Stockfish 19 Lite");
    }
    UciEngine(String path, String expected) { executable = path; expectedIdentity = expected; }
    @Override public String identity() { return identity; }
    @Override public Result search(String fen, int depth, int millis, String rootMove) throws Exception {
        return analyze(fen, depth, millis, rootMove);
    }
    private void start() throws Exception {
        if (closed) throw new IOException("Engine closed");
        if (process != null && process.isAlive()) return;
        lines.clear();
        process = new ProcessBuilder(executable).redirectErrorStream(true).start();
        writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
        final Process current = process;
        Thread reader = new Thread(() -> {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(current.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = in.readLine()) != null) {
                    if (current != process) break;
                    if (!lines.offer(line)) { current.destroy(); break; }
                }
            } catch (IOException ignored) { }
            finally { if (current == process) lines.offer(EOF); }
        }, expectedIdentity + "-UCI-reader");
        reader.setDaemon(true); reader.start();
        send("uci");
        long end = deadline(10000);
        boolean verified = false;
        for (;;) {
            String line = read(end);
            if (line.startsWith("id name ")) {
                identity = line.substring(8);
                verified = identity.equals(expectedIdentity);
            }
            if (line.equals("uciok")) break;
        }
        if (!verified) throw new IOException("Expected " + expectedIdentity + "; got " + identity);
        send("setoption name Threads value 1\nsetoption name Hash value 16\nsetoption name MultiPV value "
                + (expectedIdentity.equals("Stockfish 19") ? 1 : 3) + "\nsetoption name UCI_Chess960 value false\nisready");
        until("readyok", deadline(10000));
    }
    synchronized Result analyze(String fen, int depth, int millis) throws Exception { return analyze(fen, depth, millis, null); }
    synchronized Result analyze(String fen, int depth, int millis, String rootMove) throws Exception {
        ChessPosition pos = ChessPosition.fromFen(fen);
        if (rootMove != null) {
            boolean legal = false;
            for (ChessPosition.Move move : pos.legalMoves()) if (move.uci().equals(rootMove)) legal = true;
            if (!legal) throw new IllegalArgumentException("Root move is not legal in the confirmed FEN");
        }
        try {
            cancelled = false; start();
            if (cancelled || closed) throw new CancellationException("Search canceled before startup completed");
            // No Elo controls or limits: both roles are permanently unrestricted.
            send(maximumStrengthCommand());
            send("isready"); until("readyok", deadline(3000));
            int requestedDepth = rootMove == null ? UiState.depth(depth) : Math.max(1, Math.min(20, depth));
            send("position fen " + fen + "\ngo depth " + requestedDepth + " movetime " + UiState.thinkMillis(millis)
                    + (rootMove == null ? "" : " searchmoves " + rootMove));
            int pvCount = rootMove != null || expectedIdentity.equals("Stockfish 19") ? 1 : 3;
            SearchOutput output = new SearchOutput(Math.min(pvCount, pos.legalMoves().size()));
            long end = deadline(UiState.thinkMillis(millis) + 4000);
            for (;;) {
                String line = read(end);
                if (line.contains("CRITICAL ERROR") || line.contains("ERROR: NNUE")) throw new IOException(line);
                output.add(parseInfo(line, pos.whiteToMove));
                if (!line.startsWith("bestmove ")) continue;
                if (cancelled) throw new CancellationException("Position changed");
                String[] tokens = line.split("\\s+");
                String move = tokens.length > 1 ? tokens[1] : "";
                if (move.equals("(none)") || move.equals("0000")) {
                    if (!pos.legalMoves().isEmpty()) throw new IOException("Engine returned no move for a non-terminal position");
                    return new Result(fen, "", null, 0, Collections.emptyList(), AnalysisStyle.Quality.BEST);
                }
                return output.finish(fen, move, rootMove);
            }
        } catch (CancellationException error) { throw error; }
        catch (Exception error) { destroy(); throw error; }
    }
    @Override public void cancel() { cancelled = true; try { send("stop"); } catch (Exception ignored) { } }
    private synchronized void destroy() {
        if (process != null) { process.destroy(); if (process.isAlive()) process.destroyForcibly(); }
        process = null; writer = null; lines.clear();
    }
    private void send(String command) throws IOException {
        BufferedWriter out = writer;
        if (out == null) throw new IOException("Engine not running");
        synchronized (out) { out.write(command); out.write('\n'); out.flush(); }
    }
    private String read(long end) throws Exception {
        long wait = end - System.nanoTime();
        if (wait <= 0) throw new TimeoutException("Stockfish response timed out");
        String line = lines.poll(wait, TimeUnit.NANOSECONDS);
        if (line == null) throw new TimeoutException("Stockfish response timed out");
        if (line.equals(EOF)) throw new EOFException("Stockfish exited: " + identity);
        return line;
    }
    private void until(String marker, long end) throws Exception { while (!read(end).equals(marker)) { } }
    private static long deadline(int millis) { return System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(millis); }
    static boolean validMove(String move) { return move != null && move.matches("[a-h][1-8][a-h][1-8][qrbn]?"); }
    static Info parseInfo(String line, boolean white) {
        Score score = parseScore(line, white);
        if (score == null) return null;
        String[] tokens = line.trim().split("\\s+");
        int depth = 0, rank = 1, pv = -1;
        try {
            for (int i = 1; i < tokens.length; i++) {
                if (tokens[i].equals("depth") && i + 1 < tokens.length) depth = Integer.parseInt(tokens[++i]);
                else if (tokens[i].equals("multipv") && i + 1 < tokens.length) rank = Integer.parseInt(tokens[++i]);
                else if (tokens[i].equals("pv")) { pv = i + 1; break; }
            }
        } catch (NumberFormatException error) { return null; }
        if (pv < 0 || pv >= tokens.length || !validMove(tokens[pv])) return null;
        StringBuilder moves = new StringBuilder();
        for (int i = pv; i < tokens.length && i < pv + 16 && validMove(tokens[i]); i++) {
            if (moves.length() > 0) moves.append(' ');
            moves.append(tokens[i]);
        }
        return new Info(rank, depth, moves.toString(), score);
    }
    static Score parseScore(String line, boolean white) {
        if (!line.startsWith("info ") || line.contains("lowerbound") || line.contains("upperbound")) return null;
        String[] tokens = line.split("\\s+");
        for (int i = 0; i + 2 < tokens.length; i++) if (tokens[i].equals("score")) {
            try {
                int n = Integer.parseInt(tokens[i + 2]) * (white ? 1 : -1);
                if (tokens[i + 1].equals("cp")) return new Score(n, String.format(Locale.US, "%+.2f", n / 100.0));
                if (tokens[i + 1].equals("mate")) return new Score(n >= 0 ? 10000 : -10000, "M" + (n > 0 ? "+" : "") + n);
            } catch (NumberFormatException ignored) { }
        }
        return null;
    }
    @Override public void close() { closed = true; cancel(); destroy(); }
}
