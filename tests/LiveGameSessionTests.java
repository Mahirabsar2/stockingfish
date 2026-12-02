package dev.stockingfish.app;

/** Explicit seeds preserve hidden rights; recovered played plies feed the same game's analyst. */
public final class LiveGameSessionTests {
    private static int checks;
    private static void check(boolean ok, String message) { checks++; if (!ok) throw new AssertionError(message); }
    public static void main(String[] args) throws Exception {
        PgnGame midgame = PgnGame.parse("1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 *");
        LiveGameSession session = new LiveGameSession(midgame);
        GameTracker tracker = new GameTracker();
        tracker.seed(session.position());
        check(tracker.observeBoth(midgame.position(6).board(), 1, 0).confirmed, "explicit PGN seeds a game already in progress");
        ChessPosition next = session.position().apply(session.position().move("Ba4"));
        GameTracker.State moved = tracker.observeBoth(next.board(), 1, 1000);
        check(session.accept(moved) == 1, "one observed move appended to seeded game");
        check(session.snapshot().moves.size() == 7, "earlier explicit PGN retained");
        check(session.accept(moved) == 0, "same confirmation does not duplicate a ply");
        check(session.snapshot().position(7).fen().equals(next.fen()), "exact hidden FEN state retained");
        PgnGame detached = session.snapshot(); detached.play("Nf6");
        check(session.snapshot().moves.size() == 7, "snapshot does not mutate live history");

        ChessPosition frc = ChessPosition.fromFen("4k3/8/8/8/8/8/8/R1K4R w HA - 0 1");
        tracker = new GameTracker(); tracker.seed(frc);
        check(tracker.observeBoth(frc.board(), 1, 0).confirmed, "explicit Chess960 start supported");
        check(tracker.position().fen().equals(frc.fen()), "file-letter castling rights not guessed or lost");
        check(!tracker.observeBoth(ChessPosition.start().board(), 1, 1).confirmed, "custom seed never silently resets to standard");
        session = new LiveGameSession(new PgnGame(frc));
        ChessPosition castle = frc.apply(frc.move("O-O"));
        check(session.accept(tracker.observeBoth(castle.board(), 1, 2)) == 1, "Chess960 observed castle recorded");

        tracker = new GameTracker(); tracker.seed(ChessPosition.start());
        session = new LiveGameSession(new PgnGame());
        PgnGame missed = PgnGame.parse("1. e4 d5 2. exd5 Qxd5 *");
        GameTracker.State recovered = tracker.observeBoth(missed.position(4).board(), 1, 2000);
        check(session.accept(recovered) == 4, "all four uniquely recovered plies recorded for analysis");
        check(session.snapshot().moves.equals(missed.moves), "no recovered played move dropped");
        check(session.accept(new GameTracker.State(false, null, true, "uncertain", "")) < 0, "uncertain observation cannot alter game");
        check(session.accept(new GameTracker.State(true, ChessPosition.start(), true, "bad path", "e7e5")) < 0, "inconsistent path cannot alter game");
        check(session.position().fen().equals(missed.position(4).fen()), "failed append is atomic");
        System.out.println("PASS " + checks + " seeded live-game assertions");
    }
}
