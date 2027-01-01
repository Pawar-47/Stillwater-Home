package app.tabletlauncher.apps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AppCategoriesTest {

    @Test
    public void commonApplicationsMapToReferenceCategories() {
        assertEquals(AppCategories.SOCIAL, AppCategories.categoryFor("com.whatsapp", "WhatsApp"));
        assertEquals(AppCategories.SOCIAL, AppCategories.categoryFor("com.instagram.android", "Instagram"));
        assertEquals(AppCategories.PRODUCTIVITY, AppCategories.categoryFor("com.google.android.gm", "Gmail"));
        assertEquals(AppCategories.PRODUCTIVITY, AppCategories.categoryFor("com.android.documentsui", "Files"));
        assertEquals(AppCategories.PRODUCTIVITY, AppCategories.categoryFor("nextapp.fx", "FX"));
        assertEquals(AppCategories.PRODUCTIVITY, AppCategories.categoryFor("org.lineageos.notepad", "Notepad"));
        assertEquals(AppCategories.CREATIVITY, AppCategories.categoryFor("com.android.camera2", "Camera"));
        assertEquals(AppCategories.CREATIVITY, AppCategories.categoryFor("com.android.gallery3d", "Gallery"));
        assertEquals(AppCategories.CREATIVITY, AppCategories.categoryFor("org.lineageos.recorder", "Recorder"));
        assertEquals(AppCategories.ENTERTAINMENT, AppCategories.categoryFor("com.google.android.youtube", "YouTube"));
        assertEquals(AppCategories.ENTERTAINMENT, AppCategories.categoryFor("com.spotify.music", "Spotify"));
        assertEquals(AppCategories.ENTERTAINMENT, AppCategories.categoryFor("com.netflix.mediaclient", "Netflix"));
        assertEquals(AppCategories.UTILITIES, AppCategories.categoryFor("com.android.settings", "Settings"));
        assertEquals(AppCategories.UTILITIES, AppCategories.categoryFor("com.android.calculator2", "Calculator"));
        assertEquals(AppCategories.UTILITIES, AppCategories.categoryFor("com.google.android.apps.maps", "Maps"));
        assertEquals(AppCategories.UTILITIES, AppCategories.categoryFor("com.android.deskclock", "Clock"));
        assertEquals(AppCategories.GAMES, AppCategories.categoryFor("com.miniclip.flipdiving", "Flip Diving"));
        assertEquals(AppCategories.GAMES, AppCategories.categoryFor("com.google.android.play.games", "Play Games"));
        assertEquals(AppCategories.OTHER, AppCategories.categoryFor("com.openai.chatgpt", "ChatGPT"));
        assertEquals(AppCategories.OTHER, AppCategories.categoryFor("com.android.vending", "Play Store"));
        assertEquals(AppCategories.OTHER, AppCategories.categoryFor("com.example.bank", "Example Bank"));
    }

    @Test
    public void categoryOrderMatchesReference() {
        assertEquals(7, AppCategories.ORDER.length);
        assertEquals(AppCategories.PRODUCTIVITY, AppCategories.ORDER[0]);
        assertEquals(AppCategories.CREATIVITY, AppCategories.ORDER[1]);
        assertEquals(AppCategories.ENTERTAINMENT, AppCategories.ORDER[2]);
        assertEquals(AppCategories.SOCIAL, AppCategories.ORDER[3]);
        assertEquals(AppCategories.UTILITIES, AppCategories.ORDER[4]);
        assertEquals(AppCategories.GAMES, AppCategories.ORDER[5]);
        assertEquals(AppCategories.OTHER, AppCategories.ORDER[6]);
        for (String category : AppCategories.ORDER) {
            assertTrue(category.length() > 0);
        }
    }
}
