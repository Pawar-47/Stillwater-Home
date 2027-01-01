package app.tabletlauncher.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One top-level home item: either an application or a folder of applications. */
public final class HomeItem {
    public enum Type { APP, FOLDER }

    public final Type type;
    /** Component key for APP; stable folder id for FOLDER. */
    public final String key;
    /** Folder title, empty for APP. */
    public final String title;
    /** Ordered application keys, only for FOLDER. */
    public final List<String> children;

    private HomeItem(Type type, String key, String title, List<String> children) {
        this.type = type;
        this.key = key;
        this.title = title == null ? "" : title;
        this.children = children == null ? Collections.emptyList() : children;
    }

    public static HomeItem app(String key) {
        return new HomeItem(Type.APP, key, "", Collections.emptyList());
    }

    public static HomeItem folder(String id, String title, List<String> children) {
        return new HomeItem(Type.FOLDER, id, title, new ArrayList<>(children));
    }

    public boolean isApp() {
        return type == Type.APP;
    }

    public boolean isFolder() {
        return type == Type.FOLDER;
    }

    public HomeItem copy() {
        if (isApp()) {
            return app(key);
        }
        return folder(key, title, new ArrayList<>(children));
    }

    public JSONObject toJson() throws JSONException {
        JSONObject object = new JSONObject();
        if (isApp()) {
            object.put("type", "app");
            object.put("key", key);
        } else {
            object.put("type", "folder");
            object.put("id", key);
            object.put("title", title);
            JSONArray array = new JSONArray();
            for (String child : children) {
                array.put(child);
            }
            object.put("children", array);
        }
        return object;
    }

    public static HomeItem fromJson(JSONObject object) throws JSONException {
        String type = object.getString("type");
        if ("app".equals(type)) {
            String key = object.getString("key");
            if (key.isEmpty()) {
                throw new JSONException("Empty application key");
            }
            return app(key);
        }
        if ("folder".equals(type)) {
            String id = object.getString("id");
            if (id.isEmpty()) {
                throw new JSONException("Empty folder id");
            }
            String title = object.optString("title", "Folder");
            JSONArray array = object.optJSONArray("children");
            if (array == null) {
                throw new JSONException("Folder without children");
            }
            List<String> children = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                String child = array.getString(i);
                if (child.isEmpty()) {
                    throw new JSONException("Empty folder child");
                }
                children.add(child);
            }
            return folder(id, title, children);
        }
        throw new JSONException("Unknown home item type: " + type);
    }
}
