package dev.stockingfish.app;

/** Pure presentation rules shared by the activity, overlay and JVM tests. */
final class UiState {
    static final String VERSION = "4.0.0";
    private UiState() { }

    static int depth(int value) { return Math.max(4, Math.min(20, value)); }
    static int thinkMillis(int value) { return Math.max(100, Math.min(5000, value)); }
    static int scanOverlayVisibility(boolean stopped) { return stopped ? 8 : 0; }
    static String gradeLegend(AnalysisStyle.Quality quality){return quality.label+" · #"+String.format(java.util.Locale.ROOT,"%06X",quality.color&0xffffff);}

    static boolean targetMatches(String pkg, boolean appOnly) {
        if ("com.chess".equals(pkg) || "com.chess.android".equals(pkg)) return true;
        return !appOnly && ("com.android.chrome".equals(pkg) || "org.mozilla.firefox".equals(pkg)
                || "com.sec.android.app.sbrowser".equals(pkg) || "com.microsoft.emmx".equals(pkg)
                || "com.brave.browser".equals(pkg));
    }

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
