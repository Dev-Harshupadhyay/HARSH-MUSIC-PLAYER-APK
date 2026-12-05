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
    p=(OUT/(name+'.png')).resolve(); adb('emu','screenrecord','screenshot',p); assert p.stat().st_size>1000; print('Captured',name,flush=True)
    expected={'home-anime-dark':[5,2,12],'home-green-dark':[0,8,4],'home-anime-light':[252,248,255],'home-liquid-glass':[8,6,19]}.get(name)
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
        start();shot('startup-'+value.replace('_','-'));time.sleep(2)
        assert profile()['appearance']==value
        labels=' '.join(n.get('text','') for n in nodes()).lower()
        assert "don't show" not in labels and 'get started' not in labels
        shot('home-'+value.replace('_','-'))
    results['all_four_themes_restore_after_force_stop']=True
    results['no_repeated_onboarding_or_dont_show_checkbox']=True
    assert click('Profile');assert click('Appearance',scroll=True)
    for icon_key,icon_label in [('original','Harsh Green'),('anime_purple','Anime Purple'),('liquid_glass','Glass Note'),('aurora','Aurora Wave')]:
        assert click(icon_label,scroll=True), f'App icon option missing: {icon_label}'
        assert profile()['appIcon']==icon_key, f'App icon preference did not persist: {icon_key}'
        shot('app-icon-'+icon_key.replace('_','-'))
    start();assert profile()['appIcon']=='aurora'
    results['four_launcher_icons_persist_after_restart']=True
    assert click('Profile');assert click('Support Harsh',scroll=True)
    shot('support-top');assert click('Copy UPI ID',scroll=True);adb('shell','input','swipe',240,350,240,550,300);shot('support-qr')
    assert 'pmharsh@fam' in ' '.join(n.get('text','') for n in nodes())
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
    results['local_queue_changed_to_second_track']=any(n.get('text')=='UI test tone B' for n in nodes())
    assert results['local_queue_changed_to_second_track'], 'Next/previous did not reach second actual local file'
    for appearance in ['green_dark', 'anime_light']:
        assert click('Collapse player')
        assert click('Profile');assert click('Appearance',scroll=True)
        if appearance == 'green_dark':assert click('Spotify UI',scroll=True,exact=False)
        else:
            assert click('Light Theme',scroll=True,exact=False)
        back();assert click('Home')
        matches=[n for n in nodes() if n.get('text')=='UI test tone B' and center(n)]
        assert matches,'Persistent mini-player lost current local track during navigation'
        adb('shell','input','tap',*max((center(n) for n in matches),key=lambda p:p[1]));time.sleep(2)
        assert_waveform_visible();shot('player-'+appearance.replace('_','-'))
        assert profile()['appearance']==appearance
        sessions=adb('shell','dumpsys','media_session').decode(errors='replace')
        assert re.search(r'state=3\b',sessions),'Playback interrupted while changing appearance'
    results['playback_continues_across_navigation_and_all_three_player_appearances']=True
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
