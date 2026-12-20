"""Run against the sample build on a fresh English-language test emulator only."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET


def adb(*args):
    return subprocess.check_output(["adb", *args], text=True, timeout=30)


def start():
    adb("shell", "am", "start", "-W", "-n", "app.kadr/.MainActivity")


def target(label, *, tap=True):
    deadline = time.monotonic() + 40
    labels = set()
    while time.monotonic() < deadline:
        time.sleep(1)
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/kadr.xml")
            root = ET.fromstring(adb("exec-out", "cat", "/sdcard/kadr.xml"))
        except (ET.ParseError, subprocess.CalledProcessError):
            continue
        for node in root.iter("node"):
            for attr in ("text", "content-desc"):
                text = node.get(attr, "")
                labels.add(text)
                if label not in text:
                    continue
                left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
                if tap:
                    adb("shell", "input", "tap", str((left + right) // 2), str((top + bottom) // 2))
                print("OK", label, flush=True)
                return
    raise AssertionError(f"Missing {label!r}, saw {sorted(labels)}")


start()
target("Popular", tap=False)
target("RU")
target("Популярное", tap=False)
target("Интерстеллар")
target("В избранное")
target("Убрать из избранного", tap=False)
adb("shell", "am", "force-stop", "app.kadr")
adb("shell", "svc", "wifi", "disable")
adb("shell", "svc", "data", "disable")
try:
    start()
    target("Favorites")
    target("Интерстеллар")
    target("Remove from favorites")
    target("Add to favorites", tap=False)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    target("Your favorites will appear here", tap=False)
finally:
    adb("shell", "svc", "wifi", "enable")
    adb("shell", "svc", "data", "enable")
