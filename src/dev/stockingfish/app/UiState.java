package dev.stockingfish.app;

/** Pure presentation rules shared by the activity, overlay and JVM tests. */
final class UiState {
    static final String VERSION = "3.0.0-preview.1";
    private UiState() { }

    static int depth(int value) { return Math.max(4, Math.min(20, value)); }
    static int thinkMillis(int value) { return Math.max(150, Math.min(3000, value)); }

    static String sessionTitle(boolean running, boolean practice, boolean overlay) {
        if (running) return practice ? "Screen scan is active" : "Recommendations paused";
        if (!practice) return "Practice mode is off";
        return overlay ? "Ready when you are" : "One permission to go";
    }

    static String moveLabel(String move) {
        if (!UciEngine.validMove(move)) return "Waiting for a verified move";
        return move.substring(0, 2) + "  –  " + move.substring(2, 4)
                + (move.length() == 5 ? " = " + Character.toUpperCase(move.charAt(4)) : "");
    }

    static String confidenceLabel(float confidence) {
        if (!Float.isFinite(confidence) || confidence <= 0) return "Not confirmed";
        return Math.round(Math.min(1, confidence) * 100) + "% recognition";
    }
}
