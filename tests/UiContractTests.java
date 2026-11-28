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
        check(UiState.thinkMillis(-1) == 150, "minimum thinking time");
        check(UiState.thinkMillis(99999) == 3000, "maximum thinking time");
        check(UiState.thinkMillis(900) == 900, "saved thinking time");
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
        System.out.println("PASS " + count + " UI contract assertions");
    }
}
