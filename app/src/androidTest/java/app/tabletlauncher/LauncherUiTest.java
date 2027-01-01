package app.tabletlauncher;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class LauncherUiTest {

    private static final String PKG = "app.tabletlauncher";

    private static boolean waitUntilGone(UiDevice device, String res, long timeoutMs) {
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        while (SystemClock.uptimeMillis() < deadline) {
            device.waitForIdle();
            if (device.findObject(By.res(res)) == null) {
                return true;
            }
            SystemClock.sleep(120);
        }
        return device.findObject(By.res(res)) == null;
    }

    @Test
    public void homeIntentResolvesToLauncherActivity() {
        Context context = ApplicationProvider.getApplicationContext();
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        List<ResolveInfo> handlers = context.getPackageManager()
                .queryIntentActivities(home, PackageManager.MATCH_DEFAULT_ONLY);
        boolean found = false;
        for (ResolveInfo info : handlers) {
            if (info.activityInfo != null
                    && context.getPackageName().equals(info.activityInfo.packageName)
                    && info.activityInfo.name.endsWith("LauncherActivity")) {
                found = true;
                break;
            }
        }
        assertTrue("LauncherActivity must be visible as a HOME handler", found);
    }

    @Test
    public void dashboardLibrarySearchAndBackWork() {
        UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        try (ActivityScenario<LauncherActivity> scenario = ActivityScenario.launch(LauncherActivity.class)) {
            UiObject2 libraryButton = device.wait(Until.findObject(By.desc("Open app library")), 10000);
            assertNotNull("Dock library button not visible", libraryButton);
            UiObject2 searchPill = device.wait(Until.findObject(By.desc("Search apps")), 5000);
            assertNotNull("Dashboard search pill not visible", searchPill);

            libraryButton.click();
            UiObject2 search = device.wait(Until.findObject(By.res(PKG + ":id/library_search")), 8000);
            assertNotNull("App Library search field did not open", search);
            assertNotNull("Grouped category cards should be visible on opening the library",
                    device.wait(Until.findObject(By.descStartsWith("Open ")), 8000));

            search.setText("zzzz-no-such-app");
            device.waitForIdle();
            assertNotNull(device.wait(Until.findObject(By.res(PKG + ":id/library_empty")), 8000));
            search.setText("Settings");
            device.waitForIdle();
            assertNotNull("Searching should reveal the recycled app grid",
                    device.wait(Until.findObject(By.res(PKG + ":id/library_grid")), 8000));
            search.setText("");
            device.waitForIdle();

            device.pressBack();
            assertTrue("Back should close the App Library",
                    waitUntilGone(device, PKG + ":id/library_search", 5000));
            assertNotNull("Home dock should be visible after closing library",
                    device.wait(Until.findObject(By.desc("Open app library")), 5000));
        }
    }

    @Test
    public void rotationKeepsLauncherUsable() throws Exception {
        UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        try (ActivityScenario<LauncherActivity> scenario = ActivityScenario.launch(LauncherActivity.class)) {
            assertNotNull(device.wait(Until.findObject(By.desc("Open app library")), 10000));
            device.setOrientationLeft();
            device.waitForIdle();
            assertNotNull("Dock should remain after rotating",
                    device.wait(Until.findObject(By.desc("Open app library")), 5000));
            assertNotNull("Dashboard search pill should remain after rotating",
                    device.wait(Until.findObject(By.desc("Search apps")), 5000));

            UiObject2 libraryButton = device.findObject(By.desc("Open app library"));
            libraryButton.click();
            assertNotNull("Library should open in the rotated configuration",
                    device.wait(Until.findObject(By.res(PKG + ":id/library_search")), 5000));
            device.pressBack();
            waitUntilGone(device, PKG + ":id/library_search", 5000);

            device.setOrientationNatural();
            device.waitForIdle();
            assertNotNull(device.wait(Until.findObject(By.desc("Open app library")), 5000));
        } finally {
            device.setOrientationNatural();
        }
    }

    @Test
    public void categoryCardOpensAppsAndLaunchesThem() {
        UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        try (ActivityScenario<LauncherActivity> scenario = ActivityScenario.launch(LauncherActivity.class)) {
            UiObject2 libraryButton = device.wait(Until.findObject(By.desc("Open app library")), 10000);
            assertNotNull(libraryButton);
            libraryButton.click();
            assertNotNull(device.wait(Until.findObject(By.res(PKG + ":id/library_search")), 8000));

            UiObject2 card = device.wait(Until.findObject(By.descStartsWith("Open ")), 8000);
            assertNotNull("Expected a category card in the grouped App Library", card);
            card.click();
            device.waitForIdle();
            // A category page shows an alphabetical grid of recycled AppTileViews.
            UiObject2 tile = device.wait(
                    Until.findObject(By.clazz("android.widget.LinearLayout").clickable(true).longClickable(true)), 5000);
            if (tile == null) {
                device.pressBack();
                device.waitForIdle();
                card = device.wait(Until.findObject(By.descStartsWith("Open ")), 5000);
                assertNotNull(card);
                card.click();
                device.waitForIdle();
                tile = device.wait(Until.findObject(By.clazz("android.widget.LinearLayout").clickable(true)), 5000);
            }
            assertNotNull("Expected an app tile", tile);
            tile.click();
            device.waitForIdle();
            SystemClock.sleep(1500);
            device.waitForIdle();
            // Launching an app moves away from the launcher; Back must return to Home.
            device.pressBack();
            assertTrue("Back from a launched app should return to the launcher",
                    device.wait(Until.findObject(By.desc("Open app library")), 5000) != null);
        }
    }
}
