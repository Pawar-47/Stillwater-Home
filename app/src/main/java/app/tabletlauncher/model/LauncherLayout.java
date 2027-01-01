package app.tabletlauncher.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Pure, platform-independent home layout model and its edit operations.
 * All positions are stable inside a single method call; callers rebuild after changes.
 */
public final class LauncherLayout {
    public static final int FORMAT_VERSION = 1;
    public static final int MAX_PAGES = 30;
    public static final int MAX_FOLDER_ITEMS = 30;
    public static final int MIN_FOLDER_ITEMS = 2;
    public static final int MAX_DOCK_ITEMS = 8;
    public static final int MAX_WIDGETS = 12;
    public static final int MIN_WIDGET_WIDTH_DP = 140;
    public static final int MAX_WIDGET_WIDTH_DP = 560;
    public static final int MIN_WIDGET_HEIGHT_DP = 100;
    public static final int MAX_WIDGET_HEIGHT_DP = 480;

    private final List<List<HomeItem>> pages = new ArrayList<>();
    private final List<String> favorites = new ArrayList<>();
    private final List<WidgetItem> widgets = new ArrayList<>();

    public LauncherLayout() {
        pages.add(new ArrayList<>());
    }

    // ---------------------------------------------------------------- reading

    public int pageCount() {
        return pages.size();
    }

    public List<HomeItem> pageItems(int pageIndex) {
        if (pageIndex < 0 || pageIndex >= pages.size()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(pages.get(pageIndex));
    }

    public List<String> favorites() {
        return Collections.unmodifiableList(favorites);
    }

    public List<WidgetItem> widgets() {
        return Collections.unmodifiableList(widgets);
    }

    public List<WidgetItem> widgetsOnPage(int pageIndex) {
        List<WidgetItem> result = new ArrayList<>();
        for (WidgetItem widget : widgets) {
            if (widget.page == pageIndex) {
                result.add(widget);
            }
        }
        return result;
    }

    public boolean isAppOnHome(String appKey) {
        return locateNode(appKey) != null;
    }

    public boolean isAppInDock(String appKey) {
        return favorites.contains(appKey);
    }

    public boolean isAppInAnyFolder(String appKey) {
        Location location = locateNode(appKey);
        return location != null && location.inFolder;
    }

    public boolean folderExists(String folderId) {
        Location location = locateNode(folderId);
        return location != null && !location.inFolder
                && pages.get(location.page).get(location.itemIndex).isFolder();
    }

    public int folderChildCount(String folderId) {
        Location location = locateNode(folderId);
        if (location == null || location.inFolder) {
            return 0;
        }
        HomeItem item = pages.get(location.page).get(location.itemIndex);
        return item.isFolder() ? item.children.size() : 0;
    }

    public String folderTitle(String folderId) {
        Location location = locateNode(folderId);
        if (location == null || location.inFolder) {
            return null;
        }
        HomeItem item = pages.get(location.page).get(location.itemIndex);
        return item.isFolder() ? item.title : null;
    }

    /** Ordered copy of a folder's app keys, or an empty list when the folder does not exist. */
    public List<String> folderChildrenList(String folderId) {
        Location location = locateNode(folderId);
        if (location == null || location.inFolder) {
            return Collections.emptyList();
        }
        HomeItem item = pages.get(location.page).get(location.itemIndex);
        return item.isFolder() ? new ArrayList<>(item.children) : Collections.emptyList();
    }

    public boolean hasFolderWithTitleOnPage(int pageIndex, String title, String exceptFolderId) {
        if (pageIndex < 0 || pageIndex >= pages.size()) {
            return false;
        }
        String wanted = title == null ? "" : title.trim();
        for (HomeItem item : pages.get(pageIndex)) {
            if (item.isFolder() && !item.key.equals(exceptFolderId) && item.title.equalsIgnoreCase(wanted)) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- seeding

    /**
     * First-run layout: one page of applications and a dock of preferred apps, filled from the
     * sorted installed list when needed.
     */
    public static LauncherLayout seed(List<String> sortedHomeApps, int firstPageCapacity,
                                      List<String> preferredFavorites, int seedFavoritesCount) {
        LauncherLayout layout = new LauncherLayout();
        Set<String> available = new HashSet<>(sortedHomeApps);
        int capacity = Math.max(1, firstPageCapacity);
        for (int i = 0; i < sortedHomeApps.size() && i < capacity; i++) {
            layout.pages.get(0).add(HomeItem.app(sortedHomeApps.get(i)));
        }
        int favoriteTarget = Math.max(0, Math.min(MAX_DOCK_ITEMS, seedFavoritesCount));
        if (preferredFavorites != null) {
            for (String key : preferredFavorites) {
                if (layout.favorites.size() >= favoriteTarget) {
                    break;
                }
                if (available.contains(key) && !layout.favorites.contains(key)) {
                    layout.favorites.add(key);
                }
            }
        }
        for (String key : sortedHomeApps) {
            if (layout.favorites.size() >= favoriteTarget) {
                break;
            }
            if (!layout.favorites.contains(key)) {
                layout.favorites.add(key);
            }
        }
        return layout;
    }

    // ---------------------------------------------------------------- pages and nodes

    public int addPage() {
        if (pages.size() >= MAX_PAGES) {
            return -1;
        }
        pages.add(new ArrayList<>());
        return pages.size() - 1;
    }

    /** Reorders a home page and keeps Android widgets attached to the page they were on. */
    public boolean movePage(int from, int to) {
        if (from < 0 || from >= pages.size() || to < 0 || to >= pages.size() || from == to) {
            return false;
        }
        List<HomeItem> moved = pages.remove(from);
        pages.add(to, moved);
        for (int i = 0; i < widgets.size(); i++) {
            WidgetItem item = widgets.get(i);
            int p = item.page;
            int updated;
            if (p == from) {
                updated = to;
            } else if (from < to && p > from && p <= to) {
                updated = p - 1;
            } else if (from > to && p >= to && p < from) {
                updated = p + 1;
            } else {
                updated = p;
            }
            if (updated != p) {
                widgets.set(i, item.withPage(updated));
            }
        }
        return true;
    }

    /** Removes a home page (its apps stay installed and remain available in the App Library). */
    public boolean removePage(int index) {
        if (pages.size() <= 1 || index < 0 || index >= pages.size()) {
            return false;
        }
        pages.remove(index);
        shiftWidgetsAfterPageRemoved(index);
        return true;
    }

    public boolean addAppToPage(String appKey, int pageIndex, int insertIndex) {
        if (appKey == null || appKey.isEmpty() || isAppOnHome(appKey)) {
            return false;
        }
        if (pageIndex < 0) {
            return false;
        }
        while (pageIndex >= pages.size() && pages.size() < MAX_PAGES) {
            pages.add(new ArrayList<>());
        }
        if (pageIndex >= pages.size()) {
            return false;
        }
        List<HomeItem> page = pages.get(pageIndex);
        int index = clamp(insertIndex, 0, page.size());
        page.add(index, HomeItem.app(appKey));
        return true;
    }

    /** Moves a top-level app/folder or an app inside a folder to a page position. */
    public boolean moveNodeToPage(String nodeId, int toPage, int insertIndex) {
        if (nodeId == null || toPage < 0) {
            return false;
        }
        Location before = locateNode(nodeId);
        if (before == null) {
            return false;
        }
        if (toPage > pages.size()) {
            return false;
        }
        if (toPage == pages.size() && pages.size() >= MAX_PAGES) {
            return false;
        }
        Removed removed = removeNode(nodeId);
        if (removed == null) {
            return false;
        }
        int targetPage = toPage;
        int insert = insertIndex;
        if (removed.topLevel && removed.page != targetPage) {
            if (pages.size() > 1 && pages.get(removed.page).isEmpty()) {
                pages.remove(removed.page);
                shiftWidgetsAfterPageRemoved(removed.page);
                if (removed.page < targetPage) {
                    targetPage--;
                }
            }
        } else if (removed.topLevel && removed.page == targetPage && removed.index < insert) {
            insert--;
        }
        if (targetPage < pages.size() && pages.get(targetPage).isEmpty()
                && removed.topLevel && removed.page == targetPage && false) {
            // Kept for clarity: same-page moves always keep the page slot.
        }
        while (targetPage >= pages.size() && pages.size() < MAX_PAGES) {
            pages.add(new ArrayList<>());
        }
        if (targetPage >= pages.size()) {
            return false;
        }
        List<HomeItem> page = pages.get(targetPage);
        int index = clamp(insert, 0, page.size());
        page.add(index, removed.item);
        return true;
    }

    public boolean moveNodeToNewPage(String nodeId) {
        if (nodeId == null || pages.size() >= MAX_PAGES || locateNode(nodeId) == null) {
            return false;
        }
        int newPage = pages.size();
        pages.add(new ArrayList<>());
        if (!moveNodeToPage(nodeId, newPage, 0)) {
            if (pages.size() > 0 && pages.get(newPage).isEmpty()) {
                pages.remove(newPage);
            }
            return false;
        }
        return true;
    }

    public boolean removeAppFromHome(String appKey) {
        if (appKey == null) {
            return false;
        }
        Location location = locateNode(appKey);
        if (location == null) {
            return false;
        }
        Removed removed = removeNode(appKey);
        if (removed == null) {
            return false;
        }
        if (removed.topLevel && pages.size() > 1 && pages.get(removed.page).isEmpty()) {
            pages.remove(removed.page);
            shiftWidgetsAfterPageRemoved(removed.page);
        }
        return true;
    }

    /**
     * Creates a folder when an app is dropped on an app, or adds/merges into a folder when
     * dropped on a folder. Returns true only when the layout changed.
     */
    public boolean dropNodeOnNode(String sourceNodeId, String targetNodeId) {
        if (sourceNodeId == null || targetNodeId == null || sourceNodeId.equals(targetNodeId)) {
            return false;
        }
        Location sourceLocation = locateNode(sourceNodeId);
        Location targetLocation = locateNode(targetNodeId);
        if (sourceLocation == null || targetLocation == null) {
            return false;
        }
        if (targetLocation.inFolder) {
            return addNodeToFolder(targetLocation.folderId, sourceNodeId);
        }
        HomeItem target = pages.get(targetLocation.page).get(targetLocation.itemIndex);
        HomeItem source = sourceLocation.inFolder
                ? HomeItem.app(sourceNodeId)
                : pages.get(sourceLocation.page).get(sourceLocation.itemIndex);
        if (target.isFolder()) {
            return addNodeToFolder(target.key, sourceNodeId);
        }
        if (source.isApp()) {
            if (source.key.equals(target.key)) {
                return false;
            }
            if (removeNode(source.key) == null) {
                return false;
            }
            Location newTarget = locateNode(target.key);
            if (newTarget == null || newTarget.inFolder) {
                return false;
            }
            List<String> children = new ArrayList<>();
            children.add(target.key);
            children.add(source.key);
            pages.get(newTarget.page).set(newTarget.itemIndex,
                    HomeItem.folder(newFolderId(), "Folder", children));
            return true;
        }
        // Folder dropped on an app: the app joins the folder at the app's position.
        if (source.children.size() + 1 > MAX_FOLDER_ITEMS) {
            return false;
        }
        List<String> merged = new ArrayList<>();
        merged.add(target.key);
        merged.addAll(source.children);
        if (new HashSet<>(merged).size() != merged.size()) {
            return false;
        }
        if (removeNode(source.key) == null) {
            return false;
        }
        Location newTarget = locateNode(target.key);
        if (newTarget == null || newTarget.inFolder) {
            return false;
        }
        pages.get(newTarget.page).set(newTarget.itemIndex,
                HomeItem.folder(newFolderId(), "Folder", merged));
        return true;
    }

    /** Adds an app to a folder from a picker. The app may or may not already be on home. */
    public boolean addAppToFolder(String folderId, String appKey) {
        if (folderId == null || appKey == null || appKey.isEmpty()) {
            return false;
        }
        Location folderLocation = locateNode(folderId);
        if (folderLocation == null || folderLocation.inFolder) {
            return false;
        }
        HomeItem folder = pages.get(folderLocation.page).get(folderLocation.itemIndex);
        if (!folder.isFolder() || folder.children.contains(appKey)
                || folder.children.size() >= MAX_FOLDER_ITEMS) {
            return false;
        }
        if (isAppOnHome(appKey)) {
            Removed removed = removeNode(appKey);
            if (removed == null) {
                return false;
            }
        }
        Location refreshed = locateNode(folderId);
        if (refreshed == null || refreshed.inFolder) {
            return false;
        }
        HomeItem refreshedFolder = pages.get(refreshed.page).get(refreshed.itemIndex);
        if (!refreshedFolder.isFolder() || refreshedFolder.children.size() >= MAX_FOLDER_ITEMS
                || refreshedFolder.children.contains(appKey)) {
            return false;
        }
        refreshedFolder.children.add(appKey);
        return true;
    }

    public boolean reorderFolderChild(String folderId, String appKey, int toIndex) {
        Location folderLocation = locateNode(folderId);
        if (folderLocation == null || folderLocation.inFolder) {
            return false;
        }
        HomeItem folder = pages.get(folderLocation.page).get(folderLocation.itemIndex);
        if (!folder.isFolder()) {
            return false;
        }
        int from = folder.children.indexOf(appKey);
        if (from < 0) {
            return false;
        }
        int index = clamp(toIndex, 0, folder.children.size() - 1);
        if (from != index) {
            folder.children.remove(from);
            folder.children.add(index, appKey);
        }
        return true;
    }

    public boolean renameFolder(String folderId, String newTitle) {
        Location folderLocation = locateNode(folderId);
        if (folderLocation == null || folderLocation.inFolder || newTitle == null) {
            return false;
        }
        HomeItem old = pages.get(folderLocation.page).get(folderLocation.itemIndex);
        if (!old.isFolder()) {
            return false;
        }
        String title = newTitle.trim();
        if (title.isEmpty()) {
            return false;
        }
        if (title.length() > 40) {
            title = title.substring(0, 40).trim();
        }
        pages.get(folderLocation.page).set(folderLocation.itemIndex,
                HomeItem.folder(old.key, title, new ArrayList<>(old.children)));
        return true;
    }

    /** Moves an app out of a folder to the home grid, dissolving a one-child folder. */
    public boolean moveAppOutOfFolder(String folderId, String appKey, int pageCapacity) {
        Location folderLocation = locateNode(folderId);
        if (folderLocation == null || folderLocation.inFolder) {
            return false;
        }
        HomeItem folder = pages.get(folderLocation.page).get(folderLocation.itemIndex);
        if (!folder.isFolder() || !folder.children.contains(appKey)) {
            return false;
        }
        folder.children.remove(appKey);
        if (folder.children.size() == 1) {
            pages.get(folderLocation.page).set(folderLocation.itemIndex,
                    HomeItem.app(folder.children.get(0)));
        } else if (folder.children.isEmpty()) {
            pages.get(folderLocation.page).remove(folderLocation.itemIndex);
        }
        int capacity = Math.max(1, pageCapacity);
        int insertPage = -1;
        int insertIndex = -1;
        if (pages.get(folderLocation.page).size() < capacity) {
            insertPage = folderLocation.page;
            insertIndex = folderLocation.itemIndex + 1;
            // If folder was removed (empty), its index now points at the following item.
            if (folder.children.isEmpty()) {
                insertIndex = folderLocation.itemIndex;
            }
        } else {
            for (int p = folderLocation.page + 1; p < pages.size(); p++) {
                if (pages.get(p).size() < capacity) {
                    insertPage = p;
                    insertIndex = pages.get(p).size();
                    break;
                }
            }
            if (insertPage < 0) {
                if (pages.size() < MAX_PAGES) {
                    insertPage = pages.size();
                    pages.add(new ArrayList<>());
                    insertIndex = 0;
                } else {
                    insertPage = folderLocation.page;
                    insertIndex = pages.get(folderLocation.page).size();
                }
            }
        }
        pages.get(insertPage).add(clamp(insertIndex, 0, pages.get(insertPage).size()),
                HomeItem.app(appKey));
        return true;
    }

    /** Replaces a folder with its applications, spilling onto following/new pages. */
    public boolean dissolveFolder(String folderId, int pageCapacity) {
        Location folderLocation = locateNode(folderId);
        if (folderLocation == null || folderLocation.inFolder) {
            return false;
        }
        HomeItem folder = pages.get(folderLocation.page).get(folderLocation.itemIndex);
        if (!folder.isFolder()) {
            return false;
        }
        int capacity = Math.max(1, pageCapacity);
        List<String> remaining = new ArrayList<>(folder.children);
        pages.get(folderLocation.page).remove(folderLocation.itemIndex);
        int page = folderLocation.page;
        int insertAt = folderLocation.itemIndex;
        while (!remaining.isEmpty()) {
            if (page >= pages.size()) {
                if (pages.size() < MAX_PAGES) {
                    pages.add(new ArrayList<>());
                } else {
                    List<HomeItem> last = pages.get(pages.size() - 1);
                    while (!remaining.isEmpty()) {
                        last.add(HomeItem.app(remaining.remove(0)));
                    }
                    break;
                }
            }
            List<HomeItem> target = pages.get(page);
            while (!remaining.isEmpty() && target.size() < capacity) {
                target.add(clamp(insertAt, 0, target.size()), HomeItem.app(remaining.remove(0)));
                insertAt++;
            }
            if (!remaining.isEmpty()) {
                page++;
                insertAt = 0;
            }
        }
        return true;
    }

    /** Removes every reference to an app that is no longer installed. */
    public int pruneMissing(Set<String> existingKeys) {
        int removed = 0;
        for (int p = pages.size() - 1; p >= 0; p--) {
            List<HomeItem> page = pages.get(p);
            for (int i = page.size() - 1; i >= 0; i--) {
                HomeItem item = page.get(i);
                if (item.isApp()) {
                    if (!existingKeys.contains(item.key)) {
                        page.remove(i);
                        removed++;
                    }
                    continue;
                }
                for (int c = item.children.size() - 1; c >= 0; c--) {
                    if (!existingKeys.contains(item.children.get(c))) {
                        item.children.remove(c);
                        removed++;
                    }
                }
                if (item.children.size() == 1) {
                    page.set(i, HomeItem.app(item.children.get(0)));
                } else if (item.children.isEmpty()) {
                    page.remove(i);
                }
            }
        }
        for (int p = pages.size() - 1; p >= 0; p--) {
            if (pages.size() > 1 && pages.get(p).isEmpty()) {
                pages.remove(p);
                shiftWidgetsAfterPageRemoved(p);
            }
        }
        favorites.removeIf(key -> !existingKeys.contains(key));
        return removed;
    }

    /** All application keys referenced by pages, folders and the dock. */
    public List<String> allAppKeys() {
        List<String> keys = new ArrayList<>();
        for (List<HomeItem> page : pages) {
            for (HomeItem item : page) {
                if (item.isApp()) {
                    keys.add(item.key);
                } else {
                    keys.addAll(item.children);
                }
            }
        }
        keys.addAll(favorites);
        return keys;
    }

    // ---------------------------------------------------------------- dock

    public boolean addFavorite(String appKey, int maxFavorites) {
        if (appKey == null || appKey.isEmpty() || favorites.contains(appKey)) {
            return false;
        }
        int max = Math.max(1, Math.min(MAX_DOCK_ITEMS, maxFavorites));
        if (favorites.size() >= max) {
            return false;
        }
        favorites.add(appKey);
        return true;
    }

    public boolean removeFavorite(String appKey) {
        return favorites.remove(appKey);
    }

    public boolean moveFavorite(int fromIndex, int toIndex) {
        if (fromIndex < 0 || fromIndex >= favorites.size()) {
            return false;
        }
        int target = clamp(toIndex, 0, favorites.size() - 1);
        if (fromIndex == target) {
            return false;
        }
        String key = favorites.remove(fromIndex);
        favorites.add(target, key);
        return true;
    }

    public boolean moveFavoriteLeft(String appKey) {
        int index = favorites.indexOf(appKey);
        return index > 0 && moveFavorite(index, index - 1);
    }

    public boolean moveFavoriteRight(String appKey) {
        int index = favorites.indexOf(appKey);
        return index >= 0 && index < favorites.size() - 1 && moveFavorite(index, index + 1);
    }

    // ---------------------------------------------------------------- widgets

    public boolean addWidget(int widgetId, int page, int widthDp, int heightDp) {
        if (widgets.size() >= MAX_WIDGETS) {
            return false;
        }
        for (WidgetItem item : widgets) {
            if (item.widgetId == widgetId) {
                return false;
            }
        }
        widgets.add(new WidgetItem(widgetId, clamp(page, 0, pages.size() - 1),
                clamp(widthDp, MIN_WIDGET_WIDTH_DP, MAX_WIDGET_WIDTH_DP),
                clamp(heightDp, MIN_WIDGET_HEIGHT_DP, MAX_WIDGET_HEIGHT_DP)));
        return true;
    }

    public WidgetItem findWidget(int widgetId) {
        for (WidgetItem item : widgets) {
            if (item.widgetId == widgetId) {
                return item;
            }
        }
        return null;
    }

    public WidgetItem removeWidget(int widgetId) {
        for (int i = 0; i < widgets.size(); i++) {
            if (widgets.get(i).widgetId == widgetId) {
                return widgets.remove(i);
            }
        }
        return null;
    }

    public boolean resizeWidget(int widgetId, int widthDp, int heightDp) {
        for (int i = 0; i < widgets.size(); i++) {
            WidgetItem item = widgets.get(i);
            if (item.widgetId == widgetId) {
                widgets.set(i, item.withSize(
                        clamp(widthDp, MIN_WIDGET_WIDTH_DP, MAX_WIDGET_WIDTH_DP),
                        clamp(heightDp, MIN_WIDGET_HEIGHT_DP, MAX_WIDGET_HEIGHT_DP)));
                return true;
            }
        }
        return false;
    }

    public boolean moveWidgetToPage(int widgetId, int toPage) {
        int page = clamp(toPage, 0, pages.size() - 1);
        for (int i = 0; i < widgets.size(); i++) {
            WidgetItem item = widgets.get(i);
            if (item.widgetId == widgetId) {
                if (item.page == page) {
                    return false;
                }
                widgets.set(i, item.withPage(page));
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- backup replacement

    /**
     * Replaces pages and favorites with a validated backup. Widgets remain on pages that still
     * exist; widgets on pages the backup does not contain are returned so the host can delete them.
     */
    public List<Integer> replaceFromBackup(LauncherLayout backup) {
        pages.clear();
        for (List<HomeItem> sourcePage : backup.pages) {
            List<HomeItem> copy = new ArrayList<>();
            for (HomeItem item : sourcePage) {
                copy.add(item.copy());
            }
            pages.add(copy);
        }
        if (pages.isEmpty()) {
            pages.add(new ArrayList<>());
        }
        favorites.clear();
        favorites.addAll(backup.favorites);
        List<Integer> removedWidgetIds = new ArrayList<>();
        for (int i = widgets.size() - 1; i >= 0; i--) {
            WidgetItem item = widgets.get(i);
            if (item.page >= pages.size()) {
                removedWidgetIds.add(item.widgetId);
                widgets.remove(i);
            }
        }
        return removedWidgetIds;
    }

    // ---------------------------------------------------------------- persistence

    public JSONObject toJson(boolean includeWidgets) throws JSONException {
        JSONObject root = new JSONObject();
        root.put("version", FORMAT_VERSION);
        JSONArray pagesArray = new JSONArray();
        for (List<HomeItem> page : pages) {
            JSONArray pageArray = new JSONArray();
            for (HomeItem item : page) {
                pageArray.put(item.toJson());
            }
            pagesArray.put(pageArray);
        }
        root.put("pages", pagesArray);
        JSONArray favoritesArray = new JSONArray();
        for (String key : favorites) {
            favoritesArray.put(key);
        }
        root.put("favorites", favoritesArray);
        if (includeWidgets) {
            JSONArray widgetsArray = new JSONArray();
            for (WidgetItem item : widgets) {
                widgetsArray.put(item.toJson());
            }
            root.put("widgets", widgetsArray);
        }
        return root;
    }

    public String toJsonString(boolean includeWidgets) {
        try {
            return toJson(includeWidgets).toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Could not encode layout", e);
        }
    }

    public static LauncherLayout parse(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        LauncherLayout layout = new LauncherLayout();
        layout.pages.clear();
        JSONArray pagesArray = root.optJSONArray("pages");
        if (pagesArray != null) {
            for (int p = 0; p < pagesArray.length() && layout.pages.size() < MAX_PAGES; p++) {
                JSONArray pageArray = pagesArray.optJSONArray(p);
                List<HomeItem> page = new ArrayList<>();
                if (pageArray != null) {
                    for (int i = 0; i < pageArray.length(); i++) {
                        JSONObject itemObject = pageArray.optJSONObject(i);
                        if (itemObject == null) {
                            continue;
                        }
                        HomeItem item = HomeItem.fromJson(itemObject);
                        if (item.isApp()) {
                            if (!layout.isKeyUsed(item.key, null)) {
                                page.add(item);
                            }
                        } else {
                            List<String> cleaned = new ArrayList<>();
                            for (String child : item.children) {
                                if (!cleaned.contains(child) && !layout.isKeyUsed(child, null)
                                        && !pageContainsKey(page, child)
                                        && cleaned.size() < MAX_FOLDER_ITEMS) {
                                    cleaned.add(child);
                                }
                            }
                            if (cleaned.size() >= MIN_FOLDER_ITEMS) {
                                page.add(HomeItem.folder(item.key, item.title, cleaned));
                            } else if (cleaned.size() == 1) {
                                page.add(HomeItem.app(cleaned.get(0)));
                            }
                        }
                    }
                }
                layout.pages.add(page);
            }
        }
        if (layout.pages.isEmpty()) {
            layout.pages.add(new ArrayList<>());
        }
        JSONArray favoritesArray = root.optJSONArray("favorites");
        if (favoritesArray != null) {
            for (int i = 0; i < favoritesArray.length() && layout.favorites.size() < MAX_DOCK_ITEMS; i++) {
                String key = favoritesArray.optString(i, "");
                if (!key.isEmpty() && !layout.favorites.contains(key)) {
                    layout.favorites.add(key);
                }
            }
        }
        JSONArray widgetsArray = root.optJSONArray("widgets");
        if (widgetsArray != null) {
            for (int i = 0; i < widgetsArray.length() && layout.widgets.size() < MAX_WIDGETS; i++) {
                JSONObject widgetObject = widgetsArray.optJSONObject(i);
                if (widgetObject == null) {
                    continue;
                }
                WidgetItem widget = WidgetItem.fromJson(widgetObject);
                if (layout.findWidget(widget.widgetId) == null) {
                    int page = clamp(widget.page, 0, layout.pages.size() - 1);
                    layout.widgets.add(new WidgetItem(widget.widgetId, page,
                            clamp(widget.widthDp, MIN_WIDGET_WIDTH_DP, MAX_WIDGET_WIDTH_DP),
                            clamp(widget.heightDp, MIN_WIDGET_HEIGHT_DP, MAX_WIDGET_HEIGHT_DP)));
                }
            }
        }
        return layout;
    }

    // ---------------------------------------------------------------- internals

    private boolean isKeyUsed(String key, List<HomeItem> extra) {
        if (locateNode(key) != null) {
            return true;
        }
        if (extra != null) {
            for (HomeItem item : extra) {
                if (item.isApp() && item.key.equals(key)) {
                    return true;
                }
                if (item.isFolder() && item.children.contains(key)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean pageContainsKey(List<HomeItem> page, String key) {
        for (HomeItem item : page) {
            if (item.isApp() && item.key.equals(key)) {
                return true;
            }
            if (item.isFolder() && item.children.contains(key)) {
                return true;
            }
        }
        return false;
    }

    private static final class Location {
        final int page;
        final int itemIndex;
        final boolean inFolder;
        final String folderId;

        Location(int page, int itemIndex, boolean inFolder, String folderId) {
            this.page = page;
            this.itemIndex = itemIndex;
            this.inFolder = inFolder;
            this.folderId = folderId;
        }
    }

    private static final class Removed {
        final HomeItem item;
        final int page;
        final int index;
        final boolean topLevel;

        Removed(HomeItem item, int page, int index, boolean topLevel) {
            this.item = item;
            this.page = page;
            this.index = index;
            this.topLevel = topLevel;
        }
    }

    /** Locates a top-level item id first, then an app inside any folder. */
    private Location locateNode(String nodeId) {
        if (nodeId == null) {
            return null;
        }
        for (int p = 0; p < pages.size(); p++) {
            List<HomeItem> page = pages.get(p);
            for (int i = 0; i < page.size(); i++) {
                HomeItem item = page.get(i);
                if (item.key.equals(nodeId)) {
                    return new Location(p, i, false, null);
                }
            }
        }
        for (int p = 0; p < pages.size(); p++) {
            List<HomeItem> page = pages.get(p);
            for (int i = 0; i < page.size(); i++) {
                HomeItem item = page.get(i);
                if (item.isFolder() && item.children.contains(nodeId)) {
                    return new Location(p, i, true, item.key);
                }
            }
        }
        return null;
    }

    private Removed removeNode(String nodeId) {
        Location location = locateNode(nodeId);
        if (location == null) {
            return null;
        }
        List<HomeItem> page = pages.get(location.page);
        if (location.inFolder) {
            HomeItem folder = page.get(location.itemIndex);
            if (!folder.isFolder() || !folder.children.remove(nodeId)) {
                return null;
            }
            if (folder.children.size() == 1) {
                page.set(location.itemIndex, HomeItem.app(folder.children.get(0)));
            } else if (folder.children.isEmpty()) {
                page.remove(location.itemIndex);
            }
            return new Removed(HomeItem.app(nodeId), location.page, location.itemIndex, false);
        }
        HomeItem item = page.remove(location.itemIndex);
        return new Removed(item, location.page, location.itemIndex, true);
    }

    private boolean addNodeToFolder(String folderId, String sourceId) {
        Location targetLocation = locateNode(folderId);
        Location sourceLocation = locateNode(sourceId);
        if (targetLocation == null || targetLocation.inFolder || sourceLocation == null) {
            return false;
        }
        HomeItem targetFolder = pages.get(targetLocation.page).get(targetLocation.itemIndex);
        if (!targetFolder.isFolder()) {
            return false;
        }
        if (sourceLocation.inFolder && folderId.equals(sourceLocation.folderId)) {
            return false;
        }
        HomeItem sourceItem = sourceLocation.inFolder
                ? HomeItem.app(sourceId)
                : pages.get(sourceLocation.page).get(sourceLocation.itemIndex);
        List<String> incoming = new ArrayList<>();
        if (sourceItem.isFolder()) {
            incoming.addAll(sourceItem.children);
        } else {
            incoming.add(sourceItem.key);
        }
        if (targetFolder.children.size() + incoming.size() > MAX_FOLDER_ITEMS) {
            return false;
        }
        for (String key : incoming) {
            if (targetFolder.children.contains(key)) {
                return false;
            }
        }
        if (removeNode(sourceId) == null) {
            return false;
        }
        Location refreshed = locateNode(folderId);
        if (refreshed == null || refreshed.inFolder) {
            return false;
        }
        HomeItem refreshedFolder = pages.get(refreshed.page).get(refreshed.itemIndex);
        if (!refreshedFolder.isFolder()) {
            return false;
        }
        refreshedFolder.children.addAll(incoming);
        return true;
    }

    private void shiftWidgetsAfterPageRemoved(int removedPage) {
        for (int i = 0; i < widgets.size(); i++) {
            WidgetItem item = widgets.get(i);
            if (item.page > removedPage) {
                widgets.set(i, item.withPage(item.page - 1));
            } else if (item.page == removedPage) {
                widgets.set(i, item.withPage(Math.max(0, removedPage - 1)));
            }
        }
        for (int i = widgets.size() - 1; i >= 0; i--) {
            if (widgets.get(i).page >= pages.size()) {
                widgets.set(i, widgets.get(i).withPage(Math.max(0, pages.size() - 1)));
            }
        }
    }

    private static String newFolderId() {
        return "f-" + UUID.randomUUID().toString();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
