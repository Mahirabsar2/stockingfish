package dev.stockingfish.app;

/** Independent of frame cadence: exact placement and geometry must agree for at least 600 ms. */
final class StableGate {
    private String candidate=""; private long first; private int frames;
    synchronized boolean accept(String key,long now,boolean reliable){
        if(!reliable){reset();return false;}
        if(!candidate.equals(key)){candidate=key;first=now;frames=1;return false;}
        frames++;return frames>=2&&now-first>=600;
    }
    synchronized void reset(){candidate="";frames=0;first=0;}
}
