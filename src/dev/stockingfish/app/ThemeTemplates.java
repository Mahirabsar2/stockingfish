package dev.stockingfish.app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Session-only, explicitly labelled theme samples. Background-normalized masks
 * allow the same piece to move between light and dark squares.
 */
final class ThemeTemplates {
    static final class Read {
        final char[] board;
        final float minimum, mean;
        final float[] confidences;
        Read(char[] board, float minimum, float mean, float[] confidences) {
            this.board = board;
            this.minimum = minimum;
            this.mean = mean;
            this.confidences = confidences.clone();
        }
    }
    Read lastRead;

    private static final int SIDE = 32, CELLS = 24 * 27;
    private static final class Patch {
        final float[] mask = new float[CELLS];
        final float[] rgb = new float[CELLS * 3];
        final float[] residual = new float[CELLS];
        float ink;
    }
    private static final class Sample {
        final char piece;
        final Patch patch;
        Sample(char piece, Patch patch) { this.piece = piece; this.patch = patch; }
    }
    private final List<Sample> samples = new ArrayList<>();
    private float noiseFloor = .025f;

    static ThemeTemplates learn(int[] pixels, int width, int height,
                                BoardGeometry.Box box, boolean whiteBottom) {
        ThemeTemplates result = new ThemeTemplates();
        char[] start = ChessPosition.start().board();
        Patch[] patches = new Patch[64];
        float[] backgroundNoise = new float[32 * CELLS];
        int noiseCount = 0;
        for (int visual = 0; visual < 64; visual++) {
            Patch patch = patch(pixels, width, height, box, visual, result.noiseFloor);
            patches[visual] = patch;
            if (start[whiteBottom ? visual : 63 - visual] == '.') {
                System.arraycopy(patch.residual, 0, backgroundNoise, noiseCount, CELLS);
                noiseCount += CELLS;
            }
        }
        Arrays.sort(backgroundNoise);
        result.noiseFloor = Math.max(.025f, Math.min(.16f, backgroundNoise[(int) (noiseCount * .97f)] + .012f));
        for (int visual = 0; visual < 64; visual++) {
            char label = start[whiteBottom ? visual : 63 - visual];
            Patch patch = patches[visual];
            mask(patch, result.noiseFloor);
            // The user labels the position. Occupancy still must match an untouched start.
            if ((label == '.' && patch.ink > .055f) || (label != '.' && patch.ink < .065f))
                throw new IllegalArgumentException("Use an untouched starting board, without highlights or overlays");
            result.samples.add(new Sample(label, patch));
        }
        Read verify = result.classify(pixels, width, height, box);
        if (verify == null)
            throw new IllegalArgumentException("Piece shapes are not distinct enough; keep the board clear and try again");
        for (int i = 0; i < 64; i++) {
            if (verify.board[i] != start[whiteBottom ? i : 63 - i])
                throw new IllegalArgumentException("Starting pieces are ambiguous; increase board size and try again");
        }
        return result;
    }

    Read classify(int[] pixels, int width, int height, BoardGeometry.Box box) { return classify(pixels,width,height,box,-1); }

    Read classify(int[] pixels, int width, int height, BoardGeometry.Box box, int hiddenSquare) {
        char[] board = new char[64];
        float[] confidences = new float[64];
        Arrays.fill(confidences, Float.NaN);
        float min = 1, sum = 0;
        int measured = 0;
        boolean valid = true;
        for (int square = 0; square < 64; square++) {
            if(square==hiddenSquare){board[square]='?';continue;}
            Patch current = patch(pixels, width, height, box, square, noiseFloor);
            float[] errors = new float[13];
            Arrays.fill(errors, Float.POSITIVE_INFINITY);
            String labels = ".KQRBNPkqrbnp";
            for (Sample sample : samples) {
                int label = labels.indexOf(sample.piece);
                errors[label] = Math.min(errors[label], distance(current, sample.patch));
            }
            int best = 0;
            for (int i = 1; i < errors.length; i++) if (errors[i] < errors[best]) best = i;
            float second = Float.POSITIVE_INFINITY;
            for (int i = 0; i < errors.length; i++) if (i != best) second = Math.min(second, errors[i]);
            float certainty = Math.min(1 - errors[best] / .11f,
                    1 - .35f * errors[best] / Math.max(.00001f, second));
            if (!Float.isFinite(certainty) || certainty < .7f
                    || (second - errors[best] < .0015f && errors[best] > .001f)) valid = false;
            board[square] = labels.charAt(best);
            confidences[square] = certainty;
            if (Float.isFinite(certainty) && certainty >= 0 && certainty <= 1) {
                min = Math.min(min, certainty);
                sum += certainty;
                measured++;
            }
        }
        lastRead = new Read(board, measured == 0 ? Float.NaN : min,
                measured == 0 ? Float.NaN : sum / measured, confidences);
        return valid ? lastRead : null;
    }

    float difference(int[] first, int[] second, int width, int height, BoardGeometry.Box box) {
        float sum = 0;
        for (int i = 0; i < 64; i++)
            sum += distance(patch(first, width, height, box, i, noiseFloor), patch(second, width, height, box, i, noiseFloor));
        return sum / 64;
    }

    private static float distance(Patch a, Patch b) {
        float shape = 0, color = 0, overlap = 0;
        for (int i = 0; i < CELLS; i++) {
            float delta = a.mask[i] - b.mask[i];
            shape += delta * delta;
            float common = Math.min(a.mask[i], b.mask[i]);
            overlap += common;
            for (int c = 0; c < 3; c++) {
                float d = a.rgb[i * 3 + c] - b.rgb[i * 3 + c];
                color += d * d * common;
            }
        }
        return shape / CELLS * .8f + color / Math.max(1, overlap * 3) * .2f;
    }

    private static Patch patch(int[] pixels, int width, int height, BoardGeometry.Box box, int square, float floor) {
        if (pixels == null || pixels.length != width * height || box.size < 64
                || box.x < 0 || box.y < 0 || box.x + box.size > width || box.y + box.size > height)
            throw new IllegalArgumentException("Invalid board pixels");
        int row = 7 - square / 8, col = square % 8;
        float cell = box.size / 8f;
        float left = box.x + col * cell, top = box.y + row * cell;
        float[][] corners = new float[3][4];
        float[] rgb = new float[3];
        int k = 0;
        for (float y : new float[]{.09f, .91f}) for (float x : new float[]{.09f, .91f}) {
            sample(pixels, width, height, left + x * cell, top + y * cell, rgb);
            for (int c = 0; c < 3; c++) corners[c][k] = rgb[c];
            k++;
        }
        float[] background = new float[3];
        for (int c = 0; c < 3; c++) {
            Arrays.sort(corners[c]);
            background[c] = (corners[c][1] + corners[c][2]) * .5f;
        }
        Patch patch = new Patch();
        k = 0;
        // Ignore coordinate labels along the outer square edges.
        for (int y = 3; y < 30; y++) for (int x = 4; x < 28; x++) {
            sample(pixels, width, height,
                    left + (x + .5f) * cell / SIDE - .5f,
                    top + (y + .5f) * cell / SIDE - .5f, rgb);
            float delta = 0;
            for (int c = 0; c < 3; c++) {
                float d = rgb[c] - background[c];
                delta += d * d;
                patch.rgb[k * 3 + c] = rgb[c];
            }
            patch.residual[k] = (float) Math.sqrt(delta / 3);
            k++;
        }
        mask(patch, floor);
        return patch;
    }

    private static void mask(Patch patch, float floor) {
        patch.ink = 0;
        for (int i = 0; i < CELLS; i++) {
            patch.mask[i] = Math.max(0, Math.min(1, (patch.residual[i] - floor) / .035f));
            patch.ink += patch.mask[i];
        }
        patch.ink /= CELLS;
    }

    private static void sample(int[] pixels, int width, int height, float x, float y, float[] out) {
        x = Math.max(0, Math.min(width - 1, x));
        y = Math.max(0, Math.min(height - 1, y));
        int x0 = (int) x, y0 = (int) y, x1 = Math.min(width - 1, x0 + 1), y1 = Math.min(height - 1, y0 + 1);
        float fx = x - x0, fy = y - y0;
        for (int c = 0; c < 3; c++) {
            int shift = 16 - c * 8;
            out[c] = (((pixels[y0 * width + x0] >> shift) & 255) * (1 - fx) * (1 - fy)
                    + ((pixels[y0 * width + x1] >> shift) & 255) * fx * (1 - fy)
                    + ((pixels[y1 * width + x0] >> shift) & 255) * (1 - fx) * fy
                    + ((pixels[y1 * width + x1] >> shift) & 255) * fx * fy) / 255f;
        }
    }
}
