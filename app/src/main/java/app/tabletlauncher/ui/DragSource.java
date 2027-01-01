package app.tabletlauncher.ui;

/** In-process description of a dragged home item, folder child or dock icon. */
public final class DragSource {
    public enum Kind { HOME_ITEM, FOLDER_ITEM, DOCK_ITEM, RECENTS_ITEM }

    public final Kind kind;
    /** Top-level app key or folder id for HOME_ITEM; app key for FOLDER_ITEM and DOCK_ITEM. */
    public final String nodeId;
    public final String folderId;
    public final String appKey;
    public final boolean folder;
    public final String label;
    public final int originPage;
    public final int originIndex;

    private DragSource(Kind kind, String nodeId, String folderId, String appKey,
                       boolean folder, String label, int originPage, int originIndex) {
        this.kind = kind;
        this.nodeId = nodeId;
        this.folderId = folderId;
        this.appKey = appKey;
        this.folder = folder;
        this.label = label;
        this.originPage = originPage;
        this.originIndex = originIndex;
    }

    public static DragSource homeItem(String nodeId, boolean folder, String label, int page, int index) {
        return new DragSource(Kind.HOME_ITEM, nodeId, null, folder ? null : nodeId,
                folder, label, page, index);
    }

    public static DragSource folderItem(String folderId, String appKey, String label, int index) {
        return new DragSource(Kind.FOLDER_ITEM, appKey, folderId, appKey, false, label, -1, index);
    }

    public static DragSource dockItem(String appKey, String label, int index) {
        return new DragSource(Kind.DOCK_ITEM, appKey, null, appKey, false, label, -1, index);
    }

    public static DragSource recentItem(String appKey, String label, int index) {
        return new DragSource(Kind.RECENTS_ITEM, appKey, null, appKey, false, label, -1, index);
    }
}
