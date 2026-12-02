package dev.stockingfish.app;

import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;

/** Confidence is observed data; masked and unavailable squares must never become certain. */
public final class ConfidenceDiagnosticsTests {
    private static int checks;
    private static void check(boolean ok, String reason) {
        checks++;
        if (!ok) throw new AssertionError(reason);
    }
    public static void main(String[] args) throws Exception {
        char[] board = ChessPosition.start().board();
        float[] values = new float[64];
        Arrays.fill(values, .875f);
        board[0] = '?'; values[1] = Float.NaN; values[2] = 2;
        RecognitionConfidence snapshot = new RecognitionConfidence(board, values, "ONNX");
        board[3] = '?'; values[3] = 0;
        check(snapshot.confidence(3) == .875f, "confidence snapshot owns a defensive copy");
        check(Float.isNaN(snapshot.confidence(0)), "unknown piece cannot acquire a fabricated confidence");
        check(Float.isNaN(snapshot.confidence(1)), "missing measurement retained as unavailable");
        check(Float.isNaN(snapshot.confidence(2)), "invalid probability retained as unavailable");
        String white = snapshot.json(true, true, true);
        String black = snapshot.json(false, true, false);
        check(white.contains("\"square\":\"a1\",\"piece\":\"?\",\"confidence\":null"), "unknown canonical square explicitly unavailable");
        check(black.contains("\"square\":\"h8\",\"piece\":\"?\",\"confidence\":null"), "flipped orientation maps confidence with the same piece");
        check(snapshot.json(true, false, false).contains("\"square\":\"visual-0\""), "unconfirmed orientation not presented as canonical");
        check(!white.contains("NaN") && !white.contains("Infinity"), "valid JSON numeric domain");
        check(white.contains("\"accepted\":true") && black.contains("\"accepted\":false"), "recognition acceptance distinguished from observed confidence");
        File destination = File.createTempFile("stockingfish-diagnostics", ".log");
        File structured = new File(destination.getPath() + ".json");
        try {
            SessionLog.initialize(destination); SessionLog.clear(); SessionLog.enabled(true);
            SessionLog.add("ERROR", "private/path/account must remain local");
            SessionLog.recognition(snapshot, true, true, false);
            UciEngine.Info stats = new UciEngine.Info(1, 21, 31, 123456, 234567, 900, "e2e4", new UciEngine.Score(12, "+0.12"), null);
            SessionLog.performance(stats);
            String json = SessionLog.json();
            check(json.contains("\"schema\":1") && json.contains("\"recognition\":"), "versioned structured diagnostics");
            check(json.contains("\"nodes\":123456") && json.contains("\"nps\":234567"), "actual engine measurements retained");
            check(!json.contains("private/path/account") && !json.contains("e2e4"), "raw messages and positions excluded from diagnostic export");
            File performanceFile = new File(destination.getPath() + ".performance.jsonl");
            check(structured.isFile() && Files.readString(structured.toPath()).contains("\"confidence\":0.875"), "per-square confidence persists locally");
            check(performanceFile.isFile() && Files.readString(performanceFile.toPath()).contains("\"nodes\":123456"), "engine performance persists locally");
            SessionLog.initialize(null); SessionLog.initialize(destination);
            String reloaded = SessionLog.json();
            check(reloaded.contains("\"confidence\":0.875") && reloaded.contains("\"nodes\":123456"), "diagnostic values survive a process-local reinitialization");
            if (args.length > 0) Files.writeString(java.nio.file.Path.of(args[0]), json + "\n");
            SessionLog.enabled(false);
            String before = SessionLog.json();
            SessionLog.recognition(snapshot, false, true, true); SessionLog.performance(null);
            check(before.equals(SessionLog.json()), "diagnostics opt-out prevents numeric collection too");
            SessionLog.enabled(true);
            SessionLog.performance(new UciEngine.Info(1, 22, 30, 10, 1000, 10, "e2e4", new UciEngine.Score(10000, "M+3"), null));
            check(SessionLog.json().contains("\"mateWhite\":3") && SessionLog.json().contains("\"scoreWhiteCp\":null"), "mate is not exported as a fabricated centipawn score");
            SessionLog.clear();
            check(!SessionLog.json().contains("0.875"), "clear removes stored confidence");
            check(!Files.readString(structured.toPath()).contains("0.875"), "clear removes persisted confidence");
        } finally { destination.delete(); structured.delete(); }
        System.out.println("PASS " + checks + " confidence/structured-diagnostics assertions");
    }
}
