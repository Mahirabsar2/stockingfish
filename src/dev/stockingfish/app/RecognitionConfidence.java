package dev.stockingfish.app;

/** Immutable observed square/piece confidence, distinct from legal-history reconstruction. */
final class RecognitionConfidence {
    private final char[] pieces;
    private final float[] values;
    private final String source;
    private final long capturedAt = System.currentTimeMillis();

    RecognitionConfidence(char[] pieces, float[] values, String source) {
        if (pieces == null || values == null || pieces.length != 64 || values.length != 64)
            throw new IllegalArgumentException("Confidence requires 64 observed squares");
        this.pieces = pieces.clone();
        this.values = values.clone();
        this.source = "ONNX".equals(source) ? "ONNX" : "Theme".equals(source) ? "Theme" : "Unknown";
        for (int i = 0; i < 64; i++) {
            if (".KQRBNPkqrbnp?".indexOf(this.pieces[i]) < 0) this.pieces[i] = '?';
            if (this.pieces[i] == '?' || !Float.isFinite(this.values[i]) || this.values[i] < 0 || this.values[i] > 1)
                this.values[i] = Float.NaN;
        }
    }
    float confidence(int visualSquare) { return values[visualSquare]; }

    /** Unknown orientation keeps visual indices; no canonical coordinates are invented. */
    String json(boolean whiteBottom, boolean orientationConfirmed, boolean accepted) {
        StringBuilder out = new StringBuilder("{\"capturedAt\":").append(capturedAt)
                .append(",\"source\":\"").append(source).append("\",\"accepted\":").append(accepted)
                .append(",\"orientationConfirmed\":").append(orientationConfirmed)
                .append(",\"whiteBottom\":").append(orientationConfirmed ? Boolean.toString(whiteBottom) : "null")
                .append(",\"squares\":[");
        for (int i = 0; i < 64; i++) {
            if (i > 0) out.append(',');
            String square = orientationConfirmed ? ChessPosition.square(whiteBottom ? i : 63 - i) : "visual-" + i;
            out.append("{\"square\":\"").append(square).append("\",\"piece\":\"").append(pieces[i])
                    .append("\",\"confidence\":").append(Float.isNaN(values[i]) ? "null" : Float.toString(values[i])).append('}');
        }
        return out.append("]}").toString();
    }
}
