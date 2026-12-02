package com.edeit.sfrec;

import android.app.Activity;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import java.util.Locale;
import java.util.regex.Pattern;

/** Use the ad page's own Skip action when its control becomes available. */
final class SplashSkip implements ViewTreeObserver.OnGlobalLayoutListener {
    private static final Pattern LABEL = Pattern.compile(
            "(?:跳过(?:广告)?|skip(?:ad)?)(?:[｜|（(]?\\d{1,2}(?:s|秒)?[)）]?)?|(?:\\d{1,2}(?:s|秒)?)跳过",
            Pattern.CASE_INSENSITIVE);
    private final Activity activity;
    private final View root;
    private boolean pending;
    SplashSkip(Activity activity) {
        this.activity = activity;
        this.root = activity.getWindow().getDecorView();
    }
    static boolean matches(Activity activity) {
        String name = activity.getClass().getName();
        return name.equals("com.sf.ui.launcher.LauncherActivity") || name.equals("com.sf.ui.ad.SfHotLauncherActivity");
    }
    void start() {
        root.getViewTreeObserver().addOnGlobalLayoutListener(this);
        onGlobalLayout();
    }
    void stop() {
        if (root.getViewTreeObserver().isAlive()) root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
    }
    @Override public void onGlobalLayout() {
        if (pending || !root.isShown()) return;
        View skip = find(root);
        if (skip == null) return;
        pending = true;
        root.post(() -> {
            pending = false;
            if (!activity.isFinishing() && !activity.isDestroyed() && skip.isShown() && skip.isEnabled()
                    && XposedInit.skipSplash && skip.performClick()) {
                android.util.Log.i("SFPurify", "Splash skip control activated");
                stop();
            }
        });
    }
    private static boolean labelled(CharSequence text) {
        return text != null && text.length() <= 24 && LABEL.matcher(text.toString().replaceAll("[\\s\\p{Z}]+", "")).matches();
    }
    private static View find(View view) {
        if (!view.isShown()) return null;
        boolean skipId = false;
        if (view.getId() != View.NO_ID) {
            try {
                String id = view.getResources().getResourceEntryName(view.getId()).toLowerCase(Locale.ROOT);
                skipId = id.contains("skip");
            } catch (Resources.NotFoundException ignored) {}
        }
        if (view.isClickable() && view.isEnabled() && (skipId || labelled(view.getContentDescription()) ||
                (view instanceof TextView && labelled(((TextView) view).getText())))) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = find(group.getChildAt(i));
                if (child != null) return child;
            }
        }
        return null;
    }
}
