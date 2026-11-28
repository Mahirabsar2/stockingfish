package dev.stockingfish.app;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
public final class GeometryCli {
 public static void main(String[] args)throws Exception {
  DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(args[0])));int w=in.readInt(),h=in.readInt();int[] p=new int[w*h];for(int i=0;i<p.length;i++)p[i]=in.readInt();in.close();
  long start=System.nanoTime();List<BoardGeometry.Box> boxes=BoardGeometry.find(p,w,h,null);int k=0;
  System.out.print("{\"millis\":"+(System.nanoTime()-start)/1000000+",\"boxes\":[");
  for(BoardGeometry.Box b:boxes){if(k>0)System.out.print(",");float[] tiles=FrameTiles.extract(p,w,h,b.x,b.y,b.size);ByteBuffer bytes=ByteBuffer.allocate(tiles.length*4).order(ByteOrder.LITTLE_ENDIAN);for(float f:tiles)bytes.putFloat(f);String file=args[1]+"-"+k+".f32";Files.write(Paths.get(file),bytes.array());System.out.print("{\"x\":"+b.x+",\"y\":"+b.y+",\"size\":"+b.size+",\"score\":"+b.score+",\"file\":\""+file+"\"}");k++;}
  System.out.println("]}");
 }
}
