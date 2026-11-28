package dev.stockingfish.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Static identity artwork. Never presents a test position as a recognized live board. */
final class BoardPreview extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    BoardPreview(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    @Override protected void onMeasure(int width, int height) {
        int w = MeasureSpec.getSize(width);
        setMeasuredDimension(w, Math.round(Math.min(UiKit.dp(getContext(), 230), w * .64f)));
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        float cell = Math.min(w / 8f, h / 6f);
        float boardSize = cell * 8, left = (w - boardSize) / 2, top = (h - boardSize) / 2;
        int save = canvas.save();
        Path clip = new Path(); clip.addRoundRect(new RectF(0, 0, w, h),
                UiKit.dp(getContext(), 18), UiKit.dp(getContext(), 18), Path.Direction.CW);
        canvas.clipPath(clip);
        for (int rank = 0; rank < 8; rank++) for (int file = 0; file < 8; file++) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor((rank + file) % 2 == 0 ? 0xff29362b : 0xff1c281f);
            canvas.drawRect(left + file * cell, top + rank * cell,
                    left + (file + 1) * cell, top + (rank + 1) * cell, paint);
        }
        float cx = w * .52f, cy = h * .50f;
        paint.setColor(0xff40543b);
        canvas.drawRoundRect(cx - cell * .9f, cy - cell * .9f,
                cx + cell * .9f, cy + cell * 1.05f, 14, 14, paint);
        float size = Math.min(h * .75f, cell * 3.8f);
        UiKit.drawKnight(canvas, new RectF(cx - size / 2, cy - size / 2,
                cx + size / 2, cy + size / 2), UiKit.SAGE);
        paint.setColor(UiKit.MUTED);
        paint.setTypeface(UiKit.MONO);
        paint.setTextSize(UiKit.dp(getContext(), 11));
        canvas.drawText("a", UiKit.dp(getContext(), 12), h - UiKit.dp(getContext(), 10), paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("h", w - UiKit.dp(getContext(), 12), h - UiKit.dp(getContext(), 10), paint);
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.restoreToCount(save);
    }
}
