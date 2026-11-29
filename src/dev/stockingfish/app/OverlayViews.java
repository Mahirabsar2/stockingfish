package dev.stockingfish.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** A quiet, non-touchable move layer. Every point comes from a confirmed live board. */
final class ArrowLayer extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private RectF board;
    private String move = "";
    private boolean whiteBottom = true, visible;
    ArrowLayer(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    void update(RectF bounds, String best, boolean white, float score, boolean show) {
        board = bounds == null ? null : new RectF(bounds);
        move = best == null ? "" : best; whiteBottom = white; visible = show;
        invalidate();
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!visible || board == null || !UciEngine.validMove(move)) return;
        int from = ChessPosition.parseSquare(move.substring(0, 2));
        int to = ChessPosition.parseSquare(move.substring(2, 4));
        float cell = board.width() / 8f;
        float x1 = board.left + ((whiteBottom ? from & 7 : 7 - (from & 7)) + .5f) * cell;
        float y1 = board.top + ((whiteBottom ? 7 - (from >> 3) : from >> 3) + .5f) * cell;
        float x2 = board.left + ((whiteBottom ? to & 7 : 7 - (to & 7)) + .5f) * cell;
        float y2 = board.top + ((whiteBottom ? 7 - (to >> 3) : to >> 3) + .5f) * cell;
        float stroke = Math.max(UiKit.dp(getContext(), 4), cell * .075f);
        paint.setStyle(Paint.Style.FILL); paint.setColor(0x99b9d59b);
        canvas.drawCircle(x1, y1, cell * .22f, paint);
        paint.setColor(UiKit.INK); paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeWidth(stroke + UiKit.dp(getContext(), 2));
        canvas.drawLine(x1, y1, x2, y2, paint);
        paint.setColor(UiKit.SAGE); paint.setStrokeWidth(stroke);
        canvas.drawLine(x1, y1, x2, y2, paint);
        float angle = (float) Math.atan2(y2 - y1, x2 - x1), head = cell * .32f;
        Path arrow = new Path(); arrow.moveTo(x2, y2);
        arrow.lineTo((float) (x2 - head * Math.cos(angle - .6)), (float) (y2 - head * Math.sin(angle - .6)));
        arrow.lineTo((float) (x2 - head * Math.cos(angle + .6)), (float) (y2 - head * Math.sin(angle + .6)));
        arrow.close(); paint.setStyle(Paint.Style.FILL); canvas.drawPath(arrow, paint);
    }
}

/** Native buttons remain accessible; the title/chip/resize handle alone own drag gestures. */
final class AnalysisPanel extends LinearLayout {
    interface Host {
        void toggle();
        void opacity();
        void learnTheme();
        void invalidate();
        void layout(AnalysisPanel view, MotionEvent event);
    }
    private Host host;
    private WindowManager.LayoutParams window;
    private boolean expanded;
    private float opacity = .96f;
    private float resizeDownX, resizeDownY;
    private final TextView chip;
    private final LinearLayout expandedContent;
    private final TextView state, move, score, confidence, engine;
    private String lastMove = "", lastScore = "—";

    AnalysisPanel(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setPadding(dp(2), dp(2), dp(2), dp(2));
        setElevation(dp(5));
        setBackground(UiKit.shape(context, UiKit.SURFACE, UiKit.BORDER, 18));
        chip = UiKit.text(context, "SF", 17, UiKit.SAGE, UiKit.MEDIUM);
        chip.setGravity(Gravity.CENTER); chip.setMinHeight(dp(52));
        chip.setBackground(UiKit.touch(context, UiKit.SURFACE, 0, 16));
        chip.setClickable(true); chip.setFocusable(true);
        chip.setContentDescription("Stockingfish analysis. Double tap to expand. Drag to move.");
        chip.setOnClickListener(v -> { if (host != null) host.toggle(); });
        chip.setOnTouchListener(this::drag);
        addView(chip, new LayoutParams(-1, -1));

        expandedContent = UiKit.column(context);
        LinearLayout title = UiKit.row(context);
        TextView brand = UiKit.text(context, "Stockingfish", 17, UiKit.IVORY, UiKit.DISPLAY);
        brand.setPadding(dp(14), dp(14), 0, dp(14));
        brand.setMinHeight(dp(52)); brand.setContentDescription("Stockingfish panel. Drag title to move.");
        brand.setOnTouchListener(this::drag);
        title.addView(brand, new LayoutParams(0, -2, 1));
        Button minimize = iconButton(context, "minimize", "Minimize analysis panel", () -> { if (host != null) host.toggle(); });
        title.addView(minimize, new LayoutParams(dp(48), dp(48)));
        expandedContent.addView(title);
        expandedContent.addView(UiKit.divider(context));

        ScrollView scroll = new ScrollView(context); scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(true);
        LinearLayout content = UiKit.column(context);
        content.setPadding(dp(14), dp(12), dp(14), dp(8));
        state = UiKit.text(context, "Waiting for a clear board", 13, UiKit.MUTED, UiKit.BODY);
        state.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        UiKit.add(content, state, 0);
        move = UiKit.text(context, UiState.moveLabel(""), 23, UiKit.IVORY, UiKit.DISPLAY);
        UiKit.add(content, move, 12);
        LinearLayout evaluation = UiKit.row(context);
        score = UiKit.text(context, "—", 24, UiKit.SAGE, UiKit.MONO);
        evaluation.addView(score, new LayoutParams(0, -2, 1));
        TextView perspective = UiKit.text(context, "White's score", 12, UiKit.MUTED, UiKit.BODY);
        evaluation.addView(perspective);
        UiKit.add(content, evaluation, 14);
        confidence = UiKit.text(context, "Not confirmed", 12, UiKit.MUTED, UiKit.BODY);
        UiKit.add(content, confidence, 6);
        engine = UiKit.text(context, "Engine not started", 12, UiKit.MUTED, UiKit.BODY);
        UiKit.add(content, engine, 8);
        scroll.addView(content);
        expandedContent.addView(scroll, new LayoutParams(-1, 0, 1));
        expandedContent.addView(UiKit.divider(context));
        LinearLayout tools = UiKit.row(context);
        Button alpha = UiKit.button(context, "Opacity", false, () -> { if (host != null) host.opacity(); });
        alpha.setCompoundDrawablesWithIntrinsicBounds(new UiKit.Icon(context, "opacity", UiKit.MUTED), null, null, null);
        alpha.setCompoundDrawablePadding(dp(6)); alpha.setTextSize(12);
        alpha.setMinHeight(dp(48)); alpha.setMinimumHeight(dp(48)); alpha.setPadding(dp(10), 0, dp(10), 0);
        alpha.setBackground(UiKit.touch(context, UiKit.SURFACE, 0, 14));
        tools.addView(alpha, new LayoutParams(0, dp(48), 1));
        TextView hint = UiKit.text(context, "Keep off board", 11, UiKit.MUTED, UiKit.BODY);
        tools.addView(hint, new LayoutParams(0, -2, 1));
        Button resize = iconButton(context, "resize", "Resize panel. Tap to cycle size, or drag diagonally.", () -> {
            if (window != null && host != null) {
                boolean enlarge = window.width < dp(380);
                window.width = enlarge ? dp(400) : wantedWidth();
                window.height = enlarge ? dp(400) : wantedHeight();
                host.invalidate();
            }
        });
        resize.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                resizeDownX = event.getRawX(); resizeDownY = event.getRawY();
            }
            boolean tap = event.getActionMasked() == MotionEvent.ACTION_UP
                    && Math.abs(event.getRawX() - resizeDownX) + Math.abs(event.getRawY() - resizeDownY) < dp(5);
            drag(view, event);
            if (tap) view.performClick();
            return true;
        });
        tools.addView(resize, new LayoutParams(dp(48), dp(48)));
        expandedContent.addView(tools);
        Button learn = UiKit.button(context, "Learn theme", false, () -> { if (host != null) host.learnTheme(); });
        learn.setContentDescription("Learn piece theme from an untouched standard starting board");
        expandedContent.addView(learn, new LayoutParams(-1, dp(48)));
        expandedContent.setVisibility(GONE);
        addView(expandedContent, new LayoutParams(-1, -1));
    }
    private Button iconButton(Context context, String name, String label, Runnable action) {
        Button button = UiKit.button(context, "", false, action);
        button.setContentDescription(label);
        button.setMinWidth(dp(48)); button.setMinimumWidth(dp(48));
        button.setMinHeight(dp(48)); button.setMinimumHeight(dp(48));
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setCompoundDrawablesWithIntrinsicBounds(new UiKit.Icon(context, name, UiKit.MUTED), null, null, null);
        button.setBackground(UiKit.touch(context, UiKit.SURFACE, 0, 14));
        return button;
    }
    private boolean drag(View child, MotionEvent original) {
        if (host == null) return false;
        int[] origin = new int[2], position = new int[2];
        getLocationOnScreen(origin); child.getLocationOnScreen(position);
        MotionEvent event = MotionEvent.obtain(original);
        event.offsetLocation(position[0] - origin[0], position[1] - origin[1]);
        host.layout(this, event); event.recycle();
        return true;
    }
    void attach(Host callbacks, WindowManager.LayoutParams parameters) { host = callbacks; window = parameters; }
    boolean expanded() { return expanded; }
    int wantedWidth() { return dp(expanded ? 330 : 88); }
    int wantedHeight() {
        float scale = getResources().getConfiguration().fontScale;
        return dp(expanded ? Math.min(480, 306 + Math.max(0, scale - 1) * 120) : 56);
    }
    void setExpanded(boolean value) {
        expanded = value;
        chip.setVisibility(value ? GONE : VISIBLE); expandedContent.setVisibility(value ? VISIBLE : GONE);
        if (window != null) { window.width = wantedWidth(); window.height = wantedHeight(); }
        if (host != null) host.invalidate();
    }
    void setOpacity(float value) {
        opacity = Math.max(.5f, Math.min(1f, value));
        // Keep glyphs fully opaque and the minimum panel opacity readable over a white app.
        int alpha = Math.round(220 + opacity * 35);
        setBackground(UiKit.shape(getContext(), Color.argb(alpha, 25, 33, 27), UiKit.BORDER, 18));
    }
    float opacity() { return opacity; }
    void update(String status, String best, String evaluation, float cp, float certainty,
                String engineStatus, RectF bounds, boolean white) {
        String verified = UciEngine.validMove(best) ? best : "";
        String number = evaluation == null || verified.isEmpty() ? "—" : evaluation;
        if (!status.contentEquals(state.getText())) state.setText(status);
        if (!verified.equals(lastMove)) { move.setText(UiState.moveLabel(verified)); lastMove = verified; }
        if (!number.equals(lastScore)) { score.setText(number); lastScore = number; }
        score.setTextColor(cp < 0 && !verified.isEmpty() ? UiKit.DANGER : UiKit.SAGE);
        confidence.setText(UiState.confidenceLabel(verified.isEmpty() ? 0 : certainty));
        engine.setText(engineStatus);
        chip.setText(verified.isEmpty() ? "SF" : "SF  " + number);
        chip.setContentDescription("Stockingfish, " + (verified.isEmpty() ? status : UiState.moveLabel(verified)
                + ", White's score " + number) + ". Double tap to expand. Drag to move.");
    }
    private int dp(float value) { return UiKit.dp(getContext(), value); }
}
