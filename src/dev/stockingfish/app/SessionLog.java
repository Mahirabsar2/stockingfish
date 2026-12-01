package dev.stockingfish.app;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;

/** Bounded, local metadata log. Never stores captures, positions or screen text. */
final class SessionLog {
    private static final int MAX = 300, MAX_FILE = 48 * 1024;
    private static final ArrayDeque<String> EVENTS = new ArrayDeque<>();
    private static File file;
    private static boolean enabled = true;
    static synchronized void enabled(boolean value) { enabled = value; }

    static synchronized void initialize(File destination) {
        if (file != null && file.equals(destination)) return;
        file = destination;
        if (file != null && file.isFile()) {
            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) { EVENTS.addLast(line); while (EVENTS.size() > MAX) EVENTS.removeFirst(); }
            } catch (Exception ignored) { }
        }
    }

    static synchronized void add(String type, String message) {
        if (!enabled) return;
        String safeType = safe(type, 16).toUpperCase(Locale.ROOT);
        String safeMessage = safe(message, 180);
        String stamp = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String entry = stamp + "  " + safeType + "  " + safeMessage;
        EVENTS.addLast(entry);
        while (EVENTS.size() > MAX) EVENTS.removeFirst();
        persist();
    }

    static synchronized int size() { return EVENTS.size(); }
    static synchronized String text(String filter) {
        StringBuilder out = new StringBuilder();
        String wanted = filter == null ? "" : filter.trim().toUpperCase(Locale.ROOT);
        for (String event : EVENTS)
            if (wanted.isEmpty() || event.contains("  " + wanted + "  ")) out.append(event).append('\n');
        return out.toString();
    }
    static synchronized void clear() { EVENTS.clear(); if (file != null) { try (FileOutputStream out = new FileOutputStream(file)) { out.flush(); } catch (Exception ignored) { } } }

    private static String safe(String text, int max) {
        if (text == null) return "";
        String value = text.replaceAll("[\\r\\n\\t]", " ").replaceAll("[^ -~]", "?").trim();
        return value.length() > max ? value.substring(0, max) : value;
    }

    private static void persist() {
        if (file == null) return;
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) return;
            byte[] bytes = text("").getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream out = new FileOutputStream(file, false)) {
                int start = Math.max(0, bytes.length - MAX_FILE);
                out.write(bytes, start, bytes.length - start);
            }
        } catch (Exception ignored) { }
    }
    private SessionLog() { }
}
