package dev.stockingfish.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;

/** Optional foreground package metadata only. No node access, gestures, screenshots or content collection. */
public final class ChessBotAccessibilityService extends AccessibilityService {
    static volatile boolean connected=false,chessForeground=false;
    private static volatile ChessBotAccessibilityService active;
    static ChessBotAccessibilityService overlayContext(){return active;}
    @Override protected void onServiceConnected(){super.onServiceConnected();active=this;connected=true;chessForeground=false;}
    @Override public void onAccessibilityEvent(AccessibilityEvent e){
        if(e==null||e.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||e.getPackageName()==null)return;
        String pkg=e.getPackageName().toString();if(pkg.equals(getPackageName()))return;
        // Notification shade and Android permission dialogs are not game boards. Pause; never inspect their contents.
        boolean chess=UiState.targetMatches(pkg,false);
        if(chess==chessForeground)return;chessForeground=chess;
        if(OverlayService.running)startService(new Intent(this,OverlayService.class).setAction(OverlayService.TARGET).putExtra("active",chess));
    }
    @Override public void onInterrupt(){chessForeground=false;if(OverlayService.running)startService(new Intent(this,OverlayService.class).setAction(OverlayService.TARGET).putExtra("active",false));}
    @Override public void onDestroy(){active=null;connected=false;chessForeground=false;super.onDestroy();}
}
