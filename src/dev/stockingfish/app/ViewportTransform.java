package dev.stockingfish.app;

/** One buffer-to-physical-screen transform. Width and height rounding are independent. */
final class ViewportTransform {
    static float[] map(float left, float top, float right, float bottom,
                       int bufferW, int bufferH, int screenW, int screenH) {
        if (bufferW <= 0 || bufferH <= 0 || screenW <= 0 || screenH <= 0)
            throw new IllegalArgumentException("Invalid viewport");
        float sx = screenW / (float) bufferW, sy = screenH / (float) bufferH;
        return new float[]{left * sx, top * sy, right * sx, bottom * sy};
    }
    static float stroke(float cell, float density) {
        return Math.min(cell * .10f, Math.max(3.2f * density, cell * .055f));
    }
    private ViewportTransform() { }
}
