"""Publish the existing verified APK, never build or re-sign a replacement."""
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import xml.etree.ElementTree as ET
import zipfile

ROOT = Path(__file__).resolve().parents[1]
os.chdir(ROOT)
CFG = json.loads(Path('docs/harsh/release-v1.10.0.json').read_text())
ANDROID_PATHS = ['app', 'native-runtime', 'gradle', 'gradlew', 'gradlew.bat', 'build.gradle.kts', 'settings.gradle.kts', 'gradle.properties']


def gh_run(run_id):
    return json.loads(subprocess.check_output(['gh', 'run', 'view', str(run_id), '--json', 'headSha,conclusion,jobs'], text=True))


def verify_source():
    build = gh_run(CFG['build_run_id'])
    assert build['headSha'] == CFG['apk_source_revision']
    jobs = {j['name']: j['conclusion'] for j in build['jobs']}
    assert jobs['native'] == 'success' and jobs['engine-free'] == 'success', jobs
    ui = gh_run(CFG['ui_run_id'])
    assert ui['conclusion'] == 'success'
    assert ui['headSha'] == CFG['capture_revision']
    assert any(j['name'] == 'actual-android' and j['conclusion'] == 'success' for j in ui['jobs'])
    for sha in [CFG['apk_source_revision'], CFG['capture_revision']]:
        subprocess.run(['git', 'diff', '--exit-code', sha, 'HEAD', '--', *ANDROID_PATHS], check=True)
    print('Both tested build jobs and actual Android run passed; Android sources identical.')


def reports_ok(directory):
    paths = list(directory.rglob('TEST-*.xml'))
    assert paths, directory
    totals = {k: 0 for k in ['tests', 'failures', 'errors', 'skipped']}
    for path in paths:
        node = ET.parse(path).getroot()
        for key in totals:
            totals[key] += int(node.get(key, 0))
    assert totals == dict(tests=218, failures=0, errors=0, skipped=0), totals
    lint = list(directory.rglob('lint-results-debug.xml'))
    assert lint
    assert not any(n.get('severity') in ['Error', 'Fatal'] for n in ET.parse(lint[0]).getroot().findall('issue'))
    print(directory.name, totals, 'lint zero errors')


def zip_tree(source, destination, prefix=''):
    with zipfile.ZipFile(destination, 'w', zipfile.ZIP_DEFLATED) as z:
        for path in sorted(source.rglob('*')):
            if path.is_file():
                z.write(path, prefix + path.relative_to(source).as_posix())


def package():
    out = Path('packaged')
    out.mkdir(exist_ok=True)
    apks = list(Path('release-input/native').rglob('*.apk'))
    assert len(apks) == 1, apks
    apk = apks[0]
    assert apk.stat().st_size == CFG['apk_bytes']
    assert hashlib.sha256(apk.read_bytes()).hexdigest() == CFG['apk_sha256']
    with zipfile.ZipFile(apk) as z:
        assert 'assets/spotify-runtime/engine.jar' in z.namelist()
        assert 'lib/arm64-v8a/liborbit-jni-spotify.so' in z.namelist()
    dest = out / 'HARSH-MUSIC-v1.10.0-debug.apk'
    shutil.copy2(apk, dest)
    (out / (dest.name + '.sha256')).write_text(CFG['apk_sha256'] + '  ' + dest.name + '\n')
    ui = Path('release-input/ui')
    evidence = {p.relative_to(ui).as_posix(): p.read_bytes() for p in ui.rglob('*') if p.is_file()}
    committed = Path('docs/harsh/screenshots')
    assert evidence == {p.relative_to(committed).as_posix(): p.read_bytes() for p in committed.rglob('*') if p.is_file()}
    assert len(evidence) == 45
    smoke = json.loads((ui / 'smoke-results.json').read_text())
    assert 'failure' not in smoke and smoke['capture_revision'] == CFG['capture_revision']
    for key in ['recents_swipe_stops_audio_service_and_active_notification', 'saved_recent_history_restored_offline', 'all_four_themes_restore_after_force_stop', 'four_launcher_icons_resolve_and_persist_after_restart']:
        assert smoke[key] is True, key
    reports_ok(Path('release-input/native-reports'))
    reports_ok(Path('release-input/engine-reports'))
    zip_tree(ui, out / 'HARSH-MUSIC-v1.10.0-real-ui.zip')
    with zipfile.ZipFile(out / 'HARSH-MUSIC-v1.10.0-test-and-lint-reports.zip', 'w', zipfile.ZIP_DEFLATED) as z:
        for name in ['native-reports', 'engine-reports']:
            for p in sorted((Path('release-input') / name).rglob('*')):
                if p.is_file():
                    z.write(p, name + '/' + p.relative_to(Path('release-input') / name).as_posix())
    subprocess.run(['git', 'archive', '--format=zip', '--prefix=HARSH-MUSIC-v1.10.0/', '-o', str(out / 'HARSH-MUSIC-v1.10.0-complete-source.zip'), 'HEAD'], check=True)
    shutil.copy2('VERIFICATION.md', out / 'HARSH-MUSIC-v1.10.0-VERIFICATION.md')
    shutil.copy2('docs/harsh/verification-v1.10.0.json', out / 'verification-v1.10.0.json')
    print('Exact APK hash retained:', CFG['apk_sha256'])


if __name__ == '__main__':
    {'verify-source': verify_source, 'package': package}[sys.argv[1]]()
