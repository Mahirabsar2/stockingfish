package dev.stockingfish.app;

import java.util.Arrays;

/** In-memory observed piece silhouettes; no redistributed artwork or invented piece shapes. */
final class PieceSilhouette {
    static final int SIDE=96;
    static byte[][] extract(int[] pixels,int width,int height,BoardGeometry.Box box,char[] placement){
        byte[][] masks=new byte[64][];
        double cell=box.size/8.0;
        int[][] backgrounds = emptySquareBackgrounds(pixels, width, height, box, placement);
        for(int square=0;square<64;square++){
            if(placement[square]=='.'||placement[square]=='?')continue;
            double left=box.x+(square%8)*cell,top=box.y+(7-square/8)*cell;
            int[][] corners=new int[3][4];int n=0;
            for(double y:new double[]{.07,.93})for(double x:new double[]{.07,.93}){
                int color=pixels[Math.min(height-1,(int)(top+y*cell))*width+Math.min(width-1,(int)(left+x*cell))];
                for(int c=0;c<3;c++)corners[c][n]=(color>>(16-c*8))&255;n++;
            }
            int[] background=new int[3];
            for(int c=0;c<3;c++){Arrays.sort(corners[c]);background[c]=(corners[c][1]+corners[c][2])/2;}
            byte[] mask=new byte[SIDE*SIDE];int ink=0;
            for(int y=0;y<SIDE;y++)for(int x=0;x<SIDE;x++){
                // Coordinate labels occupy the outer edges, not the actual piece silhouette.
                if(x<SIDE*.07||x>=SIDE*.93||y<SIDE*.04||y>=SIDE*.96)continue;
                int px=Math.max(0,Math.min(width-1,(int)(left+(x+.5)*cell/SIDE)));
                int py=Math.max(0,Math.min(height-1,(int)(top+(y+.5)*cell/SIDE)));
                int color=pixels[py*width+px];double delta=0;
                int[] texture = backgrounds[(square % 8 + 7 - square / 8) & 1];
                int reference = texture == null ? 0 : texture[y * SIDE + x];
                for(int c=0;c<3;c++){
                    int channel = texture == null ? background[c] : (reference >> (16-c*8)) & 255;
                    double d=((color>>(16-c*8))&255)-channel;delta+=d*d;
                }
                if(delta>3*18*18){mask[y*SIDE+x]=1;ink++;}
            }
            if(ink>SIDE*SIDE*.03&&ink<SIDE*SIDE*.75)masks[square]=mask;
        }
        return masks;
    }
    /** Repeating board texture is background, not part of the piece. Never sample occupied squares. */
    private static int[][] emptySquareBackgrounds(int[] pixels, int width, int height,
                                                  BoardGeometry.Box box, char[] placement) {
        int[][] result = new int[2][];
        double cell = box.size / 8.0;
        for (int parity = 0; parity < 2; parity++) {
            int[] squares = new int[32];
            int count = 0;
            for (int square = 0; square < 64; square++)
                if (placement[square] == '.' && ((square % 8 + 7 - square / 8) & 1) == parity)
                    squares[count++] = square;
            // A single empty square could be highlighted. Require a robust background sample.
            if (count < 3) continue;
            int[] texture = new int[SIDE * SIDE];
            int[] colors = new int[count], values = new int[count];
            for (int y = 0; y < SIDE; y++) for (int x = 0; x < SIDE; x++) {
                for (int i = 0; i < count; i++) {
                    int square = squares[i];
                    int px = Math.max(0, Math.min(width - 1, (int) (box.x + (square % 8 + (x + .5) / SIDE) * cell)));
                    int py = Math.max(0, Math.min(height - 1, (int) (box.y + (7 - square / 8 + (y + .5) / SIDE) * cell)));
                    colors[i] = pixels[py * width + px];
                }
                int color = 0xff000000;
                for (int shift = 0; shift <= 16; shift += 8) {
                    for (int i = 0; i < count; i++) values[i] = (colors[i] >> shift) & 255;
                    Arrays.sort(values);
                    color |= ((values[(count - 1) / 2] + values[count / 2]) / 2) << shift;
                }
                texture[y * SIDE + x] = color;
            }
            result[parity] = texture;
        }
        return result;
    }
    private PieceSilhouette(){}
}
