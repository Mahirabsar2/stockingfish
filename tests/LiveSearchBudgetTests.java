package dev.stockingfish.app;

/** The live time policy changes time only, never UCI strength, depth or throughput. */
public final class LiveSearchBudgetTests {
    private static int checks;
    private static void check(boolean ok, String reason) {
        checks++;
        if (!ok) throw new AssertionError(reason);
    }
    public static void main(String[] args) {
        ChessPosition start = ChessPosition.start();
        check(LiveSearchBudget.millis(start, 2000) == 1000, "ordinary start targets one second");
        check(LiveSearchBudget.millis(start, 500) == 500, "respect configured minimum maximum");
        check(LiveSearchBudget.millis(start, 750) == 750, "respect intermediate configured maximum");
        check(LiveSearchBudget.millis(start, 100000) <= 2000, "hard live ceiling is two seconds");
        check(LiveSearchBudget.millis(start, -1) == 500, "invalid legacy low value clamps safely");
        ChessPosition forced = ChessPosition.fromFen("7k/5K2/6R1/8/8/8/8/8 b - - 0 1");
        check(forced.legalMoves().size() == 1, "fixture has one legal move");
        check(LiveSearchBudget.millis(forced, 2000) == 500, "forced move needs minimum live time");
        ChessPosition tactical = ChessPosition.fromFen("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1");
        check(LiveSearchBudget.millis(tactical, 2000) > LiveSearchBudget.millis(start, 2000), "branching and tactical choices receive longer time");
        check(LiveSearchBudget.millis(tactical, 1250) <= 1250, "complexity cannot override user's ceiling");
        for (int n = 0; n < 960; n++) {
            ChessPosition p = ChessPosition.chess960(n);
            int time = LiveSearchBudget.millis(p, 2000);
            check(time >= 500 && time <= 2000, "Chess960 budget stays bounded " + n);
        }
        System.out.println("PASS " + checks + " adaptive live-budget assertions");
    }
}
