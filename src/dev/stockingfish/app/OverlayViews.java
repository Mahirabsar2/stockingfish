package dev.stockingfish.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Persistent raster: the displayed paint and capture-compensation pixels are identical. */
final class HighlightLayer extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] origin = new int[2];
    private RectF board;
    private UciEngine.Result result;
    private boolean whiteBottom = true, showMove, previous;
    private Bitmap raster;
    private String signature = "";
    private int generation, screenW, screenH;
    private byte[][] pieceMasks;
    private float windowAlpha=OverlayCompositor.WINDOW_ALPHA;
    void windowAlpha(float alpha){windowAlpha=alpha;recycleRaster();}
    void trimRaster(){recycleRaster();invalidate();}
    void configure(int width, int height) {
        screenW = width; screenH = height; recycleRaster(); invalidate();
    }
    private volatile OverlayCompositor.Stamp[] stamps = new OverlayCompositor.Stamp[0];

    HighlightLayer(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }
    OverlayCompositor.Stamp[] snapshots() { return stamps; }
    void update(RectF bounds, UciEngine.Result analysis, boolean white, boolean moveVisible, boolean retained, byte[][] masks) {
        pieceMasks=masks;
        RectF next = bounds == null ? null : new RectF(bounds);
        String key = (next == null ? "" : next.toString()) + "|" + white + "|" + moveVisible + "|" + retained
                + "|" + (analysis == null ? "" : analysis.fen + analysis.move + analysis.depth + analysis.score.label)
                + "|" + (analysis == null || masks == null || !UciEngine.validMove(analysis.move) ? 0 : java.util.Arrays.hashCode(masks[ChessPosition.parseSquare(analysis.move.substring(0,2))]));
        if (signature.equals(key)) return;
        signature = key;
        board = next; result = analysis; whiteBottom = white; showMove = moveVisible; previous = retained;
        recycleRaster();
        invalidate();
    }
    private void recycleRaster() {
        if (raster != null) { raster.recycle(); raster = null; }
    }
    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        recycleRaster();
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (board == null || result == null || result.score == null) return;
        getLocationOnScreen(origin);
        if (raster == null) buildRaster();
        if (raster != null) canvas.drawBitmap(raster, 0, 0, null);
    }
    private void buildRaster() {
        if (getWidth() <= 0 || getHeight() <= 0) return;
        Bitmap next = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        next.setDensity(Bitmap.DENSITY_NONE);
        int[] classified=new int[getWidth()*getHeight()];
        float[] hidden=null;
        if(showMove&&UciEngine.validMove(result.move)){
            int from=ChessPosition.parseSquare(result.move.substring(0,2)),to=ChessPosition.parseSquare(result.move.substring(2,4));
            float[] source=AnalysisStyle.square(board.left-origin[0],board.top-origin[1],board.width(),from,whiteBottom);
            float[] destination=AnalysisStyle.square(board.left-origin[0],board.top-origin[1],board.width(),to,whiteBottom);
            ClassificationRaster.square(classified,getWidth(),getHeight(),source,result.quality.color,false);
            ClassificationRaster.square(classified,getWidth(),getHeight(),destination,result.quality.color,true);
            if(pieceMasks!=null){
                ClassificationRaster.protectPiece(classified,getWidth(),getHeight(),destination,pieceMasks[to],PieceSilhouette.SIDE);
                ClassificationRaster.piece(classified,getWidth(),getHeight(),source,pieceMasks[from],PieceSilhouette.SIDE,result.quality.color);
                if(pieceMasks[from]!=null)hidden=AnalysisStyle.square(board.left,board.top,board.width(),from,whiteBottom);
            }
        }
        next.setPixels(classified,0,getWidth(),0,0,getWidth(),getHeight());
        Canvas drawing = new Canvas(next);
        drawing.translate(-origin[0], -origin[1]);
        RectF bar = drawEvaluation(drawing);
        int markerX = Math.max(0, Math.round((bar == null ? board.left : bar.left) - origin[0]));
        int markerY = Math.round((bar == null ? board.top - dp(8) : bar.bottom + dp(1)) - origin[1]);
        if (markerY < 0 || markerY + 3 >= getHeight() || markerX + 24 >= getWidth()
                || RectF.intersects(new RectF(markerX + origin[0], markerY + origin[1],
                        markerX + origin[0] + 24, markerY + origin[1] + 3), board)) {
            // No safe place for a generation marker means no in-board paint either.
            next.recycle();
            return;
        }
        int[] pixels = new int[getWidth() * getHeight()];
        next.getPixels(pixels, 0, getWidth(), 0, 0, getWidth(), getHeight());
        OverlayCompositor.Stamp local = OverlayCompositor.stamp(getWidth(), getHeight(), pixels,
                markerX, markerY, ++generation,windowAlpha,hidden);
        next.setPixels(local.pixels, 0, getWidth(), 0, 0, getWidth(), getHeight());
        OverlayCompositor.Stamp stamp = OverlayCompositor.compact(local, origin[0], origin[1], screenW, screenH);
        OverlayCompositor.Stamp[] old = stamps;
        OverlayCompositor.Stamp[] recent = new OverlayCompositor.Stamp[Math.min(3, old.length + 1)];
        recent[0] = stamp;
        for (int i = 1; i < recent.length; i++) recent[i] = old[i - 1];
        stamps = recent;
        raster = next;
    }
    private RectF drawEvaluation(Canvas canvas) {
        float margin = dp(6), thickness = dp(10);
        float screenRight = getWidth() + origin[0], screenBottom = getHeight() + origin[1];
        RectF bar;
        boolean vertical;
        if (board.left >= dp(26)) {
            bar = new RectF(board.left - thickness - margin, board.top, board.left - margin, board.bottom);
            vertical = true;
        } else if (screenRight - board.right >= dp(26)) {
            bar = new RectF(board.right + margin, board.top, board.right + margin + thickness, board.bottom);
            vertical = true;
        } else {
            float y = board.bottom + margin;
            if (y + dp(40) > screenBottom) y = board.top - dp(40);
            if (y < origin[1] + dp(2)) return null;
            bar = new RectF(board.left + dp(8), y, board.right - dp(8), y + thickness);
            vertical = false;
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xff101820);
        canvas.drawRect(bar, paint);
        float share = AnalysisStyle.whiteShare(result.score.whiteCp);
        RectF white = new RectF(bar);
        if (vertical) {
            if (whiteBottom) white.top = bar.bottom - share * bar.height();
            else white.bottom = bar.top + share * bar.height();
        } else {
            if (whiteBottom) white.right = bar.left + share * bar.width();
            else white.left = bar.right - share * bar.width();
        }
        paint.setColor(0xfff5f6ee); canvas.drawRect(white, paint);
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(.7f));
        paint.setColor(0xff8aa0ad); canvas.drawRect(bar, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setTypeface(UiKit.MONO);
        paint.setTextSize(10 * getResources().getDisplayMetrics().scaledDensity);
        paint.setColor(Color.WHITE);
        if (!vertical) {
            String label = (previous ? "LAST VERIFIED · " : result.quality.label + " · " + result.move + " · ")
                    + result.score.label + " · d" + result.depth;
            // Limit long labels to the bar's actual width without painting over squares.
            while (paint.measureText(label) > bar.width() && label.length() > 12) label = label.substring(0, label.length() - 1);
            canvas.drawText(label, bar.left, bar.bottom + dp(17), paint);
        } else if (previous && bar.width() >= dp(8)) {
            canvas.save();
            canvas.rotate(-90, bar.centerX(), bar.centerY());
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(dp(8));
            paint.setColor(0xff69d8db);
            canvas.drawText("LAST", bar.centerX(), bar.centerY() + dp(2), paint);
            paint.setTextAlign(Paint.Align.LEFT);
            canvas.restore();
        }
        return bar;
    }
    @Override protected void onDetachedFromWindow() {
        recycleRaster(); stamps = new OverlayCompositor.Stamp[0];
        super.onDetachedFromWindow();
    }
    private float dp(float value) { return value * getResources().getDisplayMetrics().density; }
}
