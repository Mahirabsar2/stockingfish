package dev.stockingfish.app;

import java.util.*;

/** Deterministic JVM tests; generated positions here are test inputs, never app detections. */
public final class CoreTests {
    static int assertions;
    static void check(boolean ok, String label) { assertions++; if (!ok) throw new AssertionError(label); }
    static ChessPosition play(ChessPosition p, String... moves) {
        for (String u : moves) { ChessPosition next = null; for (ChessPosition.Move m : p.legalMoves()) if (m.uci().equals(u)) next = p.apply(m); if (next == null) throw new AssertionError("illegal test move " + u); p = next; } return p;
    }
    static long perft(ChessPosition p, int d) { if (d == 0) return 1; long n = 0; for (ChessPosition.Move m : p.legalMoves()) n += perft(p.apply(m), d - 1); return n; }
    public static void main(String[] args) throws Exception {
        ChessPosition start = ChessPosition.start();
        check(start.fen().equals(ChessPosition.START_FEN), "start FEN round trip");
        check(perft(start, 1) == 20, "perft 1"); check(perft(start, 2) == 400, "perft 2"); check(perft(start, 3) == 8902, "perft 3: checks, pins, pawns");
        ChessPosition p = play(start, "e2e4", "e7e5");
        check(p.fen().equals("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 2"), "full FEN from tracked moves");
        GameTracker tracker = new GameTracker();
        check(tracker.observe(p.board(), false, 1f, 0).confirmed, "bootstrap unique two-ply game");
        check(tracker.position().fen().equals(p.fen()), "bootstrap preserves exact hidden state");
        ChessPosition next = play(p, "g1f3");
        check(tracker.observe(next.board(), false, 1f, 1).confirmed, "legal move tracking");
        String preserved = tracker.position().fen();
        check(!tracker.observe(start.board(), false, .3f, 2).confirmed, "low confidence rejected");
        check(tracker.position().fen().equals(preserved), "last valid FEN preserved");
        GameTracker unknown = new GameTracker();
        check(!unknown.observe(ChessPosition.fromFen("4k3/8/8/8/8/8/8/4K3 w - - 0 1").board(), true, 1f, 0).confirmed, "unknown midgame never invents castling history");
        p = ChessPosition.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        check(perft(p,1) == 26, "castling legal move count");
        p = play(p, "e1g1", "e8c8");
        check(p.placement().equals("2kr3r/8/8/8/8/8/8/R4RK1"), "both castling directions relocate rook");
        check(p.fen().contains(" w - - 2 2"), "castling rights and clocks");
        p = ChessPosition.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2");
        p = play(p, "e5d6"); check(p.placement().equals("4k3/8/3P4/8/8/8/8/4K3"), "en passant removes captured pawn");
        p = ChessPosition.fromFen("4k3/P7/8/8/8/8/7p/4K3 w - - 0 1");
        int promotions = 0; for (ChessPosition.Move m : p.legalMoves()) if (m.uci().startsWith("a7a8")) promotions++;
        check(promotions == 4, "all four promotion pieces");
        p = play(p, "a7a8n", "h2h1q"); check(p.board()[56] == 'N' && p.board()[7] == 'q', "both promotion colours");
        p = ChessPosition.fromFen("4r1k1/8/8/8/8/8/4R3/4K3 w - - 0 1");
        boolean pin = true; for (ChessPosition.Move m : p.legalMoves()) if (m.uci().equals("e2a2")) pin = false;
        check(pin, "pinned rook cannot expose king");
        p = ChessPosition.fromFen("4k3/8/8/r4pPK/8/8/8/8 w - f6 0 1");
        boolean epPin = true; for (ChessPosition.Move m : p.legalMoves()) if (m.uci().equals("g5f6")) epPin = false;
        check(epPin, "en passant cannot expose king");
        for (String bad : new String[]{"8/8/8/8/8/8/8/8 w - - 0 1", "4k3/8/8/8/8/8/8/4K2P w - - 0 1"}) {
            boolean rejected = false; try { ChessPosition.fromFen(bad); } catch (IllegalArgumentException expected) { rejected = true; } check(rejected, "invalid board rejected");
        }
        StableGate gate = new StableGate();
        check(!gate.accept("A", 0, true), "first frame unconfirmed"); check(!gate.accept("B", 400, true), "animation resets stability");
        check(!gate.accept("B", 600, true), "wait minimum animation time"); check(gate.accept("B", 1050, true), "stable frames confirmed");
        check(!gate.accept("B", 1100, false), "occlusion invalidates stability");
        SessionState session = new SessionState(); long token = session.confirm("fen-A");
        check(!session.canPublish(token, "fen-A"), "practice opt-in required"); session.practice = true;
        check(session.canPublish(token, "fen-A"), "confirmed opt-in may publish"); session.invalidate();
        check(!session.canPublish(token, "fen-A"), "stale engine result rejected"); token = session.confirm("fen-A");
        check(session.canPublish(token, "fen-A"), "same FEN can recover"); session.stop();
        check(!session.canPublish(token, "fen-A"), "capture interruption rejects result");
        UciEngine.Score score = UciEngine.parseScore("info depth 12 score cp 123 pv e2e4", false);
        check(score != null && score.whiteCp == -123, "black-to-move evaluation converted to White");
        check(UciEngine.parseScore("info depth 3 score cp 20 lowerbound pv e2e4", true) == null, "bound is not exact eval");
        check(UciEngine.parseScore("info score mate -3", false).label.equals("M+3"), "mate perspective");
        check(!UciEngine.validMove("e2e9") && UciEngine.validMove("a7a8q"), "UCI move syntax");
        System.out.println("PASS " + assertions + " assertions; perft 20/400/8902");
    }
}
