# Performance measurements for the target tablet (run on a computer with adb connected)
# Usage: bash scripts/device-performance.sh > device-performance.txt
set -uo pipefail
PKG="app.tabletlauncher"
OUT="device-evidence"
mkdir -p "$OUT"

echo "## Cold start (HOME intent)"
adb shell am force-stop "$PKG"
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME > "$OUT/cold_start.txt" 2>&1 || true
cat "$OUT/cold_start.txt"

echo
echo "## Warm start (HOME intent)"
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME > "$OUT/warm_start.txt" 2>&1 || true
cat "$OUT/warm_start.txt"

sleep 4
echo
echo "## Idle memory"
adb shell dumpsys meminfo "$PKG" > "$OUT/meminfo_idle.txt" 2>&1 || true
grep -E "TOTAL PSS|TOTAL RSS|TOTAL " "$OUT/meminfo_idle.txt" | head -6

echo
echo "## Idle frame timing (reset, wait 5s, dump)"
adb shell dumpsys gfxinfo "$PKG" reset > /dev/null 2>&1 || true
sleep 5
adb shell dumpsys gfxinfo "$PKG" > "$OUT/gfxinfo_idle.txt" 2>&1 || true
grep -E "Janky frames|50th percentile|90th percentile|95th percentile|99th percentile|Number Missed Vsync|Slow UI thread" "$OUT/gfxinfo_idle.txt" | head -12

echo
echo "## Process services / network"
adb shell dumpsys activity services "$PKG" > "$OUT/services.txt" 2>&1 || true
grep -E "ServiceRecord|Started services" "$OUT/services.txt" | head -6
adb shell dumpsys package "$PKG" | grep -E "android.permission" | head -10
echo "Saved raw evidence in $OUT/"
