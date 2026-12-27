/* CODA WEB: adattamenti dell'app per la web app su iPhone (vedi web/LEGGIMI.md). Va dopo tutto il resto. */
(function(){
if(!window.IRWEB)return;
var iOS=/iPhone|iPad|iPod/.test(navigator.userAgent)||(navigator.platform=='MacIntel'&&navigator.maxTouchPoints>1),
 casa=navigator.standalone===true||matchMedia('(display-mode: standalone)').matches,q=new URLSearchParams(location.search);
if(q.get('web')=='1')try{sessionStorage.setItem('ir_web','1')}catch(e){}
var libera=casa;try{libera=casa||sessionStorage.getItem('ir_web')=='1'}catch(e){}

/* ---- guida: aggiungere Rankora alla schermata Home ---- */
var G={
it:{t:'Metti Rankora sulla schermata Home',i:'Bastano pochi secondi. Poi si apre come un\'app, anche senza rete.',s:['Apri il menu di Safari accanto all\'indirizzo e tocca <b>Condividi</b>','Scorri le voci e tocca <b>Aggiungi alla schermata Home</b>. Se non c\'è, apri l\'elenco completo','Lascia tutto com\'è e tocca <b>Aggiungi</b>','Apri Rankora dalla nuova icona'],b:'Prima apri questa pagina in Safari',bs:'Tocca il menu in alto a destra, poi scegli di aprirla nel browser.',c:'Copia il link',ok:'Copiato',a:'Questa versione è per iPhone',as:'Aprila in Safari su un iPhone.',w:'Continua qui'},
en:{t:'Put Rankora on your Home Screen',i:'It takes a few seconds. Then it opens like an app, even offline.',s:['Open the Safari menu next to the address and tap <b>Share</b>','Scroll and tap <b>Add to Home Screen</b>. If it isn\'t there, open the full list','Leave everything as it is and tap <b>Add</b>','Open Rankora from the new icon'],b:'First open this page in Safari',bs:'Tap the menu at the top right, then choose to open it in the browser.',c:'Copy the link',ok:'Copied',a:'This version is for iPhone',as:'Open it in Safari on an iPhone.',w:'Continue here'},
es:{t:'Pon Rankora en la pantalla de inicio',i:'Son unos segundos. Después se abre como una app, también sin conexión.',s:['Abre el menú de Safari junto a la dirección y toca <b>Compartir</b>','Desliza y toca <b>Añadir a pantalla de inicio</b>. Si no aparece, abre la lista completa','Deja todo como está y toca <b>Añadir</b>','Abre Rankora desde el nuevo icono'],b:'Primero abre esta página en Safari',bs:'Toca el menú de arriba a la derecha y elige abrirla en el navegador.',c:'Copiar el enlace',ok:'Copiado',a:'Esta versión es para iPhone',as:'Ábrela en Safari en un iPhone.',w:'Continuar aquí'},
fr:{t:'Ajoute Rankora à l\'écran d\'accueil',i:'Quelques secondes suffisent. Ensuite, elle s\'ouvre comme une app, même hors ligne.',s:['Ouvre le menu de Safari à côté de l\'adresse et touche <b>Partager</b>','Fais défiler et touche <b>Sur l\'écran d\'accueil</b>. Si tu ne le vois pas, ouvre la liste complète','Ne change rien et touche <b>Ajouter</b>','Ouvre Rankora depuis la nouvelle icône'],b:'Ouvre d\'abord cette page dans Safari',bs:'Touche le menu en haut à droite, puis choisis de l\'ouvrir dans le navigateur.',c:'Copier le lien',ok:'Copié',a:'Cette version est pour iPhone',as:'Ouvre-la dans Safari sur un iPhone.',w:'Continuer ici'},
de:{t:'Leg Rankora auf den Home-Bildschirm',i:'Dauert nur Sekunden. Danach öffnet es sich wie eine App, auch offline.',s:['Öffne das Safari-Menü neben der Adresse und tippe auf <b>Teilen</b>','Scrolle und tippe auf <b>Zum Home-Bildschirm</b>. Falls es fehlt, öffne die ganze Liste','Lass alles, wie es ist, und tippe auf <b>Hinzufügen</b>','Öffne Rankora über das neue Symbol'],b:'Öffne diese Seite zuerst in Safari',bs:'Tippe oben rechts auf das Menü und öffne sie im Browser.',c:'Link kopieren',ok:'Kopiert',a:'Diese Version ist für das iPhone',as:'Öffne sie in Safari auf einem iPhone.',w:'Hier weitermachen'},
pt:{t:'Coloque o Rankora na Tela de Início',i:'Leva poucos segundos. Depois ele abre como um app, mesmo sem internet.',s:['Abra o menu do Safari ao lado do endereço e toque em <b>Compartilhar</b>','Role e toque em <b>Adicionar à Tela de Início</b>. Se não aparecer, abra a lista completa','Deixe tudo como está e toque em <b>Adicionar</b>','Abra o Rankora pelo novo ícone'],b:'Primeiro abra esta página no Safari',bs:'Toque no menu no canto superior direito e escolha abrir no navegador.',c:'Copiar o link',ok:'Copiado',a:'Esta versão é para iPhone',as:'Abra no Safari em um iPhone.',w:'Continuar aqui'}};
function guida(){
 var l=String(navigator.language||'').slice(0,2),t=G[l]||G.en,ua=navigator.userAgent,dentro=iOS&&/Instagram|FBAN|FBAV|TikTok|musical_ly|Bytedance|Line\//i.test(ua),
 e=document.createElement('div');e.id='irg';e.lang=G[l]?l:'en';
 var li=t.s.map(function(x,i){return '<li><i>'+(i+1)+'</i><span>'+x+'</span></li>'}).join('');
 e.innerHTML='<div><img src="icona-180.png" width="84" height="84" alt=""><h1>'+(iOS?(dentro?t.b:t.t):t.a)+'</h1><p>'+(iOS?(dentro?t.bs:t.i):t.as)+'</p>'+(iOS&&!dentro?'<ol>'+li+'</ol>':'<button class="c">'+t.c+'</button>')+(iOS?'':'<button class="w">'+t.w+'</button>')+'</div>';
 var c=e.querySelector('.c'),w=e.querySelector('.w');
 if(c)c.onclick=function(){try{navigator.clipboard.writeText(IRWEB.base).then(function(){c.textContent=t.ok},function(){c.textContent=IRWEB.base})}catch(x){c.textContent=IRWEB.base}};
 if(w)w.onclick=function(){try{sessionStorage.setItem('ir_web','1')}catch(x){}e.remove()};
 document.body.appendChild(e)}
if(!libera)guida();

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
var _hc=hcOpen;hcOpen=function(v){if(v!='pick')return _hc(v);PSE=1;render()};
var _rn=render;render=function(){_rn.apply(this,arguments);document.querySelectorAll('.hc0').forEach(function(b){var m=b.querySelector('small'),e=b.querySelector('em');if(m)m.remove();if(e)e.textContent=LT('Aggiungi')})};
var _jump=obJump;obJump=function(ns,k){if(ns==8){OB.nt=0;ns=k<0?7:AM.acc&&AM.acc.em?10:9;if(ns==9)AUV.v='save'}return _jump(ns,k)};
var _onb=onb;onb=function(){_onb.apply(this,arguments);var a=document.getElementById('app');
 if(OB.s==0){var f=a.querySelector('.feat small');if(f)f.remove()}
 var s=a.querySelector('.seg'),p=a.querySelector('.stp');if(s){var x=s.querySelectorAll('i');if(x.length==9)x[OB.s==9?0:8].remove()}
 if(p){p.textContent=LT('Passo {n} di {n2}',{n:Math.min(8,OB.s),n2:8})}
 if(OB.s==10){var r=a.querySelectorAll('.sumr')[2];if(r)r.remove()}};
/* immagini e backup: foglio Condividi di iOS (Salva immagine, Salva su File) */
if(iOS)shareSave=function(){return shareSend()};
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
