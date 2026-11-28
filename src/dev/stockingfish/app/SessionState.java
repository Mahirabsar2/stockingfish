package dev.stockingfish.app;

/** Serializes analysis identity and invalidates stale results across consent, game and projection lifecycle. */
final class SessionState {
    volatile boolean practice=false, active=true; private long generation=0; private String fen="";
    synchronized long confirm(String f){generation++;fen=f;return generation;}
    synchronized void invalidate(){generation++;fen="";}
    synchronized void stop(){active=false;generation++;fen="";}
    synchronized boolean canPublish(long token,String f){return active&&practice&&generation==token&&fen.equals(f);}
}
