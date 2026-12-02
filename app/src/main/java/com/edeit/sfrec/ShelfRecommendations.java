package com.edeit.sfrec;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

final class ShelfRecommendations {
    private final Bookshelf shelf;
    private final SharedPreferences cache;
    volatile boolean enabled;
    volatile int count;
    ShelfRecommendations(Context app, SharedPreferences cache) {
        this.shelf = new Bookshelf(app);
        this.cache = cache;
    }
    int size() { return shelf.size(); }
    void reload() { shelf.reload(); }

    private String day() { return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date()); }
    private JSONArray pick() throws JSONException {
        String today = day();
        long seed = today.equals(cache.getString("shuffleDay", "")) ?
                cache.getLong("shuffleSeed", 0) : Long.parseLong(today);
        return shelf.pick(count, seed);
    }
    boolean write(boolean shuffle) throws JSONException {
        if (!enabled) return false;
        if (size() == 0) {
            restore();
            return false;
        }
        if (shuffle) cache.edit().putString("shuffleDay", day()).putLong("shuffleSeed", System.nanoTime()).apply();
        boolean written = shelf.updateCache(pick());
        if (written) cache.edit().putBoolean("managed", true).apply();
        return written;
    }
    void restore() {
        if (cache.getBoolean("managed", false) && shelf.updateCache(null))
            cache.edit().remove("managed").apply();
    }
    void install(ClassLoader loader) {
        XposedHelpers.findAndHookMethod("okhttp3.ResponseBody", loader, "string", new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam param) {
                if (!enabled || size() == 0 || !(param.getResult() instanceof String)) return;
                String raw = (String) param.getResult();
                if (!raw.contains("\"pocketCoverPush\"") || !raw.contains("\"novelSpecialSubject\"")) return;
                try {
                    JSONObject response = new JSONObject(raw);
                    JSONObject data = response.optJSONObject("data");
                    if (data == null || data.optJSONArray("pocketCoverPush") == null) return;
                    JSONArray selection = pick();
                    if (selection.length() == 0) return;
                    data.put("pocketCoverPush", selection);
                    param.setResult(response.toString());
                    cache.edit().putBoolean("managed", true).apply();
                    android.util.Log.i("SFPurify", "Updated pocketCoverPush (" + selection.length() + ")");
                } catch (JSONException ignored) { /* Keep the original response for other formats. */ }
            }
        });
    }
}
