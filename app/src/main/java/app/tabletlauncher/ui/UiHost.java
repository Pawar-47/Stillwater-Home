package app.tabletlauncher.ui;

import android.view.View;

import java.util.List;

import app.tabletlauncher.apps.AppEntry;
import app.tabletlauncher.icons.IconLoader;

/** Bridge between reusable views and the launcher activity that owns state and model edits. */
public interface UiHost {
    IconLoader icons();

    AppEntry app(String key);

    void launch(AppEntry app);

    void openFolder(String folderId);

    String folderTitle(String folderId);

    List<String> folderChildren(String folderId);

    void renameFolder(String folderId, String title);

    void ungroupFolder(String folderId);

    void moveAppOutOfFolder(String folderId, String appKey);

    void reorderFolderChild(String folderId, String appKey, int toIndex);

    void pickAppsForFolder(String folderId);

    void openAppMenu(String appKey, String folderId);

    void openFolderMenu(String folderId);

    void openEmptyMenu(int page);

    void openCustomizeMenu(int page);

    void openLibrary();

    void openSettings();

    void startDrag(View sourceView, DragSource source);

    /** Queues a model edit to run when the current system drag finishes successfully. */
    void queueDrop(Runnable action);

    boolean handleDropOnPage(DragSource source, int pageIndex, int insertIndex);

    boolean handleDropOnNode(DragSource source, String targetNodeId);

    boolean handleDropOnFolder(DragSource source, String folderId, int index);

    boolean handleDropOnDock(DragSource source, int index);

    void markDragMoved();

    void dragEnded(boolean handled);

    /** Switches the home pager by -1 or +1 while dragging near a page edge. */
    boolean switchPageForDrag(int direction);
}
