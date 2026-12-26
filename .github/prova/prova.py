import subprocess,json,time,re,html,os
PK='com.ironrank.app';D='out-prova';os.makedirs(D,exist_ok=True);LOG=open(D+'/log.txt','w')
def sh(*a,**k):
    r=subprocess.run(['adb',*a],capture_output=True,timeout=90);o=(r.stdout+r.stderr).decode('utf8','replace');print('$',a,o[:300],file=LOG,flush=True);return o
def dump():
    for _ in range(4):
        sh('shell','uiautomator dump /sdcard/u.xml');x=sh('exec-out','cat','/sdcard/u.xml')
        if '<hierarchy' in x:return html.unescape(x)
        time.sleep(1)
    return ''
def shot(n):
    open(f'{D}/{n}.png','wb').write(subprocess.run(['adb','exec-out','screencap','-p'],capture_output=True).stdout)
    x=re.findall(r' text="([^"]+)"',dump());print('==',n,x,file=LOG,flush=True);print(n,x)
def rec(n):
    # con il tempo che scorre uiautomator non legge: tasti toccati per posizione
    l,t,r,b=BOX;x=l+(r-l)*(.25 if n==0 else .75);sh('shell',f'input tap {int(x)} {(t+b)//2}')
def box():
    global BOX;x=dump();g=lambda t:list(map(int,re.search(r' text="'+re.escape(t)+r'"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x).groups()))
    a,b=g('Serie fatta'),g('+2,5');BOX=(a[0],a[1],b[2],a[3])
def foto(n):open(f'{D}/{n}.png','wb').write(subprocess.run(['adb','exec-out','screencap','-p'],capture_output=True).stdout)
def tap(t):
    x=dump()
    m=re.search(r' text="'+re.escape(t)+r'"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x)
    if not m:print('NON TROVATO',t,file=LOG);print('NON TROVATO',t);return False
    a=list(map(int,m.groups()));sh('shell',f'input tap {(a[0]+a[2])//2} {(a[1]+a[3])//2}');return True
def st(o):
    sh('shell',f'am force-stop {PK}')
    x="<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map><string name=\"ls\">"+html.escape(json.dumps(o))+"</string><string name=\"widget\">{&quot;lg&quot;:&quot;"+o.get('lg','it')+"&quot;}</string></map>"
    open('/tmp/p.xml','w').write(x);sh('push','/tmp/p.xml','/data/local/tmp/p.xml')
    d=f'/data/data/{PK}/shared_prefs';sh('shell',f'mkdir -p {d}; cp /data/local/tmp/p.xml {d}/IRNativePrivate.xml; chown -R $(stat -c %u:%g /data/data/{PK}) {d}; chmod 660 {d}/IRNativePrivate.xml; restorecon -R {d}')
def bc(a):sh('shell',f'am broadcast -f 0x10000020 -n {PK}/.SerieLive -a {PK}.{a}')
def S(k,r,ok=0,t='',j=0):return dict(j=j,k=k,r=r,ok=ok,t=t)
def ex(n,sets,**k):
    for j,s in enumerate(sets):s['j']=j
    return dict(dict(ei=0,n=n,rs=14,kd='',bw=0,pk=80,s=sets),**k)
now=lambda:int(float(sh('shell','date +%s').strip())*1000)
def base(e,**k):return dict(dict(day='A',t0=now()-52*60000,ce=0,ex=e,rx=-1,rest=14,re=0,u='kg',f=1,st=2.5,dn=0),**k)
def shade():
    sh('shell','cmd statusbar collapse');time.sleep(1);sh('shell','cmd statusbar expand-notifications');time.sleep(3)
    if 'Serie fatta' in dump() or 'riepilogo' in dump():return
    # aperta a mano se il telefono la mostra chiusa
    x=dump();m=re.search(r'content-desc="(?:Expand|Espandi)"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x)
    if m:shot('chiusa');a=list(map(int,m.groups()));sh('shell',f'input tap {(a[0]+a[2])//2} {(a[1]+a[3])//2}');time.sleep(2)
sh('root');time.sleep(4);sh('wait-for-device')
print(sh('install','-g','-r','android/app/build/outputs/apk/debug/app-debug.apk'))
sh('shell',f'pm grant {PK} android.permission.POST_NOTIFICATIONS')
sh('shell','cmd uimode night yes');sh('logcat','-c')
sh('shell',f'monkey -p {PK} -c android.intent.category.LAUNCHER 1');time.sleep(40);shot('app');print(sh('shell',f'ls -la /data/data/{PK}/files/ghisa'))
sh('shell','input keyevent HOME')
st(base([ex('Panca piana',[S(80,'8') for _ in range(4)]),ex('Croci ai cavi',[S(15,'12') for _ in range(3)],ei=1,pk=15)]))
bc('LS_DN');time.sleep(1);bc('LS_UP');time.sleep(2);shade();shot('1-serie')
tap('+2,5');time.sleep(2);shot('2-peso')
box();tap('Serie fatta');time.sleep(1);foto('3-record');time.sleep(17);shot('4-tocca')
tap('Serie fatta');time.sleep(3);foto('5-recupero');rec(0);time.sleep(1);foto('5b-piu15');rec(1);time.sleep(2);shot('6-saltato')
sh('shell','cmd uimode night no');time.sleep(3);shade();shot('7-chiaro')
sh('shell','cmd uimode night yes')
st(base([ex('Lento avanti con manubri da seduto',[S(102.5,'12',1),S(102.5,'12')]),ex('Trazioni alla sbarra',[S(None,'10'),S(None,'10')],ei=1,bw=1)]));bc('LS_DN');bc('LS_UP');time.sleep(2);shade();shot('9-lungo')
tap('Serie fatta');time.sleep(3);foto('10-poi-altro');rec(1);time.sleep(2);shot('11-corpo-libero')
st(base([ex('Panca piana',[S(80,'8',1),S(80,'8',1),S(80,'8')])],dn=7));bc('LS_DN');bc('LS_UP');time.sleep(2);shade();tap('Serie fatta');time.sleep(4);shot('12-finito')
sh('shell','cmd uimode night no');time.sleep(3);shade();shot('13-finito-chiaro')
sh('shell','cmd uimode night yes');sh('shell','cmd statusbar collapse');sh('shell','locksettings set-disabled false');sh('shell','locksettings set-pin 1234');sh('shell','settings put secure lock_screen_allow_private_notifications 1');sh('shell','settings put secure lock_screen_show_only_unseen_notifications 0')
st(base([ex('Panca piana',[S(80,'8',1),S(80,'8'),S(80,'8')],rs=90)]))
sh('shell','input keyevent SLEEP');time.sleep(3);bc('LS_DN');bc('LS_UP');time.sleep(2)
sh('shell','input keyevent WAKEUP');time.sleep(3);foto('14-blocco')
x=dump()
if 'Serie fatta' not in x:
    m=re.search(r'content-desc="Expand"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x) or re.search(r' text="Panca piana"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x)
    if m:
        a=list(map(int,m.groups()));X,Y=(a[0]+a[2])//2,(a[1]+a[3])//2
        if 'content-desc="Expand"' in x:sh('shell',f'input tap {X} {Y}')
        else:sh('shell',f'input swipe {X} {Y} {X} {Y+500} 500')
        time.sleep(2)
foto('15-blocco-aperta');tap('Serie fatta');time.sleep(3);foto('16-blocco-fatta')
sh('shell','locksettings clear --old 1234')
open(D+'/logcat.txt','w').write(sh('logcat','-d','-t','4000'))

from PIL import Image,ImageDraw
import glob,io,base64
im=[]
for f in sorted(glob.glob(D+'/*.png'),key=lambda f:int(re.match(r'\d+',os.path.basename(f)).group()) if os.path.basename(f)[0].isdigit() else 99):
    i=Image.open(f).convert('RGB');w=540;i=i.resize((w,i.height*w//i.width));i=i.crop((0,0,w,i.height if 'blocco' in f else 620));ImageDraw.Draw(i).text((5,2),os.path.basename(f),fill=(255,0,0));im.append(i)
H=max(i.height for i in im);R=[im[k:k+5] for k in range(0,len(im),5)];hs=[max(i.height for i in r) for r in R]
o=Image.new('RGB',(2700,sum(hs)),(90,90,90));y=0
for r,h in zip(R,hs):
    for k,i in enumerate(r):o.paste(i,(k*540,y))
    y+=h
b=io.BytesIO();o.save(b,'JPEG',quality=80);e=base64.b64encode(b.getvalue()).decode()
for k in range(0,len(e),4000):print('B64:'+e[k:k+4000])
