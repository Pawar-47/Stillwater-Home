package app.tabletlauncher.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Locally launched apps only; capped, offline, never leaves private preferences. */
public final class RecentsStore {
    private static final int MAX_RECENTS = 6;
    private final SharedPreferences preferences;

    public RecentsStore(Context context) {
        preferences = context.getSharedPreferences("stillwater_recents", Context.MODE_PRIVATE);
    }

    public List<String> recents() {
        List<String> result = new ArrayList<>();
        String raw = preferences.getString("keys", "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length() && result.size() < MAX_RECENTS; i++) {
                String key = array.optString(i, "");
                if (!key.isEmpty() && !result.contains(key)) {
                    result.add(key);
                }
            }
        } catch (JSONException ignored) {
            // Empty or corrupt history is harmless.
        }
        return result;
    }

    public void record(String key) {
        if (key == null || key.isEmpty()) {
            return;
        }
        List<String> keys = recents();
        keys.remove(key);
        keys.add(0, key);
        while (keys.size() > MAX_RECENTS) {
            keys.remove(keys.size() - 1);
        }
        JSONArray array = new JSONArray();
        for (String value : keys) {
            array.put(value);
        }
        preferences.edit().putString("keys", array.toString()).apply();
    }

    public void remove(String key) {
        if (key == null) {
            return;
        }
        List<String> keys = recents();
        if (keys.remove(key)) {
            JSONArray array = new JSONArray();
            for (String value : keys) {
                array.put(value);
            }
            preferences.edit().putString("keys", array.toString()).apply();
        }
    }

    public void clear() {
        preferences.edit().remove("keys").apply();
    }

    public void prune(java.util.Set<String> existingKeys) {
        List<String> keys = recents();
        boolean changed = keys.removeIf(key -> !existingKeys.contains(key));
        if (changed) {
            JSONArray array = new JSONArray();
            for (String value : keys) {
                array.put(value);
            }
            preferences.edit().putString("keys", array.toString()).apply();
        }
    }
}
