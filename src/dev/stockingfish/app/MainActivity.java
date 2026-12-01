package dev.stockingfish.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.media.projection.MediaProjectionConfig;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Native, offline setup and session controls. No editable FEN, accounts or network client. */
public final class MainActivity extends Activity {
    static final String PREFS = "stockingfish3";
    private static final int CAPTURE = 301, NOTIFY = 302;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService selfTestWorker = Executors.newSingleThreadExecutor();
    private SharedPreferences prefs;
    private LinearLayout shell, page, navigation;
    private ScrollView scroll;
    private TextView sessionTitle, sessionDetail, overlayState, notificationState, safeguardState;
    private TextView depthValue, timeValue, diagnostic;
    private TextView liveMove, liveScore, liveDetails, liveCandidates, logBody;
    private LiveEvalBar liveBar;
    private String logFilter="";
    private boolean freshTheme=true, freshWhite=true;
    private ControlPanel engineControls;
    private Switch practice;
    private Button sessionAction, testAction;
    private volatile DualEngineAnalysis testEngine;
    private String testResult = "Run a separate engine check. This does not test screen recognition.";
    private int destination = 0;
    private boolean pendingCapture, testing;
    private final Runnable refresh = new Runnable() {
        @Override public void run() { renderStatus(); main.postDelayed(this, 1000); }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        SessionLog.initialize(new File(getFilesDir(), "analysis-events.log"));
        if (!OverlayService.running && state == null) prefs.edit().putBoolean("bot_mode", false).apply();
        if (state != null) {
            destination = Math.max(0, Math.min(4, state.getInt("destination", 0)));
            pendingCapture = state.getBoolean("pending_capture", false);
            testResult = state.getString("test_result", testResult);
        }
        buildShell();
        showDestination(destination);
        if (state == null && prefs.getInt("onboarding", 0) < 3) main.post(() -> onboarding(0));
    }

    private void buildShell() {
        getWindow().setStatusBarColor(UiKit.INK);
        getWindow().setNavigationBarColor(UiKit.INK);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        shell = UiKit.column(this);
        shell.setBackgroundColor(UiKit.INK);
        shell.setOnApplyWindowInsetsListener((view, insets) -> {
            int left, top, right, bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                left = bars.left; top = bars.top; right = bars.right; bottom = bars.bottom;
            } else {
                left = insets.getSystemWindowInsetLeft(); top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight(); bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(left, top, right, bottom);
            return insets;
        });
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout.LayoutParams body = new LinearLayout.LayoutParams(-1, 0, 1);
        shell.addView(scroll, body);
        shell.addView(UiKit.divider(this));
        navigation = UiKit.row(this);
        navigation.setPadding(dp(8), dp(4), dp(8), dp(4));
        shell.addView(navigation, new LinearLayout.LayoutParams(-1, -2));
        setContentView(shell);
        shell.requestApplyInsets();
    }

    private void showDestination(int index) {
        destination = index;
        if (engineControls != null) { engineControls.destroy(); engineControls = null; }
        sessionTitle = sessionDetail = overlayState = notificationState = safeguardState = null;
        practice = null; sessionAction = null; depthValue = timeValue = diagnostic = null; testAction = null;
        liveMove = liveScore = liveDetails = liveCandidates = logBody = null; liveBar = null;
        page = UiKit.column(this);
        page.setPadding(dp(18), dp(18), dp(18), dp(24));
        scroll.removeAllViews();
        scroll.addView(page, new ScrollView.LayoutParams(-1, -2));
        scroll.scrollTo(0, 0);
        header();
        if (index == 0) home();
        else if (index == 1) setup();
        else if (index == 2) engine();
        else if (index == 3) guide();
        else logs();
        renderNavigation();
        renderStatus();
        if (prefs.getInt("reduce_motion", 0) == 0) { page.setAlpha(0f); page.setTranslationY(dp(10)); page.animate().alpha(1f).translationY(0f).setDuration(200).start(); }
    }

    private void header() {
        LinearLayout row = UiKit.row(this);
        TextView brand = text("STOCKINGFISH", 15, UiKit.IVORY, UiKit.MEDIUM);
        brand.setLetterSpacing(.12f);
        brand.setCompoundDrawablesWithIntrinsicBounds(new UiKit.Icon(this, "knight", UiKit.SAGE), null, null, null);
        brand.setCompoundDrawablePadding(dp(9));
        row.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(UiKit.tag(this, UiState.VERSION));
        add(page, row, 0);
    }

    private void renderNavigation() {
        navigation.removeAllViews();
        String[] labels = {"Desk", "Setup", "Engine", "Guide", "Logs"};
        String[] icons = {"home", "setup", "engine", "guide", "logs"};
        for (int i = 0; i < labels.length; i++) {
            final int target = i;
            boolean selected = i == destination;
            Button button = new Button(this);
            button.setText(labels[i]); button.setAllCaps(false); button.setTextSize(12);
            button.setTypeface(UiKit.MEDIUM);
            button.setTextColor(selected ? UiKit.SAGE : UiKit.MUTED);
            button.setCompoundDrawablesWithIntrinsicBounds(null,
                    new UiKit.Icon(this, icons[i], selected ? UiKit.SAGE : UiKit.MUTED), null, null);
            button.setCompoundDrawablePadding(dp(5));
            button.setPadding(dp(2), dp(8), dp(2), dp(8));
            button.setMinWidth(0); button.setMinimumWidth(0); button.setMinHeight(dp(60));
            button.setBackground(UiKit.touch(this, selected ? UiKit.RAISED : UiKit.INK, 0, 14));
            button.setStateListAnimator(null); button.setSelected(selected);
            button.setContentDescription(labels[i] + (selected ? ", selected" : ""));
            button.setOnClickListener(v -> showDestination(target));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
            params.leftMargin = dp(2); params.rightMargin = dp(2);
            navigation.addView(button, params);
        }
    }

    private void home() {
        pageTitle("Analysis desk", "Your board, tracked live. Two engines. One verified move.");

        LinearLayout session = card(page, 22);
        LinearLayout row = UiKit.row(this);
        TextView label = text("SESSION CONTROL", 11, UiKit.SAGE, UiKit.MONO);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(UiKit.tag(this, "OFFLINE"));
        add(session, row, 0);
        sessionTitle = text("", 23, UiKit.IVORY, UiKit.DISPLAY);
        add(session, sessionTitle, 14);
        sessionDetail = text("", 14, UiKit.MUTED, UiKit.BODY);
        sessionDetail.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(session, sessionDetail, 9);
        add(session, UiKit.divider(this), 20);
        practice = new Switch(this);
        practice.setText("Practice mode"); practice.setTextSize(16); practice.setTextColor(UiKit.IVORY);
        practice.setTypeface(UiKit.MEDIUM); practice.setMinHeight(dp(56));
        practice.setThumbTintList(UiKit.toggleColors());
        practice.setTrackTintList(ColorStateList.valueOf(UiKit.BORDER));
        practice.setChecked(prefs.getBoolean("bot_mode", false));
        practice.setOnCheckedChangeListener((button, checked) -> {
            prefs.edit().putBoolean("bot_mode", checked).apply(); renderStatus();
        });
        add(session, practice, 8);
        add(session, text("Only for bot or practice games where assistance is allowed. Opponent type cannot be verified. Turning this off hides recommendations immediately.",
                13, UiKit.MUTED, UiKit.BODY), 2);
        sessionAction = UiKit.button(this, "Start screen scan", true, () -> {
            if (OverlayService.running) stopCapture(); else start();
        });
        add(session, sessionAction, 20);
        LinearLayout shortcuts = UiKit.row(this);
        Button setupButton = UiKit.button(this, "Session setup", false, () -> showDestination(1));
        Button learnButton = UiKit.button(this, "Learn pieces", false, this::learnCurrentTheme);
        shortcuts.addView(setupButton, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams shortcutParams = new LinearLayout.LayoutParams(0, -2, 1); shortcutParams.leftMargin = dp(8);
        shortcuts.addView(learnButton, shortcutParams); add(page, shortcuts, 12);
        liveAnalysis();
        note(page, "Continuous capture. Steady guidance.", "Only square borders and evaluation sit over the board. The scan never hides them to take a screenshot. Pause, Learn theme and Stop are in the notification.", UiKit.SAGE, 16);
        action(page, "Open session events", false, () -> showDestination(4), 12);
        note(page, "Private by design", "Frames stay in memory. No uploads, accounts or analytics. Practice games only, where assistance is permitted.", UiKit.MUTED, 14);
    }

    private void setup() {
        pageTitle("Session setup", "Three controls. Clear permissions. Nothing running in secret.");
        LinearLayout overlay = card(page, 22);
        section(overlay, "01", "Display over other apps");
        overlayState = text("", 13, UiKit.SAGE, UiKit.MEDIUM); add(overlay, overlayState, 10);
        add(overlay, text("Places precise source/destination square highlights and an evaluation bar above your practice board. No floating SF bubble. The analysis layer does not intercept touches.", 14, UiKit.MUTED, UiKit.BODY), 10);
        Switch exact = new Switch(this); exact.setText("Exact solid piece colors (optional accessibility overlay)"); exact.setChecked(prefs.getBoolean("exact_colors",false)); exact.setOnCheckedChangeListener((button,on)->prefs.edit().putBoolean("exact_colors",on).apply()); add(overlay, exact, 10);
        add(overlay, text("Ordinary overlays stay below Android's touch-through opacity limit. Exact mode uses the optional package-name-only accessibility service; it does not read screen content, take screenshots or perform gestures.", 12, UiKit.WARNING, UiKit.BODY), 8);
        action(overlay, "Manage overlay permission", false, () -> openSettings(
                new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))), 16);

        LinearLayout notifications = card(page, 14);
        section(notifications, "02", "Session notifications");
        notificationState = text("", 13, UiKit.SAGE, UiKit.MEDIUM); add(notifications, notificationState, 10);
        add(notifications, text("A persistent capture notification includes Stop. Android 13+ asks you whether to show it; its active-app controls remain available if denied.", 14, UiKit.MUTED, UiKit.BODY), 10);
        action(notifications, "Manage notifications", false, this::notifications, 16);

        LinearLayout safeguard = card(page, 14);
        section(safeguard, "Optional", "Pause outside Chess.com");
        safeguardState = text("", 13, UiKit.SAGE, UiKit.MEDIUM); add(safeguard, safeguardState, 10);
        add(safeguard, text("The optional accessibility safeguard reads foreground app names only. It cannot read screen text, passwords or board pieces, perform gestures, or capture screenshots.", 14, UiKit.MUTED, UiKit.BODY), 10);
        action(safeguard, "Review app-switch safeguard", false, this::accessibility, 16);
        note(page, "Fresh consent, every session", "Android screen sharing starts only after you press Start and approve Android's prompt. It cannot restart silently after capture ends.", UiKit.SAGE, 20);
        action(page, "Back to your session", true, () -> showDestination(0), 20);
    }

    private void engine() {
        pageTitle("Engine room", "Maximum strength is locked. Set your search budget.");
        engineControls = new ControlPanel(this, prefs);
        LinearLayout.LayoutParams controlsLayout = new LinearLayout.LayoutParams(-1, dp(420));
        controlsLayout.topMargin = dp(12);
        page.addView(engineControls, controlsLayout);
        note(page, "Read the score correctly", "Full Stockfish 19 chooses the move. Stockfish 19 Lite independently evaluates that exact move before it appears. Both run at maximum strength. The bar uses Lite's candidate score, always from White's perspective; positive favors White. Time and depth caps still limit search.", UiKit.SAGE, 16);
        LinearLayout check = card(page, 16);
        add(check, text("Engine health check", 20, UiKit.IVORY, UiKit.DISPLAY), 0);
        diagnostic = text(testResult, 14, UiKit.MUTED, UiKit.BODY);
        diagnostic.setTextIsSelectable(true);
        diagnostic.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(check, diagnostic, 10);
        testAction = UiKit.button(this, testing ? "Checking engine…" : "Run engine check", false, this::selfTest);
        testAction.setEnabled(!testing); add(check, testAction, 18);
    }

    private void guide() {
        pageTitle("Field guide", "Get a reliable read. Understand every signal.");
        LinearLayout first = card(page, 22);
        add(first, text("Your first session", 23, UiKit.IVORY, UiKit.DISPLAY), 0);
        guideStep(first, "1", "Choose a permitted practice game", "Use a new standard Chess.com bot game. The app can recover at most the first two plies; it cannot reliably reconstruct a game already in progress.");
        guideStep(first, "2", "Start a screen scan", "Enable Practice mode, allow the overlay, then approve Android's screen-share prompt. Avoid opening private material while sharing your screen.");
        guideStep(first, "3", "Give the board a moment", "Wait for a still, unobstructed board. The app tracks legal moves and pauses when pieces, history or orientation are uncertain.");
        guideStep(first, "4", "Stop when you are finished", "Use Stop in Home, the session notification, or Android's screen-share control. New approval is required next time.");
        LinearLayout overlay = card(page, 16);
        add(overlay, text("Precise squares. No SF bubble.", 23, UiKit.IVORY, UiKit.DISPLAY), 0);
        add(overlay, text("The recommended piece uses its move-classification color, traced from the observed artwork. Its source square has an outline but no filler. Only the destination has 30% fill, with the same color border and outer glow. Ordinary Android overlays have reduced opacity; Setup offers optional exact solid colors. The evaluation bar stays outside the board. Controls are in the notification, not on your board.", 14, UiKit.MUTED, UiKit.BODY), 12);
        note(page, "Classic and Deep Sea themes", "Use Learn a fresh board theme on Home or Learn theme in the notification before the first move. This learns Classic's white/black pieces or Deep Sea's pink/navy marine pieces from the current green/ivory or textured aqua/cream board. Confirm the untouched standard start and bottom side. Two still frames train this session only. Relearn after changing art; recognition can abstain if shapes remain ambiguous. Board colors never determine piece identities. 3D/perspective boards and arbitrary midgame starts are unsupported.", UiKit.SAGE, 16);
        LinearLayout palette = card(page, 16);
        add(palette, text("Your move-color legend", 23, UiKit.IVORY, UiKit.DISPLAY), 0);
        for (AnalysisStyle.Quality quality : AnalysisStyle.Quality.values())
            add(palette, text(UiState.gradeLegend(quality), 14, quality.color, UiKit.MEDIUM), 8);
        add(palette, text("Local Stockfish-based estimates, not Chess.com Game Review grades. Great uses a large searched alternative gap; Brilliant uses a conservative searched sacrifice heuristic. Book covers a small named opening seed. No invented labels for unverified positions.", 12, UiKit.MUTED, UiKit.BODY), 14);
        action(page, "Replay onboarding", false, () -> onboarding(0), 16);
        note(page, "If the board becomes uncertain", "The scan keeps running. One bad frame has a short grace period; a changed board immediately removes the previous move. A last-verified bar can remain for up to 10 seconds, labelled LAST. Keep the board clear to recover. Up to four missed legal plies can be recovered only when the resulting state is unique; otherwise start a fresh game.", UiKit.WARNING, 16);
        note(page, "Installation security", "This build is not Play-certified. A new signature does not guarantee that Play Protect accepts it. Do not disable Play Protect. Review the source and compare the published APK checksum and certificate fingerprint.", UiKit.WARNING, 16);
        LinearLayout about = card(page, 16);
        add(about, text("Built for local analysis", 23, UiKit.IVORY, UiKit.DISPLAY), 0);
        add(about, text("Version " + UiState.VERSION + " · ARM64\nAndroid 8 or newer\nFull Stockfish 19 + Stockfish 19 Lite\nONNX Runtime · Fenshot", 14, UiKit.MUTED, UiKit.BODY), 12);
        add(about, text("No Internet permission. No screenshots are saved. Accessibility is optional and never used to recognize pieces. Not affiliated with Chess.com or the Stockfish project.", 14, UiKit.MUTED, UiKit.BODY), 14);
        action(about, "View open-source licenses", false, this::licenses, 16);
        action(about, "Open source repository", false, () -> openSettings(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://github.com/Mahirabsar2/stockingfish"))), 10);
    }

    private void liveAnalysis() {
        LinearLayout card = card(page, 18);
        LinearLayout top = UiKit.row(this);
        top.addView(text("VERIFIED LINE", 11, UiKit.SAGE, UiKit.MONO), new LinearLayout.LayoutParams(0, -2, 1));
        top.addView(UiKit.tag(this, "FULL + LITE"));
        add(card, top, 0);
        liveMove = text("Waiting for a verified board", 27, UiKit.IVORY, UiKit.DISPLAY);
        liveMove.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(card, liveMove, 17);
        liveDetails = text("No screen captured. Open a fresh permitted bot/practice board to begin.", 13, UiKit.MUTED, UiKit.BODY);
        add(card, liveDetails, 8);
        LinearLayout evaluation = UiKit.row(this);
        evaluation.setGravity(Gravity.CENTER_VERTICAL);
        evaluation.addView(text("−", 14, UiKit.MUTED, UiKit.MONO));
        liveBar = new LiveEvalBar(this);
        evaluation.addView(liveBar, new LinearLayout.LayoutParams(0, dp(15), 1));
        evaluation.addView(text("+", 14, UiKit.MUTED, UiKit.MONO));
        add(card, evaluation, 16);
        liveScore = text("White perspective · no score yet", 13, UiKit.MUTED, UiKit.MONO);
        add(card, liveScore, 7);
        liveCandidates = text("Candidates appear after a legal, confirmed read.", 12, UiKit.MUTED, UiKit.BODY);
        liveCandidates.setTextIsSelectable(true);
        add(card, liveCandidates, 11);
        renderAnalysis();
    }

    private void renderAnalysis() {
        if (liveMove == null) return;
        UciEngine.Result result = OverlayService.publicResult;
        boolean active = OverlayService.running;
        if (result == null || result.score == null || result.verification == null) {
            liveMove.setText(active ? "Waiting for a verified board" : "Waiting for a practice board");
            liveDetails.setText(active ? OverlayService.publicStatus.replace('\n', ' ')
                    : "No screen captured. Start a fresh, permitted Chess.com bot/practice game.");
            UciEngine.Result previous = OverlayService.publicEvaluation;
            liveScore.setText(previous == null ? "White perspective · no score yet"
                    : "LAST VERIFIED · White " + previous.score.label + " · not a current move");
            liveCandidates.setText("No current verified candidates. The scan keeps running; open Logs for details.");
            liveBar.setScore(previous == null ? 0 : previous.score.whiteCp, previous != null);
            return;
        }
        liveMove.setText(result.quality.label + "   " + UiState.moveLabel(result.move));
        liveDetails.setText("Full Stockfish 19 d" + result.verification.fullDepth + " recommends · Stockfish 19 Lite d"
                + result.depth + " verified · " + Math.round(OverlayService.publicConfidence * 100) + "% recognition"
                + "\n" + result.quality.label + " · local estimate · loss " + result.verification.lossCp + " cp");
        liveScore.setText("Lite verified · White " + result.score.label + "   ·   "
                + (result.score.whiteCp > 0 ? "White advantage" : result.score.whiteCp < 0 ? "Black advantage" : "Balanced"));
        liveBar.setScore(result.score.whiteCp, true);
        StringBuilder lines = new StringBuilder("Full Stockfish 19 · White " + result.recommendationScore.label + "\nFull engine principal line");
        for (UciEngine.Info candidate : result.candidates) {
            if (candidate.rank > 3) continue;
            lines.append('\n').append(candidate.rank).append(". ").append(candidate.pv)
                    .append("   ").append(candidate.score.label);
        }
        liveCandidates.setText(lines.toString());
    }

    private void onboarding(int step) {
        if (isFinishing() || isDestroyed()) return;
        String message = "1  Use only a bot or practice game where assistance is allowed.\n\n"
                + "2  Allow display over other apps, then approve Android screen sharing. Captures are never saved or uploaded; bounded move/error logs stay on-device.\n\n"
                + "3  Start from a fresh standard board. For Classic, Deep Sea or other custom artwork, tap Learn a fresh board theme before any move and select which side is at the bottom.\n\n"
                + "Source squares are outlines; destination squares get the translucent fill. No SF bubble or arrows. Pause and Stop in the capture notification.";
        new AlertDialog.Builder(this).setTitle("Welcome to Stockingfish")
                .setMessage(message)
                .setPositiveButton("Open the guide", (dialog, which) -> {
                    prefs.edit().putInt("onboarding", 3).apply(); showDestination(3);
                })
                .setNegativeButton("I'll set it up", (dialog, which) -> {
                    prefs.edit().putInt("onboarding", 3).apply(); showDestination(1);
                })
                .setNeutralButton("Not now", (dialog, which) -> prefs.edit().putInt("onboarding", 3).apply())
                .show();
    }

    private void learnCurrentTheme() {
        if (OverlayService.running) { startService(new Intent(this, OverlayService.class).setAction(OverlayService.LEARN)); return; }
        new AlertDialog.Builder(this).setTitle("Learn a fresh piece theme")
                .setMessage("Keep all 32 pieces on their original starting squares. Never learn after a move. This session-only calibration supports distinctive custom piece art; board textures are handled separately. Choose the side nearest the bottom.")
                .setPositiveButton("White at bottom", (dialog, which) -> { freshTheme = true; freshWhite = true; start(); })
                .setNegativeButton("Black at bottom", (dialog, which) -> { freshTheme = true; freshWhite = false; start(); })
                .setNeutralButton("Cancel", null).show();
    }

    private void logs() {
        pageTitle("Session events", "Moves, recognition and engine checks. Only on this phone.");
        LinearLayout card = card(page, 16);
        android.widget.HorizontalScrollView filterScroll = new android.widget.HorizontalScrollView(this);
        filterScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout filters = UiKit.row(this);
        filterScroll.addView(filters);
        for (String filter : new String[]{"ALL", "MOVE", "ERROR", "SCAN", "ANALYSIS"}) {
            Button chip = UiKit.button(this, filter, filter.equals(logFilter) || (filter.equals("ALL") && logFilter.isEmpty()), () -> {
                logFilter = filter.equals("ALL") ? "" : filter;
                showDestination(4);
            });
            chip.setTextSize(12); chip.setMinHeight(dp(44));
            LinearLayout.LayoutParams filterParams = new LinearLayout.LayoutParams(-2, -2); filterParams.rightMargin = dp(6);
            filters.addView(chip, filterParams);
        }
        add(card, filterScroll, 0);
        logBody = text("No events yet. Start an approved practice session.", 12, UiKit.MUTED, UiKit.MONO);
        logBody.setTextIsSelectable(true);
        logBody.setFocusable(true);
        logBody.setPadding(dp(12), dp(14), dp(12), dp(14));
        logBody.setBackground(UiKit.shape(this, UiKit.INK, UiKit.BORDER, 12));
        add(card, logBody, 12);
        action(page, "Refresh events", false, this::renderLogs, 12);
        action(page, "Clear local logs", false, () -> new AlertDialog.Builder(this)
                .setTitle("Clear local logs?").setMessage("Only event metadata is removed. No captured images are stored.")
                .setNegativeButton("Keep logs", null).setPositiveButton("Clear", (dialog, which) -> {
                    SessionLog.clear(); renderLogs();
                }).show(), 8);
        note(page, "Local diagnostics only", "Move coordinates and engine scores help explain analysis. Screen images, raw screen text and account data are never logged or uploaded.", UiKit.SAGE, 14);
    }

    private void renderLogs() {
        if (logBody == null) return;
        String value = SessionLog.text(logFilter);
        logBody.setText(value.isEmpty() ? "No " + (logFilter.isEmpty() ? "events" : logFilter.toLowerCase()) + " yet. Events remain on this device." : value);
    }

    private static final class LiveEvalBar extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private int cp;
        private boolean valid;
        LiveEvalBar(android.content.Context context) { super(context); setContentDescription("Position evaluation bar, White advantage at right"); }
        void setScore(int value, boolean available) { cp=value;valid=available;invalidate(); }
        @Override protected void onDraw(android.graphics.Canvas canvas) {
            float split=getWidth()*(valid?AnalysisStyle.whiteShare(cp):.5f), mid=getHeight()/2f;
            paint.setStyle(android.graphics.Paint.Style.FILL); paint.setColor(0xff222a2c);
            canvas.drawRoundRect(new android.graphics.RectF(0,0,getWidth(),getHeight()),getHeight()/2,getHeight()/2,paint);
            paint.setColor(valid?0xfff4f2e9:0xff65716c);
            canvas.drawRoundRect(new android.graphics.RectF(0,0,split,getHeight()),getHeight()/2,getHeight()/2,paint);
            paint.setColor(UiKit.SAGE);canvas.drawCircle(split,mid,getHeight()/2,paint);
        }
    }

    private SeekBar slider(String description, int maximum, int progress) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(maximum); bar.setProgress(progress); bar.setMinHeight(dp(48));
        bar.setThumbTintList(ColorStateList.valueOf(UiKit.SAGE));
        bar.setProgressTintList(ColorStateList.valueOf(UiKit.SAGE));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(UiKit.BORDER));
        bar.setContentDescription(description);
        return bar;
    }
    private void updateEngineLabels() {
        if (depthValue != null) depthValue.setText("Depth " + UiState.depth(prefs.getInt("engine_depth", 12)));
        if (timeValue != null) timeValue.setText(UiState.thinkMillis(prefs.getInt("engine_time_ms", 900)) + " ms thinking time");
    }
    private void pageTitle(String value, String subtitle) {
        TextView title = text(value, 34, UiKit.IVORY, UiKit.DISPLAY); heading(title);
        add(page, title, 30); add(page, text(subtitle, 15, UiKit.MUTED, UiKit.BODY), 12);
    }
    private void section(LinearLayout parent, String number, String title) {
        add(parent, text(number, 12, UiKit.SAGE, UiKit.MONO), 0);
        TextView name = text(title, 22, UiKit.IVORY, UiKit.DISPLAY); heading(name); add(parent, name, 10);
    }
    private void guideStep(LinearLayout parent, String number, String title, String body) {
        add(parent, text(number + "  /  " + title, 15, UiKit.SAGE, UiKit.MEDIUM), 22);
        add(parent, text(body, 14, UiKit.MUTED, UiKit.BODY), 8);
    }
    private void note(LinearLayout parent, String title, String body, int color, int top) {
        LinearLayout block = UiKit.column(this);
        block.setPadding(dp(16), dp(15), dp(16), dp(15));
        block.setBackground(UiKit.shape(this, UiKit.SURFACE, UiKit.BORDER, 14));
        add(block, text(title, 14, color, UiKit.MEDIUM), 0);
        add(block, text(body, 13, UiKit.MUTED, UiKit.BODY), 8); add(parent, block, top);
    }
    private LinearLayout card(LinearLayout parent, int top) {
        LinearLayout card = UiKit.card(this); add(parent, card, top); return card;
    }
    private void action(LinearLayout parent, String label, boolean primary, Runnable action, int top) {
        add(parent, UiKit.button(this, label, primary, action), top);
    }
    private TextView text(String value, float size, int color, Typeface typeface) {
        return UiKit.text(this, value, size, color, typeface);
    }
    private void heading(TextView view) { if (Build.VERSION.SDK_INT >= 28) view.setAccessibilityHeading(true); }
    private void add(LinearLayout parent, View view, int top) { UiKit.add(parent, view, top); }
    private int dp(float value) { return UiKit.dp(this, value); }
    private void toast(String value) { Toast.makeText(this, value, Toast.LENGTH_LONG).show(); }

    private void renderStatus() {
        boolean mode = prefs.getBoolean("bot_mode", false), overlay = Settings.canDrawOverlays(this);
        if (sessionTitle != null) sessionTitle.setText(UiState.sessionTitle(OverlayService.running, mode, overlay));
        if (sessionDetail != null) {
            String detail = OverlayService.running ? OverlayService.publicStatus
                    : "No screen is being captured. Start a new session when your practice board is ready.";
            if (!OverlayService.running && (OverlayService.publicStatus.contains("declined")
                    || OverlayService.publicStatus.contains("error:") || OverlayService.publicStatus.contains("Cannot")))
                detail = OverlayService.publicStatus;
            if (!detail.contentEquals(sessionDetail.getText())) sessionDetail.setText(detail);
        }
        if (sessionAction != null) sessionAction.setText(OverlayService.running ? "Stop capture & remove overlay" : "Start screen scan");
        if (overlayState != null) overlayState.setText(overlay ? "Allowed" : "Not allowed yet");
        if (notificationState != null) notificationState.setText(notificationsAllowed() ? "Allowed" : "Not allowed · optional on Android 13+");
        if (safeguardState != null) safeguardState.setText(ChessBotAccessibilityService.connected ? "Connected · app names only" : "Off · optional");
        renderAnalysis();
        renderLogs();
    }

    private boolean notificationsAllowed() {
        return Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED;
    }
    private void notifications() {
        if (Build.VERSION.SDK_INT >= 33 && !notificationsAllowed()) {
            pendingCapture = false; requestPermissions(new String[] {"android.permission.POST_NOTIFICATIONS"}, NOTIFY);
        } else openSettings(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
    }
    private void accessibility() {
        new AlertDialog.Builder(this).setTitle("Optional app-switch safeguard")
                .setMessage("This reads foreground app package names only, to pause outside Chess.com. It cannot retrieve window contents, read passwords, perform gestures, or take screenshots. Piece recognition uses separately approved screen sharing. You can leave this off and stop capture yourself.")
                .setPositiveButton("Open accessibility settings", (dialog, which) -> openSettings(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
                .setNegativeButton("Not now", null).show();
    }
    private void openSettings(Intent intent) {
        try { startActivity(intent); } catch (Exception e) { toast("Android could not open that settings page."); }
    }
    private void start() {
        if (OverlayService.running) { toast("A session is already running."); return; }
        if (pendingCapture) { toast("Finish the current Android permission prompt first."); return; }
        if (!prefs.getBoolean("bot_mode", false)) { toast("Enable Practice mode first."); return; }
        if (!Settings.canDrawOverlays(this)) { showDestination(1); toast("Allow display over other apps first."); return; }
        new AlertDialog.Builder(this).setTitle("Share your screen for local analysis?")
                .setMessage("Only use a fresh standard bot/practice game where assistance is allowed. Fresh-theme learning means you confirm that all 32 pieces are on their original squares, before any moves. Keep the full board still after switching to Chess.com.\n\nAndroid sends frames locally; nothing is saved or uploaded. Stop in this app, the notification or Android's screen-share controls.")
                .setSingleChoiceItems(new String[]{"Learn fresh theme · White at bottom", "Learn fresh theme · Black at bottom", "Automatic model only · no theme learning"}, freshTheme ? (freshWhite ? 0 : 1) : 2,
                        (dialog, which) -> { freshTheme = which != 2; freshWhite = which != 1; })
                .setPositiveButton("Continue", (dialog, which) -> {
                    pendingCapture = true;
                    if (Build.VERSION.SDK_INT >= 33 && !notificationsAllowed())
                        requestPermissions(new String[] {"android.permission.POST_NOTIFICATIONS"}, NOTIFY);
                    else captureConsent();
                }).setNegativeButton("Cancel", null).show();
    }
    private void captureConsent() {
        if (!prefs.getBoolean("bot_mode", false) || OverlayService.running) { pendingCapture = false; return; }
        try {
            MediaProjectionManager manager = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
            Intent intent = Build.VERSION.SDK_INT >= 34
                    ? manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
                    : manager.createScreenCaptureIntent();
            startActivityForResult(intent, CAPTURE);
        } catch (Exception e) { pendingCapture = false; toast("Android could not open screen-share consent."); }
    }
    @Override public void onRequestPermissionsResult(int request, String[] names, int[] results) {
        super.onRequestPermissionsResult(request, names, results);
        if (request == NOTIFY) {
            if (pendingCapture) captureConsent();
            renderStatus();
        }
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != CAPTURE) return;
        pendingCapture = false;
        if (result != RESULT_OK || data == null) {
            OverlayService.publicStatus = "Screen sharing declined · nothing captured"; renderStatus(); return;
        }
        if (!prefs.getBoolean("bot_mode", false) || !Settings.canDrawOverlays(this)) {
            toast("Practice mode and overlay permission are required. Nothing captured."); return;
        }
        try {
            startForegroundService(new Intent(this, OverlayService.class).setAction(OverlayService.BEGIN)
                    .putExtra("code", result).putExtra("data", data)
                    .putExtra("fresh_theme",freshTheme).putExtra("white_bottom",freshWhite));
            OverlayService.publicStatus = "Starting local scan · open a fresh practice game";
        } catch (Exception e) { OverlayService.publicStatus = "Cannot start capture: " + e.getClass().getSimpleName(); }
        renderStatus();
    }
    private void stopCapture() {
        stopService(new Intent(this, OverlayService.class));
        OverlayService.publicStatus = "Stopped · start a new session when ready";
        main.postDelayed(this::renderStatus, 150);
    }

    private void selfTest() {
        if (OverlayService.running) { toast("Stop capture before running the separate engine check."); return; }
        if (testing) return;
        testing = true; testResult = "Checking both Stockfish identities, embedded networks and pre-play verification…";
        diagnostic.setText(testResult); testAction.setEnabled(false); testAction.setText("Checking engine…");
        selfTestWorker.execute(() -> {
            String result;
            File directory = new File(getApplicationInfo().nativeLibraryDir);
            try (DualEngineAnalysis engine = new DualEngineAnalysis(
                    new UciEngine(new File(directory, "libstockfish.so").getAbsolutePath(), "Stockfish 19"),
                    new UciEngine(directory, DualEngineAnalysis.Role.LITE_VERIFIER))) {
                testEngine = engine;
                UciEngine.Result search = engine.analyze(ChessPosition.START_FEN, 6, 1000);
                if (search.verification == null) throw new IllegalStateException("Lite verification missing");
                result = "Both engine checks passed\n" + engine.identity(DualEngineAnalysis.Role.FULL_RECOMMENDER)
                        + " recommends " + search.move + " · White " + search.recommendationScore.label
                        + "\n" + engine.identity(DualEngineAnalysis.Role.LITE_VERIFIER) + " verified White " + search.score.label
                        + " · " + search.quality.label + " (local estimate)\nFixed test position only. Screen recognition was not tested.";
            } catch (Exception e) { result = "Engine check failed\n" + e.getClass().getSimpleName() + ": " + e.getMessage(); }
            finally { testEngine = null; }
            final String message = result;
            main.post(() -> {
                if (isDestroyed()) return;
                testing = false; testResult = message;
                if (diagnostic != null) diagnostic.setText(message);
                if (testAction != null) { testAction.setEnabled(true); testAction.setText("Run engine check"); }
            });
        });
    }
    private void licenses() {
        StringBuilder all = new StringBuilder("Stockingfish " + UiState.VERSION
                + "\nApplication source: GNU GPL v3 or later. Third-party components retain their own licenses.\n\n");
        for (String path : new String[] {"Stockfish-COPYING.txt", "Stockfish-AUTHORS.txt", "Stockfish-Full-PROVENANCE.txt", "Stockfish-Lite-PROVENANCE.txt",
                "models/FENSHOT-LICENSE.txt", "ONNXRuntime-LICENSE.txt"}) {
            try (InputStream input = getAssets().open(path); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096]; int read;
                while ((read = input.read(buffer)) != -1) bytes.write(buffer, 0, read);
                all.append(path).append("\n").append(new String(bytes.toByteArray(), StandardCharsets.UTF_8)).append("\n\n");
            } catch (Exception e) { all.append(path).append(": see the source repository.\n\n"); }
        }
        ScrollView content = new ScrollView(this);
        TextView copy = text(all.toString(), 13, UiKit.IVORY, UiKit.BODY);
        copy.setPadding(dp(20), dp(16), dp(20), dp(16)); copy.setTextIsSelectable(true); content.addView(copy);
        new AlertDialog.Builder(this).setTitle("Open-source licenses").setView(content).setPositiveButton("Close", null).show();
    }
    @Override public void onBackPressed() {
        if (destination != 0) showDestination(0); else super.onBackPressed();
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("destination", destination); state.putBoolean("pending_capture", pendingCapture);
        state.putString("test_result", testing ? "Engine check interrupted. Run it again." : testResult);
        super.onSaveInstanceState(state);
    }
    @Override protected void onResume() { super.onResume(); main.removeCallbacks(refresh); main.post(refresh); }
    @Override protected void onPause() { main.removeCallbacks(refresh); super.onPause(); }
    @Override protected void onDestroy() {
        if (engineControls != null) { engineControls.destroy(); engineControls = null; }
        main.removeCallbacksAndMessages(null);
        DualEngineAnalysis engine = testEngine; if (engine != null) engine.cancel();
        selfTestWorker.shutdownNow(); super.onDestroy();
    }
}
