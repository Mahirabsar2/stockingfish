package dev.stockingfish.app;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

/** Native Stockfish 19 Lite; persistent process, bounded waits, exact legal UCI moves. */
final class UciEngine implements AutoCloseable {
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
        Result(String fen, String move, Score score, int depth, List<Info> candidates,
               AnalysisStyle.Quality quality) {
            this.fen = fen; this.move = move; this.score = score; this.depth = depth;
            this.candidates = Collections.unmodifiableList(new ArrayList<>(candidates));
            this.quality = quality;
        }
    }
    private final String executable;
    private Process process;
    private BufferedWriter writer;
    private final BlockingQueue<String> lines = new LinkedBlockingQueue<>(8192);
    private volatile boolean cancelled, closed;
    private static final String EOF = "\u0000EOF";
    String identity = "Not started";

    UciEngine(String path) { executable = path; }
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
                while ((line = in.readLine()) != null) if (!lines.offer(line)) { current.destroy(); break; }
            } catch (IOException ignored) { }
            finally { lines.offer(EOF); }
        }, "SF19-Lite-UCI-reader");
        reader.setDaemon(true); reader.start();
        send("uci");
        long end = deadline(10000);
        boolean verified = false;
        for (;;) {
            String line = read(end);
            if (line.startsWith("id name ")) {
                identity = line.substring(8);
                verified = identity.startsWith("Stockfish 19");
            }
            if (line.equals("uciok")) break;
        }
        if (!verified) throw new IOException("Expected Stockfish 19 Lite; got " + identity);
        send("setoption name Threads value 1\nsetoption name Hash value 16\nsetoption name MultiPV value 3\nsetoption name UCI_Chess960 value false\nisready");
        until("readyok", deadline(10000));
    }
    synchronized Result analyze(String fen, int depth, int millis) throws Exception { return analyze(fen, depth, millis, 0); }
    synchronized Result analyze(String fen, int depth, int millis, int elo) throws Exception {
        ChessPosition pos = ChessPosition.fromFen(fen);
        try {
            start(); cancelled = false;
            int strength = UiState.elo(elo);
            send("setoption name Skill Level value 20\nsetoption name UCI_LimitStrength value " + (strength > 0));
            if (strength > 0) send("setoption name UCI_Elo value " + strength);
            send("isready"); until("readyok", deadline(3000));
            send("position fen " + fen + "\ngo depth " + UiState.depth(depth) + " movetime " + UiState.thinkMillis(millis));
            Info[] latest = new Info[3];
            long end = deadline(UiState.thinkMillis(millis) + 4000);
            for (;;) {
                String line = read(end);
                if (line.contains("CRITICAL ERROR") || line.contains("ERROR: NNUE")) throw new IOException(line);
                Info info = parseInfo(line, pos.whiteToMove);
                if (info != null && info.rank >= 1 && info.rank <= 3) latest[info.rank - 1] = info;
                if (!line.startsWith("bestmove ")) continue;
                if (cancelled) throw new CancellationException("Position changed");
                String[] tokens = line.split("\\s+");
                String move = tokens.length > 1 ? tokens[1] : "";
                if (move.equals("(none)") || move.equals("0000")) {
                    if (!pos.legalMoves().isEmpty()) throw new IOException("Engine returned no move for a non-terminal position");
                    return new Result(fen, "", latest[0] == null ? null : latest[0].score,
                            latest[0] == null ? 0 : latest[0].depth, Collections.emptyList(), AnalysisStyle.Quality.BEST);
                }
                boolean legal = false;
                for (ChessPosition.Move m : pos.legalMoves()) if (m.uci().equals(move)) legal = true;
                if (!validMove(move) || !legal || latest[0] == null) throw new IOException("Invalid/unevaluated engine response");
                List<Info> candidates = new ArrayList<>();
                // Never compare partial MultiPV iterations with completed deeper scores.
                for (Info candidate : latest) if (candidate != null && candidate.depth == latest[0].depth) candidates.add(candidate);
                Info primary = latest[0];
                int sign = pos.whiteToMove ? 1 : -1;
                int runner = candidates.size() > 1 ? candidates.get(1).score.whiteCp * sign : primary.score.whiteCp * sign;
                AnalysisStyle.Quality quality = move.equals(primary.move)
                        ? AnalysisStyle.recommendation(pos, move, primary.pv, primary.score.whiteCp * sign, runner, primary.depth)
                        : AnalysisStyle.Quality.GOOD;
                return new Result(fen, move, primary.score, primary.depth, candidates, quality);
            }
        } catch (CancellationException error) { throw error; }
        catch (Exception error) { destroy(); throw error; }
    }
    void cancel() { cancelled = true; try { send("stop"); } catch (Exception ignored) { } }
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
