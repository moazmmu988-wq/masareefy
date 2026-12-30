#!/usr/bin/env bash
# يشغّل الـ APK المنشور على محاكي حقيقي: يضيف مصروف، يتأكد إنه ظهر،
# يشوف تقسيم الشهر، يقفل التطبيق ويفتحه تاني ويتأكد إن المصروف لسه موجود.
set -uo pipefail

PKG=com.moaz.masareefy
OUT=device-shots
APK=masareefy-release.apk
mkdir -p "$OUT"

dump() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true; adb shell cat /sdcard/ui.xml 2>/dev/null; }
has() { dump | grep -q "$1"; }
shot() { adb exec-out screencap -p > "$OUT/$1.png"; echo "shot $1"; }

fail() {
  echo "FAILED: $1"
  dump > "$OUT/ui-fail.xml" || true
  adb logcat -d > "$OUT/logcat.txt" || true
  exit 1
}

hide_ime() {
  for i in 1 2 3 4 5; do
    if adb shell dumpsys input_method | grep -q "mInputShown=true"; then
      adb shell input keyevent 111
      sleep 1
    else
      echo "keyboard hidden"
      return 0
    fi
  done
  echo "keyboard still shown"
  return 1
}

echo "== waiting for device"
adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0

echo "== apk sha256"
sha256sum "$APK" | tee "$OUT/apk-sha256.txt"

echo "== install the published release apk"
adb install -r "$APK" || fail "install"
adb shell pm clear "$PKG"
adb shell dumpsys package "$PKG" | grep -E "versionName|versionCode" | head -3

wait_for() {  # نص، مدة بالثواني
  local text="$1" limit="${2:-60}" waited=0
  while [ "$waited" -lt "$limit" ]; do
    if has "$text"; then return 0; fi
    sleep 2
    waited=$((waited + 2))
  done
  return 1
}

adb logcat -c
echo "== launch"
adb shell am start -W -n "$PKG/.MainActivity" || fail "launch"
sleep 6
shot 01-home-empty
if ! wait_for "أضف مصروف" 60; then
  shot 01b-launch-stuck
  adb shell input keyevent 4
  sleep 2
  wait_for "أضف مصروف" 30 || fail "home not ready"
fi

echo "== add expense"
python3 scripts/tap.py "أضف مصروف" || fail "tap add"
sleep 2
wait_for "مصروف جديد" 20 || fail "sheet not open"
set_amount() {
  python3 scripts/tap.py "@edit" >/dev/null || fail "tap amount field"
  sleep 1
  adb shell input keyevent 123
  for i in 1 2 3 4 5 6 7 8 9 10; do adb shell input keyevent 67; done
  adb shell input text "$1"
  sleep 1
}

# أربع قيم للتأكد إن العرض مظبوط: 45.5 و 7 و 1000.25 و 0.75
set_amount "45.5";    shot 02a-amount-45-5
set_amount "7";       shot 02b-amount-7
set_amount "1000.25"; shot 02c-amount-1000-25
set_amount "0.75";    shot 02d-amount-0-75
set_amount "45.5"
shot 02-sheet-filled

# الكيبورد بيفضل مفتوح: أي BACK أو ESC بيقفل الشيت نفسه،
# فبنعمل تمرير جوه الشيت لحد ما زرار الحفظ يبان ويتلمس.
# الأول نجرب زرار Done بتاع الكيبورد نفسه: بيقفل الكيبورد من غير ما يقفل الشيت
python3 scripts/tap.py "@ime_done" || echo "no ime done key"
sleep 2
shot 02e-after-ime-done

saved=0
for attempt in 1 2 3 4 5; do
  if has "حفظ"; then
    python3 scripts/tap.py "حفظ" >/dev/null 2>&1 || true
    sleep 2
    if ! has "مصروف جديد"; then saved=1; break; fi
  fi
  echo "scroll to save ($attempt)"
  adb shell input swipe 540 1500 540 900 250
  sleep 1
done
[ "$saved" = "1" ] || fail "save"
sleep 2
shot 03-home-with-expense
has "45.5" || fail "expense not in list"

echo "== month breakdown"
python3 scripts/tap.py "الشهر" || fail "tap month tab"
sleep 2
shot 04-month
has "إجمالي الشهر" || fail "month screen"
python3 scripts/tap.py "الرئيسية" || true
sleep 1

echo "== restart and check persistence"
adb shell am force-stop "$PKG"
sleep 1
adb shell am start -W -n "$PKG/.MainActivity" || fail "relaunch"
sleep 4
shot 05-home-after-restart
has "45.5" || fail "expense lost after restart"

echo "== logcat scan"
adb logcat -d > "$OUT/logcat.txt"
if grep -E "FATAL EXCEPTION|ANR in $PKG" "$OUT/logcat.txt"; then
  grep -A 25 "FATAL EXCEPTION" "$OUT/logcat.txt" | head -60
  fail "crash in logcat"
fi
echo "logcat clean for $PKG"
ls -l "$OUT"
echo "ALL DEVICE CHECKS PASSED"
