package com.edeit.sfrec;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class Bookshelf {
    private static final String KEY = "shelf_recommend_cover_push_";
    private final Context context;
    private volatile List<String[]> books = Collections.emptyList();

    Bookshelf(Context context) { this.context = context; }
    int size() { return books.size(); }

    void reload() {
        for (String name : new String[]{"sf.dy.green.orm.db", "sf.green.orm.db"}) {
            File file = context.getDatabasePath(name);
            if (!file.isFile()) continue;
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READONLY)) {
                List<String[]> fromShelf = readBooks(db);
                if (!fromShelf.isEmpty()) {
                    books = fromShelf;
                    return;
                }
            } catch (android.database.SQLException error) {
                android.util.Log.w("SFPurify", "Shelf read failed: " + error.getClass().getSimpleName());
            }
        }
        books = Collections.emptyList();
    }

    private static List<String[]> readBooks(SQLiteDatabase db) {
        LinkedHashSet<String> ids = new LinkedHashSet<>();
        try (Cursor rows = db.rawQuery("SELECT IDS FROM POCKET_NOVEL_MAP", null)) {
            while (rows.moveToNext()) {
                String packed = rows.getString(0);
                if (packed == null) continue;
                for (String id : packed.split(",")) {
                    if (!id.trim().isEmpty()) ids.add(id.trim());
                }
            }
        }
        List<String> ordered = new ArrayList<>(ids);
        List<String[]> result = new ArrayList<>();
        for (int first = 0; first < ordered.size(); first += 400) {
            List<String> batch = ordered.subList(first, Math.min(first + 400, ordered.size()));
            String slots = android.text.TextUtils.join(",", Collections.nCopies(batch.size(), "?"));
            String sql = "SELECT _id,NOVEL_NAME,NOVEL_COVER,AUTHOR_NAME FROM NOVEL WHERE _id IN (" + slots + ") ORDER BY _id";
            try (Cursor rows = db.rawQuery(sql, batch.toArray(new String[0]))) {
                while (rows.moveToNext()) {
                    String title = rows.getString(1), cover = rows.getString(2);
                    if (!android.text.TextUtils.isEmpty(title) && !android.text.TextUtils.isEmpty(cover))
                        result.add(new String[]{rows.getString(0), title, cover, rows.isNull(3) ? "" : rows.getString(3)});
                }
            }
        }
        return result;
    }

    JSONArray pick(int count, long seed) throws JSONException {
        List<String[]> sample = new ArrayList<>(books);
        Collections.shuffle(sample, new Random(seed));
        String end = new SimpleDateFormat("yyyy-MM-dd'T'00:00:00", Locale.US)
                .format(new Date(System.currentTimeMillis() + 86400000L));
        JSONArray result = new JSONArray();
        for (String[] book : sample.subList(0, Math.min(count, sample.size()))) {
            result.put(new JSONObject().put("link", book[0]).put("entityName", book[1])
                    .put("type", "novel").put("imgUrl", book[2]).put("endDate", end)
                    .put("desc", book[3].isEmpty() ? book[1] : book[3] + " · " + book[1]));
        }
        return result;
    }

    boolean updateCache(JSONArray selection) {
        File file = context.getDatabasePath("sf.cache.room.common.db");
        if (!file.isFile()) return false;
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null, SQLiteDatabase.OPEN_READWRITE)) {
            if (selection == null) {
                db.delete("df_cache_room_tb", "id=?", new String[]{KEY});
            } else {
                long now = System.currentTimeMillis();
                db.execSQL("INSERT OR REPLACE INTO df_cache_room_tb(id,json,createdTime,outDateTime) VALUES(?,?,?,?)",
                        new Object[]{KEY, selection.toString(), now, now + 86400000L});
            }
            return true;
        }
    }
}
