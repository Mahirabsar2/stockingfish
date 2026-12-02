package dev.stockingfish.app;

import java.util.List;

/**
 * Transparent board-complexity time heuristic, not an engine-strength setting.
 * The configured live value is a ceiling. Normal starts target 1 second;
 * forced moves use 0.5 seconds and branching/tactical positions use more time.
 * No depth, node, NPS or skill setting is involved. Deep analysis bypasses this policy.
 */
final class LiveSearchBudget {
    static int millis(ChessPosition position, int configuredMaximum) {
        int ceiling = Math.max(500, Math.min(2000, configuredMaximum));
        List<ChessPosition.Move> moves = position.legalMoves();
        if (moves.size() <= 1) return 500;
        char[] board = position.board();
        int forcing = 0;
        for (ChessPosition.Move move : moves) {
            if (!move.castle && (board[move.to] != '.' || move.ep || move.promotion != 0)) forcing++;
        }
        int target = 500 + Math.min(1000, moves.size() * 25)
                + Math.min(500, forcing * 75)
                + (position.inCheck(position.whiteToMove) ? 500 : 0);
        return Math.min(ceiling, Math.min(2000, target));
    }
    private LiveSearchBudget() { }
}
