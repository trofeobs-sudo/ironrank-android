# uso prolungato: allenamenti uno dopo l'altro toccando i tasti veri, app chiusa a meta', poi senza rete: python3 web/safari/uso.py
import json
from wk import *
w=WK(390,844,4540,86);ok=lambda n,c,i='':print('ok ' if c else 'NO ',n,'' if c else i)
try:
  w.go('?casa=1');w.js(SEED+";localStorage.setItem('ir_spo','0')");w.go('?casa=1');n0=w.js('return S.log.length')
  for k in range(5):
    w.js("LAY=[];tab='oggi';sd(0)");time.sleep(.5)
    for ei in range(2):
      for j in range(3):
        w.js("let b=[...document.querySelectorAll('.sgw')][arguments[0]].querySelector('.sg4>button:last-of-type');b.scrollIntoView({block:'center'});b.click()",j);time.sleep(.12)
      if k%2 and ei==0:
        a=w.js('return JSON.stringify(W.d)');w.go('?casa=1');b=w.js('return [W.day,JSON.stringify(W.d),LAY.join()]');ok(f'{k} riaperta a meta: allenamento ritrovato',b[0]=='Giorno A' and json.loads(b[1])==json.loads(a),b);w.js("openL('wk')");time.sleep(.6)
      w.js("let b=[...document.querySelectorAll('button')].find(b=>/^Completa/.test(b.textContent.trim()));if(b)b.click()");time.sleep(.5)
    w.js("if(!W.sum)endW()");time.sleep(.5);r=w.js('return [W.sum,(S.ses||[]).length,S.log.length,!!localStorage.ir_w]');ok(f'{k} riepilogo',r[0]==1 and not r[3],r)
    w.js("let b=[...document.querySelectorAll('button')].find(b=>/^(Fatto|Chiudi|Continua|Torna|Fine)/.test(b.textContent.trim()));if(b)b.click()");time.sleep(.9)
    if k==4:w.shot('u_fine')
  ok('allenamenti salvati',w.js('return (S.ses||[]).length')==5 and w.js('return S.log.length')==n0+10,w.js('return [(S.ses||[]).length,S.log.length]'))
  w.aj('for(let i=0;i<7;i++){await bkDev(0,"a");await new Promise(k=>setTimeout(k,60))}return 1');time.sleep(.4);ok('al massimo 5 copie di backup',w.js('return bkList().length')<=5,w.js('return bkList().length'))
  # server spento = senza rete. La pagina di prova e' una cornice: la copia dell'app arriva dal service worker
  w.aj('await navigator.serviceWorker.ready;return 1');w.go('?casa=1');w.srv.shutdown();w.srv.server_close()
  try:
    r=w.aj("let r=await fetch('./');let t=await r.text();let i=await fetch('icona-180.png');return [r.status,t.length,i.status]");ok('senza rete: app dalla copia salvata',r[0]==200 and r[1]>2e6,r)
  except Exception as x:ok('senza rete',0,str(x)[:200])
  e=w.js('return __e');ok('nessun errore',not e,e)
finally:w.end()
