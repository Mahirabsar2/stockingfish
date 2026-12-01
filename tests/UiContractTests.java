package dev.stockingfish.app;

/** Android-free regression checks for the UI's real readiness and engine controls. */
public final class UiContractTests {
    private static int count;
    private static void check(boolean value, String label) {
        count++;
        if (!value) throw new AssertionError(label);
    }
    public static void main(String[] args) {
        check(UiState.depth(-9) == 4, "minimum depth");
        check(UiState.depth(99) == 20, "maximum depth");
        check(UiState.depth(12) == 12, "saved depth");
        check(UiState.thinkMillis(-1) == 100, "minimum thinking time");
        check(UiState.thinkMillis(99999) == 5000, "maximum thinking time");
        check(UiState.thinkMillis(750) == 750, "saved thinking time");
        check(UiState.thinkMillis(1200) == 1200, "fractional quick time");
        check(UciEngine.maximumStrengthCommand().equals("setoption name Skill Level value 20\nsetoption name UCI_LimitStrength value false\nsetoption name Ponder value false"), "maximum strength locked for both engines");
        check(UiState.VERSION.equals("4.0.0"), "classification and recognition resilience version");
        check(UiState.scanOverlayVisibility(false) == 0, "overlay stays visible while scanning");
        check(UiState.scanOverlayVisibility(true) == 8, "overlay hides only when stopped");
        check(UiState.targetMatches("com.android.chrome", false), "browser target allowed");
        check(UiState.targetMatches("com.chess", true), "app target allowed");
        check(!UiState.targetMatches("com.android.systemui", false), "system target blocked");
        check(UiState.sessionTitle(false, false, false).equals("Practice mode is off"), "consent off");
        check(UiState.sessionTitle(false, true, false).equals("One permission to go"), "overlay missing");
        check(UiState.sessionTitle(false, true, true).equals("Ready when you are"), "ready is not scanning");
        check(UiState.sessionTitle(true, true, true).equals("Screen scan is active"), "capture active");
        check(UiState.sessionTitle(true, false, true).equals("Recommendations paused"), "running without consent");
        check(UiState.moveLabel("").equals("Waiting for a verified move"), "no invented best move");
        check(UiState.moveLabel(null).equals("Waiting for a verified move"), "null move");
        check(UiState.moveLabel("e2e4").equals("e2  –  e4"), "readable legal move");
        check(UiState.moveLabel("a7a8q").equals("a7  –  a8 = Q"), "promotion label");
        check(UiState.moveLabel("e2e9").equals("Waiting for a verified move"), "bad move hidden");
        check(UiState.confidenceLabel(0).equals("Not confirmed"), "no invented confidence");
        check(UiState.confidenceLabel(Float.NaN).equals("Not confirmed"), "NaN confidence");
        check(UiState.confidenceLabel(.945f).equals("95% recognition"), "rounded confidence");
        check(UiState.confidenceLabel(2f).equals("100% recognition"), "clamped confidence");
        check(UiState.gradeLegend(AnalysisStyle.Quality.BRILLIANT).equals("Brilliant · #25C3A3"), "indicator uses exact grade color");
        check(UiState.gradeLegend(AnalysisStyle.Quality.GREAT).equals("Great · #749ABF"), "guide displays exact steel blue");
        System.out.println("PASS " + count + " UI contract assertions");
    }
}
