import subprocess,json,time,re,html,sys
PK='com.ironrank.app';D=f'/data/data/{PK}/shared_prefs';bad=[]
def sh(c,t=90):
    r=subprocess.run(['adb','shell',c],capture_output=True,timeout=t);return (r.stdout+r.stderr).decode('utf8','replace')
def ok(n,c,i=''):
    print('ok ' if c else 'NO ',n,'' if c else str(i)[:600],flush=True)
    if not c:bad.append(n)
def put(f,m):
    x="<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>"+''.join(f'<string name="{k}">{html.escape(v if isinstance(v,str) else json.dumps(v))}</string>' for k,v in m.items())+'</map>'
    open('/tmp/p.xml','w').write(x);subprocess.run(['adb','push','/tmp/p.xml','/data/local/tmp/p.xml'],capture_output=True)
    sh(f'mkdir -p {D}; cp /data/local/tmp/p.xml {D}/{f}.xml; rm -f {D}/{f}.xml.bak; chown -R $(stat -c %u:%g /data/data/{PK}) {D}; chmod 660 {D}/{f}.xml; restorecon -R {D}')
def get(f,k):
    x=sh(f'cat {D}/{f}.xml');m=re.search(r'<string name="'+k+r'">(.*?)</string>',x,re.S);return html.unescape(m.group(1)) if m else None
def stop():sh(f'am force-stop {PK}');time.sleep(1)
def start(s=25):sh(f'monkey -p {PK} -c android.intent.category.LAUNCHER 1');time.sleep(s)
def bc(a,c='SerieLive'):sh(f'am broadcast -f 0x10000020 -n {PK}/.{c} -a {a}');time.sleep(2)
def scr():
    for _ in range(4):
        sh('uiautomator dump /sdcard/u.xml');x=sh('cat /sdcard/u.xml')
        if '<hierarchy' in x:return html.unescape(x)
    return ''
subprocess.run(['adb','root']);time.sleep(4);subprocess.run(['adb','wait-for-device'])
print(subprocess.run(['adb','install','-g','-r','android/app/build/outputs/apk/debug/app-debug.apk'],capture_output=True).stdout)
start(35);stop()
now=int(float(sh('date +%s').strip())*1000);la=now-4*3600000;t0=la-300000
P=[dict(e='Panca piana',g='Petto',s=3,r=8,u=''),dict(e='Croci ai cavi',g='Petto',s=2,r=12,u='')]
S=dict(u=dict(n='Prova',sx='m',w=78,a=27,g='Forza',lv='Intermedio',lg='it',un='kg',nt=1,ts=now-10**10,wh=[dict(d=now,w=78)]),plan=dict(A=P,B=P),log=[],ses=[],sesFrom=now-10**10)
W=dict(day='A',t0=t0,la=la,ci=0,pl=P,f={},li={},d={'0':[dict(k=80,r=8,ok=1),dict(k=80,r=8),dict(k=80,r=8)],'1':[dict(k=15,r=12),dict(k=15,r=12)]})
sets=lambda l:[dict(j=j,k=k,r=str(r),ok=o,t='') for j,(k,r,o) in enumerate(l)]
LS=dict(day='A',t0=t0,ce=0,ex=[dict(ei=0,n='Panca piana',rs=90,kd='',bw=0,pk=80,s=sets([(80,8,1),(80,8,0),(80,8,0)])),dict(ei=1,n='Croci ai cavi',rs=90,kd='',bw=0,pk=15,s=sets([(15,12,0),(15,12,0)]))],rx=-1,rest=90,re=0,u='kg',f=1,st=2.5,dn=0)
put('CapacitorStorage',dict(ir=S,ir_spo='0'));put('IRLive',dict(ir_w=W));put('IRNativePrivate',dict(ls=LS))
for _ in range(4):bc(PK+'.LS_OK')
q=json.loads(get('IRNativePrivate','lsq') or '[]');ok('4 serie in coda ad app chiusa',sum(a['a']=='ok' for a in q)==4,q);ok('ogni azione ha allenamento e ora',q and all(a.get('t0')==t0 and abs(a.get('at',0)-now)<300000 for a in q),q)
# come se le serie fossero di 4 ore fa
for a in q:a['at']=la+60000
stop();put('IRNativePrivate',dict(ls=LS,lsq=json.dumps(q)));start()
s=json.loads(get('CapacitorStorage','ir'));L=[(l['e'],len(l['s'])) for l in s['log'] if l.get('t0')==t0];ok('riaperta dopo 4 ore: tutte le serie salvate',L==[('Panca piana',3),('Croci ai cavi',2)],L);ok('allenamento chiuso',not get('IRLive','ir_w'));ok('coda vuota',not get('IRNativePrivate','lsq'))
ok('nessun errore segnato',not get('CapacitorStorage','ir_err'),get('CapacitorStorage','ir_err'))
# promemoria dopo il riavvio
def al():
    x=sh('dumpsys alarm');m=re.search(r'\n\s*(\d+ pending alarms|Pending alarm batches)',x);x=x[m.start():] if m else 'SEZIONE?';e=re.search(r'\n\s*(Past-due|Removal history|Broadcast ref count|Top Alarms|Alarm Stats|LazyAlarmStore)',x)
    return len(re.findall(r'(?m)^\s*tag=\S*'+re.escape(PK)+r'/\.NotifReceiver',x[:e.start()] if e else x))
assert re.search(r'pending alarms|Pending alarm batches',sh('dumpsys alarm'))
sv=json.loads(get('IRNativePrivate','sveglie') or '{}');ok('promemoria segnati',len(sv)>=1,sv);time.sleep(1)
stop();n0=al();bc('android.intent.action.BOOT_COMPLETED','NotifReceiver');n1=al();ok(f'dopo il riavvio la sveglia torna ({n0} -> {n1})',n0==0 and n1>0,sh('dumpsys alarm | grep -B1 -A3 '+PK)[:800])
# telefono che non riesce a scrivere
JS="new Promise(f=>{S.rst={'Panca piana':%d};save();setTimeout(()=>f([document.querySelector('#toast').className,document.querySelector('#toast').textContent]),2500)})"
def pag(n):r=subprocess.run(['node','.github/prova/pagina.js',JS%n],capture_output=True,text=True);return r.stdout+r.stderr
start(25);v=pag(75);ok('memoria libera: nessun avviso','Non riesco' not in v and v.startswith('['),v)
print('blocco cartella:',sh(f'chattr +i {D}; lsattr -d {D}'));v=pag(90);ok('memoria bloccata: avviso visibile','Non riesco a salvare' in v and 'on' in v,v)
sh(f'chattr -i {D}');pag(105);time.sleep(2);ok('memoria tornata: dati scritti',json.loads(get('CapacitorStorage','ir')).get('rst')=={'Panca piana':105},'')
print(sh('logcat -d -b crash | tail -20'))
sh(f'chattr -i {D}');print('FALLITE',bad);sys.exit(1 if bad else 0)
