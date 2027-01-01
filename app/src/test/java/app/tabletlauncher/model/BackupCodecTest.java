package app.tabletlauncher.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BackupCodecTest {

    private static LauncherLayout sampleLayout() {
        LauncherLayout layout = new LauncherLayout();
        layout.addAppToPage("app.one/.Main#0", 0, 0);
        layout.addAppToPage("app.two/.Main#0", 0, 1);
        layout.addAppToPage("app.three/.Main#0", 0, 2);
        layout.dropNodeOnNode("app.one/.Main#0", "app.two/.Main#0");
        layout.addFavorite("app.three/.Main#0", 5);
        layout.addWidget(1, 0, 300, 180);
        return layout;
    }

    private static Set<String> installed() {
        return new HashSet<>(Arrays.asList("app.one/.Main#0", "app.two/.Main#0", "app.three/.Main#0"));
    }

    @Test
    public void exportThenRestoreRoundTrip() throws Exception {
        LauncherLayout layout = sampleLayout();
        BackupCodec.Settings settings = new BackupCodec.Settings();
        settings.theme = "dark";
        settings.wallpaper = "ipados17_dark";
        settings.showClock = false;
        settings.themedIcons = false;
        settings.dockScale = 1.15f;
        settings.dockOffsetDp = 12;
        settings.showRecents = true;
        String json = BackupCodec.export(layout, settings);
        assertFalse(json.contains("widgetId")); // widgets are device-specific and not exported
        BackupCodec.Restore restore = BackupCodec.parseAndValidate(json, installed());
        assertEquals(0, restore.missingApps);
        assertEquals(2, restore.layout.pageItems(0).size());
        assertTrue(restore.layout.pageItems(0).get(0).isFolder());
        assertEquals(Arrays.asList("app.three/.Main#0"), restore.layout.favorites());
        assertTrue(restore.layout.widgets().isEmpty());
        assertEquals("dark", restore.settings.theme);
        assertEquals("ipados17_dark", restore.settings.wallpaper);
        assertFalse(restore.settings.showClock);
        assertFalse(restore.settings.themedIcons);
        assertEquals(1.15f, restore.settings.dockScale, 0.001f);
        assertEquals(12, restore.settings.dockOffsetDp);
        assertTrue(restore.settings.showRecents);
    }

    @Test
    public void missingApplicationsAreOmittedAndCounted() throws Exception {
        LauncherLayout layout = sampleLayout();
        String json = BackupCodec.export(layout, new BackupCodec.Settings());
        Set<String> onlyOne = new HashSet<>(Arrays.asList("app.one/.Main#0"));
        BackupCodec.Restore restore = BackupCodec.parseAndValidate(json, onlyOne);
        assertEquals(3, restore.missingApps); // app.two, app.three (folder & dock)
        // Folder dissolved because only app.one remains; dock app missing.
        assertEquals(1, restore.layout.pageItems(0).size());
        assertTrue(restore.layout.pageItems(0).get(0).isApp());
        assertEquals("app.one/.Main#0", restore.layout.pageItems(0).get(0).key);
        assertTrue(restore.layout.favorites().isEmpty());
    }

    @Test
    public void invalidDocumentsAreRejected() {
        expectInvalid("not json at all");
        expectInvalid("");
        expectInvalid("{\"format\":\"other\",\"version\":1,\"layout\":{\"pages\":[[]]}}");
        expectInvalid("{\"format\":\"stillwater-home-backup\",\"version\":99,\"layout\":{\"pages\":[[]]}}");
        expectInvalid("{\"format\":\"stillwater-home-backup\",\"version\":1}");
        expectInvalid("{\"format\":\"stillwater-home-backup\",\"version\":1,\"layout\":{\"pages\":[]}}");
        // Duplicate app across pages.
        expectInvalid("{\"format\":\"stillwater-home-backup\",\"version\":1,\"layout\":{\"pages\":[[" +
                "{\"type\":\"app\",\"key\":\"a\"}],[{\"type\":\"app\",\"key\":\"a\"}]]}}");
        // Folder with only one child.
        expectInvalid("{\"format\":\"stillwater-home-backup\",\"version\":1,\"layout\":{\"pages\":[[" +
                "{\"type\":\"folder\",\"id\":\"f1\",\"title\":\"Solo\",\"children\":[\"a\"]}]]}}");
        // Folder with invalid title.
        expectInvalid("{\"format\":\"stillwater-home-backup\",\"version\":1,\"layout\":{\"pages\":[[" +
                "{\"type\":\"folder\",\"id\":\"f1\",\"title\":\"  \",\"children\":[\"a\",\"b\"]}]]}}");
        // Unknown item type.
        expectInvalid("{\"format\":\"stillwater-home-backup\",\"version\":1,\"layout\":{\"pages\":[[" +
                "{\"type\":\"widget\",\"id\":\"x\"}]]}}");
        // Too many dock apps.
        expectInvalid("{\"format\":\"stillwater-home-backup\",\"version\":1,\"layout\":{\"pages\":[[]]," +
                "\"favorites\":[\"1\",\"2\",\"3\",\"4\",\"5\",\"6\",\"7\",\"8\",\"9\"]}}");
    }

    @Test
    public void settingsAreClampedToSafeRanges() throws Exception {
        String json = "{\"format\":\"stillwater-home-backup\",\"version\":1,\"layout\":{\"pages\":[[]]}," +
                "\"settings\":{\"theme\":\"neon\",\"wallpaper\":\"custom\",\"dockScale\":9.0,\"dockOffsetDp\":-5," +
                "\"showClock\":false,\"showRecents\":true,\"iconMode\":\"pack:com.example.pack\"}}";
        BackupCodec.Restore restore = BackupCodec.parseAndValidate(json, new HashSet<String>());
        assertEquals("auto", restore.settings.theme);
        assertEquals("custom", restore.settings.wallpaper);
        assertEquals(1.2f, restore.settings.dockScale, 0.001f);
        assertEquals(0, restore.settings.dockOffsetDp);
        assertFalse(restore.settings.showClock);
        assertTrue(restore.settings.showRecents);
        assertEquals("pack:com.example.pack", restore.settings.iconMode);
        assertEquals("ipados17_lake", new BackupCodec.Settings().wallpaper);
    }

    @Test
    public void failedValidationLeavesCallerLayoutUntouched() throws Exception {
        LauncherLayout layout = sampleLayout();
        String before = layout.toJsonString(true);
        try {
            BackupCodec.parseAndValidate("{\"format\":\"wrong\"}", new HashSet<String>());
            fail("Expected rejection");
        } catch (BackupCodec.BackupException expected) {
            assertEquals(before, layout.toJsonString(true));
        }
        // Exhaustive exported JSON remains valid against a loader as well.
        String exported = BackupCodec.export(layout, new BackupCodec.Settings());
        BackupCodec.Restore restore = BackupCodec.parseAndValidate(exported, installed());
        assertNotNull(restore.layout);
        BackupCodec.Settings defaults = new BackupCodec.Settings();
        assertEquals(defaults.theme, restore.settings.iconMode);
    }

    private static void expectInvalid(String json) {
        try {
            BackupCodec.parseAndValidate(json, new HashSet<String>());
            fail("Expected BackupException for: " + json);
        } catch (BackupCodec.BackupException expected) {
            // Expected.
        }
    }
}
