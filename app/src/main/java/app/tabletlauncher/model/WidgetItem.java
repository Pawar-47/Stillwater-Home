package app.tabletlauncher.model;

import org.json.JSONException;
import org.json.JSONObject;

/** A bound AppWidgetHost widget placed on a home page. Widget ids belong to this device only. */
public final class WidgetItem {
    public final int widgetId;
    public final int page;
    public final int widthDp;
    public final int heightDp;

    public WidgetItem(int widgetId, int page, int widthDp, int heightDp) {
        this.widgetId = widgetId;
        this.page = page;
        this.widthDp = widthDp;
        this.heightDp = heightDp;
    }

    public WidgetItem withPage(int newPage) {
        return new WidgetItem(widgetId, newPage, widthDp, heightDp);
    }

    public WidgetItem withSize(int widthDp, int heightDp) {
        return new WidgetItem(widgetId, page, widthDp, heightDp);
    }

    public WidgetItem copy() {
        return new WidgetItem(widgetId, page, widthDp, heightDp);
    }

    public JSONObject toJson() throws JSONException {
        JSONObject object = new JSONObject();
        object.put("id", widgetId);
        object.put("page", page);
        object.put("widthDp", widthDp);
        object.put("heightDp", heightDp);
        return object;
    }

    public static WidgetItem fromJson(JSONObject object) throws JSONException {
        return new WidgetItem(
                object.getInt("id"),
                Math.max(0, object.optInt("page", 0)),
                Math.max(1, object.optInt("widthDp", 280)),
                Math.max(1, object.optInt("heightDp", 160)));
    }
}
