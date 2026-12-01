package dev.stockingfish.app;

/** Classification-only pixels, shared by the real overlay and JVM rendering tests. */
final class ClassificationRaster {
    static float stroke(float cell) { return 3 * cell / 192f; }
    static float primaryBlur(float cell) { return 12 * cell / 192f; }
    static float secondaryBlur(float cell) { return 22 * cell / 192f; }

    static void square(int[] pixels, int w, int h, float[] box, int color, boolean destination) {
        if (box == null) return;
        float cell=box[2]-box[0], border=stroke(cell), first=primaryBlur(cell), second=secondaryBlur(cell);
        float margin=second*3;
        int left=Math.max(0,(int)Math.floor(box[0]-margin)),right=Math.min(w,(int)Math.ceil(box[2]+margin));
        int top=Math.max(0,(int)Math.floor(box[1]-margin)),bottom=Math.min(h,(int)Math.ceil(box[3]+margin));
        for(int y=top;y<bottom;y++)for(int x=left;x<right;x++) {
            float px=x+.5f,py=y+.5f;
            boolean inside=px>=box[0]&&px<box[2]&&py>=box[1]&&py<box[3];
            double alpha=0;
            if(inside) {
                float edge=Math.min(Math.min(px-box[0],box[2]-px),Math.min(py-box[1],box[3]-py));
                if(edge<border)alpha=1;
                else if(destination)alpha=.30;
            } else {
                double dx=Math.max(Math.max(box[0]-px,px-box[2]),0);
                double dy=Math.max(Math.max(box[1]-py,py-box[3]),0);
                double distance=Math.hypot(dx,dy);
                // Gaussian outer glow, retaining the exact RGB at every alpha level.
                double a=Math.exp(-distance*distance/(2*first*first));
                double b=.45*Math.exp(-distance*distance/(2*second*second));
                alpha=1-(1-a)*(1-b);
            }
            int a=(int)Math.round(alpha*255);
            if(a>0)over(pixels,y*w+x,(a<<24)|(color&0xffffff));
        }
    }
    static void piece(int[] pixels,int w,int h,float[] box,byte[] mask,int side,int color) {
        if(box==null||mask==null||side<=0||mask.length!=side*side)return;
        for(int y=Math.max(0,(int)Math.floor(box[1]));y<Math.min(h,(int)Math.ceil(box[3]));y++)
            for(int x=Math.max(0,(int)Math.floor(box[0]));x<Math.min(w,(int)Math.ceil(box[2]));x++) {
                int mx=Math.min(side-1,Math.max(0,(int)((x+.5f-box[0])*side/(box[2]-box[0]))));
                int my=Math.min(side-1,Math.max(0,(int)((y+.5f-box[1])*side/(box[3]-box[1]))));
                if(mask[my*side+mx]!=0)pixels[y*w+x]=color|0xff000000;
            }
    }
    static void protectPiece(int[] pixels,int w,int h,float[] box,byte[] mask,int side){
        if(box==null||mask==null)return;
        for(int y=Math.max(0,(int)Math.floor(box[1]));y<Math.min(h,(int)Math.ceil(box[3]));y++)
            for(int x=Math.max(0,(int)Math.floor(box[0]));x<Math.min(w,(int)Math.ceil(box[2]));x++){
                int mx=Math.min(side-1,Math.max(0,(int)((x+.5f-box[0])*side/(box[2]-box[0]))));
                int my=Math.min(side-1,Math.max(0,(int)((y+.5f-box[1])*side/(box[3]-box[1]))));
                if(mask[my*side+mx]!=0)pixels[y*w+x]=0;
            }
    }
    private static void over(int[] pixels,int at,int paint) {
        int old=pixels[at];
        double a=(paint>>>24)/255.0,b=(old>>>24)/255.0,out=a+b*(1-a);
        if(out==0)return;
        int value=(int)Math.round(out*255)<<24;
        for(int shift:new int[]{16,8,0})value|=(int)Math.round((((paint>>shift)&255)*a+((old>>shift)&255)*b*(1-a))/out)<<shift;
        pixels[at]=value;
    }
    private ClassificationRaster() { }
}
