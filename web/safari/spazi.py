# notch e barra in basso, benvenuto e accesso, immagini da condividere: python3 web/safari/spazi.py (onb4 segna NO: sono le righe nascoste della rotella dell'eta')
import sys
from wk import *
H.S=1;w=WK(393,852,4506,96)
CK='''let o=[];document.querySelectorAll('button,input,h1,h2,h3,b,p,[onclick]').forEach(e=>{let r=e.getBoundingClientRect(),c=getComputedStyle(e);if(r.width<2||r.height<2||c.visibility=='hidden'||+c.opacity==0||e.closest('#toast,#wamb,#di')||/shb|scrim|lpb|dim|stmb/.test(e.className))return;let f=e;while(f&&getComputedStyle(f).position!='fixed')f=f.parentElement;if(r.top<55&&r.bottom>0&&r.height<300)o.push('alto '+(e.textContent||e.id).trim().slice(0,24)+' '+Math.round(r.top));if(f&&f.scrollHeight<=f.clientHeight+2&&r.bottom>852-20&&r.top<852&&e.tagName=='BUTTON')o.push('basso '+e.textContent.trim().slice(0,24)+' '+Math.round(r.bottom))});return [...new Set(o)].slice(0,6)'''
def k(n,j,t=.5):
  w.js('(0,eval)(arguments[0])',j);time.sleep(t);w.shot('q_'+n);r=w.js(CK);print(('NO ' if r else 'ok ')+n,r,w.js('return __e.splice(0)') or '')
try:
  w.js('return 1');w.go('?casa=1');w.js("localStorage.setItem('ir_spo','0')");w.go('?casa=1');k('benvenuto','1')
  for i in [1,2,4,6,7,9,10,11]:k('onb%d'%i,"OB.n='Prova';OB.g='Forza';OB.lv='Intermedio';OB.x=1;OB.s=%d;AUV={v:%s};render()"%(i,"'in'" if i==11 else "'save'"))
  for v in ['em','chk','fg','np']:k('acc-'+v,"OB.s=9;AUV={v:'%s',em:'a@b.it'};render()"%v)
  w.js(SEED);w.go('?casa=1')
  for n,j in [('oggi',"tab='oggi';render()"),('prog',"tab='prog';PS='pan';render()"),('set',"LAY=[];openL('set')"),('shr',"LAY=[];shareOpen('story')"),('acc',"LAY=[];openL('acc')"),('pick',"LAY=[];openL('pick')"),('esempio-amici',"LAY=[];tab='prog';PS='ami';render();amDemo&&amDemo()"),('intro',"LAY=[];tab='oggi';sd(0)"),('w',"document.querySelectorAll('#di').forEach(e=>e.remove())"),('rec',"W.d[0].forEach((s,j)=>{s.k=120;s.r=8;tick(0,j)});fin(0)"),('fine',"endW()")]:
    try:k(n,j,1.2)
    except Exception as x:print('ECC',n,str(x)[:160])
  for f in ['story','sticker','card','stk','stks']:
    w.aj("W.stk=25;window.__u=await shareMake('%s')"%f);open(f'/tmp/wk/i_{f}.png','wb').write(base64.b64decode(w.js('return __u').split(',')[1]))
  w.js("SHF='story';SHC={story:__u};window.__n=0;Navigator.prototype.canShare=function(){return true};Navigator.prototype.share=function(){__n++;return Promise.reject(new DOMException('x','NotAllowedError'))};shareSend()");time.sleep(.5);print('rifiuto:',w.js("return [__n,document.getElementById('toast').textContent]"))
finally:w.end()
