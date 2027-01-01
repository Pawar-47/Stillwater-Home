package app.tabletlauncher.apps;

import android.content.ComponentName;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherActivityInfo;
import android.os.Build;
import android.os.Process;
import android.os.UserHandle;

import java.text.Normalizer;
import java.util.Locale;

/** One launchable activity from any profile. */
public final class AppEntry {
    public final String label;
    public final String packageName;
    public final String className;
    public final String key;
    public final UserHandle user;
    public final LauncherActivityInfo info;
    public final String searchLabel;
    public final boolean workProfile;
    public final boolean uninstallable;

    public AppEntry(LauncherActivityInfo info) {
        this.info = info;
        ComponentName component = info.getComponentName();
        this.packageName = component.getPackageName();
        this.className = component.getClassName();
        this.user = info.getUser();
        this.key = AppRepository.key(component, user);
        CharSequence rawLabel = null;
        try {
            rawLabel = info.getLabel();
        } catch (Exception ignored) {
            // Fall back to the package name.
        }
        String value = rawLabel == null ? "" : rawLabel.toString().trim();
        this.label = value.isEmpty() ? packageName : value;
        this.searchLabel = normalize(this.label);
        this.workProfile = !Process.myUserHandle().equals(user);
        boolean systemOnly = false;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ApplicationInfo applicationInfo = info.getActivityInfo().applicationInfo;
                if (applicationInfo != null) {
                    boolean system = (applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                    boolean updatedSystem = (applicationInfo.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0;
                    systemOnly = system && !updatedSystem;
                }
            }
        } catch (Exception ignored) {
            // Unknown flags: keep uninstall action available and let Android decide.
        }
        this.uninstallable = !systemOnly;
    }

    public static String normalize(CharSequence text) {
        if (text == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(text.toString(), Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).trim();
    }
}
