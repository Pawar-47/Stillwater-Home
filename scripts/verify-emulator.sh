#!/usr/bin/env bash
# Emulator verification for Stillwater Home. Run only against an Android emulator
# (it changes HOME role, rotation and reboots the device).
set -uo pipefail

OUT="artifacts/emulator"
mkdir -p "$OUT"
RELEASE_APK="app/build/outputs/apk/release/app-release.apk"
[ -f "$RELEASE_APK" ] || { echo "FAIL: missing $RELEASE_APK"; exit 1; }

fail() {
  echo "FAIL: $*"
  exit 1
}

wait_boot() {
  adb wait-for-device
  for _ in $(seq 1 180); do
    if [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; then
      return 0
    fi
    sleep 2
  done
  return 1
}

resumed_line() {
  adb shell dumpsys activity activities 2>/dev/null | grep -E "topResumedActivity|mResumedActivity" | head -1
}

echo "Waiting for emulator boot..."
wait_boot || fail "emulator did not finish booting"
adb shell settings put global window_animation_scale 0 >/dev/null 2>&1 || true
adb shell settings put global transition_animation_scale 0 >/dev/null 2>&1 || true
adb shell settings put global animator_duration_scale 0 >/dev/null 2>&1 || true

# Install the signed release APK, not the debug build.
adb uninstall app.tabletlauncher >/dev/null 2>&1 || true
adb install -r "$RELEASE_APK" > "$OUT/install_release.txt" 2>&1 || { cat "$OUT/install_release.txt"; fail "release APK install failed"; }
adb shell wm dismiss-keyguard >/dev/null 2>&1 || true

# Grant HOME role (user-approved default launcher selection equivalent).
adb shell cmd role add-role-holder --user 0 android.app.role.HOME app.tabletlauncher > "$OUT/add_home_role.txt" 2>&1 || true
adb shell cmd role get-role-holders --user 0 android.app.role.HOME > "$OUT/home_role.txt" 2>&1 || true
grep -q "app.tabletlauncher" "$OUT/home_role.txt" || fail "HOME role was not granted: $(cat "$OUT/home_role.txt")"

# Landscape tablet orientation.
adb shell settings put system accelerometer_rotation 0 >/dev/null 2>&1 || true
adb shell settings put system user_rotation 1 >/dev/null 2>&1 || true
sleep 2

# Cold start measurement through the HOME intent.
adb shell am force-stop app.tabletlauncher >/dev/null 2>&1 || true
sleep 1
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME > "$OUT/cold_start.txt" 2>&1 || true
cat "$OUT/cold_start.txt"
sleep 3
cold_resumed=$(resumed_line)
echo "$cold_resumed" > "$OUT/cold_start_resumed.txt"
echo "$cold_resumed" | grep -q "app.tabletlauncher" || fail "Launcher not resumed after HOME launch: $cold_resumed"
adb exec-out screencap -p > "$OUT/01_home_dashboard_landscape.png" || true

# Warm start measurement (process alive).
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME > "$OUT/warm_start.txt" 2>&1 || true
cat "$OUT/warm_start.txt"
sleep 2

# Idle memory.
adb shell dumpsys meminfo app.tabletlauncher > "$OUT/meminfo_idle.txt" 2>&1 || true
grep -E "TOTAL PSS|TOTAL RSS|TOTAL " "$OUT/meminfo_idle.txt" | head -6 > "$OUT/meminfo_idle_summary.txt" || true
cat "$OUT/meminfo_idle_summary.txt"

# Open Settings, then press Home and verify the launcher returns.
adb shell am start -W -a android.settings.SETTINGS >/dev/null 2>&1 || true
sleep 2
adb shell input keyevent KEYCODE_HOME
sleep 3
home_returned=$(resumed_line)
echo "$home_returned" > "$OUT/home_return.txt"
echo "$home_returned" | grep -q "app.tabletlauncher" || fail "HOME did not return to launcher: $home_returned"

# Portrait rotation screenshot and layout check.
adb shell settings put system user_rotation 0 >/dev/null 2>&1 || true
sleep 3
adb shell input keyevent KEYCODE_HOME
sleep 1
adb exec-out screencap -p > "$OUT/02_home_dashboard_portrait.png" || true
adb shell dumpsys window displays > "$OUT/displays_portrait.txt" 2>&1 || true
grep -E "cur=|init=" "$OUT/displays_portrait.txt" | head -4 > "$OUT/displays_portrait_summary.txt" || true
adb shell settings put system user_rotation 1 >/dev/null 2>&1 || true
sleep 2

# App Library through a real tap on the dock library button, if reachable.
if python3 scripts/ui_tap.py "Open app library"; then
  sleep 2
  adb exec-out screencap -p > "$OUT/03_app_library_landscape.png" || true
  adb shell dumpsys meminfo app.tabletlauncher > "$OUT/meminfo_library_open.txt" 2>&1 || true
  if python3 scripts/ui_tap.py "Open Others category" || python3 scripts/ui_tap.py "Open Tools category"; then
    sleep 2
    adb exec-out screencap -p > "$OUT/04_app_library_category.png" || true
  fi
  adb shell input keyevent KEYCODE_BACK
  sleep 1
  adb shell input keyevent KEYCODE_BACK
  sleep 1
else
  echo "Library button not located by ui_tap.py; see screenshot 01." > "$OUT/ui_tap_notes.txt"
fi

# Reboot persistence.
echo "Rebooting emulator..."
adb reboot || fail "adb reboot failed"
wait_boot || fail "emulator did not finish booting after reboot"
adb shell wm dismiss-keyguard >/dev/null 2>&1 || true
sleep 4
adb shell cmd role get-role-holders --user 0 android.app.role.HOME > "$OUT/home_role_after_reboot.txt" 2>&1 || true
grep -q "app.tabletlauncher" "$OUT/home_role_after_reboot.txt" || fail "HOME role did not persist after reboot"
adb shell input keyevent KEYCODE_HOME
sleep 4
after_reboot=$(resumed_line)
echo "$after_reboot" > "$OUT/after_reboot_resumed.txt"
echo "$after_reboot" | grep -q "app.tabletlauncher" || fail "Launcher not resumed after reboot: $after_reboot"
adb exec-out screencap -p > "$OUT/05_after_reboot.png" || true

# Package/services/network footprint checks.
adb shell dumpsys package app.tabletlauncher > "$OUT/package_dump.txt" 2>&1 || true
grep -E "versionName|targetSdk|android.permission" "$OUT/package_dump.txt" | head -20 > "$OUT/package_info.txt" || true
adb shell dumpsys activity services app.tabletlauncher > "$OUT/services.txt" 2>&1 || true
adb shell dumpsys netstats detail 2>/dev/null | grep -i "app.tabletlauncher" | head -5 > "$OUT/netstats.txt" || true
echo "Emulator verification completed."
