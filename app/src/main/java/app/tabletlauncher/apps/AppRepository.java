package app.tabletlauncher.apps;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.os.Process;
import android.os.UserHandle;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Synchronous discovery, always called from a worker thread. */
public final class AppRepository {
    private final LauncherApps launcherApps;

    public AppRepository(Context context) {
        launcherApps = (LauncherApps) context.getApplicationContext().getSystemService(Context.LAUNCHER_APPS_SERVICE);
    }

    public static String key(ComponentName component, UserHandle user) {
        return component.flattenToString() + "#" + (user == null ? 0 : user.hashCode());
    }

    public List<AppEntry> discover() {
        List<AppEntry> result = new ArrayList<>();
        Map<String, AppEntry> byKey = new LinkedHashMap<>();
        if (launcherApps == null) {
            return result;
        }
        List<UserHandle> profiles = new ArrayList<>();
        try {
            List<UserHandle> available = launcherApps.getProfiles();
            if (available != null) {
                profiles.addAll(available);
            }
        } catch (Exception ignored) {
            // Fall back to the current profile.
        }
        if (profiles.isEmpty()) {
            profiles.add(Process.myUserHandle());
        }
        for (UserHandle profile : profiles) {
            List<LauncherActivityInfo> activities;
            try {
                activities = launcherApps.getActivityList(null, profile);
            } catch (Exception e) {
                continue;
            }
            if (activities == null) {
                continue;
            }
            for (LauncherActivityInfo info : activities) {
                try {
                    AppEntry entry = new AppEntry(info);
                    if (!byKey.containsKey(entry.key)) {
                        byKey.put(entry.key, entry);
                    }
                } catch (Exception ignored) {
                    // Skip an activity that cannot be described.
                }
            }
        }
        result.addAll(byKey.values());
        final Collator collator = Collator.getInstance(java.util.Locale.getDefault());
        collator.setStrength(Collator.PRIMARY);
        Collections.sort(result, (a, b) -> {
            int compared = collator.compare(a.label, b.label);
            if (compared != 0) {
                return compared;
            }
            return a.key.compareTo(b.key);
        });
        return result;
    }
}
