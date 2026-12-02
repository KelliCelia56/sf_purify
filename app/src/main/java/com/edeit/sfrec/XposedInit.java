package com.edeit.sfrec;

import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import java.util.IdentityHashMap;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class XposedInit implements IXposedHookLoadPackage {
    static volatile boolean skipSplash;
    private static final String TAG = "SFPurify";
    private static final int SUPPORTED = 5296;
    private final IdentityHashMap<Activity, SplashSkip> skips = new IdentityHashMap<>();
    private ShelfRecommendations shelf;
    private Handler worker;
    private SharedPreferences cached;
    private boolean supported;

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
        if (!SettingsProvider.TARGET.equals(lp.packageName) || !lp.packageName.equals(lp.processName)) return;
        XposedHelpers.findAndHookMethod(Application.class, "attach", Context.class, new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam param) {
                try { attach((Application) param.thisObject); }
                catch (Throwable e) { Log.w(TAG, "Could not initialize module", e); }
            }
        });
    }
    private void attach(Application app) throws Exception {
        if (shelf != null) return;
        supported = app.getPackageManager().getPackageInfo(app.getPackageName(), 0).versionCode == SUPPORTED;
        cached = SettingsProvider.prefs(app);
        shelf = new ShelfRecommendations(app, cached);
        apply(SettingsProvider.settings(cached));
        HandlerThread thread = new HandlerThread("SF bookshelf");
        thread.start();
        worker = new Handler(thread.getLooper());
        if (supported) {
            try { shelf.install(app.getClassLoader()); }
            catch (Throwable error) { Log.w(TAG, "Shelf response hook unavailable", error); }
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            boolean initialized;
            @Override public void onActivityCreated(Activity a, Bundle state) {
                if (initialized) return;
                initialized = true;
                try {
                    Bundle settings = app.getContentResolver().call(SettingsProvider.URI, "settings", null,
                            SettingsProvider.settings(cached));
                    if (settings != null) apply(settings);
                } catch (RuntimeException e) { Log.w(TAG, "Using last applied settings", e); }
                if (supported) {
                    try { SplashSkip.installColdStart(a.getClassLoader()); }
                    catch (Throwable e) { Log.w(TAG, "Using splash skip control", e); }
                }
                if (supported) worker.post(() -> {
                    try {
                        if (shelf.enabled) { shelf.reload(); shelf.write(false); }
                        else shelf.restore();
                    } catch (Exception e) { Log.w(TAG, "Shelf cache unavailable", e); }
                });
            }
            @Override public void onActivityResumed(Activity a) {
                if (skipSplash && SplashSkip.matches(a)) {
                    SplashSkip watch = new SplashSkip(a);
                    skips.put(a, watch);
                    watch.start();
                }
            }
            @Override public void onActivityPaused(Activity a) {
                SplashSkip watch = skips.remove(a);
                if (watch != null) watch.stop();
            }
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
            @Override public void onActivityDestroyed(Activity a) { onActivityPaused(a); }
        });

        BroadcastReceiver commands = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                try {
                    boolean wasEnabled = shelf.enabled;
                    int oldCount = shelf.count;
                    Bundle settings = i.getBundleExtra("settings");
                    if (settings != null) apply(settings);
                    String cmd = i.getStringExtra("cmd");
                    boolean ok = true;
                    boolean shelfChanged = shelf.enabled != wasEnabled || shelf.count != oldCount;
                    if (supported && ("sync".equals(cmd) || "refresh".equals(cmd) || shelfChanged)) {
                        if (shelf.enabled) {
                            if ("sync".equals(cmd) || shelf.size() == 0) shelf.reload();
                            ok = shelf.write("refresh".equals(cmd));
                        } else shelf.restore();
                    }
                    Bundle status = new Bundle();
                    status.putInt("size", shelf.size());
                    status.putBoolean("supported", supported);
                    status.putBoolean("ok", ok);
                    setResult(Activity.RESULT_OK, null, status);
                } catch (Exception e) { Log.w(TAG, "Module command failed", e); setResultCode(Activity.RESULT_CANCELED); }
            }
        };
        IntentFilter filter = new IntentFilter(SettingsProvider.ACTION);
        if (Build.VERSION.SDK_INT >= 33) app.registerReceiver(commands, filter, SettingsProvider.PERMISSION, worker, Context.RECEIVER_EXPORTED);
        else app.registerReceiver(commands, filter, SettingsProvider.PERMISSION, worker);
        Log.i(TAG, "Main process attached, supported=" + supported);
    }
    private void apply(Bundle data) {
        skipSplash = supported && data.getBoolean("splash", true);
        shelf.enabled = supported && data.getBoolean("enabled", true);
        shelf.count = Math.max(1, Math.min(10, data.getInt("count", 4)));
        cached.edit().putBoolean("splash", data.getBoolean("splash", true))
                .putBoolean("enabled", data.getBoolean("enabled", true)).putInt("count", shelf.count).apply();
    }
}
