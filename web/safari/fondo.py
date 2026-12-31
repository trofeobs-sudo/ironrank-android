# finestre che si aprono dalle altre, con dieci settimane di allenamenti: python3 web/safari/fondo.py 390 844 4551 71 f_ [lingua]
import re,sys
from wk import *
W,Hh,port,dp,pre=int(sys.argv[1]),int(sys.argv[2]),int(sys.argv[3]),int(sys.argv[4]),sys.argv[5];LG=sys.argv[6] if len(sys.argv)>6 else 'it'
CH=re.search(r"p\.evaluate\(\(\)=>(\{const o=\[\],vis.*?return\[\.\.\.new Set\(o\)\]\})\)",open(Q+'/../../prove/giro.js').read(),re.S).group(1)
# testo tagliato, uscito dal proprio riquadro o dallo schermo
TX='''let o=[];document.querySelectorAll('#app *,.sheet *').forEach(e=>{if(![...e.childNodes].some(n=>n.nodeType==3&&n.textContent.trim()))return;let c=getComputedStyle(e),r=e.getBoundingClientRect();if(r.width<2||c.visibility=='hidden'||+c.opacity==0||e.closest('svg'))return;let t=e.textContent.trim().slice(0,40);if(e.scrollWidth>e.clientWidth+2&&c.display!='inline'&&c.overflowX!='visible')o.push('tagliato: '+t);let p=e;while((p=p.parentElement)&&p.id!='app'){let s=getComputedStyle(p).overflowX;if(s=='auto'||s=='scroll')return}if(r.right>innerWidth+1||r.left<-1)o.push('fuori: '+t+' '+Math.round(r.left)+'-'+Math.round(r.right))});let k=document.createTreeWalker(document.getElementById('app'),4),n;while(n=k.nextNode()){let e=n.parentElement;if(!e||e.closest('svg,script,style'))continue;for(let m of n.textContent.matchAll(/[\\p{L}\\d.,]+/gu)){let r=document.createRange();r.setStart(n,m.index);r.setEnd(n,m.index+m[0].length);let q=[...r.getClientRects()].filter(x=>x.width>0);if(q.length>1&&q[q.length-1].top>q[0].top+4)o.push('parola spezzata: '+m[0])}}
return [...new Set(o)].slice(0,8)'''
R=json.load(open(Q+'/ricco.json'));fx=max(l['d'] for l in R['log']);sp=int(time.time()*1000)-864e5-fx
def m(o):
  if isinstance(o,list):return [m(x) for x in o]
  if isinstance(o,dict):return {k:m(v) for k,v in o.items()}
  return int(o+sp) if isinstance(o,(int,float)) and not isinstance(o,bool) and abs(o-fx)<5e10 else o
R=m(R);R['u']['lg']=LG
# due muscoli fermi da piu' di 90 giorni: "Da riconfermare"
for l in R['log']:
  if l['g'] in('Petto','Tricipiti') and l['e'] in('Panca piana','Push down') and l['d']<fx+sp-60*864e5:l['d']-=60*864e5;l['t0']-=60*864e5;l['s']=[{'k':90,'r':6}]
H.S=1;w=WK(W,Hh,port,dp);bad=0
try:
  w.go('?casa=1');w.js("localStorage.setItem('ir',arguments[0]);localStorage.setItem('ir_spo','0')",json.dumps(R));w.go('?casa=1')
  Z="LAY=[];AG&&(AG.d=null);"
  st=[('oggi',Z+"tab='oggi';render()"),('oggi-tendina',"document.querySelector('.tnd button').click()"),('muscolo',"LAY=[];tab='prog';PS='pan';render();openMus('Petto')"),('muscolo2',"LAY=[];render();openMus('Dorsali')"),('panoramica',"LAY=[];render()"),('percorso',"PS='per';render()"),('esercizio',"exOpen(0)"),('correggi',"LAY=[];tab='prog';render();openL('cal');CSd=null;render();he(S.log.length-1)"),('calendario',"HE=null;LAY=[];openL('cal')"),
  ('scheda',"LAY=[];tab='scheda';SS='sch';render()"),('aggiungi',"addOpen(0)"),('aggiungi-cerca',"AG.q='panca';render()"),('nuovo-giorno',"LAY=[];render();addOpen('new')"),('cambia-scheda',"LAY=[];render();openL('pcg')"),('superserie',"LAY=[];render();ssOpen(0,1)"),('incolla-letto',"LAY=[];render();openL('imt');let t=document.querySelector('textarea');t.value='Push:\\nPanca piana 4x8\\nCosa strana del coach 3x10\\nPull:\\nTrazioni 4x6';t.dispatchEvent(new Event('input',{bubbles:true}));[...document.querySelectorAll('#app .btn')].pop().click()"),
  ('ghisa-risposta',"LAY=[];SS='sp';render();[...document.querySelectorAll('#app button')].filter(b=>/^Analizza|scheda|plan|plano/i.test(b.textContent)).pop().click()"),
  ('amici',"LAY=[];tab='prog';PS='ami';render();amDemo()"),('amico',"AMX.f=AM.fr[0].id;openL('amf')"),('amici-streak',"LAY=[];render();openL('amsk')"),('amici-invito',"LAY=[];render();amOpen('inv')"),('profilo',"AM.demo&&amOut();LAY=[];tab='prof';render()"),('modifica-peso',"seOpen('w')"),('modifica-obiettivo',"LAY=[];render();seOpen('g')"),('modifica-eta',"LAY=[];render();seOpen('a')"),('novita',"LAY=['set'];render();sOpen('snw')"),
  ('allenamento',"LAY=[];tab='oggi';render();sd(0);document.querySelectorAll('#di').forEach(e=>e.remove())"),('elenco',"wlOpen()"),('menu-esercizio',"LAY=['wk'];render();xmTog(0)"),('cambia-esercizio',"swOpen(0)"),('nota',"LAY=['wk'];render();ntOpen('Panca piana')"),('serie-tipo',"ntClose(1);stOpen(0,0)"),('peso-esagerato',"W.tm=null;W.d[0][0].k=600;W.d[0][0].r=8;tick(0,0);render()"),('fine',"W.d[0][0].k=80;W.nb=null;W.pl.forEach((x,i)=>{W.d[i].forEach((s,j)=>{s.k=s.k||20;s.r=8;s.ok=1})});W.pl.forEach((x,i)=>fin(i));if(!W.sum)endW()")]
  for k,j in st:
    e0=w.js('return __e.length')
    try:w.js('(0,eval)(arguments[0])',j)
    except Exception as x:print('ECC',pre,k,str(x)[:180])
    time.sleep(3.2 if k=='fine' else .75);w.shot(pre+k);r=w.js('return (function()'+CH+')()')+w.js(TX);er=w.js('return __e.slice(arguments[0])',e0)
    if r or er:bad+=1;print('NO',pre,k,r[:7],er)
  print(pre,len(st),'finestre',bad,'da guardare')
finally:w.end()
