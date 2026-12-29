#!/usr/bin/env bash
# يشغّل الـ APK المنشور على محاكي حقيقي ويجرّب إضافة مصروف وحفظه بعد إعادة التشغيل.
set -uo pipefail

PKG=com.moaz.masareefy
OUT=device-shots
APK=masareefy-release.apk
mkdir -p "$OUT"

echo "== waiting for device"
adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0

echo "== apk sha256"
sha256sum "$APK" | tee "$OUT/apk-sha256.txt"

echo "== install published release apk"
adb install -r -g "$APK" || { echo "INSTALL FAILED"; exit 1; }
adb shell pm clear "$PKG"
adb shell dumpsys package "$PKG" | grep -E "versionName|versionCode|firstInstallTime" | head -5

adb logcat -c
shot() { adb exec-out screencap -p > "$OUT/$1.png"; echo "shot $1"; }

echo "== launch"
adb shell am start -W -n "$PKG/.MainActivity" || { echo "LAUNCH FAILED"; exit 1; }
sleep 4
shot 01-home-empty

echo "== add expense"
python3 scripts/tap.py "أضف مصروف" || { echo "TAP ADD FAILED"; exit 1; }
sleep 2
python3 scripts/tap.py "@edit" || { echo "TAP AMOUNT FAILED"; exit 1; }
sleep 1
adb shell input text "45.5"
sleep 1
shot 02-sheet-filled
# زرار Done بيقفل الكيبورد من غير ما يقفل الشيت
adb shell input keyevent 66
sleep 1
if ! python3 scripts/tap.py "حفظ"; then
  echo "retry after scroll"
  adb shell input swipe 540 1600 540 900 300
  sleep 1
  python3 scripts/tap.py "حفظ" || {
    adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
    adb pull /sdcard/ui.xml "$OUT/ui-fail.xml" || true
    echo "TAP SAVE FAILED"
    exit 1
  }
fi
sleep 3
shot 03-home-with-expense

echo "== month breakdown"
python3 scripts/tap.py "الشهر" || { echo "TAP MONTH FAILED"; exit 1; }
sleep 2
shot 04-month
python3 scripts/tap.py "الرئيسية" || true
sleep 1

echo "== restart and check persistence"
adb shell am force-stop "$PKG"
sleep 1
adb shell am start -W -n "$PKG/.MainActivity"
sleep 4
shot 05-home-after-restart

echo "== logcat scan"
adb logcat -d > "$OUT/logcat.txt"
if grep -E "FATAL EXCEPTION|AndroidRuntime: Process: $PKG|ANR in $PKG" "$OUT/logcat.txt"; then
  echo "CRASH FOUND"
  grep -A 20 "FATAL EXCEPTION" "$OUT/logcat.txt" | head -60
  exit 1
fi
echo "logcat clean for $PKG"
grep -iE "crash|exception" "$OUT/logcat.txt" | grep -i "$PKG" | head -10 || true
ls -l "$OUT"
