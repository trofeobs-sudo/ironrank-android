/* CODA WEB: adattamenti dell'app per la web app su iPhone (vedi web/LEGGIMI.md). Va dopo tutto il resto. */
(function(){
if(!window.IRWEB)return;
var iOS=/iPhone|iPad|iPod/.test(navigator.userAgent)||(navigator.platform=='MacIntel'&&navigator.maxTouchPoints>1),
 casa=navigator.standalone===true||matchMedia('(display-mode: standalone)').matches,q=new URLSearchParams(location.search);
if(q.get('web')=='1')try{sessionStorage.setItem('ir_web','1')}catch(e){}
var libera=casa;try{libera=casa||sessionStorage.getItem('ir_web')=='1'}catch(e){}

/* ---- guida: aggiungere Rankora alla schermata Home (guida.js) ---- */
if(!libera)IRWEB.guida(iOS);
IRWEB.conta(casa?'/app':libera?'/app/browser':'/app/guida');
if(iOS){var _rest=rest;rest=function(){_rest.apply(this,arguments);IRWEB.recupero()}}

/* ---- uso senza rete e versione nuova: si ricarica quando si torna nell'app, mai con un allenamento aperto ---- */
var nuova=0;
if('serviceWorker' in navigator&&(libera||iOS)){var c0=!!navigator.serviceWorker.controller;
 navigator.serviceWorker.register('sw.js').then(function(r){var t=Date.now();document.addEventListener('visibilitychange',function(){if(!document.hidden&&Date.now()-t>36e5){t=Date.now();r.update().catch(function(){})}})}).catch(function(){});
 navigator.serviceWorker.addEventListener('controllerchange',function(){if(c0)nuova=1;c0=true})}
document.addEventListener('visibilitychange',function(){if(!document.hidden&&nuova&&S.u&&!W.day&&!LAY.length)location.reload()});
if(casa&&navigator.storage&&navigator.storage.persist)navigator.storage.persist().catch(function(){});
/* dopo il blocco schermo iOS sospende l'audio: riparte al primo tocco */
document.addEventListener('pointerdown',function(){try{if(AC&&AC.state!='running')AC.resume()}catch(e){}},{passive:true});

/* ---- ciò che un iPhone non ha ---- */
var _set=vSet;vSet=function(){return _set.apply(this,arguments)
 .replace(/<button class="srx"[^>]*aria-label="Vibrazione"[^]*?<\/button>/,'').replace(/<button class="srx" onclick="hcOpen[^]*?<\/button>/,'').replace(/<button onclick="sOpen\('snw'\)">[^<]*<\/button>/,'')};
/* il cerchio in Oggi: niente app della salute, si scrive a mano */
var _hc=hcOpen;hcOpen=function(v){if(v!='pick')return _hc(v);pseT(1)};
var _rn=render;render=function(){_rn.apply(this,arguments);document.querySelectorAll('.hc0').forEach(function(b){var m=b.querySelector('small'),e=b.querySelector('em');if(m)m.remove();if(e)e.textContent=LT('Aggiungi')})};
var _jump=obJump;obJump=function(ns,k){if(ns==8){OB.nt=0;ns=k<0?7:AM.acc&&AM.acc.em?10:9;if(ns==9)AUV.v='save'}return _jump(ns,k)};
var _onb=onb;onb=function(){_onb.apply(this,arguments);var a=document.getElementById('app');
 if(OB.s==0){var f=a.querySelector('.feat small');if(f)f.remove()}
 var s=a.querySelector('.seg'),p=a.querySelector('.stp');if(s){var x=s.querySelectorAll('i');if(x.length==9)x[OB.s==9?0:8].remove()}
 if(p){p.textContent=LT('Passo {n} di {n2}',{n:Math.min(8,OB.s),n2:8})}
 if(OB.s==10){var r=a.querySelectorAll('.sumr')[2];if(r)r.remove()}};
/* immagini e backup: foglio Condividi di iOS (Salva immagine, Salva su File) */
/* senza attese prima di share(): Safari vuole che parta subito dal tocco. Se non si può, si salva tenendo premuta l'anteprima */
if(iOS)shareSend=shareSave=async function(){var b=shB64();if(!b)return toast('Aspetta un attimo: preparo l\'immagine');
 try{var s=atob(b),u=new Uint8Array(s.length);for(var i=0;i<s.length;i++)u[i]=s.charCodeAt(i);var f=new File([u],'rankora-'+SHN[SHF][0]+'.png',{type:'image/png'});
  if(navigator.canShare&&navigator.canShare({files:[f]}))return await navigator.share({files:[f]})}catch(e){if(e&&e.name=='AbortError')return}
 toast(IRWEB.testo('i'))};
/* immagini da condividere: Safari mette textBaseline 'top' più in basso di Chrome e i testi si sovrappongono. Si riportano dove li mette Chrome:
   K = distanza tra 'top' e la linea di base in Chrome, per pixel di carattere */
(function(){var X=CanvasRenderingContext2D.prototype,K={Anton:.781375,Inter:.80064},ft=X.fillText,mt=X.measureText;
 function sp(x){var m=/([\d.]+)px\s+"?(\w+)/.exec(x.font);if(!m||!K[m[2]])return 0;x.textBaseline='alphabetic';var a=mt.call(x,'H').actualBoundingBoxAscent;x.textBaseline='top';return a-mt.call(x,'H').actualBoundingBoxAscent-K[m[2]]*m[1]}
 X.fillText=function(t,a,b){if(this.textBaseline=='top')b-=sp(this);return arguments.length>3?ft.call(this,t,a,b,arguments[3]):ft.call(this,t,a,b)};
 X.measureText=function(t){var m=mt.call(this,t);if(this.textBaseline!='top')return m;var d=sp(this);return{width:m.width,actualBoundingBoxLeft:m.actualBoundingBoxLeft,actualBoundingBoxRight:m.actualBoundingBoxRight,actualBoundingBoxAscent:m.actualBoundingBoxAscent+d,actualBoundingBoxDescent:m.actualBoundingBoxDescent-d}}})();
var _bk=bkGo;bkGo=function(){if(BKRUN)return;_bk();try{var f=new File([bkData()],bkName('m'),{type:'application/json'});if(navigator.canShare&&navigator.canShare({files:[f]}))return navigator.share({files:[f]}).catch(function(){})}catch(e){}bkDl()};

/* ---- accesso: i link delle email si aprono in Safari (account.html), non dentro l'app ---- */
var att=null,_auF=auF;
auF=function(m,p,b,t){return _auF(m,p.replace(encodeURIComponent(IRWEB.app),encodeURIComponent(IRWEB.base+'account.html')),b,t)};
var _su=auSignup;auSignup=function(){att={em:String(AUV.em||'').trim().toLowerCase(),pw:AUV.pw||''};return _su()};
/* email confermata in Safari: tornando nell'app si entra da soli (la password resta solo in memoria, finché l'app è aperta) */
var prova=0;async function entra(){if(prova||!att||AUV.v!='chk')return;prova=1;try{var j=await _auF('POST','/auth/v1/token?grant_type=password',{email:att.em,password:att.pw});if(att&&AUV.v=='chk'){att=null;await auDone(j,'signup')}}catch(e){}prova=0}
document.addEventListener('visibilitychange',function(){if(!document.hidden)entra()});window.addEventListener('focus',entra);
var _vau=vAu;vAu=function(){var h=_vau.apply(this,arguments);if(AUV.v!='chk')return h;return h.replace(/onclick="auMailApp\(\)">[^]*?<\/button>/,'onclick="IRWEB.entra()"><span>Accedi</span></button>')};
IRWEB.entra=async function(){if(!att){AUV.v='in';return render()}await entra();if(AUV.v=='chk')toast('Conferma prima l\'email: apri il link che ti abbiamo mandato')};
/* andata e ritorno da Google: il benvenuto riparte da dov'era */
IRWEB.pausa=function(){if(!S.u)Store.set('ir_obw',JSON.stringify({t:Date.now(),o:OB}))};
try{var w=JSON.parse(Store.get('ir_obw'));if(w){Store.del('ir_obw');if(!S.u&&Date.now()-w.t<9e5){Object.assign(OB,w.o);AUV={v:OB.s==11?'in':'save'}}}}catch(e){}
render();
})();
// fascia sotto l'orologio (stile.css, .gsc)
(function(){var f=function(){document.documentElement.classList.toggle('gsc',scrollY>4)};addEventListener('scroll',f,{passive:true});f()})();
