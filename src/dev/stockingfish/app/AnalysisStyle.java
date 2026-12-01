package dev.stockingfish.app;

/** Screen-coordinate and local grading rules. Grades are not Chess.com Game Review. */
final class AnalysisStyle {
    enum Quality {
        BRILLIANT("Brilliant", 0xff25c3a3), GREAT("Great", 0xff749abf),
        BEST("Best", 0xff81b44a), EXCELLENT("Excellent", 0xff80b64b),
        BOOK("Book", 0xffd4a37d), GOOD("Good", 0xff95b775),
        INACCURACY("Inaccuracy", 0xfff8c530), MISTAKE("Mistake", 0xffffa558),
        MISS("Miss", 0xfffe786a), BLUNDER("Blunder", 0xfffb412e);
        final String label;
        final int color;
        Quality(String label, int color) { this.label = label; this.color = color; }
    }

    static float referenceScale(float cell) { return cell / 192f; }
    static float borderWidth(float cell) { return ClassificationRaster.stroke(cell); }
    static float primaryGlow(float cell) { return ClassificationRaster.primaryBlur(cell); }
    static float secondaryGlow(float cell) { return ClassificationRaster.secondaryBlur(cell); }

    static float[] square(float left, float top, float size, int square, boolean whiteBottom) {
        if (!Float.isFinite(left) || !Float.isFinite(top) || !Float.isFinite(size)
                || size <= 0 || square < 0 || square >= 64) return null;
        int file = square & 7, rank = square >> 3;
        int col = whiteBottom ? file : 7 - file, row = whiteBottom ? 7 - rank : rank;
        float cell = size / 8f;
        return new float[]{left + col * cell, top + row * cell,
                left + (col + 1) * cell, top + (row + 1) * cell};
    }

    /** Display scale, not an estimated win probability. Positive always favors White. */
    static float whiteShare(int cp) {
        if (cp >= 10000) return 1;
        if (cp <= -10000) return 0;
        return Math.max(.02f, Math.min(.98f, .5f + (float) Math.atan(cp / 350.0) / (float) Math.PI));
    }

    static int loss(int bestWhiteCp, int afterWhiteCp, boolean moverWhite) {
        return Math.max(0, (bestWhiteCp - afterWhiteCp) * (moverWhite ? 1 : -1));
    }

    static Quality played(boolean engineMove, int priorMoverCp, int loss, int afterMoverCp) {
        if (engineMove && loss < 25) return Quality.BEST;
        if (priorMoverCp >= 150 && afterMoverCp <= 50 && loss >= 150) return Quality.MISS;
        if (loss >= 250) return Quality.BLUNDER;
        if (loss >= 150) return Quality.MISTAKE;
        if (loss >= 100) return Quality.INACCURACY;
        if (loss >= 50) return Quality.GOOD;
        return Quality.EXCELLENT;
    }

    /** Positive labels require a verified near-best candidate, never an unsearched guess. */
    static Quality verified(ChessPosition pos, String move, String liteMove, String pv,
                            int baselineWhiteCp, int candidateWhiteCp, Integer runnerWhiteCp, int depth) {
        int sign = pos.whiteToMove ? 1 : -1;
        int baseline = baselineWhiteCp * sign, candidate = candidateWhiteCp * sign;
        int loss = Math.max(0, baseline - candidate);
        if (loss >= 25) return played(false, baseline, loss, candidate);
        if (book(pos, move)) return Quality.BOOK;
        if (!move.equals(liteMove)) return Quality.EXCELLENT;
        if (runnerWhiteCp == null) return Quality.BEST;
        return recommendation(pos, move, pv, candidate, runnerWhiteCp * sign, depth);
    }

    static Quality recommendation(ChessPosition pos, String move, String pv,
                                  int bestMoverCp, int runnerMoverCp, int depth) {
        if (book(pos, move)) return Quality.BOOK;
        // A conservative local sacrifice heuristic: only label a searched line, never
        // color a merely hanging piece "brilliant". The UI discloses this distinction.
        if (depth >= 12 && bestMoverCp >= 0 && bestMoverCp - runnerMoverCp >= 30
                && pv != null && pv.startsWith(move + " ") && searchedSacrifice(pos, pv)) return Quality.BRILLIANT;
        if (depth >= 10 && bestMoverCp - runnerMoverCp >= 120) return Quality.GREAT;
        return Quality.BEST;
    }

    private static boolean searchedSacrifice(ChessPosition pos, String pv) {
        if (pv == null) return false;
        String[] line = pv.trim().split("\\s+");
        if (line.length < 4) return false;
        boolean white = pos.whiteToMove;
        int initial = material(pos, white);
        ChessPosition p = pos;
        for (int i = 0; i < Math.min(4, line.length); i++) {
            ChessPosition next = null;
            for (ChessPosition.Move m : p.legalMoves())
                if (m.uci().equals(line[i])) { next = p.apply(m); break; }
            if (next == null) return false;
            p = next;
        }
        return material(p, white) <= initial - 2;
    }

    private static int material(ChessPosition pos, boolean white) {
        int value = 0;
        for (char p : pos.board()) {
            int n;
            switch (Character.toLowerCase(p)) {
                case 'p': n = 1; break;
                case 'n': case 'b': n = 3; break;
                case 'r': n = 5; break;
                case 'q': n = 9; break;
                default: n = 0;
            }
            value += Character.isUpperCase(p) == white ? n : -n;
        }
        return value;
    }

    /** Small explicitly named opening seed, not an exhaustive opening database. */
    private static boolean book(ChessPosition position, String move) {
        if (position.fen().equals(ChessPosition.START_FEN))
            return "e2e4 d2d4 c2c4 g1f3".contains(move) && UciEngine.validMove(move);
        String[] lines = {
                "e2e4 e7e5 g1f3 b8c6 f1b5 a7a6",
                "e2e4 c7c5 g1f3 d7d6 d2d4 c5d4",
                "e2e4 e7e6 d2d4 d7d5",
                "e2e4 c7c6 d2d4 d7d5",
                "d2d4 d7d5 c2c4 e7e6",
                "d2d4 g8f6 c2c4 e7e6",
                "c2c4 e7e5", "g1f3 d7d5"
        };
        for (String line : lines) {
            ChessPosition p = ChessPosition.start();
            for (String u : line.split(" ")) {
                if (p.fen().equals(position.fen()) && u.equals(move)) return true;
                ChessPosition next = null;
                for (ChessPosition.Move m : p.legalMoves()) if (m.uci().equals(u)) { next = p.apply(m); break; }
                if (next == null) break;
                p = next;
            }
        }
        return false;
    }

    private AnalysisStyle() { }
}
