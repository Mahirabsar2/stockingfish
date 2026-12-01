package dev.stockingfish.app;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** JNI owns isolated Stockfish child handles. JVM tests use the same line protocol. */
final class NativeEnginePipe implements AutoCloseable {
 private static final boolean NATIVE;
 static {boolean loaded=false;if(System.getProperty("java.vm.name","").contains("Dalvik")||Boolean.getBoolean("stockingfish.native")){System.loadLibrary("enginepipe");loaded=true;}NATIVE=loaded;}
 private long handle;private Process process;private BufferedReader reader;private BufferedWriter writer;
 NativeEnginePipe(String path)throws IOException{if(NATIVE){handle=open(path);if(handle==0)throw new IOException("Cannot spawn native engine");}else{process=new ProcessBuilder(path).redirectErrorStream(true).start();reader=new BufferedReader(new InputStreamReader(process.getInputStream(),StandardCharsets.UTF_8));writer=new BufferedWriter(new OutputStreamWriter(process.getOutputStream(),StandardCharsets.UTF_8));}}
 String readLine()throws IOException{if(NATIVE)return receive(handle);return reader.readLine();}
 synchronized void send(String line)throws IOException{if(NATIVE){if(handle==0||!write(handle,line+"\n"))throw new IOException("Engine pipe closed");}else{writer.write(line);writer.newLine();writer.flush();}}
 boolean alive(){return NATIVE?handle!=0:process!=null&&process.isAlive();}
 public synchronized void close(){if(NATIVE){long h=handle;handle=0;if(h!=0)terminate(h);}else if(process!=null){process.destroy();if(process.isAlive())process.destroyForcibly();process=null;}}
 private static native long open(String path);
 private static native String receive(long handle);
 private static native boolean write(long handle,String line);
 private static native void terminate(long handle);
}
