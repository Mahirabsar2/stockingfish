package dev.stockingfish.app;

/** Short, bounded visual continuity. Retained evaluation is explicitly not a current recommendation. */
final class LiveDisplayState {
    static final long MOVE_GRACE_MS = 1200, EVALUATION_GRACE_MS = 10000;
    private long confirmedAt = -1;
    private boolean changed;
    void confirm(long now) { confirmedAt = now; changed = false; }
    void softFailure() { /* Do not restart the grace period on repeated bad frames. */ }
    void changed() { changed = true; }
    void clear() { confirmedAt = -1; changed = true; }
    boolean moveVisible(long now) {
        return !changed && confirmedAt >= 0 && now >= confirmedAt && now - confirmedAt <= MOVE_GRACE_MS;
    }
    boolean evaluationVisible(long now) {
        return confirmedAt >= 0 && now >= confirmedAt && now - confirmedAt < EVALUATION_GRACE_MS;
    }
}
