package dev.stockingfish.app;

import java.util.*;

/** Legal replay from a known start. Ambiguous or budget-limited recovery never invents FEN fields. */
final class GameTracker {
    static final class State {
        final boolean confirmed, whiteBottom;
        final String reason, move;
        final ChessPosition position;
        State(boolean c, ChessPosition p, boolean w, String r, String m) {
            confirmed = c; position = p; whiteBottom = w; reason = r; move = m;
        }
    }
    private ChessPosition position;
    private boolean explicitSeed;
    synchronized void seed(ChessPosition seed) {
        position = Objects.requireNonNull(seed);
        explicitSeed = true;
    }
    private boolean orientation = true;
    private static final int RECOVERY_NODES = 180000;
    ChessPosition position() { return position; }
    boolean whiteBottom() { return orientation; }
    static String toPlacement(char[] board) {
        StringBuilder s = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            int empty = 0;
            for (int file = 0; file < 8; file++) {
                char p = board[rank * 8 + file];
                if (p == '.') empty++;
                else { if (empty > 0) { s.append(empty); empty = 0; } s.append(p); }
            }
            if (empty > 0) s.append(empty);
            if (rank > 0) s.append('/');
        }
        return s.toString();
    }
    synchronized State observe(char[] canonical, boolean whiteBottom, float confidence, long time) {
        if (!Float.isFinite(confidence) || confidence < .7f) return uncertain("Uncertain square — preserving legal history");
        List<Match> matches = reachable(canonical);
        if (matches.size() != 1) return mismatch();
        return commit(matches.get(0), whiteBottom);
    }
    synchronized State previewBoth(char[] bottomLeft,float confidence){
        if(!Float.isFinite(confidence)||confidence<.7f||bottomLeft==null||bottomLeft.length!=64)return uncertain("Uncertain board");
        char[] rotated=new char[64];for(int i=0;i<64;i++)rotated[63-i]=bottomLeft[i];
        List<Match> a=reachable(bottomLeft),b=reachable(rotated);
        if(a.size()+b.size()!=1)return mismatch();
        Match match=a.size()==1?a.get(0):b.get(0);
        return new State(true,match.p,a.size()==1,"Confirmed",match.move);
    }
    synchronized State observeBoth(char[] bottomLeft, float confidence, long time) {
        if (!Float.isFinite(confidence) || confidence < .7f || bottomLeft == null || bottomLeft.length != 64)
            return uncertain("Uncertain square — preserving legal history");
        char[] rotated = new char[64];
        for (int i = 0; i < 64; i++) rotated[63 - i] = bottomLeft[i];
        // A confirmed orientation is not guessed again on every animation frame.
        List<Match> a = reachable(bottomLeft), b = reachable(rotated);
        if (a.size() + b.size() != 1) return mismatch();
        return commit(a.size() == 1 ? a.get(0) : b.get(0), a.size() == 1);
    }
    private State mismatch() {
        return uncertain(position == null ? "History unknown — load this game's FEN/PGN or open a fresh practice game"
                : "Reacquiring legal position — keep the board clear; resynchronize with the exact FEN/PGN if needed");
    }
    private State uncertain(String reason) { return new State(false, position, orientation, reason, ""); }
    private State commit(Match match, boolean whiteBottom) {
        position = match.p; orientation = whiteBottom;
        return new State(true, position, orientation, "Confirmed", match.move);
    }
    private static final class Match {
        final ChessPosition p; final String move;
        Match(ChessPosition p, String move) { this.p = p; this.move = move; }
    }
    private static final class Search {
        int nodes;
        boolean exhausted;
        final Map<String, Match> matches = new LinkedHashMap<>();
    }
    private List<Match> reachable(char[] target) {
        if (target == null || target.length != 64) return Collections.emptyList();
        int unknown = 0;
        for (char piece : target) {
            if (piece == '?') unknown++;
            else if (".KQRBNPkqrbnp".indexOf(piece) < 0) return Collections.emptyList();
        }
        if (unknown > 1 || (unknown != 0 && position == null)) return Collections.emptyList();
        ChessPosition start = ChessPosition.start(), root = position == null ? start : position;
        if (!explicitSeed && unknown == 0 && start.sameBoard(target)) return Collections.singletonList(new Match(start, ""));
        if (matches(root, target)) return Collections.singletonList(new Match(root, ""));
        // Prefer the shortest uniquely legal continuation; a visually unchanged board does not
        // imply an invisible repetition cycle. Bootstrap remains limited to two observed plies.
        int maximum = position == null ? 2 : 4;
        for (int depth = 1; depth <= maximum; depth++) {
            Search search = new Search();
            matchChildren(root, target, depth, "", search);
            if (search.exhausted) return Collections.emptyList();
            if (!search.matches.isEmpty()) return new ArrayList<>(search.matches.values());
        }
        return Collections.emptyList();
    }
    private void matchChildren(ChessPosition p, char[] target, int remaining, String path, Search search) {
        if (search.exhausted || search.matches.size() > 1) return;
        if (++search.nodes > RECOVERY_NODES) { search.exhausted = true; return; }
        if (!canReach(p, target, remaining)) return;
        for (ChessPosition.Move m : p.legalMoves()) {
            ChessPosition next = p.apply(m);
            String moves = path.isEmpty() ? m.uci() : path + " " + m.uci();
            if (matches(next, target)) search.matches.put(next.fen(), new Match(next, moves));
            else if (remaining > 1) matchChildren(next, target, remaining - 1, moves, search);
            if (search.exhausted || search.matches.size() > 1) return;
        }
    }
    private static boolean matches(ChessPosition p, char[] target) {
        char[] pieces = p.board();
        for (int i = 0; i < 64; i++) if (target[i] != '?' && pieces[i] != target[i]) return false;
        return true;
    }
    private static boolean canReach(ChessPosition p, char[] target, int remaining) {
        char[] board = p.board();
        int differences = 0, whiteMissing = 0, blackMissing = 0;
        int whiteMoves = (remaining + (p.whiteToMove ? 1 : 0)) / 2;
        int blackMoves = remaining - whiteMoves;
        for (int i = 0; i < 64; i++) {
            if (target[i] == '?' || board[i] == target[i]) continue;
            differences++;
            char piece = target[i];
            if (piece == '.') continue;
            boolean white = Character.isUpperCase(piece);
            if (white) whiteMissing++; else blackMissing++;
            if (piece == 'P' || piece == 'p') {
                boolean possible = false;
                int moves = white ? whiteMoves : blackMoves;
                for (int j = 0; j < 64 && !possible; j++) if (board[j] == piece) {
                    int ranks = ((i >> 3) - (j >> 3)) * (white ? 1 : -1);
                    int files = Math.abs((i & 7) - (j & 7));
                    int minMoves = ranks - (((j >> 3) == (white ? 1 : 6) && ranks >= 2 && files < ranks) ? 1 : 0);
                    possible = ranks > 0 && files <= ranks && minMoves <= moves;
                }
                if (!possible) return false;
            }
        }
        // A castle can place two friendly pieces in one move; every other move places one.
        return differences <= remaining * 4 && (whiteMissing + 1) / 2 <= whiteMoves
                && (blackMissing + 1) / 2 <= blackMoves;
    }
}
