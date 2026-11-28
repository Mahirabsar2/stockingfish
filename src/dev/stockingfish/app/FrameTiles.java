package dev.stockingfish.app;

/** Model preprocessing contract: bilinear 256x256 RGB luma, [0,1], 64 bottom-left-rank tiles, 32x32. */
final class FrameTiles {
    static float[] extract(int[] screen,int width,int height,double left,double top,double size){
        float[] board=new float[65536];
        for(int py=0;py<256;py++)for(int px=0;px<256;px++){
            double x=Math.max(0,Math.min(width-1,left+(px+.5)*size/256-.5));
            double y=Math.max(0,Math.min(height-1,top+(py+.5)*size/256-.5));
            int x0=(int)x,y0=(int)y,x1=Math.min(width-1,x0+1),y1=Math.min(height-1,y0+1);double fx=x-x0,fy=y-y0;
            board[py*256+px]=(float)((lum(screen[y0*width+x0])*(1-fx)*(1-fy)+lum(screen[y0*width+x1])*fx*(1-fy)+lum(screen[y1*width+x0])*(1-fx)*fy+lum(screen[y1*width+x1])*fx*fy)/255.0);
        }
        float[] out=new float[65536];for(int rank=0;rank<8;rank++)for(int file=0;file<8;file++)for(int y=0;y<32;y++)System.arraycopy(board,((7-rank)*32+y)*256+file*32,out,(rank*8+file)*1024+y*32,32);return out;
    }
    private static double lum(int c){return .299*((c>>16)&255)+.587*((c>>8)&255)+.114*(c&255);}
}
