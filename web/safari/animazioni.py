# cambio scheda, finestra "Oggi" e modulo a mano con il motore di Safari, animazioni accese: python3 web/safari/animazioni.py
from wk import *
w=WK(390,844,4560,88);ST="let c=getComputedStyle(document.getElementById('app'));return [tab,LAY.join(),document.querySelectorAll('.skg,.tgh,.hcqr').length,document.querySelectorAll('.hcqb').length,c.transform,PSE,getComputedStyle(document.querySelector('.actr')||document.body).opacity]"
def ok(n,c,i):print('ok ' if c else 'NO ',n,'' if c else i)
try:
  w.go('?casa=1');w.js(SEED);w.go('?casa=1');w.js("let k=dk(Date.now());S.steps={[k]:6420};S.amin={[k]:38};S.kcal={[k]:310};render()");ok('animazioni accese',w.js('return LM()'),'')
  for t in ['scheda','prog','prof','oggi']:
    w.js("go(arguments[0])",t);time.sleep(1);r=w.js(ST);ok(t,r[0]==t and r[2]==0 and r[4]=='none' and r[1]==('' if t=='oggi' else 'tab'),r)
  w.js("['prof','oggi','prog','scheda','oggi','prof'].forEach((t,i)=>setTimeout(()=>go(t),i*60))");time.sleep(1.8);r=w.js(ST);ok('tocchi veloci',r[0]=='prof' and r[2]==0,r)
  w.js("go('oggi')");time.sleep(1);w.js("document.querySelector('.actr').click()");time.sleep(.9);w.shot('an_modulo');r=w.js(ST);ok('modulo aperto',r[5]==1 and r[2]==0,r)
  w.js("document.querySelector('.psc .btn-secondary').click()");time.sleep(.8);r=w.js(ST);ok('modulo chiuso',not r[5] and r[2]==0,r)
  w.js("HCOK=1;hcOpen('big')");time.sleep(1);w.shot('an_finestra');r=w.js(ST);ok('finestra aperta',r[3]==1 and r[1]=='hc',r)
  w.js("document.querySelector('.hcqx').click()");time.sleep(1);r=w.js(ST);ok('finestra chiusa',r[3]==0 and r[6]=='1' and r[2]==0,r)
  e=w.js('return __e');ok('nessun errore',not e,e)
finally:w.end()
