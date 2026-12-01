package dev.stockingfish.app;

/** Invert only this overlay's known paint, identified by a generation marker outside the board. */
final class OverlayCompositor {
    static final float WINDOW_ALPHA = .79f;
    private static final int BITS = 24;
    static final class Stamp {
        final int width, height, markerX, markerY, code;
        final int[] pixels, positions, colors;
        float alpha=WINDOW_ALPHA;
        float[] hiddenSquare;
        Stamp(int w, int h, int[] pixels, int x, int y, int code) {
            this(w, h, pixels, x, y, code, null, null);
        }
        Stamp(int w, int h, int[] pixels, int x, int y, int code, int[] positions, int[] colors) {
            width=w; height=h; this.pixels=pixels; markerX=x; markerY=y; this.code=code;
            this.positions=positions; this.colors=colors;
        }
    }
    static Stamp stamp(int w, int h, int[] pixels, int x, int y, int generation) {
        return stamp(w,h,pixels,x,y,generation,WINDOW_ALPHA,null);
    }
    static Stamp stamp(int w,int h,int[] pixels,int x,int y,int generation,float alpha,float[] hiddenSquare) {
        if (pixels.length!=w*h || x<0 || y<0 || x+BITS>w || y+3>h)
            throw new IllegalArgumentException("Invalid overlay marker");
        int code=(0xa50001^(generation*0x45d9f3b))&0xffffff;
        for(int bit=0;bit<BITS;bit++)for(int dy=0;dy<3;dy++)
            pixels[(y+dy)*w+x+bit]=(code&(1<<bit))!=0?0xffffffff:0xff000000;
        Stamp result=new Stamp(w,h,pixels,x,y,code);
        result.alpha=alpha;result.hiddenSquare=hiddenSquare==null?null:hiddenSquare.clone();return result;
    }
    /** Preserve only painted pixels; translates the view's origin into physical screen space. */
    static Stamp compact(Stamp local,int originX,int originY,int screenW,int screenH) {
        if(local==null||local.pixels==null)throw new IllegalArgumentException("Missing paint pixels");
        int count=0;
        for(int y=0;y<local.height;y++)for(int x=0;x<local.width;x++)
            if(local.pixels[y*local.width+x]>>>24!=0&&x+originX>=0&&x+originX<screenW&&y+originY>=0&&y+originY<screenH)count++;
        int[] positions=new int[count],colors=new int[count];int n=0;
        for(int y=0;y<local.height;y++)for(int x=0;x<local.width;x++){
            int color=local.pixels[y*local.width+x],sx=x+originX,sy=y+originY;
            if(color>>>24==0||sx<0||sx>=screenW||sy<0||sy>=screenH)continue;
            positions[n]=sy*screenW+sx;colors[n++]=color;
        }
        Stamp result=new Stamp(screenW,screenH,null,local.markerX+originX,local.markerY+originY,local.code,positions,colors);
        result.alpha=local.alpha;result.hiddenSquare=local.hiddenSquare==null?null:local.hiddenSquare.clone();return result;
    }
    static boolean matches(int[] capture,int w,int h,Stamp stamp) {
        if(stamp==null||stamp.width!=w||stamp.height!=h||capture.length!=w*h
                ||stamp.markerX<0||stamp.markerY<0||stamp.markerX+BITS>w||stamp.markerY+3>h)return false;
        for(int bit=0;bit<BITS;bit++){
            int c=capture[(stamp.markerY+1)*w+stamp.markerX+bit];
            int low=Math.min(c>>16&255,Math.min(c>>8&255,c&255));
            int high=Math.max(c>>16&255,Math.max(c>>8&255,c&255));
            if((stamp.code&(1<<bit))!=0?low<184:high>71)return false;
        }
        return true;
    }
    static Stamp matched(int[] capture,int w,int h,Stamp[] recent){
        if(recent!=null)for(Stamp stamp:recent)if(matches(capture,w,h,stamp))return stamp;
        return null;
    }
    /** 1 reconstructed; 0 unpainted/unknown. Opaque pixels remain unknown, never fabricated. */
    static int restore(int[] capture,int w,int h,Stamp[] recent) {
        if(recent==null)return 0;
        for(Stamp stamp:recent)if(matches(capture,w,h,stamp)){
            if(stamp.positions!=null){
                for(int i=0;i<stamp.positions.length;i++){
                    int at=stamp.positions[i];capture[at]=invert(capture[at],stamp.colors[i],stamp.alpha);
                }
            }else for(int i=0;i<capture.length;i++)if(stamp.pixels[i]>>>24!=0)
                capture[i]=invert(capture[i],stamp.pixels[i],stamp.alpha);
            return 1;
        }
        return 0;
    }
    private static int invert(int captured,int paint,float windowAlpha){
        double a=(paint>>>24)/255.0*windowAlpha;
        if(a>=.995)return captured;
        int color=0xff000000;
        for(int shift=0;shift<=16;shift+=8){
            int c=(int)Math.round(((captured>>shift&255)-a*(paint>>shift&255))/(1-a));
            color|=Math.max(0,Math.min(255,c))<<shift;
        }
        return color;
    }
    static int blend(int background,int paint){return blend(background,paint,WINDOW_ALPHA);}
    static int blend(int background,int paint,float windowAlpha){
        double a=(paint>>>24)/255.0*windowAlpha;int color=0xff000000;
        for(int shift=0;shift<=16;shift+=8)
            color|=(int)Math.round((background>>shift&255)*(1-a)+(paint>>shift&255)*a)<<shift;
        return color;
    }
    private OverlayCompositor(){}
}
