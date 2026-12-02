package dev.stockingfish.app;

/** A captured game starts from explicit history, never from guessed side/rights. */
final class LiveGameSession {
    private PgnGame game;
    LiveGameSession(PgnGame seed) { game = PgnGame.parse(seed.export()); }
    synchronized ChessPosition position() { return game.position(game.moves.size()); }
    synchronized PgnGame snapshot() { return PgnGame.parse(game.export()); }
    /** Returns appended plies, zero for an unchanged board, or -1 without mutation. */
    synchronized int accept(GameTracker.State observation) {
        if (observation == null || !observation.confirmed || observation.position == null) return -1;
        if (observation.position.fen().equals(position().fen())) return 0;
        if (observation.move == null || observation.move.isEmpty()) return -1;
        try {
            PgnGame next = snapshot();
            int before = next.moves.size();
            for (String move : observation.move.split(" ")) next.play(move);
            if (!next.position(next.moves.size()).fen().equals(observation.position.fen())) return -1;
            game = next;
            return next.moves.size() - before;
        } catch (IllegalArgumentException invalid) { return -1; }
    }
}
