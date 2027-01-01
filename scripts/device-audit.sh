# Device audit for the target LineageOS tablet (run on a computer with adb connected)
# Usage: bash scripts/device-audit.sh > device-audit.txt
set -uo pipefail

section() { printf '\n## %s\n' "$1"; }
prop() { adb shell getprop "$1" | tr -d '\r'; }

section "Build and SDK"
echo "ro.build.fingerprint=$(prop ro.build.fingerprint)"
echo "ro.lineage.version=$(prop ro.lineage.version)"
echo "ro.build.version.release=$(prop ro.build.version.release)"
echo "ro.build.version.sdk=$(prop ro.build.version.sdk)"
echo "ro.build.version.security_patch=$(prop ro.build.version.security_patch)"

section "CPU and ABI"
echo "ro.product.cpu.abi=$(prop ro.product.cpu.abi)"
echo "ro.product.cpu.abilist=$(prop ro.product.cpu.abilist)"
echo "ro.hardware.egl=$(prop ro.hardware.egl)"
adb shell "cat /proc/cpuinfo | grep -m1 -E 'Hardware|model name'" | tr -d '\r'

section "Display, density and orientation"
adb shell wm size | tr -d '\r'
adb shell wm density | tr -d '\r'
adb shell settings get system accelerometer_rotation | tr -d '\r'
adb shell settings get system user_rotation | tr -d '\r'
echo "ro.sf.lcd_density=$(prop ro.sf.lcd_density)"

section "Memory"
adb shell "cat /proc/meminfo | head -6" | tr -d '\r'
adb shell dumpsys meminfo | grep -E "Total RAM|Free RAM|Used RAM|Lost RAM" | head -6 | tr -d '\r'

section "Navigation mode"
adb shell settings get secure navigation_mode | tr -d '\r'
adb shell cmd overlay list 2>/dev/null | grep -i navbar | head -10 | tr -d '\r' || true

section "Default HOME handler"
adb shell cmd role get-role-holders --user 0 android.app.role.HOME 2>/dev/null | tr -d '\r' || true
adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME 2>/dev/null | tail -3 | tr -d '\r' || true

section "Supported orientations and display configurations"
adb shell dumpsys window displays 2>/dev/null | grep -E "init=|cur=|app=|rot=|displayId" | head -12 | tr -d '\r' || true
adb shell dumpsys activity activities 2>/dev/null | grep -E "mGlobalConfiguration|mOverrideConfiguration" | head -6 | tr -d '\r' || true

section "Low-RAM / memory pressure signals"
echo "ro.config.low_ram=$(prop ro.config.low_ram)"
echo "ro.lmk.low=$(prop ro.lmk.low)"
echo "ro.lmk.medium=$(prop ro.lmk.medium)"
echo "ro.lmk.critical=$(prop ro.lmk.critical)"
