package app.tabletlauncher.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LauncherLayoutTest {

    private static List<String> apps(int count) {
        List<String> keys = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            keys.add("app.test/.Activity" + i + "#0");
        }
        return keys;
    }

    @Test
    public void seedFillsFirstPageAndPreferredFavorites() {
        List<String> keys = apps(10);
        LauncherLayout layout = LauncherLayout.seed(keys, 4, Arrays.asList(keys.get(7), keys.get(2)), 5);
        assertEquals(4, layout.pageItems(0).size());
        assertEquals(keys.get(0), layout.pageItems(0).get(0).key);
        assertEquals(5, layout.favorites().size());
        assertEquals(keys.get(7), layout.favorites().get(0));
        assertEquals(keys.get(2), layout.favorites().get(1));
        assertTrue(layout.favorites().contains(keys.get(0)));
    }

    @Test
    public void addMoveAcrossPagesAndNewPage() {
        LauncherLayout layout = new LauncherLayout();
        assertTrue(layout.addAppToPage("a", 0, 0));
        assertFalse(layout.addAppToPage("a", 0, 0)); // duplicate on home
        assertTrue(layout.addAppToPage("b", 0, 1));
        assertTrue(layout.addAppToPage("c", 0, 2));
        assertTrue(layout.moveNodeToPage("a", 0, 3));
        assertEquals("b", layout.pageItems(0).get(0).key);
        assertEquals("a", layout.pageItems(0).get(2).key);
        assertTrue(layout.moveNodeToNewPage("b"));
        assertEquals(2, layout.pageCount());
        assertEquals("b", layout.pageItems(1).get(0).key);
        assertEquals(2, layout.pageItems(0).size());
        assertTrue(layout.moveNodeToPage("a", 1, 0));
        assertEquals("a", layout.pageItems(1).get(0).key);
        assertEquals("b", layout.pageItems(1).get(1).key);
    }

    @Test
    public void movingOnlyItemOffPageRemovesEmptyPage() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addPage();
        layout.addAppToPage("b", 1, 0);
        assertTrue(layout.moveNodeToPage("a", 1, 0));
        assertEquals(1, layout.pageCount());
        assertEquals(2, layout.pageItems(0).size());
    }

    @Test
    public void dropAppOnAppCreatesFolderAndDropsIntoFolder() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addAppToPage("b", 0, 1);
        layout.addAppToPage("c", 0, 2);
        assertTrue(layout.dropNodeOnNode("a", "b"));
        assertEquals(2, layout.pageItems(0).size());
        HomeItem folder = layout.pageItems(0).get(0);
        assertTrue(folder.isFolder());
        assertEquals(Arrays.asList("b", "a"), folder.children);
        String folderId = folder.key;
        assertTrue(layout.dropNodeOnNode("c", folderId));
        assertEquals(3, layout.folderChildCount(folderId));
        assertFalse(layout.dropNodeOnNode("c", folderId)); // already inside
        assertEquals(3, layout.folderChildCount(folderId));
        assertTrue(layout.pageItems(0).get(0).isFolder());
    }

    @Test
    public void folderOnAppAndFolderOnFolderMerge() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addAppToPage("b", 0, 1);
        layout.addAppToPage("c", 0, 2);
        layout.addAppToPage("d", 0, 3);
        layout.dropNodeOnNode("a", "b");
        String firstFolder = layout.pageItems(0).get(0).key;
        layout.dropNodeOnNode("c", "d");
        String secondFolder = layout.pageItems(0).get(1).key;
        assertTrue(layout.dropNodeOnNode(secondFolder, firstFolder));
        assertEquals(1, layout.pageItems(0).size());
        assertEquals(4, layout.folderChildCount(firstFolder));
        assertNull(layout.folderTitle(secondFolder));

        // New folder made from an app dropped onto a folder merge is placed at target.
        layout.addAppToPage("e", 0, 1);
        assertTrue(layout.dropNodeOnNode("e", firstFolder));
        assertEquals(5, layout.folderChildCount(firstFolder));
    }

    @Test
    public void folderDissolvesWhenOnlyOneChildRemains() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addAppToPage("b", 0, 1);
        layout.addAppToPage("c", 0, 2);
        layout.dropNodeOnNode("a", "b");
        String folderId = layout.pageItems(0).get(0).key;
        assertTrue(layout.moveAppOutOfFolder(folderId, "a", 10));
        assertNull(layout.folderTitle(folderId));
        assertEquals(3, layout.pageItems(0).size());
        assertEquals("b", layout.pageItems(0).get(0).key);
        assertEquals("a", layout.pageItems(0).get(1).key);
        assertTrue(layout.isAppOnHome("a"));
        assertTrue(layout.isAppOnHome("b"));
    }

    @Test
    public void addAppToFolderMovesFromHomeAndRejectsFullFolder() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addAppToPage("b", 0, 1);
        layout.addAppToPage("c", 0, 2);
        layout.dropNodeOnNode("a", "b");
        String folderId = layout.pageItems(0).get(0).key;
        assertTrue(layout.addAppToFolder(folderId, "c"));
        assertEquals(3, layout.folderChildCount(folderId));
        assertEquals(1, layout.pageItems(0).size());
        assertFalse(layout.addAppToFolder(folderId, "c"));
        assertTrue(layout.addAppToFolder(folderId, "not-on-home-yet"));
        assertEquals(4, layout.folderChildCount(folderId));
        for (int i = 0; i < 25; i++) {
            assertTrue(layout.addAppToFolder(folderId, "extra" + i));
        }
        assertEquals(29, layout.folderChildCount(folderId));
        assertTrue(layout.addAppToFolder(folderId, "last-one"));
        assertEquals(LauncherLayout.MAX_FOLDER_ITEMS, layout.folderChildCount(folderId));
        assertFalse(layout.addAppToFolder(folderId, "overflow"));
    }

    @Test
    public void renameAndReorderFolderChildren() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addAppToPage("b", 0, 1);
        layout.dropNodeOnNode("a", "b");
        String folderId = layout.pageItems(0).get(0).key;
        assertTrue(layout.renameFolder(folderId, "  Games  "));
        assertEquals("Games", layout.folderTitle(folderId));
        assertTrue(layout.reorderFolderChild(folderId, "b", 1));
        assertEquals(Arrays.asList("a", "b"), layout.folderChildrenList(folderId));
        assertTrue(layout.hasFolderWithTitleOnPage(0, "games", folderId) == false);
    }

    @Test
    public void dissolveFolderSpillsOntoNextPages() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addAppToPage("b", 0, 1);
        layout.addAppToPage("c", 0, 2);
        layout.dropNodeOnNode("a", "b");
        String folderId = layout.pageItems(0).get(0).key;
        layout.dropNodeOnNode("c", folderId);
        assertTrue(layout.dissolveFolder(folderId, 2));
        assertEquals(2, layout.pageItems(0).size());
        assertEquals(1, layout.pageItems(1).size());
        assertEquals(3, layout.allAppKeys().size());
    }

    @Test
    public void dockAddReorderRemoveAndLimit() {
        LauncherLayout layout = new LauncherLayout();
        assertTrue(layout.addFavorite("a", 3));
        assertTrue(layout.addFavorite("b", 3));
        assertTrue(layout.addFavorite("c", 3));
        assertFalse(layout.addFavorite("d", 3));
        assertFalse(layout.addFavorite("a", 3));
        assertTrue(layout.moveFavorite(0, 2));
        assertEquals(Arrays.asList("b", "c", "a"), layout.favorites());
        assertTrue(layout.moveFavoriteLeft("a"));
        assertEquals(Arrays.asList("b", "a", "c"), layout.favorites());
        assertTrue(layout.moveFavoriteRight("b"));
        assertEquals(Arrays.asList("a", "b", "c"), layout.favorites());
        assertTrue(layout.removeFavorite("b"));
        assertEquals(Arrays.asList("a", "c"), layout.favorites());
    }

    @Test
    public void pruneMissingRemovesAppsDissolvesFoldersAndDockEntries() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addAppToPage("b", 0, 1);
        layout.addAppToPage("c", 0, 2);
        layout.addAppToPage("d", 0, 3);
        layout.dropNodeOnNode("a", "b");
        String folderId = layout.pageItems(0).get(0).key;
        layout.dropNodeOnNode("c", folderId);
        layout.addFavorite("a", 5);
        layout.addFavorite("d", 5);
        int removed = layout.pruneMissing(new HashSet<>(Arrays.asList("b", "d")));
        assertEquals(2, removed); // a and c
        assertNull(layout.folderTitle(folderId)); // dissolved into the single remaining app
        assertFalse(layout.isAppInAnyFolder("b"));
        assertEquals(2, layout.pageItems(0).size());
        assertEquals("b", layout.pageItems(0).get(0).key);
        assertEquals("d", layout.pageItems(0).get(1).key);
        assertEquals(Arrays.asList("d"), layout.favorites());
    }

    @Test
    public void jsonRoundTripPreservesPagesFavoritesAndWidgets() throws Exception {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addAppToPage("b", 0, 1);
        layout.addAppToPage("c", 0, 2);
        layout.dropNodeOnNode("a", "b");
        layout.addFavorite("c", 5);
        layout.addPage();
        layout.addWidget(42, 1, 300, 180);
        String json = layout.toJsonString(true);
        LauncherLayout parsed = LauncherLayout.parse(json);
        assertEquals(2, parsed.pageCount());
        assertEquals(2, parsed.pageItems(0).size());
        assertTrue(parsed.pageItems(0).get(0).isFolder());
        assertEquals("c", parsed.pageItems(0).get(1).key);
        assertEquals(Arrays.asList("c"), parsed.favorites());
        assertEquals(1, parsed.widgets().size());
        assertEquals(42, parsed.widgets().get(0).widgetId);
        assertEquals(1, parsed.widgets().get(0).page);
    }

    @Test
    public void pageRemovalShiftsWidgetPages() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("a", 0, 0);
        layout.addPage();
        layout.addAppToPage("b", 1, 0);
        layout.addPage();
        layout.addWidget(7, 2, 300, 180);
        assertTrue(layout.moveNodeToPage("b", 0, 1)); // page 1 empties; widget moves to page 1
        assertEquals(2, layout.pageCount());
        assertEquals(1, layout.findWidget(7).page);
    }

    @Test
    public void replaceFromBackupKeepsWidgetsOnExistingPagesOnly() {
        LauncherLayout current = new LauncherLayout();
        current.addAppToPage("old", 0, 0);
        current.addPage();
        current.addWidget(5, 0, 300, 160);
        current.addWidget(6, 1, 300, 160);
        LauncherLayout backup = new LauncherLayout();
        backup.addAppToPage("new", 0, 0);
        backup.addFavorite("new", 5);
        List<Integer> removed = current.replaceFromBackup(backup);
        assertEquals(Arrays.asList(6), removed);
        assertEquals("new", current.pageItems(0).get(0).key);
        assertEquals(Arrays.asList("new"), current.favorites());
        assertEquals(Arrays.asList("new", "new"), current.allAppKeys());
        assertNotNull(current.findWidget(5));
        assertNull(current.findWidget(6));
    }
}
