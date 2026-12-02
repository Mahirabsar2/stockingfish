package dev.stockingfish.app;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

/** Bounded local chess metadata. No captures, account data or raw screen text. */
final class SessionLog {
    private static final int MAX = 300, MAX_FILE = 48 * 1024;
    private static final ArrayDeque<String> EVENTS = new ArrayDeque<>();
    private static final ArrayDeque<String> RECOGNITION = new ArrayDeque<>();
    private static final ArrayDeque<String> PERFORMANCE = new ArrayDeque<>();
    private static File file;
    private static long recordedAt;
    private static boolean enabled = true;
    static synchronized void enabled(boolean value) { enabled = value; }

    static synchronized void initialize(File destination) {
        if (file != null && file.equals(destination)) return;
        file = destination;
        EVENTS.clear(); RECOGNITION.clear(); PERFORMANCE.clear();
        if (file != null && file.isFile()) {
            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) { EVENTS.addLast(line); while (EVENTS.size() > MAX) EVENTS.removeFirst(); }
            } catch (Exception ignored) { }
        }
        if (file != null) {
            loadJsonLines(new File(file.getPath() + ".recognition.jsonl"), RECOGNITION, 64, true);
            loadJsonLines(new File(file.getPath() + ".performance.jsonl"), PERFORMANCE, 128, false);
        }
    }

    static synchronized void add(String type, String message) {
        if (!enabled) return;
        String safeType = safe(type, 16).toUpperCase(Locale.ROOT);
        String safeMessage = safe(message, 180);
        recordedAt = System.currentTimeMillis();
        String stamp = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(recordedAt));
        EVENTS.addLast(stamp + "  " + safeType + "  " + safeMessage);
        while (EVENTS.size() > MAX) EVENTS.removeFirst();
        persist();
    }

    static synchronized void recognition(RecognitionConfidence confidence, boolean whiteBottom, boolean orientationConfirmed, boolean accepted) {
        if (!enabled || confidence == null) return;
        recordedAt = System.currentTimeMillis();
        RECOGNITION.addLast(confidence.json(whiteBottom, orientationConfirmed, accepted));
        while (RECOGNITION.size() > 64) RECOGNITION.removeFirst();
        persistStructured();
    }
    static synchronized void performance(UciEngine.Info info) {
        if (!enabled || info == null) return;
        recordedAt = System.currentTimeMillis();
        boolean mate = info.score != null && info.score.label.matches("M[+-]?[0-9]+");
        PERFORMANCE.addLast("{\"capturedAt\":" + recordedAt + ",\"depth\":" + nullable(info.depth)
                + ",\"seldepth\":" + nullable(info.seldepth) + ",\"nodes\":" + nullable(info.nodes)
                + ",\"nps\":" + nullable(info.nps) + ",\"knps\":" + (info.nps < 0 ? "null" : Double.toString(info.nps / 1000.0))
                + ",\"timeMs\":" + nullable(info.millis) + ",\"scoreWhiteCp\":" + (info.score == null || mate ? "null" : info.score.whiteCp)
                + ",\"mateWhite\":" + (mate ? Integer.toString(Integer.parseInt(info.score.label.substring(1))) : "null") + "}");
        while (PERFORMANCE.size() > 128) PERFORMANCE.removeFirst();
        persistStructured();
    }

    /** Export numeric metadata and event types only; arbitrary error/messages remain local. */
    static synchronized String json() {
        StringBuilder out = new StringBuilder("{\"schema\":1,\"recordedAt\":").append(recordedAt).append(",\"events\":[");
        boolean comma = false;
        for (String row : EVENTS) {
            if (comma) out.append(','); comma = true;
            String[] fields = row.split("  ", 3);
            out.append("{\"time\":").append(quote(fields[0])).append(",\"type\":")
                    .append(quote(fields.length > 1 ? fields[1] : "INFO")).append('}');
        }
        return out.append("],\"recognition\":[").append(String.join(",", RECOGNITION))
                .append("],\"performance\":[").append(String.join(",", PERFORMANCE)).append("]}").toString();
    }
    static synchronized int size() { return EVENTS.size(); }
    static synchronized String text(String filter) {
        StringBuilder out = new StringBuilder();
        String wanted = filter == null ? "" : filter.trim().toUpperCase(Locale.ROOT);
        for (String event : EVENTS)
            if (wanted.isEmpty() || event.contains("  " + wanted + "  ")) out.append(event).append('\n');
        return out.toString();
    }
    static synchronized void clear() {
        EVENTS.clear(); RECOGNITION.clear(); PERFORMANCE.clear(); recordedAt = 0;
        if (file != null) { write(file, new byte[0]); persistStructured(); }
    }
    private static String nullable(long value) { return value < 0 ? "null" : Long.toString(value); }
    private static String quote(String value) {
        return '"' + safe(value, 40).replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }
    private static String safe(String text, int max) {
        if (text == null) return "";
        String value = text.replaceAll("[\\r\\n\\t]", " ").replaceAll("[^ -~]", "?").trim();
        return value.length() > max ? value.substring(0, max) : value;
    }
    private static void write(File target, byte[] bytes) {
        try {
            File parent = target.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) return;
            try (FileOutputStream out = new FileOutputStream(target, false)) { out.write(bytes); }
        } catch (Exception ignored) { }
    }
    private static void persist() {
        if (file == null) return;
        byte[] bytes = text("").getBytes(StandardCharsets.UTF_8);
        int start = Math.max(0, bytes.length - MAX_FILE);
        write(file, java.util.Arrays.copyOfRange(bytes, start, bytes.length));
        persistStructured();
    }
    private static void persistStructured() {
        if (file == null) return;
        write(new File(file.getPath() + ".recognition.jsonl"), lines(RECOGNITION));
        write(new File(file.getPath() + ".performance.jsonl"), lines(PERFORMANCE));
        write(new File(file.getPath() + ".json"), (json() + "\n").getBytes(StandardCharsets.UTF_8));
    }
    private static byte[] lines(ArrayDeque<String> rows) {
        return (rows.isEmpty() ? "" : String.join("\n", rows) + "\n").getBytes(StandardCharsets.UTF_8);
    }
    private static void loadJsonLines(File source, ArrayDeque<String> rows, int limit, boolean recognition) {
        // Only our numeric schema may enter an export after restart; never echo arbitrary stored text.
        if (!source.isFile() || source.length() > 1024 * 1024) return;
        String number = "(?:null|-?[0-9]+(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?)";
        String square = "\\{\"square\":\"(?:[a-h][1-8]|visual-(?:[0-9]|[1-5][0-9]|6[0-3]))\",\"piece\":\"[.KQRBNPkqrbnp?]\",\"confidence\":" + number + "\\}";
        String schema = recognition
                ? "\\{\"capturedAt\":[0-9]{1,19},\"source\":\"(?:ONNX|Theme|Unknown)\",\"accepted\":(?:true|false),\"orientationConfirmed\":(?:true|false),\"whiteBottom\":(?:true|false|null),\"squares\":\\[" + square + "(?:," + square + "){63}\\]\\}"
                : "\\{\"capturedAt\":[0-9]{1,19},\"depth\":" + number + ",\"seldepth\":" + number + ",\"nodes\":" + number + ",\"nps\":" + number + ",\"knps\":" + number + ",\"timeMs\":" + number + ",\"scoreWhiteCp\":" + number + ",\"mateWhite\":" + number + "\\}";
        java.util.regex.Pattern valid = java.util.regex.Pattern.compile(schema);
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(source))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.length() > 16384 || !valid.matcher(line).matches()) continue;
                long timestamp;
                try { timestamp = Long.parseLong(line.substring(14, line.indexOf(','))); }
                catch (NumberFormatException invalid) { continue; }
                rows.addLast(line);
                while (rows.size() > limit) rows.removeFirst();
                recordedAt = Math.max(recordedAt, timestamp);
            }
        } catch (java.io.IOException ignored) { }
    }
    private SessionLog() { }
}
