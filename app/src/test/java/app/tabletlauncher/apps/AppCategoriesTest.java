package app.tabletlauncher.apps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AppCategoriesTest {

    @Test
    public void commonApplicationsMapToReferenceCategories() {
        assertEquals(AppCategories.COMMUNICATION, AppCategories.categoryFor("com.android.messaging", "Messages"));
        assertEquals(AppCategories.COMMUNICATION, AppCategories.categoryFor("com.whatsapp", "WhatsApp"));
        assertEquals(AppCategories.COMMUNICATION, AppCategories.categoryFor("com.google.android.gm", "Gmail"));
        assertEquals(AppCategories.ENTERTAINMENT, AppCategories.categoryFor("com.google.android.youtube", "YouTube"));
        assertEquals(AppCategories.ENTERTAINMENT, AppCategories.categoryFor("com.android.vending", "Play Store"));
        assertEquals(AppCategories.ENTERTAINMENT, AppCategories.categoryFor("com.spotify.music", "Spotify"));
        assertEquals(AppCategories.TOOLS, AppCategories.categoryFor("com.android.calculator2", "Calculator"));
        assertEquals(AppCategories.TOOLS, AppCategories.categoryFor("com.android.documentsui", "Files"));
        assertEquals(AppCategories.TOOLS, AppCategories.categoryFor("com.android.settings", "Settings"));
        assertEquals(AppCategories.TOOLS, AppCategories.categoryFor("nextapp.fx", "FX"));
        assertEquals(AppCategories.GOOGLE, AppCategories.categoryFor("com.android.chrome", "Chrome"));
        assertEquals(AppCategories.GOOGLE, AppCategories.categoryFor("com.google.android.googlequicksearchbox", "Google"));
        assertEquals(AppCategories.GOOGLE, AppCategories.categoryFor("com.google.android.apps.maps", "Maps"));
        assertEquals(AppCategories.SOCIAL, AppCategories.categoryFor("com.instagram.android", "Instagram"));
        assertEquals(AppCategories.PRODUCTIVITY, AppCategories.categoryFor("com.openai.chatgpt", "ChatGPT"));
        assertEquals(AppCategories.PRODUCTIVITY, AppCategories.categoryFor("org.lineageos.notepad", "Notepad"));
        assertEquals(AppCategories.GAMES, AppCategories.categoryFor("com.miniclip.flipdiving", "Flip Diving"));
        assertEquals(AppCategories.GAMES, AppCategories.categoryFor("com.google.android.play.games", "Play Games"));
        assertEquals(AppCategories.MEDIA, AppCategories.categoryFor("com.android.camera2", "Camera"));
        assertEquals(AppCategories.MEDIA, AppCategories.categoryFor("com.android.gallery3d", "Gallery"));
        assertEquals(AppCategories.MEDIA, AppCategories.categoryFor("org.lineageos.recorder", "Recorder"));
        assertEquals(AppCategories.OTHERS, AppCategories.categoryFor("com.example.bank", "Example Bank"));
    }

    @Test
    public void categoryOrderMatchesReference() {
        assertEquals(9, AppCategories.ORDER.length);
        assertEquals(AppCategories.COMMUNICATION, AppCategories.ORDER[0]);
        assertEquals(AppCategories.ENTERTAINMENT, AppCategories.ORDER[1]);
        assertEquals(AppCategories.TOOLS, AppCategories.ORDER[2]);
        assertEquals(AppCategories.GOOGLE, AppCategories.ORDER[3]);
        assertEquals(AppCategories.OTHERS, AppCategories.ORDER[8]);
        for (String category : AppCategories.ORDER) {
            assertTrue(category.length() > 0);
        }
    }
}
