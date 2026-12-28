# tutte le schermate: python3 web/safari/giro.py 393 852 4501 91 n_  (larghezza, altezza, porta, schermo finto, prefisso immagini)
import re,sys
from wk import *
W,Hh,port,dp,pre=int(sys.argv[1]),int(sys.argv[2]),int(sys.argv[3]),int(sys.argv[4]),sys.argv[5]
CH=re.search(r"p\.evaluate\(\(\)=>(\{const o=\[\],vis.*?return\[\.\.\.new Set\(o\)\]\})\)",open(Q+'/../../prove/giro.js').read(),re.S).group(1)
H.S=1;w=WK(W,Hh,port,dp);bad=0;n=0
try:
  w.go('?casa=1');w.js(SEED+";localStorage.setItem('ir_spo','0')");w.go('?casa=1')
  st=[('oggi',"LAY=[];tab='oggi';render()"),('scheda',"LAY=[];tab='scheda';render()"),('ghisa',"SS='sp';render()"),('panoramica',"SS='sch';tab='prog';PS='pan';render()"),('percorso',"PS='per';render()"),('amici',"PS='ami';render()"),('profilo',"tab='prof';render()"),('impostazioni',"LAY=[];openL('set')")]
  for k,j in dict(profilo='pfOpen()',obiettivi='sgOpen()',fastidi="INJF={z:null,lv:1};sOpen('inj')",backup="sOpen('sbk')",lingua="sOpen('slg')",codice='obOpen()',ripristina='bkrOpen()',cancella="SDEL='log';sOpen('sdl')",privacy="legOpen('p')",termini="legOpen('t')",licenze="legOpen('l')").items():st.append(('set-'+k,"LAY=['set'];render();"+j))
  st.append(('passi',"LAY=[];tab='oggi';render();hcOpen('pick')"))
  for l,t in [('imt','scheda'),('cal','oggi'),('atv','prof'),('shr','prog'),('pick','oggi'),('acc','prof')]:st.append((l,f"LAY=[];PSE=0;tab='{t}';openL('{l}')"))
  st+=[('allenamento',"LAY=[];tab='oggi';sd(0);document.querySelectorAll('#di').forEach(e=>e.remove())"),('serie',"W.d[0][0].k=80;W.d[0][0].r=8;tick(0,0)"),('esercizio-finito',"W.d[0].forEach((s,j)=>{s.k=80;s.r=8;if(!s.ok)tick(0,j)});fin(0)"),('termina',"endAsk()"),('riepilogo',"endW()")]
  for k,j in st:
    e0=w.js('return __e.length')
    try:w.js('(0,eval)(arguments[0])',j)
    except Exception as x:print('ECC',k,str(x)[:200])
    time.sleep(.45 if k!='shr' else 2.5);w.shot(pre+k)
    r=w.js('return (function()'+CH+')()');t=w.js("return document.getElementById('app').innerText")
    a=[m for m in re.findall(r'.{0,40}(?:Android|APK|Samsung|Health|Now Bar|widget|Galleria|Download|IronRank|disinstall|nell\'app installata|Play Store|schermata di blocco|notific).{0,40}',t,re.I)]
    er=w.js('return __e.slice(arguments[0])',e0);n+=1
    if r or a or er:bad+=1;print('NO',k,r[:5],a[:6] if k!='set-licenze' else '',er)
  print(pre,n,'schermate',bad,'da guardare')
finally:w.end()
