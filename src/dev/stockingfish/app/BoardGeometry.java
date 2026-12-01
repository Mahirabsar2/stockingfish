package dev.stockingfish.app;

import java.util.*;

/** Palette-independent lattice search + robust alternating-corner colour validation. Axis aligned 2D boards only. */
final class BoardGeometry {
    static final class Box {
        final int x,y,size;final double score;
        Box(int x,int y,int s,double v){this.x=x;this.y=y;size=s;score=v;}
        String key(){return x+","+y+","+size;}
    }
    private static final class Axis {final int origin,size;final double score;Axis(int o,int s,double v){origin=o;size=s;score=v;}}
    static List<Box> find(int[] pixels,int width,int height,Box prior){
        if(width<96||height<96)return Collections.emptyList();
        List<Box> found=new ArrayList<>();
        if(prior!=null&&prior.x>=0&&prior.y>=0&&prior.x+prior.size<=width&&prior.y+prior.size<=height){Box b=refine(pixels,width,height,prior,3);if(b.score>.85){found.add(b);return found;}if(b.score>.68)put(found,b,8);}
        // Mobile boards usually span the viewport. Search these before texture gradients.
        for(int size: new int[]{Math.min(width,height),Math.min(width,height)-8,(int)(Math.min(width,height)*.95)}){
            if(size<96)continue;
            int x=(width-size)/2;
            for(int y=0;y+size<=height;y+=Math.max(2,size/100)){
                double value=score(pixels,width,height,x,y,size);
                if(value>.85)put(found,new Box(x,y,size,value),8);
            }
        }
        if(!found.isEmpty()){
            List<Box> fast=new ArrayList<>();
            // Palette scores plateau inside a square. Search beyond the coarse-grid
            // pruning radius, then refine at pixel resolution to recover the edge.
            for(Box box:found){Box b=refine(pixels,width,height,box,Math.max(8,box.size/50));b=refine(pixels,width,height,b,2);put(fast,b,4);}
            return fast;
        }
        double[] rows=new double[height],cols=new double[width];
        for(int y=1;y<height;y++)for(int x=1;x<width;x++){
            int v=pixels[y*width+x];double dx=distance(v,pixels[y*width+x-1]),dy=distance(v,pixels[(y-1)*width+x]);cols[x]+=dx;rows[y]+=dy;
        }
        List<Axis> xs=axes(cols,Math.min(width,height)),ys=axes(rows,Math.min(width,height));
        for(Axis a:xs){int step=Math.max(2,a.size/64);for(int y=0;y+a.size<=height;y+=step){double score=score(pixels,width,height,a.origin,y,a.size);if(score>.52)put(found,new Box(a.origin,y,a.size,score),8);}}
        for(Axis a:ys){int step=Math.max(2,a.size/64);for(int x=0;x+a.size<=width;x+=step){double score=score(pixels,width,height,x,a.origin,a.size);if(score>.52)put(found,new Box(x,a.origin,a.size,score),8);}}
        List<Box> shifted=new ArrayList<>();
        // Gradient peaks may select a translated seven-line lattice. Include its
        // one-cell neighbors before pruning, otherwise the true board can vanish.
        for(Box b:found){
            int cell=Math.round(b.size/8f);
            for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
                int x=b.x+dx*cell,y=b.y+dy*cell;
                if(x<0||y<0||x+b.size>width||y+b.size>height)continue;
                put(shifted,new Box(x,y,b.size,score(pixels,width,height,x,y,b.size)),8);
            }
        }
        List<Box> refined=new ArrayList<>();
        for(Box b:shifted){
            Box r=refine(pixels,width,height,b,Math.max(3,b.size/64));
            if(r.score>.58)put(refined,r,8);
        }
        if(!refined.isEmpty()){
            double floor=refined.get(0).score-.035;
            refined.removeIf(box->box.score<floor);
        }
        return refined;
    }
    private static double distance(int a,int b){return Math.abs(((a>>16)&255)-((b>>16)&255))+Math.abs(((a>>8)&255)-((b>>8)&255))+Math.abs((a&255)-(b&255));}
    private static List<Axis> axes(double[] response,int maximum){
        List<Axis> best=new ArrayList<>();double avg=0;for(double d:response)avg+=d;avg=Math.max(1,avg/response.length);
        for(int size=96;size<=maximum;size+=2){double cell=size/8.0;for(int o=0;o+size<=response.length;o+=2){double sum=0,weak=Double.POSITIVE_INFINITY;for(int i=1;i<8;i++){int at=(int)Math.round(o+i*cell);double v=0;for(int j=-1;j<=1;j++)if(at+j>=0&&at+j<response.length)v=Math.max(v,response[at+j]);sum+=v;weak=Math.min(weak,v);}double val=(sum/7*.7+weak*.3)/avg;
            if(val<1.1)continue;Axis a=new Axis(o,size,val);int at=0;while(at<best.size()&&best.get(at).score>=val)at++;if(at>=18)continue;boolean near=false;for(Axis old:best)if(Math.abs(old.origin-o)<4&&Math.abs(old.size-size)<5){near=true;break;}if(!near){best.add(at,a);if(best.size()>18)best.remove(18);}
        }}return best;
    }
    private static void put(List<Box> list,Box b,int limit){
        for(int i=0;i<list.size();i++){Box a=list.get(i);if(Math.abs(a.x-b.x)<Math.max(4,b.size/32)&&Math.abs(a.y-b.y)<Math.max(4,b.size/32)&&Math.abs(a.size-b.size)<Math.max(4,b.size/32)){if(a.score>=b.score)return;list.remove(i);break;}}
        int at=0;while(at<list.size()&&list.get(at).score>=b.score)at++;list.add(at,b);if(list.size()>limit)list.remove(limit);
    }
    private static Box refine(int[] p,int w,int h,Box b,int radius){Box best=b;int step=Math.max(1,radius/3);for(int s=Math.max(96,b.size-radius);s<=b.size+radius;s+=step)for(int y=Math.max(0,b.y-radius);y<=Math.min(h-s,b.y+radius);y+=step)for(int x=Math.max(0,b.x-radius);x<=Math.min(w-s,b.x+radius);x+=step){double v=score(p,w,h,x,y,s);if(v>best.score)best=new Box(x,y,s,v);}return best;}
    static double score(int[] p,int w,int h,int x,int y,int size){
        if(x<0||y<0||x+size>w||y+size>h||size<64)return -1;
        double[][] samples=new double[3][64];double cell=size/8.0;
        // Median of four in-square corners tolerates coordinates, highlights, and most piece silhouettes.
        for(int row=0;row<8;row++)for(int col=0;col<8;col++){
            int[] c=new int[4];int k=0;for(double fy:new double[]{.13,.87})for(double fx:new double[]{.13,.87})c[k++]=p[(y+(int)((row+fy)*cell))*w+x+(int)((col+fx)*cell)];
            for(int channel=0;channel<3;channel++){int shift=16-channel*8;int[] v={(c[0]>>shift)&255,(c[1]>>shift)&255,(c[2]>>shift)&255,(c[3]>>shift)&255};Arrays.sort(v);samples[channel][row*8+col]=(v[1]+v[2])*.5;}
        }
        double contrast=0,error=0;int inliers=0;double[][] centers=new double[2][3];
        for(int parity=0;parity<2;parity++)for(int channel=0;channel<3;channel++){double[] vals=new double[32];int n=0;for(int i=0;i<64;i++)if(((i/8+i%8)&1)==parity)vals[n++]=samples[channel][i];Arrays.sort(vals);double sum=0;for(int i=5;i<27;i++)sum+=vals[i];centers[parity][channel]=sum/22;}
        for(int c=0;c<3;c++)contrast+=Math.pow(centers[0][c]-centers[1][c],2);
        if(contrast<36)return 0;
        for(int i=0;i<64;i++){int parity=(i/8+i%8)&1;double own=0,other=0;for(int c=0;c<3;c++){own+=Math.pow(samples[c][i]-centers[parity][c],2);other+=Math.pow(samples[c][i]-centers[1-parity][c],2);}error+=Math.min(contrast,own);if(own<other&&own<contrast*.6)inliers++;}
        double palette=(inliers/64.0)*.6+Math.max(0,1-error/(64*contrast))*.4;
        // Flat square interiors have a wide score plateau. Require the actual seven
        // boundaries too: a few pixels of drift can change every CNN tile.
        double edges=0;
        for(int line=1;line<8;line++)for(int square=0;square<8;square++){
            int bx=x+(int)Math.round(line*cell),by=y+(int)Math.round(line*cell);
            int cx=x+(int)((square+.18)*cell),cy=y+(int)((square+.18)*cell);
            edges+=edge(p[cy*w+Math.max(x,bx-1)],p[cy*w+Math.min(x+size-1,bx+1)],contrast);
            edges+=edge(p[Math.max(y,by-1)*w+cx],p[Math.min(y+size-1,by+1)*w+cx],contrast);
        }
        return palette*.82+edges/112*.18;
    }
    /** Keep a validated lattice instead of moving every piece crop when artwork changes a score tie. */
    static Box stabilize(int[] pixels,int width,int height,Box prior,Box candidate){
        if(prior==null)return candidate;
        if(candidate==null)return null;
        if(Math.abs(prior.x-candidate.x)<=3&&Math.abs(prior.y-candidate.y)<=3&&Math.abs(prior.size-candidate.size)<=3){
            double evidence=score(pixels,width,height,prior.x,prior.y,prior.size);
            if(evidence>=.90)return new Box(prior.x,prior.y,prior.size,evidence);
        }
        return candidate;
    }
    /** Refit the seven internal grid lines at physical-pixel resolution. */
    static Box refineSource(int[] pixels,int width,int height,Box estimate){
        Box seeded=new Box(estimate.x,estimate.y,estimate.size,
                score(pixels,width,height,estimate.x,estimate.y,estimate.size));
        Box coarse=refine(pixels,width,height,seeded,Math.max(4,estimate.size/150));
        return refine(pixels,width,height,coarse,2);
    }
    private static double edge(int a,int b,double contrast){
        double delta=0;
        for(int shift:new int[]{16,8,0})delta+=Math.pow(((a>>shift)&255)-((b>>shift)&255),2);
        return Math.min(1,Math.sqrt(delta/contrast));
    }
}
