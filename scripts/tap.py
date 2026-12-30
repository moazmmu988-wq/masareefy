"""يدوّر على عنصر في شجرة uiautomator ويلمسه. استخدم @edit لأول خانة كتابة."""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET


def dump():
    for _ in range(6):
        subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"],
                       check=False, capture_output=True)
        out = subprocess.run(["adb", "shell", "cat", "/sdcard/ui.xml"],
                             check=False, capture_output=True, text=True).stdout
        if "<hierarchy" in out:
            try:
                return ET.fromstring(out)
            except ET.ParseError:
                pass
        time.sleep(1)
    raise SystemExit("uiautomator dump فشل")


def center(bounds):
    nums = [int(n) for n in re.findall(r"-?\d+", bounds or "")]
    if len(nums) != 4:
        return None
    return (nums[0] + nums[2]) // 2, (nums[1] + nums[3]) // 2


def find(root, target):
    nodes = list(root.iter("node"))
    if target == "@ime_done":
        for n in nodes:
            rid = n.get("resource-id") or ""
            desc = (n.get("content-desc") or "").lower()
            cls = n.get("class") or ""
            if "inputmethod" in rid and ("enter" in rid or "action" in rid or "done" in rid):
                return center(n.get("bounds"))
            if desc in ("done", "تم", "enter", "إدخال") and "inputmethod" in rid:
                return center(n.get("bounds"))
        for n in nodes:
            rid = n.get("resource-id") or ""
            if "inputmethod" in rid and "enter" in rid:
                return center(n.get("bounds"))
        return None
    if target == "@edit":
        for n in nodes:
            if "EditText" in (n.get("class") or ""):
                return center(n.get("bounds"))
        return None
    for n in nodes:
        if (n.get("text") or "") == target or (n.get("content-desc") or "") == target:
            return center(n.get("bounds"))
    for n in nodes:
        if target in (n.get("text") or "") or target in (n.get("content-desc") or ""):
            return center(n.get("bounds"))
    return None


def main():
    target = sys.argv[1]
    for attempt in range(10):
        point = find(dump(), target)
        if point:
            print("tap", target, point)
            subprocess.run(["adb", "shell", "input", "tap", str(point[0]), str(point[1])], check=False)
            return
        time.sleep(2)
    raise SystemExit("مش لاقي العنصر: " + target)


main()
