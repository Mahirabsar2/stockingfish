package dev.stockingfish.app;

import java.io.*;
import java.util.Arrays;

/** Synthetic regression fixtures prove contracts, not compatibility with unseen piece artwork. */
public final class ThemeTemplatesTests {
    private static int count;
    private static void check(boolean value, String message) {
        count++;
        if (!value) throw new AssertionError(message);
    }
    private static final int SIZE = 256;

    static int[] board(char[] pieces, boolean whiteBottom, boolean neon, int jitter) {
        int[] image = new int[SIZE * SIZE];
        for (int row = 0; row < 8; row++) for (int col = 0; col < 8; col++) {
            int square = whiteBottom ? (7 - row) * 8 + col : row * 8 + 7 - col;
            char piece = pieces[square];
            int background = ((row + col) & 1) == 0
                    ? (neon ? 0xfffaeee4 : 0xffeeeed2) : (neon ? 0xff4c89a4 : 0xff769656);
            for (int y = 0; y < 32; y++) for (int x = 0; x < 32; x++) {
                int color = background;
                if (neon && ((x + y * 2) % 17) < 3 && ((row + col) & 1) != 0)
                    color = 0xff619fb9;
                if (piece != '.') {
                    int type = "PNBRQK".indexOf(Character.toUpperCase(piece));
                    int dx = x - 16 - jitter, dy = y - 17;
                    boolean base = Math.abs(dx) <= 9 && dy >= 7 && dy <= 10;
                    boolean stem = Math.abs(dx) <= 3 + type && dy >= -6 && dy <= 7;
                    boolean crown = dy >= -11 && dy <= -7
                            && (Math.abs(dx) <= 2 || Math.abs(dx - (type + 3)) <= 1);
                    if (base || stem || crown) {
                        boolean white = Character.isUpperCase(piece);
                        color = white ? (neon ? 0xffffb4d5 : 0xfffafaf5)
                                : (neon ? 0xff463276 : 0xff444641);
                        if ((dy == 10 || Math.abs(dx) == 3 + type) && !base)
                            color = white ? 0xff3b3b47 : 0xff191b29;
                    }
                }
                image[(row * 32 + y) * SIZE + col * 32 + x] = color;
            }
        }
        return image;
    }

    private static ChessPosition move(ChessPosition p, String uci) {
        for (ChessPosition.Move m : p.legalMoves()) if (m.uci().equals(uci)) return p.apply(m);
        throw new AssertionError("Illegal fixture move " + uci);
    }

    private static int[] readPixels(String path, int[] dimensions) throws Exception {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(path)))) {
            dimensions[0]=in.readInt();dimensions[1]=in.readInt();
            int[] pixels=new int[dimensions[0]*dimensions[1]];
            for(int i=0;i<pixels.length;i++)pixels[i]=in.readInt();return pixels;
        }
    }

    public static void main(String[] args) throws Exception {
        if(args.length==3){
            int[] dimensions=new int[2];int[] first=readPixels(args[0],dimensions);
            int width=dimensions[0],height=dimensions[1];boolean white=Boolean.parseBoolean(args[2]);
            BoardGeometry.Box found=BoardGeometry.find(first,width,height,null).get(0);
            if (found.x != 0 || Math.abs(found.y - 137) > 1 || Math.abs(found.size - 512) > 1)
                throw new AssertionError("Real artwork grid must align with square boundaries: " + found.key()
                        + "; expected 0,137,512, score " + BoardGeometry.score(first,width,height,0,137,512));
            ThemeTemplates learned=ThemeTemplates.learn(first,width,height,found,white);
            int[] moved=readPixels(args[1],dimensions);
            ThemeTemplates.Read read=learned.classify(moved,width,height,found);
            char[] expected=move(move(move(ChessPosition.start(),"e2e4"),"e7e5"),"g1f3").board();
            if(!white){char[] copy=expected.clone();for(int i=0;i<64;i++)expected[i]=copy[63-i];}
            if(read==null||!Arrays.equals(read.board,expected))throw new AssertionError("Real artwork moved board mismatch; box "+found.key()+"; read "+(read==null?"abstained":GameTracker.toPlacement(read.board)));
            for (int delta : new int[]{-2,-1,1,2}) {
                int size=Math.min(width-found.x,found.size+delta);
                BoardGeometry.Box jitter=new BoardGeometry.Box(found.x,found.y,size,1);
                BoardGeometry.Box stable=BoardGeometry.stabilize(moved,width,height,found,jitter);
                ThemeTemplates.Read recovered=learned.classify(moved,width,height,stable);
                if(recovered==null||!Arrays.equals(recovered.board,expected))
                    throw new AssertionError("Crop jitter must not kill learned recognition: "+delta+" "+stable.key());
            }
            System.out.println("PASS real artwork, geometry "+found.key()+", 64 exact squares after three plies and four crop-jitter cases, minimum "+read.minimum);
            return;
        }
        BoardGeometry.Box box = new BoardGeometry.Box(0, 0, SIZE, 1);
        for (boolean neon : new boolean[]{false, true}) for (boolean whiteBottom : new boolean[]{true, false}) {
            char[] start = ChessPosition.start().board();
            int[] first = board(start, whiteBottom, neon, 0);
            ThemeTemplates templates = ThemeTemplates.learn(first, SIZE, SIZE, box, whiteBottom);
            ThemeTemplates.Read read = templates.classify(first, SIZE, SIZE, box);
            char[] expected = start.clone();
            if (!whiteBottom) for (int i = 0; i < 64; i++) expected[i] = start[63 - i];
            check(read != null && Arrays.equals(read.board, expected), "confirmed starting layout " + neon + "/" + whiteBottom);
            check(read.minimum >= .7f, "confident samples");
            check(read.confidences.length == 64, "one confidence value per observed square");
            ThemeTemplates.Read masked = templates.classify(first, SIZE, SIZE, box, 0);
            check(masked != null && Float.isNaN(masked.confidences[0]), "covered square has no invented confidence");
            float measuredSum = 0;
            for (int square = 1; square < 64; square++) measuredSum += masked.confidences[square];
            check(Math.abs(masked.mean - measuredSum / 63) < .00001f, "mean excludes unobserved square rather than filling 100 percent");
            ChessPosition p = move(move(move(ChessPosition.start(), "e2e4"), "e7e5"), "g1f3");
            int[] moved = board(p.board(), whiteBottom, neon, 0);
            read = templates.classify(moved, SIZE, SIZE, box);
            expected = p.board();
            if (!whiteBottom) {
                char[] flipped = expected.clone();
                for (int i = 0; i < 64; i++) expected[i] = flipped[63 - i];
            }
            check(read != null && Arrays.equals(read.board, expected), "moves across square colors " + neon + "/" + whiteBottom);
            int[] occluded = moved.clone();
            for (int y = 0; y < 32; y++) for (int x = 0; x < 32; x++)
                occluded[y * SIZE + x] = ((x + y) & 1) == 0 ? 0xff00ff00 : 0xffff00ff;
            check(templates.classify(occluded, SIZE, SIZE, box) == null, "unknown occlusion abstains");
            boolean rejected = false;
            try {
                ThemeTemplates.learn(board(p.board(), whiteBottom, neon, 0), SIZE, SIZE, box, whiteBottom);
            } catch (IllegalArgumentException expectedError) { rejected = true; }
            check(rejected, "learning a moved board is rejected");
            check(templates.difference(first, first, SIZE, SIZE, box) == 0, "identical calibration frames stable");
            check(templates.difference(first, moved, SIZE, SIZE, box) > .002f, "moving calibration frames not stable");
        }
        for (boolean neon : new boolean[]{false, true}) {
            int[] screen = new int[SIZE * 520];
            Arrays.fill(screen, 0xff171d27);
            int[] image = board(ChessPosition.start().board(), true, neon, 0);
            for (int y = 0; y < SIZE; y++) System.arraycopy(image, y * SIZE, screen, (y + 121) * SIZE, SIZE);
            BoardGeometry.Box found = BoardGeometry.find(screen, SIZE, 520, null).get(0);
            check(found.x == 0 && Math.abs(found.y - 121) <= 1 && Math.abs(found.size - SIZE) <= 1,
                    "grid boundaries align, not just flat square interiors: " + found.key());
        }
        int[] empty = new int[SIZE * SIZE];
        Arrays.fill(empty, 0xff777777);
        boolean rejected = false;
        try { ThemeTemplates.learn(empty, SIZE, SIZE, box, true); }
        catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected, "blank board cannot become a learned start");
        byte[][] silhouettes=PieceSilhouette.extract(board(ChessPosition.start().board(),true,false,0),SIZE,SIZE,box,ChessPosition.start().board());
        check(silhouettes[12]!=null && silhouettes[28]==null, "only observed piece squares have silhouette masks");
        int ink=0; for(byte pixel:silhouettes[12])if(pixel!=0)ink++;
        check(ink>100 && ink<PieceSilhouette.SIDE*PieceSilhouette.SIDE*.7, "piece silhouette is not a square filler");
        int[] textured = board(ChessPosition.start().board(), true, true, 0);
        byte[][] texturedMasks = PieceSilhouette.extract(textured, SIZE, SIZE, box, ChessPosition.start().board());
        check(texturedMasks[11] != null, "colored pieces on textured aqua board retain a silhouette");
        int falseTexture = 0;
        // These left-edge pixels contain only the blue square's diagonal texture, never a pawn.
        byte[] pawnMask = texturedMasks[11];
        for (int y = 10; y < 72; y++) for (int x = 8; x < 16; x++)
            if (pawnMask[y * PieceSilhouette.SIDE + x] != 0) falseTexture++;
        check(falseTexture == 0, "textured blue square must not be recolored as part of a pink piece: " + falseTexture);
        ThemeTemplates learnedMask=ThemeTemplates.learn(board(ChessPosition.start().board(),true,false,0),SIZE,SIZE,box,true);
        ThemeTemplates.Read partiallyHidden=learnedMask.classify(board(ChessPosition.start().board(),true,false,0),SIZE,SIZE,box,12);
        check(partiallyHidden!=null&&partiallyHidden.board[12]=='?', "opaque piece pixels explicitly unknown, never historical pixels");
        System.out.println("PASS " + count + " theme calibration assertions");
    }
}
