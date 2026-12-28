# scritte rimaste in italiano nelle altre lingue: python3 web/safari/lingue.py en 4530 80  (lingua, porta, schermo finto)
import sys,re
from wk import *
L,port,dp=sys.argv[1],int(sys.argv[2]),int(sys.argv[3]);w=WK(390,844,port,dp)
ST=[('oggi',"LAY=[];tab='oggi';render()"),('scheda',"LAY=[];SS='sch';tab='scheda';render()"),('ghisa',"SS='sp';render()"),('panoramica',"SS='sch';tab='prog';PS='pan';render()"),('percorso',"PS='per';render()"),('amici',"PS='ami';render()"),('amici-esempio',"amDemo()"),('profilo',"tab='prof';render()"),('impostazioni',"LAY=[];openL('set')")]
ST+=[('set-'+k,"LAY=['set'];render();"+j) for k,j in dict(profilo='pfOpen()',obiettivi='sgOpen()',fastidi="INJF={z:null,lv:1};sOpen('inj')",backup="sOpen('sbk')",codice='obOpen()',ripristina='bkrOpen()',cancella="SDEL='log';sOpen('sdl')",privacy="legOpen('p')",termini="legOpen('t')").items()]
ST+=[('passi',"LAY=[];tab='oggi';render();hcOpen('pick')")]+[(l,f"LAY=[];PSE=0;tab='{t}';openL('{l}')") for l,t in [('imt','scheda'),('cal','oggi'),('atv','prof'),('pick','oggi'),('acc','prof')]]
ST+=[('condividi',"LAY=[];shareOpen('story')"),('adesivo',"SHF='sticker';shGen();render()"),('allenamento',"LAY=[];tab='oggi';sd(0);document.querySelectorAll('#di').forEach(e=>e.remove())"),('serie',"W.d[0][0].k=80;W.d[0][0].r=8;tick(0,0)"),('fatto',"W.d[0].forEach((s,j)=>{s.k=80;s.r=8;if(!s.ok)tick(0,j)});fin(0)"),('termina',"endAsk()"),('riepilogo',"endW()")]
ST+=[('benvenuto%d'%i,"S.u=null;LAY=[];OB.n='Prova';OB.g='Forza';OB.lv='Intermedio';OB.x=1;OB.s=%d;AUV={v:'%s'};render()"%(i,v)) for i,v in [(0,'save'),(1,'save'),(2,'save'),(3,'save'),(4,'save'),(5,'save'),(6,'save'),(7,'save'),(9,'save'),(9,'em'),(9,'chk'),(9,'fg'),(10,'save'),(11,'in')]]
G="let o=[];document.querySelectorAll('#app,#toast,#tm').forEach(a=>{o.push(...a.innerText.split('\\n'));a.querySelectorAll('[aria-label],[placeholder],img[alt]').forEach(e=>['aria-label','placeholder','alt'].forEach(k=>e.getAttribute(k)&&o.push('@'+e.getAttribute(k))))});return o.map(s=>s.trim()).filter(s=>/[a-zà-ù]{3}/i.test(s))"
def giro(l):
  w.go('?casa=1');w.js(SEED.replace("lg:'auto'","lg:'%s'"%l)+";localStorage.removeItem('ir_w');localStorage.removeItem('ir_wrec');localStorage.setItem('ir_spo','0')");w.go('?casa=1');R={}
  for i,(n,j) in enumerate(ST):
    if n=='benvenuto0':w.js("lgPh=()=>arguments0,0".replace('arguments0',"'%s'"%l));w.js("try{setLg&&0}catch(e){}")
    try:w.js('(0,eval)(arguments[0])',j)
    except Exception as x:print('ECC',l,n,str(x)[:140])
    time.sleep(.35);R[n+str(i)]=w.js(G)
  e=w.js('return __e');
  if e:print('ERRORI',l,e[:5])
  return R
try:
  it=giro('it');x=giro(L);OK=re.compile(r'^@?(Prova|PROVA|RANKORA.*|Rankora|Ghisa|Marco|Giulia|Sara|Luca|Squat|SQUAT|Streak|STREAK|Backup|BACKUP|App|APP|Privacy|Email|Password|Story|Card.*|English|Italiano.*|Español|Français|Deutsch|Português|kcal|Kcal|a@b.it|Google|[A-Z]{1,3}|.*XXXX.*|© .*)$');vis=set()
  for k in it:
    for s in x.get(k,[]):
      if s in it[k] and not OK.match(s) and s not in vis:vis.add(s);print(L,k,'->',s[:140])
  print(L,'schermate',len(x),'scritte uguali all\'italiano',len(vis))
finally:w.end()
