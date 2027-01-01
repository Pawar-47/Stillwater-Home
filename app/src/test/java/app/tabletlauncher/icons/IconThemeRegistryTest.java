package app.tabletlauncher.icons;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class IconThemeRegistryTest {

    @Test
    public void requestedApplicationsHaveOriginalThemeMappings() {
        List<String> packages = Arrays.asList(
                "org.lineageos.jelly",           // Browser
                "com.android.calculator2",       // Calculator
                "com.android.calendar",          // Calendar
                "com.android.camera2",           // Camera
                "com.openai.chatgpt",            // ChatGPT
                "com.android.deskclock",         // Clock
                "com.android.documentsui",       // Files
                "org.mozilla.firefox",           // Firefox
                "com.miniclip.flipdiving",       // Flip Diving
                "nextapp.fx",                    // FX File Explorer
                "com.android.gallery3d",         // Gallery
                "com.google.android.googlequicksearchbox", // Google
                "com.android.messaging",         // Messages
                "com.android.music",             // Music
                "org.lineageos.notepad",         // Notepad
                "com.google.android.play.games", // Play Games
                "com.android.vending",           // Play Store
                "org.lineageos.recorder",        // Recorder
                "com.android.settings",          // Settings
                "com.whatsapp",                  // WhatsApp
                "com.google.android.youtube"     // YouTube
        );
        for (String pkg : packages) {
            IconThemeRegistry.IconSpec spec = IconThemeRegistry.specFor(pkg, null);
            assertNotNull("Missing themed icon for " + pkg, spec);
            assertTrue("Empty glyph for " + pkg, spec.glyph.length() > 0);
        }
    }

    @Test
    public void lineageSystemAppsAndRenamedVariantsResolve() {
        for (String pkg : Arrays.asList(
                "org.lineageos.aperture", "org.lineageos.twelve", "org.lineageos.backgrounds",
                "org.lineageos.updater", "com.stevesoltys.seedvault", "com.android.stk",
                "com.android.traceur", "com.android.wallpaper.livepicker", "org.lineageos.fmradio")) {
            assertNotNull("Missing Lineage/AOSP mapping for " + pkg, IconThemeRegistry.specFor(pkg, null));
        }
        // Unknown Lineage package still receives a generic themed system icon.
        assertNotNull(IconThemeRegistry.specFor("org.lineageos.somefutureapp", null));
        // Keyword fallback for renamed Flip Diving / ChatGPT builds.
        assertEquals("dive", IconThemeRegistry.specFor("com.example.flipdiving.hd", null).glyph);
        assertEquals("chatgpt", IconThemeRegistry.specFor("com.example.chatgpt.mobile", null).glyph);
    }

    @Test
    public void unmappedUserApplicationKeepsOriginalAdaptiveIcon() {
        assertNull(IconThemeRegistry.specFor("com.example.unmapped.bank", null));
        assertNull(IconThemeRegistry.specFor("com.unknown.gallerypro", null));
        // Component-specific entries and package entries both resolve.
        assertNotNull(IconThemeRegistry.specFor("com.google.android.apps.maps",
                "com.google.android.maps.MapsActivity"));
    }

    @Test
    public void customArtUsesArtSchemeForSignatureIcons() {
        assertEquals("art:gallery", IconThemeRegistry.specFor("com.android.gallery3d", null).glyph);
        assertEquals("art:files", IconThemeRegistry.specFor("com.android.documentsui", null).glyph);
        assertEquals("art:calendar", IconThemeRegistry.specFor("com.android.calendar", null).glyph);
        assertEquals("art:clock", IconThemeRegistry.specFor("com.android.deskclock", null).glyph);
        assertEquals("art:playstore", IconThemeRegistry.specFor("com.android.vending", null).glyph);
        assertEquals("art:youtube", IconThemeRegistry.specFor("com.google.android.youtube", null).glyph);
        assertEquals("art:gmail", IconThemeRegistry.specFor("com.google.android.gm", null).glyph);
        assertEquals("art:chrome", IconThemeRegistry.specFor("com.android.chrome", null).glyph);
        assertEquals("art:google", IconThemeRegistry.specFor("com.google.android.googlequicksearchbox", null).glyph);
        assertEquals("playgames", IconThemeRegistry.specFor("com.google.android.play.games", null).id);
    }
}
