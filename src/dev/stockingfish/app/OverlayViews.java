package dev.stockingfish.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Only board-aligned squares and evaluation; no arrows, bubble or touch target. */
final class HighlightLayer extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] origin = new int[2];
    private RectF board;
    private String move = "", score = "";
    private int whiteCp, depth;
    private boolean whiteBottom = true, confirmed;
    private AnalysisStyle.Quality quality = AnalysisStyle.Quality.BEST;

    HighlightLayer(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    void update(RectF bounds, UciEngine.Result result, boolean white, boolean show) {
        board = bounds == null ? null : new RectF(bounds);
        whiteBottom = white;
        confirmed = show && result != null && result.score != null;
        move = confirmed ? result.move : "";
        score = confirmed ? result.score.label : "";
        whiteCp = confirmed ? result.score.whiteCp : 0;
        depth = confirmed ? result.depth : 0;
        quality = confirmed ? result.quality : AnalysisStyle.Quality.BEST;
        invalidate();
    }

    boolean hasAnalysis() { return confirmed && board != null; }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!hasAnalysis()) return;
        getLocationOnScreen(origin);
        int saved = canvas.save();
        canvas.translate(-origin[0], -origin[1]);
        if (UciEngine.validMove(move)) {
            float[] from = AnalysisStyle.square(board.left, board.top, board.width(),
                    ChessPosition.parseSquare(move.substring(0, 2)), whiteBottom);
            float[] to = AnalysisStyle.square(board.left, board.top, board.width(),
                    ChessPosition.parseSquare(move.substring(2, 4)), whiteBottom);
            drawSquare(canvas, from, false);
            drawSquare(canvas, to, true);
        }
        drawEvaluation(canvas);
        canvas.restoreToCount(saved);
    }

    private void drawSquare(Canvas canvas, float[] box, boolean destination) {
        if (box == null) return;
        RectF square = new RectF(box[0], box[1], box[2], box[3]);
        int saved = canvas.save();
        canvas.clipRect(square);
        float cell = square.width();
        float stroke = Math.max(dp(1.7f), cell * .035f);
        // Source remains transparent. Fill belongs ONLY to the destination square.
        if (destination) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor((quality.color & 0x00ffffff) | 0x38000000);
            canvas.drawRect(square, paint);
        }
        RectF edge = new RectF(square);
        edge.inset(stroke / 2 + .5f, stroke / 2 + .5f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.MITER);
        for (int i = 3; i >= 1; i--) {
            paint.setStrokeWidth(stroke + dp(i * 1.5f));
            paint.setColor((quality.color & 0x00ffffff) | (0x15 << 24));
            canvas.drawRect(edge, paint);
        }
        paint.setColor(quality.color);
        paint.setStrokeWidth(stroke);
        canvas.drawRect(edge, paint);
        canvas.restoreToCount(saved);
    }

    private void drawEvaluation(Canvas canvas) {
        float margin = dp(6), thickness = dp(12);
        float screenRight = getWidth() + origin[0], screenBottom = getHeight() + origin[1];
        RectF bar;
        boolean vertical;
        if (board.left >= dp(26)) {
            bar = new RectF(board.left - thickness - margin, board.top,
                    board.left - margin, board.bottom);
            vertical = true;
        } else if (screenRight - board.right >= dp(26)) {
            bar = new RectF(board.right + margin, board.top,
                    board.right + margin + thickness, board.bottom);
            vertical = true;
        } else {
            float y = board.bottom + margin;
            if (y + dp(38) > screenBottom) y = board.top - dp(38);
            if (y < origin[1] + dp(2)) return; // Never cover board pixels to fit a bar.
            bar = new RectF(board.left + dp(8), y, board.right - dp(8), y + thickness);
            vertical = false;
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xff171c20);
        canvas.drawRect(bar, paint);
        float white = AnalysisStyle.whiteShare(whiteCp);
        RectF whiteArea = new RectF(bar);
        if (vertical) {
            if (whiteBottom) whiteArea.top = bar.bottom - white * bar.height();
            else whiteArea.bottom = bar.top + white * bar.height();
        } else {
            if (whiteBottom) whiteArea.right = bar.left + white * bar.width();
            else whiteArea.left = bar.right - white * bar.width();
        }
        paint.setColor(0xfff9f8f2);
        canvas.drawRect(whiteArea, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(0xff9ba5a7);
        canvas.drawRect(bar, paint);
        if (!vertical) {
            String label = quality.label + "  " + move + "  ·  " + score + "  ·  d" + depth;
            paint.setStyle(Paint.Style.FILL);
            paint.setTypeface(UiKit.MONO);
            paint.setTextSize(11 * getResources().getDisplayMetrics().scaledDensity);
            paint.setColor(Color.WHITE);
            paint.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
            canvas.drawText(label, bar.left, bar.bottom + dp(17), paint);
            paint.clearShadowLayer();
        }
    }

    private float dp(float value) { return value * getResources().getDisplayMetrics().density; }
}
