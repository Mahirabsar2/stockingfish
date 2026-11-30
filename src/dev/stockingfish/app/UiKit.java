package dev.stockingfish.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Deliberately small, offline-native visual system. All dimensions are dp or sp. */
final class UiKit {
    static final int INK = 0xff0b1119, SURFACE = 0xff121d29, RAISED = 0xff1a2a39;
    static final int BORDER = 0xff2b4052, IVORY = 0xffedf5f6, SAGE = 0xff74e1c0;
    static final int MUTED = 0xffa6bacb, WARNING = 0xfff1cb87, DANGER = 0xffffb2a6;
    static final Typeface DISPLAY = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    static final Typeface BODY = Typeface.create("sans-serif", Typeface.NORMAL);
    static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    static final Typeface MONO = Typeface.create("monospace", Typeface.NORMAL);

    private UiKit() { }
    static int dp(Context c, float value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }
    static GradientDrawable shape(Context c, int fill, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(c, radius));
        if (stroke != 0) d.setStroke(dp(c, 1), stroke);
        return d;
    }
    static Drawable touch(Context c, int fill, int stroke, int radius) {
        ColorStateList feedback = new ColorStateList(new int[][] {
                new int[] {android.R.attr.state_focused}, new int[] {}
        }, new int[] {0x5574e1c0, 0x3374e1c0});
        return new RippleDrawable(feedback, shape(c, fill, stroke, radius),
                shape(c, 0xffffffff, 0, radius));
    }
    static TextView text(Context c, String value, float size, int color, Typeface face) {
        TextView view = new TextView(c);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(face);
        view.setIncludeFontPadding(false);
        view.setLineSpacing(dp(c, 3), 1f);
        view.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        return view;
    }
    static LinearLayout column(Context c) {
        LinearLayout layout = new LinearLayout(c);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }
    static LinearLayout row(Context c) {
        LinearLayout layout = new LinearLayout(c);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }
    static LinearLayout card(Context c) {
        LinearLayout layout = column(c);
        int padding = dp(c, 18);
        layout.setPadding(padding, padding, padding, padding);
        layout.setBackground(shape(c, SURFACE, BORDER, 12));
        return layout;
    }
    static void add(LinearLayout parent, View child, int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(parent.getContext(), top);
        parent.addView(child, params);
    }
    static View divider(Context c) {
        View line = new View(c);
        line.setBackgroundColor(BORDER);
        line.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(c, 1)));
        return line;
    }
    static TextView tag(Context c, String value) {
        TextView tag = text(c, value, 12, SAGE, MEDIUM);
        tag.setPadding(dp(c, 10), dp(c, 6), dp(c, 10), dp(c, 6));
        tag.setBackground(shape(c, RAISED, BORDER, 6));
        return tag;
    }
    static Button button(Context c, String label, boolean primary, Runnable action) {
        Button button = new Button(c);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setTypeface(MEDIUM);
        button.setTextColor(primary ? INK : IVORY);
        button.setMinHeight(dp(c, 54));
        button.setMinimumHeight(dp(c, 54));
        button.setPadding(dp(c, 16), dp(c, 13), dp(c, 16), dp(c, 13));
        button.setBackground(touch(c, primary ? SAGE : RAISED, primary ? 0 : BORDER, 10));
        button.setStateListAnimator(null);
        button.setOnClickListener(v -> action.run());
        return button;
    }
    static ColorStateList toggleColors() {
        return new ColorStateList(new int[][] {new int[] {android.R.attr.state_checked}, new int[] {}},
                new int[] {SAGE, MUTED});
    }

    /** Consistent vector-like line icons; no emoji font or remote image dependency. */
    static final class Icon extends Drawable {
        private final Context context;
        private final String name;
        private final int color;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Icon(Context context, String name, int color) {
            this.context = context;
            this.name = name;
            this.color = color;
            setBounds(0, 0, dp(context, 24), dp(context, 24));
        }
        @Override public int getIntrinsicWidth() { return dp(context, 24); }
        @Override public int getIntrinsicHeight() { return dp(context, 24); }
        @Override public void draw(Canvas canvas) {
            int save = canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(getBounds().width() / 24f, getBounds().height() / 24f);
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.65f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            Path path = new Path();
            switch (name) {
                case "home":
                    path.moveTo(3, 10); path.lineTo(12, 3); path.lineTo(21, 10);
                    path.moveTo(5, 9); path.lineTo(5, 21); path.lineTo(19, 21); path.lineTo(19, 9);
                    path.moveTo(10, 21); path.lineTo(10, 14); path.lineTo(14, 14); path.lineTo(14, 21);
                    canvas.drawPath(path, paint); break;
                case "setup":
                    path.moveTo(12, 3); path.lineTo(20, 6); path.lineTo(20, 12);
                    path.cubicTo(20, 16, 16, 20, 12, 22); path.cubicTo(8, 20, 4, 16, 4, 12);
                    path.lineTo(4, 6); path.close(); canvas.drawPath(path, paint);
                    path.reset(); path.moveTo(8, 12); path.lineTo(11, 15); path.lineTo(16, 9);
                    canvas.drawPath(path, paint); break;
                case "engine":
                    canvas.drawRoundRect(6, 6, 18, 18, 2, 2, paint);
                    canvas.drawRect(10, 10, 14, 14, paint);
                    for (int x = 8; x <= 16; x += 4) {
                        canvas.drawLine(x, 2, x, 6, paint); canvas.drawLine(x, 18, x, 22, paint);
                        canvas.drawLine(2, x, 6, x, paint); canvas.drawLine(18, x, 22, x, paint);
                    } break;
                case "guide":
                    path.moveTo(12, 6); path.cubicTo(8, 3, 5, 4, 2, 5); path.lineTo(2, 20);
                    path.cubicTo(5, 19, 8, 18, 12, 21); path.cubicTo(16, 18, 19, 19, 22, 20);
                    path.lineTo(22, 5); path.cubicTo(19, 4, 16, 3, 12, 6); path.lineTo(12, 21);
                    canvas.drawPath(path, paint); break;
                case "arrow":
                    canvas.drawLine(4, 12, 20, 12, paint);
                    canvas.drawLine(14, 6, 20, 12, paint); canvas.drawLine(14, 18, 20, 12, paint); break;
                case "check":
                    path.moveTo(5, 12); path.lineTo(10, 17); path.lineTo(20, 6);
                    canvas.drawPath(path, paint); break;
                case "minimize": canvas.drawLine(6, 12, 18, 12, paint); break;
                case "opacity":
                    canvas.drawCircle(12, 12, 8, paint); paint.setStyle(Paint.Style.FILL);
                    canvas.drawArc(new RectF(4, 4, 20, 20), 90, 180, true, paint); break;
                case "resize":
                    canvas.drawLine(9, 19, 19, 9, paint); canvas.drawLine(15, 19, 19, 15, paint); break;
                default: drawKnight(canvas, new RectF(2, 1, 22, 23), color);
            }
            canvas.restoreToCount(save);
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Original geometric knight silhouette, shared by the home artwork and identity mark. */
    static void drawKnight(Canvas canvas, RectF bounds, int color) {
        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.scale(bounds.width() / 100f, bounds.height() / 100f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        Path knight = new Path();
        knight.moveTo(22, 83); knight.lineTo(28, 68); knight.lineTo(44, 53);
        knight.lineTo(31, 57); knight.lineTo(17, 47); knight.lineTo(35, 22);
        knight.lineTo(37, 7); knight.lineTo(50, 17); knight.lineTo(62, 15);
        knight.cubicTo(88, 33, 82, 55, 72, 73); knight.lineTo(77, 83); knight.close();
        canvas.drawPath(knight, p);
        canvas.drawRoundRect(18, 88, 82, 97, 3, 3, p);
        p.setColor(INK); canvas.drawCircle(44, 32, 2.5f, p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.2f); p.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(60, 28, 67, 39, p);
        canvas.restoreToCount(save);
    }
}
