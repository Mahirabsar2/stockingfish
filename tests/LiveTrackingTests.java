package dev.stockingfish.app;

/** Regression cases for missed frames, safe recovery and persistent overlay rendering. */
public final class LiveTrackingTests {
    private static int count;
    private static void check(boolean value, String label) {
        count++;
        if (!value) throw new AssertionError(label);
    }
    private static ChessPosition play(ChessPosition p, String... moves) {
        return CoreTests.play(p, moves);
    }
    public static void main(String[] args) {
        GameTracker tracker = new GameTracker();
        check(tracker.observe(ChessPosition.start().board(), true, 1, 0).confirmed, "known start");
        ChessPosition three = play(ChessPosition.start(), "e2e4", "d7d5", "e4d5");
        check(tracker.observe(three.board(), true, 1, 1000).confirmed, "recover three missed plies without restarting capture");
        check(tracker.position().fen().equals(three.fen()), "three-ply exact hidden state");
        tracker = new GameTracker();
        tracker.observe(ChessPosition.start().board(), true, 1, 0);
        ChessPosition four = play(three, "d8d5");
        check(tracker.observe(four.board(), true, 1, 1000).confirmed, "recover four missed plies");
        check(tracker.position().fen().equals(four.fen()), "four-ply exact hidden state");
        String known = tracker.position().fen();
        check(!tracker.observe(ChessPosition.start().board(), true, .4f, 1100).confirmed, "uncertain frame rejected before recovery");
        check(tracker.position().fen().equals(known), "uncertainty preserves legal history");
        check(tracker.observe(four.board(), true, .99f, 1500).confirmed, "recover same known position after uncertainty");
        char[] rotated = new char[64];
        for (int i = 0; i < 64; i++) rotated[63 - i] = four.board()[i];
        check(tracker.observeBoth(rotated, 1, 1700).confirmed && !tracker.whiteBottom(), "orientation recovery");
        check(tracker.observe(ChessPosition.start().board(), true, 1, 2000).confirmed, "new game recovery");
        ChessPosition ambiguous = play(ChessPosition.start(), "e2e4", "g8f6", "g1f3", "b8c6");
        check(!tracker.observe(ambiguous.board(), true, 1, 2400).confirmed,
                "different legal histories with different halfmove clocks are not guessed");
        check(tracker.position().fen().equals(ChessPosition.start().fen()), "ambiguous recovery preserves confirmed FEN");
        check(!tracker.observeBoth(null, 1, 2500).confirmed, "missing frame is rejected");
        check(!tracker.observeBoth(ChessPosition.start().board(), Float.NaN, 2600).confirmed,
                "nonfinite confidence never confirms a frame");
        GameTracker maskedTracker = new GameTracker();
        char[] maskedStart = ChessPosition.start().board();
        maskedStart[12] = '?';
        check(!maskedTracker.observeBoth(maskedStart, 1, 0).confirmed, "unknown pixels never bootstrap history");
        maskedTracker.observeBoth(ChessPosition.start().board(), 1, 0);
        check(maskedTracker.previewBoth(maskedStart,1).confirmed, "opaque recoloring previews the same legal board without flashing");
        check(maskedTracker.position().fen().equals(ChessPosition.START_FEN), "preview never advances legal history");
        char[] maskedMoved = play(ChessPosition.start(), "e2e4").board();
        maskedMoved[12] = '?';
        check(maskedTracker.observeBoth(maskedMoved, 1, 1000).confirmed, "opaque previous piece mask permits uniquely proven move");
        check(maskedTracker.position().fen().equals(play(ChessPosition.start(), "e2e4").fen()), "masked replay exact FEN");
        char[] twoUnknown = maskedMoved.clone(); twoUnknown[13] = '?';
        check(!maskedTracker.observeBoth(twoUnknown, 1, 1100).confirmed, "two unknown squares never accepted");
        GameTracker illegalMask = new GameTracker();
        illegalMask.observeBoth(ChessPosition.start().board(), 1, 0);
        char[] illegal = maskedStart.clone(); illegal[4] = '.';
        check(!illegalMask.observeBoth(illegal, 1, 1200).confirmed, "unknown square cannot conceal illegal visible king removal");
        String midgame = "r1bqkbnr/1pp1pppp/p1n5/3p4/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3";
        GameTracker seeded = new GameTracker();
        ChessPosition exact = ChessPosition.fromFen(midgame); seeded.seed(exact);
        check(seeded.observeBoth(exact.board(), 1, 3000).confirmed, "explicit midgame FEN seeds confirmed history");
        check(seeded.position().fen().equals(exact.fen()), "FEN side, rights, en-passant and clocks retained");
        check(!seeded.observeBoth(ChessPosition.start().board(), 1, 3100).confirmed, "a seeded midgame never resets to standard start");
        System.out.println("PASS " + count + " live tracking assertions");
    }
}
