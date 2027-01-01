#!/usr/bin/env python3
"""Tiny UI Automator helper used by emulator verification screenshots.

Usage: ui_tap.py <content-description substring> [--exact] [--long]
Exits non-zero when no matching node is found on screen.
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET


def adb(*args):
    return subprocess.run(["adb", *args], capture_output=True, text=True)


def main():
    if len(sys.argv) < 2:
        print("usage: ui_tap.py <text> [--exact] [--long]", file=sys.stderr)
        return 2
    wanted = sys.argv[1]
    exact = "--exact" in sys.argv
    long_press = "--long" in sys.argv
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    time.sleep(0.4)
    dump = adb("shell", "cat", "/sdcard/ui.xml").stdout
    start = dump.find("<")
    end = dump.rfind(">")
    if start < 0 or end <= start:
        print("No UI hierarchy returned", file=sys.stderr)
        return 3
    try:
        root = ET.fromstring(dump[start:end + 1])
    except ET.ParseError as exc:
        print(f"UI hierarchy parse error: {exc}", file=sys.stderr)
        return 3
    matches = []
    for node in root.iter("node"):
        desc = node.attrib.get("content-desc", "")
        if not desc:
            continue
        ok = desc == wanted if exact else wanted in desc
        if not ok:
            continue
        bounds = node.attrib.get("bounds", "")
        match = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
        if not match:
            continue
        left, top, right, bottom = map(int, match.groups())
        if right <= left or bottom <= top:
            continue
        clickable = node.attrib.get("clickable") == "true"
        matches.append((not clickable, 0 if desc == wanted else 1, left, top, right, bottom, desc))
    if not matches:
        print(f"No node matched '{wanted}'", file=sys.stderr)
        return 1
    matches.sort()
    _, _, left, top, right, bottom, desc = matches[0]
    x = (left + right) // 2
    y = (top + bottom) // 2
    if long_press:
        adb("shell", "input", "swipe", str(x), str(y), str(x), str(y), "1100")
    else:
        adb("shell", "input", "tap", str(x), str(y))
    print(f"Tapped '{desc}' at {x},{y}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
