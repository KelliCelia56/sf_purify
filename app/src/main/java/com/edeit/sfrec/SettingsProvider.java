package com.edeit.sfrec;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.Process;
import java.util.Arrays;

public final class SettingsProvider extends ContentProvider {
    static final String TARGET = "com.sfacg";
    static final String ACTION = BuildConfig.APPLICATION_ID + ".APPLY";
    static final String PERMISSION = BuildConfig.APPLICATION_ID + ".CONTROL";
    static final Uri URI = Uri.parse("content://" + BuildConfig.APPLICATION_ID + ".settings");
    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("sfrec", Context.MODE_PRIVATE);
    }
    static Bundle settings(SharedPreferences prefs) {
        Bundle result = new Bundle();
        result.putBoolean("splash", prefs.getBoolean("splash", true));
        result.putBoolean("enabled", prefs.getBoolean("enabled", true));
        result.putInt("count", Math.max(1, Math.min(10, prefs.getInt("count", 4))));
        return result;
    }
    @Override public boolean onCreate() { return true; }
    @Override public synchronized Bundle call(String method, String arg, Bundle extras) {
        int uid = Binder.getCallingUid();
        String[] packages = getContext().getPackageManager().getPackagesForUid(uid);
        if (uid != Process.myUid() && (packages == null || !Arrays.asList(packages).contains(TARGET))) {
            throw new SecurityException("Caller outside module scope");
        }
        if (!"settings".equals(method)) throw new IllegalArgumentException(method);
        SharedPreferences preferences = prefs(getContext());
        // Restore values last applied inside the host when the module has a fresh install.
        if (extras != null) {
            SharedPreferences.Editor migration = preferences.edit();
            if (!preferences.contains("splash") && extras.containsKey("splash"))
                migration.putBoolean("splash", extras.getBoolean("splash"));
            if (!preferences.contains("enabled") && extras.containsKey("enabled"))
                migration.putBoolean("enabled", extras.getBoolean("enabled"));
            if (!preferences.contains("count") && extras.containsKey("count"))
                migration.putInt("count", Math.max(1, Math.min(10, extras.getInt("count"))));
            migration.apply();
        }
        return settings(preferences);
    }
    @Override public Cursor query(Uri uri, String[] columns, String where, String[] args, String order) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String where, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String where, String[] args) { throw new UnsupportedOperationException(); }
}
