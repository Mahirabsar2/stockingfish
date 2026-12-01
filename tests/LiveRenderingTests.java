package dev.stockingfish.app;

import java.util.Arrays;

/** Actual pixel blends and display validity, independent of Android UI classes. */
public final class LiveRenderingTests {
    private static int count;
    private static void check(boolean value, String label) {
        count++;
        if (!value) throw new AssertionError(label);
    }
    public static void main(String[] args) {
        LiveDisplayState live = new LiveDisplayState();
        check(!live.moveVisible(0) && !live.evaluationVisible(0), "no invented initial analysis");
        live.confirm(100);
        check(live.moveVisible(100), "confirmed move visible");
        live.softFailure();
        check(live.moveVisible(800), "single bad frame does not flash highlights");
        check(!live.moveVisible(1800), "uncertain move expires rather than pretending current");
        check(live.evaluationVisible(1800), "previous evaluation retained during recovery");
        live.changed();
        check(!live.moveVisible(900), "changed board suppresses old move immediately");
        live.confirm(2000);
        check(live.moveVisible(2000), "legal recovery restores current guidance");
        live.confirm(3000);
        check(live.moveVisible(3000), "confirmed legal board refreshes indicator");
        check(!live.moveVisible(1801), "out-of-order confirmation time never moves display backward");
        check(!live.evaluationVisible(13000), "old evaluation expires");
        live.clear();
        check(!live.moveVisible(2100) && !live.evaluationVisible(2100), "privacy boundary clears display");

        int w = 80, h = 60;
        int[] paint = new int[w * h];
        Arrays.fill(paint, 20 * w + 5, 20 * w + 55, 0xff59c969);
        for (int y = 23; y < 48; y++) for (int x = 8; x < 40; x++) paint[y * w + x] = 0x3859c969;
        OverlayCompositor.Stamp stamp = OverlayCompositor.stamp(w, h, paint, 5, 5, 91);
        int[] original = new int[w * h];
        for (int i = 0; i < original.length; i++) original[i] = 0xff000000 | (i * 11777 & 0xffffff);
        int[] captured = original.clone();
        for (int i = 0; i < captured.length; i++) captured[i] = OverlayCompositor.blend(original[i], stamp.pixels[i]);
        check(OverlayCompositor.matches(captured, w, h, stamp), "paint fingerprint finds exact compositor generation");
        int corrected = OverlayCompositor.restore(captured, w, h, new OverlayCompositor.Stamp[]{stamp});
        check(corrected == 1, "known alpha blend reconstructed");
        int maximum = 0;
        for (int i = 0; i < captured.length; i++) for (int shift : new int[]{0, 8, 16})
            maximum = Math.max(maximum, Math.abs((captured[i] >> shift & 255) - (original[i] >> shift & 255)));
        check(maximum <= 3, "current pixels reconstructed within blend quantization, not historical pieces");
        int[] clean = original.clone();
        check(OverlayCompositor.restore(clean, w, h, new OverlayCompositor.Stamp[]{stamp}) == 0, "unpainted frame is not altered");
        check(Arrays.equals(clean, original), "no overlay never changes board pixels");
        OverlayCompositor.Stamp older = OverlayCompositor.stamp(w, h, paint.clone(), 5, 5, 17);
        int[] oldFrame = original.clone();
        for (int i = 0; i < oldFrame.length; i++) oldFrame[i] = OverlayCompositor.blend(original[i], older.pixels[i]);
        check(OverlayCompositor.restore(oldFrame, w, h, new OverlayCompositor.Stamp[]{stamp, older}) == 1, "previous paint generation survives capture timing");
        check(OverlayCompositor.restore(new int[30], 5, 6, new OverlayCompositor.Stamp[]{stamp}) == 0, "resize cannot apply old paint dimensions");
        OverlayCompositor.Stamp compact = OverlayCompositor.compact(stamp, 0, 0, w, h);
        int[] sparseCapture = original.clone();
        for (int i = 0; i < sparseCapture.length; i++) sparseCapture[i] = OverlayCompositor.blend(original[i], stamp.pixels[i]);
        check(compact.pixels == null, "live paint history does not retain full-screen image arrays");
        check(OverlayCompositor.restore(sparseCapture, w, h, new OverlayCompositor.Stamp[]{compact}) == 1,
                "compact paint restores the same current capture");
        check(Arrays.equals(sparseCapture, captured), "sparse and full paint reconstructions match exactly");
        int[] trustedPaint=new int[w*h];
        trustedPaint[30*w+25]=0xff25c3a3;
        trustedPaint[31*w+26]=0x4d25c3a3;
        OverlayCompositor.Stamp trusted=OverlayCompositor.stamp(w,h,trustedPaint,2,2,44,1f,new float[]{20,20,40,40});
        int[] trustedCapture=original.clone();
        for(int i=0;i<trustedCapture.length;i++)trustedCapture[i]=OverlayCompositor.blend(original[i],trustedPaint[i],1f);
        check(OverlayCompositor.restore(trustedCapture,w,h,new OverlayCompositor.Stamp[]{trusted})==1,"trusted generation recognized");
        check(trustedCapture[30*w+25]==0xff25c3a3,"opaque pixels are not fabricated by inversion");
        check(Math.abs((trustedCapture[31*w+26]&255)-(original[31*w+26]&255))<=1,"trusted alpha pixels reconstruct with actual window alpha");
        check(OverlayCompositor.matched(trustedCapture,w,h,new OverlayCompositor.Stamp[0])==null,"absent generation never invents a piece mask");
        float[] mapped = ViewportTransform.map(3, 50, 503, 550, 540, 1200, 1081, 2401);
        check(Math.abs(mapped[0] - 6.00556f) < .01f, "per-axis rounded width transform");
        check(Math.abs(mapped[1] - 100.04167f) < .01f, "per-axis rounded height transform");
        check(Math.abs((mapped[2] - mapped[0]) - 1000.9259f) < .01f, "noninteger source scaling");
        int gw = 1081, gh = 1800, gx = 12, gy = 421, size = 1056;
        int[] grid = new int[gw * gh];
        Arrays.fill(grid, 0xff15202c);
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++)
            grid[(gy + y) * gw + gx + x] = ((x / 132 + y / 132) & 1) == 0 ? 0xffeeeed2 : 0xff769656;
        BoardGeometry.Box precise = BoardGeometry.refineSource(grid, gw, gh,
                new BoardGeometry.Box(gx + 2, gy - 3, size - 3, .8));
        check(Math.abs(precise.x - gx) <= 1 && Math.abs(precise.y - gy) <= 1 && Math.abs(precise.size - size) <= 1,
                "source-resolution grid fit removes downsampling drift");
        float stroke = ViewportTransform.stroke(135, 3);
        check(Math.abs(stroke - 2.109375f)<.00001f, "border scales from exact 3px/192px regardless of density");
        System.out.println("PASS " + count + " live rendering assertions");
    }
}
