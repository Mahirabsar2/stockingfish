package dev.stockingfish.app;

/** Literal pixel expectations for the user-supplied 192px reference specification. */
public final class ClassificationRasterTests {
    private static int count;
    private static void check(boolean value, String why) { count++; if (!value) throw new AssertionError(why); }
    public static void main(String[] args) {
        check(ClassificationRaster.stroke(192) == 3, "reference border exactly 3px");
        check(ClassificationRaster.primaryBlur(192) == 12, "reference primary blur 12px");
        check(ClassificationRaster.secondaryBlur(192) == 22, "reference secondary blur 22px");
        check(ClassificationRaster.stroke(96) == 1.5f, "border scales without density clamping");
        check(ClassificationRaster.primaryBlur(96) == 6, "glow scales uniformly");
        int w=600,h=400,color=0xff25c3a3;
        int[] pixels=new int[w*h];
        ClassificationRaster.square(pixels,w,h,new float[]{40,60,232,252},color,false);
        ClassificationRaster.square(pixels,w,h,new float[]{330,60,522,252},color,true);
        check(pixels[156*w+136] == 0, "no source-square filler");
        check(pixels[156*w+426] == 0x4d25c3a3, "destination only 30% fill, exact RGB");
        check(pixels[60*w+100] == color, "solid border preserves supplied RGB");
        check((pixels[56*w+100]>>>24)>0, "neon glow extends outside border");
        check(pixels[399*w+599] == 0, "unrelated squares remain unpainted");
        for (int p:pixels) if(p!=0) check((p&0xffffff)==0x25c3a3, "no hue change, white outline or extra color");
        byte[] mask=new byte[16]; mask[5]=mask[6]=mask[9]=mask[10]=1;
        ClassificationRaster.piece(pixels,w,h,new float[]{40,60,232,252},mask,4,color);
        check(pixels[156*w+136]==color, "piece is fully solid, not translucent fill");
        check(pixels[80*w+60]==0, "piece paint does not fill the whole source square");
        ClassificationRaster.protectPiece(pixels,w,h,new float[]{330,60,522,252},mask,4);
        check(pixels[156*w+426]==0, "destination fill never tints an existing captured piece");
        check(!MemoryPolicy.pressure(20), "UI hidden is not memory pressure");
        for(int level:new int[]{5,10,15,40,60,80})check(MemoryPolicy.pressure(level), "real pressure recognized: "+level);
        check(!MemoryPolicy.pressure(0), "no trim is not pressure");
        System.out.println("PASS "+count+" exact classification/pixel/memory assertions");
    }
}
