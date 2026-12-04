"""Capture the real, unmodified Compose UI; never draw replacement screen content."""
import pathlib
import re
import subprocess
import time
import xml.etree.ElementTree as ET

OUT = pathlib.Path('docs/harsh/screenshots')
OUT.mkdir(parents=True, exist_ok=True)
PKG = 'fr.spotifeur'


def adb(*args):
    return subprocess.check_output(['adb', *args], timeout=45)


def shot(name):
    # Emulator console captures the actual framebuffer without adding guest-side UI work.
    path = (OUT / (name + '.png')).resolve()
    adb('emu', 'screenrecord', 'screenshot', str(path))
    assert path.is_file() and path.stat().st_size > 1000
    print('Captured', path.name, flush=True)


def start():
    adb('shell', 'am', 'force-stop', PKG)
    return adb('shell', 'am', 'start', '-W', '-n', PKG + '/.MainActivity')


def nodes():
    adb('shell', 'uiautomator', 'dump', '/sdcard/harsh-window.xml')
    xml = adb('exec-out', 'cat', '/sdcard/harsh-window.xml')
    return list(ET.fromstring(xml).iter('node'))


def click_text(part, scroll=False):
    for attempt in range(9 if scroll else 5):
        for n in nodes():
            label = (n.get('text', '') + ' ' + n.get('content-desc', '')).lower()
            if part.lower() in label:
                bounds = list(map(int, re.findall(r'\d+', n.get('bounds', ''))))
                if len(bounds) == 4 and bounds[2] > bounds[0] and bounds[3] > bounds[1]:
                    adb('shell', 'input', 'tap', str((bounds[0] + bounds[2]) // 2), str((bounds[1] + bounds[3]) // 2))
                    time.sleep(1)
                    return True
        if scroll:
            adb('shell', 'input', 'swipe', '240', '790', '240', '300', '350')
        time.sleep(.5)
    return False


adb('shell', 'wm', 'size', '480x960')
adb('shell', 'wm', 'density', '240')
adb('shell', 'settings', 'put', 'system', 'screen_off_timeout', '2147483647')
adb('shell', 'input', 'keyevent', '82')
adb('install', '-r', '-g', 'screenshot-apk/app-debug.apk')
# Warm class loading/Compose before timing the actual 2.5-second welcome captures.
start()
time.sleep(10)
shot('account')
start()
time.sleep(.8)
shot('welcome-english')
time.sleep(4)
start()
time.sleep(.2)
adb('shell', 'input', 'tap', '392', '102')
time.sleep(.6)
shot('welcome-hindi')
time.sleep(4)
if click_text('continue without'):
    time.sleep(3)
    shot('home')
    if click_text('settings'):
        shot('settings')
        if click_text('developer', scroll=True):
            time.sleep(1)
            shot('developer')
        else:
            print('Developer category not located; no fabricated developer screenshot.', flush=True)
    else:
        print('Settings not located; no fabricated settings screenshot.', flush=True)
else:
    print('Guest button not located; captured welcome/account only.', flush=True)
adb('logcat', '-d', '-t', '200')
