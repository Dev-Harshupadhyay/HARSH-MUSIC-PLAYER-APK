"""Real installed app smoke checks. Synthetic LOCAL audio is explicitly labelled QA audio, not catalogue music."""
import json, pathlib, re, subprocess, time, traceback, xml.etree.ElementTree as ET, struct, zlib
OUT=pathlib.Path('docs/harsh/screenshots'); OUT.mkdir(parents=True,exist_ok=True)
for p in OUT.iterdir():
    if p.is_file(): p.unlink()
PKG='fr.spotifeur'
results={'capture_revision':subprocess.check_output(['git','rev-parse','HEAD'],text=True).strip(), 'apk_mode':'engine-free UI and real local-playback verification; not native Spotify validation'}
def adb(*args): return subprocess.check_output(['adb',*map(str,args)],timeout=60)
def png_pixel(path, x, y):
    data=path.read_bytes(); pos=8; packed=b''
    while pos<len(data):
        count=struct.unpack('>I',data[pos:pos+4])[0];kind=data[pos+4:pos+8];chunk=data[pos+8:pos+8+count];pos+=12+count
        if kind==b'IHDR':width,height,depth,ctype,*_=struct.unpack('>IIBBBBB',chunk)
        elif kind==b'IDAT':packed+=chunk
    x=int(x*width/480);y=int(y*height/960)
    assert depth==8 and ctype in (2,6)
    channels=3 if ctype==2 else 4;stride=width*channels;raw=zlib.decompress(packed);previous=bytearray(stride)
    for row_index in range(y+1):
        offset=row_index*(stride+1);kind=raw[offset];row=bytearray(raw[offset+1:offset+1+stride])
        for j in range(stride):
            a=row[j-channels] if j>=channels else 0;b=previous[j];c=previous[j-channels] if j>=channels else 0
            if kind==1:predict=a
            elif kind==2:predict=b
            elif kind==3:predict=(a+b)//2
            elif kind==4:
                v=a+b-c;pa,pb,pc=abs(v-a),abs(v-b),abs(v-c);predict=a if pa<=pb and pa<=pc else (b if pb<=pc else c)
            else:predict=0
            row[j]=(row[j]+predict)&255
        previous=row
    return list(previous[x*channels:x*channels+3])
def shot(name):
    p=(OUT/(name+'.png')).resolve(); p.write_bytes(adb('exec-out','screencap','-p')); assert p.stat().st_size>1000; print('Captured',name,flush=True)
    expected={'home-anime-dark':[5,2,12],'home-green-dark':[0,8,4],'home-anime-light':[252,248,255]}.get(name)
    if expected:
        actual=png_pixel(p,2,480);results.setdefault('rendered_palette_rgb',{})[name]=actual
        assert max(abs(a-b) for a,b in zip(actual,expected))<=16, f'{name} rendered {actual}, expected {expected}'
    return p
def artwork_pixels(path, second=None):
    command=['ffmpeg','-loglevel','error']
    if second is not None:command+=['-ss',str(second)]
    command+=['-i',str(path),'-vf','scale=480:960,crop=240:240:120:160','-frames:v','1','-f','rawvideo','-pix_fmt','rgb24','-']
    return subprocess.check_output(command)
def artwork_delta(a,b):
    assert len(a)==len(b) and len(a)>1000
    return sum(abs(x-y) for x,y in zip(a,b))/len(a)
def startup_shot(appearance):
    # am start -W may return while the OS starting window still covers Compose.
    # Retain an unmodified actual framebuffer only after the central logo has drawn.
    time.sleep(.60)
    for attempt in range(3):
        p=shot('startup-'+appearance.replace('_','-'))
        data=artwork_pixels(p)
        span=max(data)-min(data)
        bright=sum(max(data[i:i+3])>100 for i in range(0,len(data),3))
        dark=sum(min(data[i:i+3])<70 for i in range(0,len(data),3))
        if span>100 and bright>800 and dark>800:
            results.setdefault('startup_logo_frame_checks',{})[appearance]={'rgb_span':span,'bright_pixels':bright,'dark_pixels':dark}
            return
        time.sleep(.20)
    raise AssertionError('Startup capture is a blank/system starting window, not the HARSH MUSIC logo')
def actual_greeting():
    hour=int(adb('shell','date','+%H').decode().strip())
    return 'Good Morning' if 5<=hour<=11 else 'Good Afternoon' if 12<=hour<=16 else 'Good Evening' if 17<=hour<=20 else 'Good Night'
def assert_local_greeting():
    expected=actual_greeting()
    assert any(expected in n.get('text','') for n in nodes()), f'Expected real local greeting: {expected}'
    results.setdefault('local_time_greetings_observed',[]).append(expected)
def effective_position():
    session=adb('shell','dumpsys','media_session').decode(errors='replace')
    m=re.search(r'PlaybackState \{state=(\d+), position=(\d+), buffered position=\d+, speed=([\d.]+), updated=(\d+)',session)
    assert m, 'No actual Android playback state'
    state,position,speed,updated=int(m[1]),int(m[2]),float(m[3]),int(m[4])
    now=float(adb('shell','cat','/proc/uptime').split()[0])*1000
    return position+(max(0,now-updated)*speed if state==3 else 0)
def start():
    adb('shell','am','force-stop',PKG);adb('shell','am','start','-W','-n',PKG+'/.MainActivity')
def nodes():
    adb('shell','uiautomator','dump','/sdcard/harsh-window.xml')
    return list(ET.fromstring(adb('exec-out','cat','/sdcard/harsh-window.xml')).iter('node'))
def center(n):
    b=list(map(int,re.findall(r'-?\d+',n.get('bounds',''))))
    if len(b)!=4 or b[2]<=b[0] or b[3]<=b[1]:return None
    x,y=(b[0]+b[2])//2,(b[1]+b[3])//2
    return (x,y) if 0<x<480 and 35<y<925 else None
def click(text,scroll=False,exact=True):
    for _ in range(20 if scroll else 3):
        for n in nodes():
            labels=[n.get('text','').strip(),n.get('content-desc','').strip()]
            if any((s.lower()==text.lower() if exact else text.lower() in s.lower()) for s in labels) and center(n):
                adb('shell','input','tap',*center(n));time.sleep(.9);return True
        if scroll:adb('shell','input','swipe',240,790,240,320,300)
        time.sleep(.3)
    return False
def assert_waveform_visible():
    found=[n for n in nodes() if n.get('content-desc')=='Playback-state waveform']
    assert found, 'Playback-state waveform not exposed on actual player'
    bounds=list(map(int,re.findall(r'-?\d+',found[0].get('bounds',''))))
    assert len(bounds)==4 and bounds[3]-bounds[1]>=24 and 0<=bounds[1]<bounds[3]<=960, f'Waveform clipped: {bounds}'
    results.setdefault('waveform_visible_bounds',[]).append(bounds)
def profile():
    root=ET.fromstring(adb('shell','run-as',PKG,'cat','shared_prefs/harsh_experience.xml'))
    return json.loads(next(n.text for n in root if n.get('name')=='profile'))
def top():
    for _ in range(5):adb('shell','input','swipe',240,300,240,820,250)
def back():adb('shell','input','keyevent',4);time.sleep(.7)
def local_audio():
    # Two distinct embedded covers, generated test tones. These are never packaged into production APK.
    for i,color in [('B','teal'),('A','purple')]:
        art=f'/tmp/harsh-{i}.png'; audio=f'/tmp/harsh-{i}.mp3'
        subprocess.run(['ffmpeg','-loglevel','error','-y','-f','lavfi','-i',f'color=c={color}:s=512x512','-vf','drawbox=x=30:y=70:w=180:h=300:color=white@0.7:t=fill','-frames:v','1',art],check=True)
        subprocess.run(['ffmpeg','-loglevel','error','-y','-f','lavfi','-i',f'sine=frequency={440 if i=="A" else 660}:duration=240','-i',art,'-map','0:a','-map','1:v','-c:a','libmp3lame','-c:v','png','-id3v2_version','3','-metadata',f'title=UI test tone {i}','-metadata',f'album=UI test album {i}','-metadata','artist=HARSH MUSIC local QA','-metadata:s:v','title=Album cover','-metadata:s:v','comment=Cover (front)',audio],check=True)
        adb('push',audio,f'/sdcard/Music/harsh-{i}.mp3')
        scan=adb('shell','content','call','--uri','content://media','--method','scan_file','--arg',f'/storage/emulated/0/Music/harsh-{i}.mp3')
        print('MediaStore synchronous scan',i,scan.decode(errors='replace'),flush=True)
        adb('shell','am','broadcast','-a','android.intent.action.MEDIA_SCANNER_SCAN_FILE','-d',f'file:///sdcard/Music/harsh-{i}.mp3');time.sleep(3)
    # Wait for the actual media database, not just asynchronous broadcast acknowledgement.
    for attempt in range(10):
        index=adb('shell','content','query','--uri','content://media/external/audio/media','--projection','_id:_display_name:title:album:is_music:is_pending').decode(errors='replace')
        (OUT/'local-media-index.txt').write_text(index)
        if 'UI test tone A' in index and 'UI test tone B' in index:break
        for i in ['A','B']:
            adb('shell','content','call','--uri','content://media','--method','scan_file','--arg',f'/storage/emulated/0/Music/harsh-{i}.mp3')
            adb('shell','am','broadcast','-a','android.intent.action.MEDIA_SCANNER_SCAN_FILE','-d',f'file:///sdcard/Music/harsh-{i}.mp3')
        time.sleep(2)
    (OUT/'local-files.txt').write_bytes(adb('shell','ls','-l','/sdcard/Music'))
try:
    adb('shell','wm','size','480x960');adb('shell','wm','density','240')
    adb('shell','settings','put','system','screen_off_timeout','2147483647');adb('shell','input','keyevent',82)
    adb('install','-r','-g','screenshot-apk/app-debug.apk');adb('shell','mkdir','-p','/sdcard/Music');local_audio()
    start();time.sleep(4);shot('first-use-green')
    assert not any("don't show" in n.get('text','').lower() for n in nodes())
    assert click('Get Started',scroll=True,exact=False)
    time.sleep(25);shot('home-green-dark');assert profile()['appearance']=='green_dark'
    results['fresh_install_defaults_green_without_dont_show_popup']=True
    for value,label in [('green_dark','Spotify UI'),('anime_light','Light Theme'),('anime_dark','Anime Dark'),('liquid_glass','Liquid Glass')]:
        assert click('Profile');assert click('Appearance',scroll=True)
        assert click(label,scroll=True,exact=False)
        assert profile()['appearance']==value
        shot('appearance-'+value.replace('_','-'));back();assert click('Home')
        start();startup_shot(value);time.sleep(2)
        assert profile()['appearance']==value
        labels=' '.join(n.get('text','') for n in nodes()).lower()
        assert "don't show" not in labels and 'get started' not in labels
        shot('home-'+value.replace('_','-'));assert_local_greeting()
    results['all_four_themes_restore_after_force_stop']=True
    results['no_repeated_onboarding_or_dont_show_checkbox']=True
    assert click('Profile');assert click('Appearance',scroll=True)
    for icon_key,icon_label in [('original','Harsh Green'),('anime_purple','Anime Purple'),('liquid_glass','Glass Note'),('aurora','Aurora Wave')]:
        top()
        assert click(icon_label,scroll=True), f'App icon option missing: {icon_label}'
        assert profile()['appIcon']==icon_key
        resolved=adb('shell','cmd','package','resolve-activity','--brief','-a','android.intent.action.MAIN','-c','android.intent.category.LAUNCHER',PKG).decode()
        suffix={'original':'IconOriginal','anime_purple':'IconAnimePurple','liquid_glass':'IconLiquidGlass','aurora':'IconAurora'}[icon_key]
        assert suffix in resolved, f'Launcher component did not switch: {resolved}'
        results.setdefault('resolved_launcher_components',{})[icon_key]=resolved.strip()
        shot('app-icon-'+icon_key.replace('_','-'))
    top();assert click('Anime Dark',scroll=True,exact=False)
    start();time.sleep(2)
    assert profile()['appIcon']=='aurora'
    assert profile()['appearance']=='anime_dark'
    results['four_launcher_icons_resolve_and_persist_after_restart']=True
    # A real timezone change while foreground must refresh the native badge without relaunching.
    original_zone=adb('shell','getprop','persist.sys.timezone').decode().strip() or 'Etc/UTC'
    zone_result=adb('shell','cmd','alarm','set-timezone','Pacific/Honolulu').decode(errors='replace')
    time.sleep(1)
    if adb('shell','getprop','persist.sys.timezone').decode().strip()=='Pacific/Honolulu':
        assert_local_greeting();shot('home-timezone-refreshed')
        adb('shell','cmd','alarm','set-timezone',original_zone);time.sleep(1);assert_local_greeting()
        results['foreground_timezone_broadcast_refreshed_greeting']=True
    else:
        results['foreground_timezone_broadcast_refreshed_greeting']='not verified; emulator rejected cmd alarm set-timezone: '+zone_result
    adb('shell','input','keyevent',3);time.sleep(.5)
    adb('shell','am','start','-W','-n',PKG+'/.MainActivity');time.sleep(.5);assert_local_greeting()
    results['foreground_resume_refreshed_greeting']=True
    assert click('Profile');assert click('Support Harsh',scroll=True)
    shot('support-top');assert click('Copy UPI ID',scroll=True)
    # The UPI caption is BELOW the QR. Do not swipe back toward the page title
    # after copying; that made this assertion depend on the previous scroll offset.
    for _ in range(5):
        if 'pmharsh@fam' in ' '.join(n.get('text','') for n in nodes()):break
        adb('shell','input','swipe',240,750,240,430,300);time.sleep(.3)
    assert 'pmharsh@fam' in ' '.join(n.get('text','') for n in nodes())
    time.sleep(1);shot('support-qr')
    results['support_qr_and_copy_button_reachable']=True
    back();assert click('Home');top()
    assert click('UI test tone A',scroll=True), 'Real MediaStore QA track not found on Home'
    time.sleep(2)
    shot('mini-player-playing')
    adb('shell','screenrecord','--time-limit','5','--bit-rate','1000000','/sdcard/harsh-mini-motion.mp4')
    adb('pull','/sdcard/harsh-mini-motion.mp4',str(OUT/'mini-player-motion.mp4'))
    matches=[n for n in nodes() if n.get('text')=='UI test tone A' and center(n)]
    assert matches,'Mini-player track metadata missing'
    adb('shell','input','tap',*max((center(n) for n in matches),key=lambda p:p[1]));time.sleep(2)
    assert_waveform_visible();p=shot('player-anime-dark-playing');backgroundA=png_pixel(p,2,700)
    sessions=adb('shell','dumpsys','media_session').decode(errors='replace');(OUT/'media-session-playing.txt').write_text(sessions)
    assert re.search(r'state=3\b',sessions), 'Android media session did not report actual playing state'
    assert any(n.get('content-desc')=='Song playback progress' for n in nodes()), 'Progress ring semantics missing'
    before=effective_position();time.sleep(1.5);after=effective_position()
    assert after-before>1000, f'Playback progress did not advance: {before}, {after}'
    results['actual_playback_progress_advanced_ms']=after-before
    adb('shell','screenrecord','--time-limit','6','--bit-rate','1500000','/sdcard/harsh-player-motion.mp4')
    adb('pull','/sdcard/harsh-player-motion.mp4',str(OUT/'player-motion.mp4'))
    video=OUT/'player-motion.mp4'
    moving=artwork_delta(artwork_pixels(video,.5),artwork_pixels(video,4.5))
    assert moving>.03, f'Artwork did not rotate during actual playback: {moving}'
    assert click('Pause');time.sleep(1);paused1=shot('player-anime-dark-paused')
    time.sleep(1.3);paused2=shot('player-paused-still')
    frozen=artwork_delta(artwork_pixels(paused1),artwork_pixels(paused2))
    assert frozen<.02, f'Artwork did not freeze after smooth pause: {frozen}'
    sessions=adb('shell','dumpsys','media_session').decode(errors='replace');(OUT/'media-session-paused.txt').write_text(sessions)
    assert re.search(r'state=2\b',sessions),'Pause did not reach Android media session'
    before=effective_position();time.sleep(.7);after=effective_position()
    assert abs(after-before)<100, 'Paused playback position kept advancing'
    results['paused_playback_position_frozen']=True
    assert click('Play');time.sleep(1);resumed1=shot('player-resumed-one')
    time.sleep(1.3);resumed2=shot('player-resumed-two')
    resumed=artwork_delta(artwork_pixels(resumed1),artwork_pixels(resumed2))
    assert resumed>.03, f'Artwork failed to resume rotating: {resumed}'
    results['artwork_frame_delta']={'playing':moving,'paused':frozen,'resumed':resumed}
    results['actual_artwork_rotation_freezes_and_resumes']=True
    results['real_local_audio_play_pause_and_media_session']=True
    # Verify existing next/previous actions stay connected to queue, without fabricating song changes.
    click('Next');time.sleep(1)
    for _ in range(2):
        if any(n.get('text')=='UI test tone B' for n in nodes()):break
        click('Previous');time.sleep(1)
    p=shot('player-next-local-artwork');assert png_pixel(p,2,700)==backgroundA, 'Song change recoloured the fixed player background'
    results['player_background_independent_of_song_artwork']=True
    cover_delta=artwork_delta(artwork_pixels(resumed2),artwork_pixels(p))
    assert cover_delta>10, f'Actual local song artwork did not change: {cover_delta}'
    results['actual_song_artwork_changed_delta']=cover_delta
    results['local_queue_changed_to_second_track']=any(n.get('text')=='UI test tone B' for n in nodes())
    assert results['local_queue_changed_to_second_track'], 'Next/previous did not reach second actual local file'
    for appearance in ['green_dark', 'anime_light', 'liquid_glass']:
        assert click('Collapse player')
        assert click('Profile');assert click('Appearance',scroll=True)
        if appearance == 'green_dark':assert click('Spotify UI',scroll=True,exact=False)
        elif appearance == 'anime_light':
            assert click('Light Theme',scroll=True,exact=False)
        else:
            assert click('Liquid Glass',scroll=True,exact=False)
        back();assert click('Home')
        matches=[n for n in nodes() if n.get('text')=='UI test tone B' and center(n)]
        assert matches,'Persistent mini-player lost current local track during navigation'
        adb('shell','input','tap',*max((center(n) for n in matches),key=lambda p:p[1]));time.sleep(2)
        assert_waveform_visible();shot('player-'+appearance.replace('_','-'))
        assert profile()['appearance']==appearance
        sessions=adb('shell','dumpsys','media_session').decode(errors='replace')
        assert re.search(r'state=3\b',sessions),'Playback interrupted while changing appearance'
    results['playback_continues_across_navigation_and_all_four_player_appearances']=True
    # Home and screen-off are NOT explicit task removal: background listening survives.
    adb('shell','input','keyevent',3);time.sleep(1)
    assert re.search(r'state=3\b',adb('shell','dumpsys','media_session').decode()), 'Home unexpectedly stopped audio'
    results['home_preserves_background_playback']=True
    # Actual Recents UI gesture, not force-stop or a fake lifecycle callback.
    adb('shell','input','keyevent',187);time.sleep(1.5);shot('recents-before-remove')
    adb('shell','input','swipe',240,460,240,50,400);time.sleep(2)
    services=adb('shell','dumpsys','activity','services',PKG).decode(errors='replace')
    sessions=adb('shell','dumpsys','media_session').decode(errors='replace')
    notifications=adb('shell','dumpsys','notification','--noredact').decode(errors='replace')
    (OUT/'after-recents-services.txt').write_text(services)
    (OUT/'after-recents-media-session.txt').write_text(sessions)
    (OUT/'after-recents-notifications.txt').write_text(notifications)
    assert not re.search(r'ServiceRecord.*SpotifeurPlaybackService',services), 'Playback service survived actual task removal'
    assert not re.search(r'state=3\b',sessions), 'Audio kept playing after task removal'
    active=notifications.split('Historical notifications:')[0]
    assert not re.search(r'NotificationRecord\([^\n]*pkg=fr\.spotifeur\b',active), 'Playback notification survived removal'
    adb('shell','cmd','statusbar','expand-notifications');time.sleep(.7);shot('notification-after-recents-remove')
    adb('shell','cmd','statusbar','collapse')
    results['recents_swipe_stops_audio_service_and_active_notification']=True
    adb('shell','am','start','-W','-n',PKG+'/.MainActivity');time.sleep(2)
    # Offline cold restart must restore real recent history without a remote catalogue request.
    adb('shell','svc','wifi','disable');adb('shell','svc','data','disable')
    start();time.sleep(2);top();shot('recently-played-after-offline-restart')
    history=adb('shell','run-as',PKG,'cat','files/listening-history.jsonl').decode()
    assert 'UI test tone B' in history and 'UI test tone A' in history
    tree=nodes()
    assert any(n.get('text')=='Recently played' for n in tree), 'Home recent shelf missing'
    assert any(n.get('content-desc')=='UI test tone B' or n.get('text')=='UI test tone B' for n in tree), 'Saved recent artwork/title missing after offline restart'
    # Card captions begin below the viewport on this 480x960 device; reveal them
    # rather than mistaking a clipped caption for an empty history store.
    adb('shell','input','swipe',240,740,240,430,300);time.sleep(.5)
    tree=nodes()
    assert any(n.get('text')=='UI test tone B' and center(n) for n in tree), 'Saved recent caption not reachable by scrolling'
    shot('recently-played-offline-visible-titles')
    results['saved_recent_history_restored_offline']=True
    results['startup_animation_budget_ms']=1000
    results['physical_device_playback_tested']=False
    results['native_spotify_playback_tested']=False
    results['catalogue_data_fabricated']=False
    results['waveform_kind']='playback-state decorative animation, not audio frequency measurement'
except Exception:
    results['failure']=traceback.format_exc();print(results['failure'],flush=True)
    shot('failure-screen')
    try:(OUT/'failure-window.xml').write_bytes(adb('exec-out','cat','/sdcard/harsh-window.xml'))
    except Exception:pass
    raise
finally:
    (OUT/'smoke-results.json').write_text(json.dumps(results,ensure_ascii=False,indent=2)+'\n')
    try:(OUT/'device-log.txt').write_bytes(adb('logcat','-d','-t','250'))
    except Exception:pass
