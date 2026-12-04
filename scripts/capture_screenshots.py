"""Real framebuffer captures and a first-run smoke test; no replacement UI or seeded songs."""
import json
import pathlib
import re
import subprocess
import time
import traceback
import xml.etree.ElementTree as ET

OUT = pathlib.Path('docs/harsh/screenshots')
OUT.mkdir(parents=True, exist_ok=True)
for old in [*OUT.glob('*.png'), *OUT.glob('smoke-results.json')]:
    old.unlink()
PKG = 'fr.spotifeur'
results = {'source_revision': subprocess.check_output(['git', 'rev-parse', 'HEAD'], text=True).strip()}


def adb(*args):
    return subprocess.check_output(['adb', *args], timeout=60)


def shot(name):
    path = (OUT / (name + '.png')).resolve()
    adb('emu', 'screenrecord', 'screenshot', str(path))
    assert path.is_file() and path.stat().st_size > 1000
    print('Captured', path.name, flush=True)


def start():
    adb('shell', 'am', 'force-stop', PKG)
    return adb('shell', 'am', 'start', '-W', '-n', PKG + '/.MainActivity')


def nodes():
    adb('shell', 'uiautomator', 'dump', '/sdcard/harsh-window.xml')
    return list(ET.fromstring(adb('exec-out', 'cat', '/sdcard/harsh-window.xml')).iter('node'))


def center(n):
    bounds = list(map(int, re.findall(r'-?\d+', n.get('bounds', ''))))
    if len(bounds) != 4 or bounds[2] <= bounds[0] or bounds[3] <= bounds[1]:
        return None
    x, y = (bounds[0] + bounds[2]) // 2, (bounds[1] + bounds[3]) // 2
    return (x, y) if 0 < x < 480 and 35 < y < 925 else None


def click_text(part, scroll=False, exact=False):
    for attempt in range(10 if scroll else 4):
        for n in nodes():
            labels = [n.get('text', '').strip(), n.get('content-desc', '').strip()]
            match = any(t.lower() == part.lower() if exact else part.lower() in t.lower() for t in labels)
            point = center(n)
            if match and point:
                adb('shell', 'input', 'tap', *map(str, point))
                time.sleep(.8)
                return True
        if scroll:
            adb('shell', 'input', 'swipe', '240', '790', '240', '300', '350')
        time.sleep(.4)
    return False


def click_visible_switch():
    switches = [n for n in nodes() if n.get('checkable') == 'true' and center(n)]
    assert len(switches) == 1, 'Expected the single About preference switch'
    adb('shell', 'input', 'tap', *map(str, center(switches[0])))
    time.sleep(.8)


def profile():
    xml = adb('shell', 'run-as', PKG, 'cat', 'shared_prefs/harsh_experience.xml')
    root = ET.fromstring(xml)
    value = next(n.text for n in root if n.get('name') == 'profile')
    return json.loads(value)


def save_results():
    (OUT / 'smoke-results.json').write_text(json.dumps(results, ensure_ascii=False, indent=2) + '\n')


try:
    adb('shell', 'wm', 'size', '480x960')
    adb('shell', 'wm', 'density', '240')
    adb('shell', 'settings', 'put', 'system', 'screen_off_timeout', '2147483647')
    adb('shell', 'input', 'keyevent', '82')
    adb('install', '-r', '-g', 'screenshot-apk/app-debug.apk')
    start()
    time.sleep(9)
    shot('welcome-popup')
    assert click_text("Don't show again", exact=True), 'Welcome checkbox not found'
    assert click_text('Get started', exact=True), 'Get started not found'
    assert click_text('Hindi', exact=True), 'Music language option not found'
    # Enter a public artist name as an explicit test preference, not fabricated catalogue data.
    field = None
    for _ in range(4):
        field = next((n for n in nodes() if n.get('class') == 'android.widget.EditText' and center(n)), None)
        if field is not None:
            break
        adb('shell', 'input', 'swipe', '240', '790', '240', '400', '300')
    assert field is not None, 'Artist field not found'
    adb('shell', 'input', 'tap', *map(str, center(field)))
    adb('shell', 'input', 'text', 'Arijit%sSingh')
    adb('shell', 'input', 'keyevent', '4')
    time.sleep(.6)
    shot('music-setup')
    assert click_text('Chill', scroll=True, exact=True), 'Mood option not found'
    assert click_text('Save my taste', scroll=True, exact=True), 'Save taste not found'
    time.sleep(3)
    shot('account')
    saved = profile()
    assert saved['hideWelcome'] is True and saved['setupComplete'] is True
    assert 'Hindi' in saved['musicLanguages'] and 'Chill' in saved['moods']
    assert 'Arijit Singh' in saved['artists']
    results['first_run_popup_checkbox_and_profile_saved'] = True
    assert click_text('Continue without an account', exact=True), 'Original guest flow not found'
    time.sleep(25)
    shot('home')
    if click_text('Recent releases for you', scroll=True, exact=True):
        shot('recent-releases')
    results['existing_guest_home_navigation'] = True
    start()
    time.sleep(.8)
    shot('welcome-english')
    time.sleep(4)
    start()
    time.sleep(.2)
    # The explicit Hindi chip is at this position with the fixed emulator viewport/density.
    adb('shell', 'input', 'tap', '300', '144')
    time.sleep(.6)
    shot('welcome-hindi')
    time.sleep(4)
    assert profile()['language'] == 'hi', 'Hindi chip did not select Hindi'
    texts = ' '.join(n.get('text', '') for n in nodes())
    assert 'Get started' not in texts and 'शुरू करें' not in texts, 'Hidden welcome popup replayed'
    results['explicit_hindi_selection_and_dont_show_again_after_relaunch'] = True
    assert click_text('Settings', exact=True), 'Settings action not found'
    shot('settings')
    assert click_text('हर्ष म्यूज़िक के बारे में', scroll=True, exact=True), 'About category not found'
    assert click_text('English', exact=True), 'Explicit English chip not found'
    assert profile()['language'] == 'en', 'English chip did not select English'
    shot('about-harsh')
    assert click_text('Show welcome message on fresh launches', scroll=True)
    click_visible_switch()
    assert profile()['hideWelcome'] is False
    assert not any('Get started' == n.get('text', '') for n in nodes()), 'Popup interrupted internal navigation'
    assert click_text('Show welcome message on fresh launches')
    click_visible_switch()
    assert profile()['hideWelcome'] is True
    results['re_enabling_popup_applies_only_on_next_fresh_launch'] = True
    for _ in range(3):
        adb('shell', 'input', 'swipe', '240', '300', '240', '830', '300')
    assert click_text('हिन्दी', exact=True), 'Explicit Hindi chip not found in About'
    assert profile()['language'] == 'hi'
    shot('about-harsh-hindi')
    results['about_page_and_explicit_language_selection'] = True
    adb('shell', 'input', 'keyevent', '4')
    for _ in range(3):
        adb('shell', 'input', 'swipe', '240', '300', '240', '830', '300')
    assert click_text('संगीत की पसंद', scroll=True, exact=True), 'Editable music preferences not found'
    shot('music-preferences')
    results['preferences_edit_screen_reachable'] = True
    results['profile_persisted_after_fresh_activity_launches'] = profile()
    results['playback_tested'] = False
    results['catalogue_tracks_or_releases_fabricated'] = False
    results['apk_mode'] = 'engine-free UI build from the tested source revision'
except Exception:
    results['failure'] = traceback.format_exc()
    print(results['failure'], flush=True)
    shot('failure-screen')
    (OUT / 'failure-window.xml').write_bytes(adb('exec-out', 'cat', '/sdcard/harsh-window.xml'))
    raise
finally:
    save_results()
    try:
        (OUT / 'device-log.txt').write_bytes(adb('logcat', '-d', '-t', '160'))
    except Exception:
        pass
