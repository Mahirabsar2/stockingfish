package dev.stockingfish.app;

import java.io.*;
import java.util.*;

/** Actual artwork and current moved pixels under a previous move's persistent overlay. */
public final class OverlayFixtureTests {
    static int[] paint(int width, int height, BoardGeometry.Box board, String move, boolean whiteBottom, int generation) {
        int[] overlay = new int[width * height];
        for (int side = 0; side < 2; side++) {
            float[] square = AnalysisStyle.square(board.x, board.y, board.size,
                    ChessPosition.parseSquare(move.substring(side * 2, side * 2 + 2)), whiteBottom);
            int stroke = Math.round(ViewportTransform.stroke(board.size / 8f, 1));
            for (int y = (int) square[1]; y < square[3]; y++) for (int x = (int) square[0]; x < square[2]; x++) {
                boolean border = x < square[0] + stroke || x >= square[2] - stroke
                        || y < square[1] + stroke || y >= square[3] - stroke;
                if (x >= 0 && x < width && y >= 0 && y < height)
                    overlay[y * width + x] = border ? 0xff59c969 : side == 1 ? 0x3059c969 : 0;
            }
        }
        return overlay;
    }
    static int[] capturedAndRestored(int[] pixels, int width, int height, BoardGeometry.Box board, String move, boolean whiteBottom) {
        int[] paint = paint(width, height, board, move, whiteBottom, 33);
        int markerY = board.y >= 10 ? board.y - 6 : board.y + board.size + 3;
        OverlayCompositor.Stamp stamp = OverlayCompositor.stamp(width, height, paint, board.x + 2, markerY, 33);
        int[] capture = pixels.clone();
        for (int i = 0; i < capture.length; i++) capture[i] = OverlayCompositor.blend(capture[i], paint[i]);
        if (OverlayCompositor.restore(capture, width, height, new OverlayCompositor.Stamp[]{stamp}) != 1)
            throw new AssertionError("Exact capture generation was not detected");
        return capture;
    }
    private static int[] read(String path, int[] dims) throws Exception {
        try (DataInputStream input = new DataInputStream(new BufferedInputStream(new FileInputStream(path)))) {
            dims[0] = input.readInt(); dims[1] = input.readInt();
            int[] result = new int[dims[0] * dims[1]];
            for (int i = 0; i < result.length; i++) result[i] = input.readInt();
            return result;
        }
    }
    public static void main(String[] args) throws Exception {
        int[] dims = new int[2], first = read(args[0], dims);
        int w = dims[0], h = dims[1]; boolean white = Boolean.parseBoolean(args[2]);
        BoardGeometry.Box box = BoardGeometry.find(first, w, h, null).get(0);
        ThemeTemplates templates = ThemeTemplates.learn(first, w, h, box, white);
        int[] moved = read(args[1], dims);
        char[] expected = CoreTests.play(ChessPosition.start(), "e2e4", "e7e5", "g1f3").board();
        if (!white) { char[] copy = expected.clone(); for (int i = 0; i < 64; i++) expected[i] = copy[63 - i]; }
        // The e2/e4 and e7/e5 highlights overlap squares whose real pieces have just moved.
        for (String oldMove : new String[]{"e2e4", "e7e5", "g1f3", "b1c3"}) {
            int[] restored = capturedAndRestored(moved, w, h, box, oldMove, white);
            BoardGeometry.Box aligned = BoardGeometry.find(restored, w, h, box).get(0);
            ThemeTemplates.Read read = templates.classify(restored, w, h, aligned);
            if (read == null || !Arrays.equals(expected, read.board))
                throw new AssertionError("Persistent overlay changed current piece recognition: " + oldMove + "/" + white);
        }
        System.out.println("PASS 4 overlay/current-piece artwork cases");
    }
}
