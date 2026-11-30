package dev.stockingfish.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import org.json.JSONObject;

/** Offline controls only. The bridge never receives frames, paths or arbitrary commands. */
final class ControlPanel extends WebView {
    private final SharedPreferences prefs;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean destroyed;

    ControlPanel(Context context, SharedPreferences preferences) {
        super(context);
        prefs = preferences;
        setBackgroundColor(UiKit.INK);
        getSettings().setJavaScriptEnabled(true);
        getSettings().setAllowFileAccess(false);
        getSettings().setAllowContentAccess(false);
        getSettings().setBlockNetworkLoads(true);
        getSettings().setDomStorageEnabled(false);
        setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return new WebResourceResponse("text/plain", "UTF-8", new ByteArrayInputStream(new byte[0]));
            }
        });
        addJavascriptInterface(new Controls(), "EngineControls");
        try (InputStream in = context.getAssets().open("ui/engine.html");
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            loadDataWithBaseURL("https://stockingfish.invalid/", out.toString("UTF-8"), "text/html", "UTF-8", null);
        } catch (Exception error) {
            loadData("<p>Controls unavailable. Restart the app.</p>", "text/html", "UTF-8");
        }
    }

    final class Controls {
        @JavascriptInterface public String state() {
            try {
                return new JSONObject()
                        .put("engine_time_ms", UiState.thinkMillis(prefs.getInt("engine_time_ms", 900)))
                        .put("engine_depth", UiState.depth(prefs.getInt("engine_depth", 12)))
                        .put("board_theme", prefs.getInt("board_theme", 0))
                        .put("reduce_motion", prefs.getInt("reduce_motion", 0)).toString();
            } catch (Exception error) { return "{}"; }
        }

        @JavascriptInterface public void contentHeight(int cssPixels) {
            final int height = UiKit.dp(getContext(), Math.max(120, Math.min(6000, cssPixels)));
            main.post(() -> {
                if (destroyed || getLayoutParams() == null || getLayoutParams().height == height) return;
                android.view.ViewGroup.LayoutParams layout = getLayoutParams();
                layout.height = height; setLayoutParams(layout);
            });
        }

        @JavascriptInterface public void set(String key, int raw) {
            final int value;
            if ("engine_time_ms".equals(key)) value = UiState.thinkMillis(raw);
            else if ("engine_depth".equals(key)) value = UiState.depth(raw);
            else if ("board_theme".equals(key) || "reduce_motion".equals(key)) value = raw == 1 ? 1 : 0;
            else return;
            main.post(() -> prefs.edit().putInt(key, value).apply());
        }
    }

    @Override public void destroy() {
        destroyed = true;
        main.removeCallbacksAndMessages(null);
        removeJavascriptInterface("EngineControls");
        stopLoading();
        super.destroy();
    }
}
