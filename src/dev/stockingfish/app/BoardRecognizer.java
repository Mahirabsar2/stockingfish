package dev.stockingfish.app;

import ai.onnxruntime.*;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.RectF;
import java.io.*;
import java.nio.FloatBuffer;
import java.util.*;

/** Geometry, explicit session calibration, and an offline CNN fallback. Uncertainty never fills squares. */
final class BoardRecognizer implements AutoCloseable {
    static final float MIN_CONFIDENCE = .70f;
    static final class Detection {
        final char[] canonical;
        final RectF bounds;
        final float min, mean;
        final RecognitionConfidence confidence;
        byte[][] silhouettes;
        char[] resolvedCanonical;
        Detection(char[] board, RectF bounds, float min, float mean, RecognitionConfidence confidence) {
            canonical = board.clone();
            this.confidence = confidence;
            this.bounds = new RectF(bounds);
            this.min = min;
            this.mean = mean;
        }
    }

    private static final char[] LABELS = {'.', 'K', 'Q', 'R', 'B', 'N', 'P', 'k', 'q', 'r', 'b', 'n', 'p'};
    private final OrtEnvironment env;
    private final OrtSession session;
    private final String input;
    private BoardGeometry.Box prior, sourcePrior, learningBox;
    private int oldW = -1, oldH = -1;
    private boolean closed, learning, learningWhite;
    private int[] learningPixels;
    private long learningSince;
    private ThemeTemplates learned;
    RectF lastGeometry;
    RecognitionConfidence lastConfidence;
    String diagnostic = "Looking for an 8 × 8 board";

    BoardRecognizer(Context context) throws Exception {
        env = OrtEnvironment.getEnvironment();
        File dir = new File(context.getFilesDir(), "models");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("Cannot create local model directory");
        File model = new File(dir, "chess-tiles-v2.onnx");
        copy(context, "models/chess-tiles-v2.onnx", model);
        try (OrtSession.SessionOptions options = new OrtSession.SessionOptions()) {
            options.setIntraOpNumThreads(2);
            options.setInterOpNumThreads(1);
            options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT);
            session = env.createSession(model.getAbsolutePath(), options);
        }
        input = session.getInputNames().iterator().next();
        if (session.getNumInputs() != 1 || session.getNumOutputs() != 1) {
            session.close();
            throw new IOException("Unexpected chess model input/output contract");
        }
    }

    private static void copy(Context context, String asset, File dst) throws Exception {
        if (dst.isFile() && dst.length() > 500000) return;
        try (InputStream in = context.getAssets().open(asset);
             FileOutputStream out = new FileOutputStream(dst)) {
            byte[] buffer = new byte[65536];
            int count;
            while ((count = in.read(buffer)) > 0) out.write(buffer, 0, count);
            out.getFD().sync();
        }
        if (dst.length() < 500000) throw new IOException("Chess recognition model is incomplete");
    }

    synchronized void beginLearning(boolean whiteBottom) {
        learned = null;
        learning = true;
        learningWhite = whiteBottom;
        learningPixels = null;
        learningBox = null;
        diagnostic = "Learning theme — leave all starting pieces still";
    }

    synchronized List<Detection> detect(Bitmap source) throws Exception { return detect(source, null); }

    synchronized List<Detection> detect(Bitmap source, RectF covered) throws Exception { return detect(source, covered, null); }

    synchronized List<Detection> detect(Bitmap source, RectF covered, RectF hiddenPiece) throws Exception {
        if (closed) throw new IOException("Recognizer closed");
        lastGeometry = null;
        lastConfidence = null;
        if (source == null || source.getWidth() < 240 || source.getHeight() < 240)
            return Collections.emptyList();
        int w = source.getWidth(), h = source.getHeight();
        float scale = Math.min(1f, 1000f / Math.max(w, h));
        int sw = Math.max(1, Math.round(w * scale)), sh = Math.max(1, Math.round(h * scale));
        Bitmap resized = scale == 1 ? source : Bitmap.createScaledBitmap(source, sw, sh, true);
        int[] fullPixels = new int[w * h];
        source.getPixels(fullPixels, 0, w, 0, 0, w, h);
        int[] pixels = new int[sw * sh];
        resized.getPixels(pixels, 0, sw, 0, 0, sw, sh);
        if (resized != source) resized.recycle();
        if (oldW != w || oldH != h) {
            prior = null;
            sourcePrior = null;
            learningPixels = null;
            oldW = w;
            oldH = h;
        }
        List<BoardGeometry.Box> boxes = BoardGeometry.find(pixels, sw, sh, prior);
        if (boxes.isEmpty()) {
            diagnostic = "Grid not found — show the whole square board";
            learningPixels = null;
            return Collections.emptyList();
        }
        float sx = w / (float) sw, sy = h / (float) sh;
        BoardGeometry.Box best = boxes.get(0);
        RectF precise = preciseBounds(best, sx, sy, fullPixels, w, h);
        BoardGeometry.Box sourceBox = BoardGeometry.stabilize(fullPixels, w, h, sourcePrior,
                new BoardGeometry.Box(Math.round(precise.left), Math.round(precise.top), Math.round(precise.width()), best.score));
        lastGeometry = new RectF(sourceBox.x, sourceBox.y, sourceBox.x + sourceBox.size, sourceBox.y + sourceBox.size);
        sourcePrior = sourceBox;
        if (best.score > .85) prior = best;
        // Never train on, or interpret, pixels covered by our own persistent panel.
        if (covered != null && RectF.intersects(lastGeometry, covered)) {
            diagnostic = "Panel covers the board — move or minimize it";
            learningPixels = null;
            return Collections.emptyList();
        }

        if (learning) {
            if (hiddenPiece != null) { diagnostic = "Waiting for old piece overlay to clear before learning"; return Collections.emptyList(); }
            if (best.score < .85) {
                diagnostic = "Learning needs a clear complete board";
                return Collections.emptyList();
            }
            if (learningPixels == null || learningBox == null
                    || Math.abs(learningBox.x - sourceBox.x) > 1 || Math.abs(learningBox.y - sourceBox.y) > 1
                    || Math.abs(learningBox.size - sourceBox.size) > 1) {
                remember(fullPixels, sourceBox);
                return Collections.emptyList();
            }
            ThemeTemplates candidate;
            try {
                candidate = ThemeTemplates.learn(fullPixels, w, h, sourceBox, learningWhite);
                if (candidate.difference(learningPixels, fullPixels, w, h, sourceBox) > .002f) {
                    remember(fullPixels, sourceBox);
                    diagnostic = "Learning — waiting for pieces to stop moving";
                    return Collections.emptyList();
                }
                if (System.nanoTime() - learningSince < 500000000L) return Collections.emptyList();
                // Both frames, not only the latest, must satisfy the start-occupancy contract.
                ThemeTemplates.learn(learningPixels, w, h, sourceBox, learningWhite);
            } catch (IllegalArgumentException error) {
                learning = false;
                learningPixels = null;
                diagnostic = "Theme not learned: " + error.getMessage();
                return Collections.emptyList();
            }
            learned = candidate;
            learning = false;
            learningPixels = null;
        }

        List<Detection> out = new ArrayList<>();
        for (BoardGeometry.Box box : boxes) {
            RectF proposed = preciseBounds(box, sx, sy, fullPixels, w, h);
            BoardGeometry.Box aligned = BoardGeometry.stabilize(fullPixels, w, h, sourcePrior,
                    new BoardGeometry.Box(Math.round(proposed.left), Math.round(proposed.top), Math.round(proposed.width()), box.score));
            RectF original = new RectF(aligned.x, aligned.y, aligned.x + aligned.size, aligned.y + aligned.size);
            if (covered != null && RectF.intersects(original, covered)) continue;
            int unknown = hiddenSquare(hiddenPiece, original);
            if (unknown == -2) { diagnostic = "Overlay grid moved — waiting for a clear frame"; continue; }
            if (learned != null) {
                ThemeTemplates.Read read = learned.classify(fullPixels, w, h, aligned, unknown);
                ThemeTemplates.Read measured = learned.lastRead;
                RecognitionConfidence observation = measured == null ? null : new RecognitionConfidence(measured.board, measured.confidences, "Theme");
                if (lastConfidence == null) lastConfidence = observation;
                if (read != null && plausible(read.board))
                    out.add(new Detection(read.board, original, read.minimum, read.mean, observation));
            } else {
                float[] data = FrameTiles.extract(fullPixels, w, h, aligned.x, aligned.y, aligned.size);
                try (OnnxTensor tensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(data), new long[]{64, 1024});
                     OrtSession.Result result = session.run(Collections.singletonMap(input, tensor))) {
                    Object value = result.get(0).getValue();
                    if (!(value instanceof float[][])) continue;
                    float[][] probs = (float[][]) value;
                    if (probs.length != 64) continue;
                    char[] board = new char[64];
                    float[] squareConfidence = new float[64];
                    Arrays.fill(squareConfidence, Float.NaN);
                    float min = 1, sum = 0;
                    boolean valid = true;
                    for (int square = 0; square < 64; square++) {
                        if (square == unknown) { board[square] = '?'; continue; }
                        if (probs[square].length != 13) { valid = false; break; }
                        int label = 0;
                        float confidence = -1;
                        for (int i = 0; i < 13; i++) if (probs[square][i] > confidence) {
                            confidence = probs[square][i];
                            label = i;
                        }
                        if (!Float.isFinite(confidence) || confidence < 0) { valid = false; break; }
                        board[square] = LABELS[label];
                        squareConfidence[square] = confidence;
                        sum += confidence;
                        min = Math.min(min, confidence);
                    }
                    int measured = 0;
                    for(float certainty:squareConfidence)if(Float.isFinite(certainty))measured++;
                    float mean = measured==0?0:sum/measured;
                    RecognitionConfidence observation = new RecognitionConfidence(board, squareConfidence, "ONNX");
                    if (lastConfidence == null) lastConfidence = observation;
                    if (valid && plausible(board) && min >= MIN_CONFIDENCE && mean >= .80f)
                        out.add(new Detection(board, original, min, mean, observation));
                }
            }
        }
        for (Detection detection : out) {
            BoardGeometry.Box crop = new BoardGeometry.Box(Math.round(detection.bounds.left), Math.round(detection.bounds.top), Math.round(detection.bounds.width()), 1);
            detection.silhouettes = PieceSilhouette.extract(fullPixels, w, h, crop, detection.canonical);
        }
        out.sort((a, b) -> Float.compare(b.mean, a.mean));
        if (!out.isEmpty()) lastConfidence = out.get(0).confidence;
        if (out.size() > 1 && out.get(0).mean - out.get(1).mean < .03f
                && !Arrays.equals(out.get(0).canonical, out.get(1).canonical)) {
            diagnostic = "Alignment contested — keep the board clear";
            return Collections.emptyList();
        }
        if (out.isEmpty() && learned == null) prior = null;
        diagnostic = out.isEmpty()
                ? learned == null ? "Grid found; pieces uncertain — use Learn theme on a fresh game"
                                  : "Learned theme uncertain — clear the board or learn again"
                : learned == null ? "Automatic board read" : "Session theme read";
        return out;
    }

    private void remember(int[] pixels, BoardGeometry.Box box) {
        learningPixels = pixels.clone();
        learningBox = box;
        learningSince = System.nanoTime();
        diagnostic = "Learning theme — hold the untouched board still";
    }

    private static RectF preciseBounds(BoardGeometry.Box box, float sx, float sy,
                                       int[] pixels, int width, int height) {
        BoardGeometry.Box scaled = new BoardGeometry.Box(Math.round(box.x * sx), Math.round(box.y * sy),
                Math.round(box.size * (sx + sy) / 2), box.score);
        BoardGeometry.Box precise = BoardGeometry.refineSource(pixels, width, height, scaled);
        return new RectF(precise.x, precise.y, precise.x + precise.size, precise.y + precise.size);
    }

    private static boolean plausible(char[] board) {
        int wk = 0, bk = 0, wp = 0, bp = 0, white = 0, black = 0, unknown = 0;
        for (char piece : board) {
            if (piece == 'K') wk++;
            if (piece == 'k') bk++;
            if (piece == 'P') wp++;
            if (piece == 'p') bp++;
            if (piece >= 'A' && piece <= 'Z') white++;
            if (piece >= 'a' && piece <= 'z') black++;
            if (piece == '?') unknown++;
            else if (".KQRBNPkqrbnp".indexOf(piece) < 0) return false;
        }
        return unknown <= 1 && wk <= 1 && bk <= 1 && wk + bk + unknown >= 2
                && wp <= 8 && bp <= 8 && white <= 16 && black <= 16;
    }

    private static int hiddenSquare(RectF hidden, RectF grid) {
        if (hidden == null) return -1;
        float cell = grid.width() / 8;
        int col = Math.round((hidden.left-grid.left)/cell), row = Math.round((hidden.top-grid.top)/cell);
        if(col<0||col>=8||row<0||row>=8||Math.abs(hidden.width()-cell)>3
                ||Math.abs(hidden.left-grid.left-col*cell)>3||Math.abs(hidden.top-grid.top-row*cell)>3)return -2;
        return (7-row)*8+col;
    }
    synchronized void clear() { prior = null; sourcePrior = null; oldW = oldH = -1; learningPixels = null; }
    @Override public synchronized void close() {
        closed = true;
        learned = null;
        learningPixels = null;
        try { session.close(); } catch (Exception ignored) { }
    }
}
