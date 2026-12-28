/* GUIDA WEB: come mettere Rankora sulla schermata Home, con animazione (vedi web/LEGGIMI.md). Sta in uno shadow DOM: i suoi stili non toccano l'app. */
(function(){
if(!window.IRWEB)return;
/* nomi dei tasti di Safari come nel manuale Apple. s = passi, m = nota sotto un passo, b = pagina aperta in un'altra app */
var G={
it:{t:'Metti Rankora sulla Home',q:'Inizia da qui',sh:'Condividi',ho:'Aggiungi alla schermata Home',vm:'Visualizza altro',ad:'Aggiungi',an:'Annulla',web:'Apri come app web',s1:'Apri il menu e tocca {x}',s1b:'Tocca {x}',s3:'Tocca {x}',m1:'Se vedi già {i}, tocca quello',m2:'La trovi sotto "{x}"',m2b:'Se non la vedi, scorri',b:'Aprila in Safari',bs:'Tocca il menu in alto a destra, poi scegli di aprirla nel browser.',bc:'Copia il link e incollalo in Safari.',c:'Copia il link',ok:'Copiato',a:'Questa versione è per iPhone',as:'Aprila in Safari su un iPhone o un iPad.',w:'Continua qui'},
en:{t:'Put Rankora on your Home Screen',q:'Start here',sh:'Share',ho:'Add to Home Screen',vm:'View More',ad:'Add',an:'Cancel',web:'Open as Web App',s1:'Open the menu and tap {x}',s1b:'Tap {x}',s3:'Tap {x}',m1:'If you already see {i}, tap that',m2:'It\'s under "{x}"',m2b:'Can\'t see it? Scroll',b:'Open it in Safari',bs:'Tap the menu at the top right, then choose to open it in the browser.',bc:'Copy the link and paste it in Safari.',c:'Copy the link',ok:'Copied',a:'This version is for iPhone',as:'Open it in Safari on an iPhone or iPad.',w:'Continue here'},
es:{t:'Pon Rankora en tu pantalla de inicio',q:'Empieza aquí',sh:'Compartir',ho:'Añadir a pantalla de inicio',vm:'Ver más',ad:'Añadir',an:'Cancelar',web:'Abrir como app web',s1:'Abre el menú y toca {x}',s1b:'Toca {x}',s3:'Toca {x}',m1:'Si ya ves {i}, toca ese',m2:'Está en "{x}"',m2b:'Si no la ves, desliza',b:'Ábrela en Safari',bs:'Toca el menú de arriba a la derecha y elige abrirla en el navegador.',bc:'Copia el enlace y pégalo en Safari.',c:'Copiar el enlace',ok:'Copiado',a:'Esta versión es para iPhone',as:'Ábrela en Safari en un iPhone o un iPad.',w:'Continuar aquí'},
fr:{t:'Mets Rankora sur l\'écran d\'accueil',q:'Commence ici',sh:'Partager',ho:'Sur l\'écran d\'accueil',vm:'En voir plus',ad:'Ajouter',an:'Annuler',web:'Ouvrir comme app web',s1:'Ouvre le menu et touche {x}',s1b:'Touche {x}',s3:'Touche {x}',m1:'Si tu vois déjà {i}, touche-le',m2:'C\'est sous « {x} »',m2b:'Pas visible ? Fais défiler',b:'Ouvre-la dans Safari',bs:'Touche le menu en haut à droite, puis choisis de l\'ouvrir dans le navigateur.',bc:'Copie le lien et colle-le dans Safari.',c:'Copier le lien',ok:'Copié',a:'Cette version est pour iPhone',as:'Ouvre-la dans Safari sur un iPhone ou un iPad.',w:'Continuer ici'},
de:{t:'Leg Rankora auf den Home-Bildschirm',q:'Hier starten',sh:'Teilen',ho:'Zum Home-Bildschirm',vm:'Mehr anzeigen',ad:'Hinzufügen',an:'Abbrechen',web:'Als Web-App öffnen',s1:'Öffne das Menü und tippe auf {x}',s1b:'Tippe auf {x}',s3:'Tippe auf {x}',m1:'Siehst du schon {i}, tippe darauf',m2:'Steht unter „{x}“',m2b:'Nicht zu sehen? Scrolle',b:'Öffne sie in Safari',bs:'Tippe oben rechts auf das Menü und öffne sie im Browser.',bc:'Kopiere den Link und füge ihn in Safari ein.',c:'Link kopieren',ok:'Kopiert',a:'Diese Version ist für das iPhone',as:'Öffne sie in Safari auf einem iPhone oder iPad.',w:'Hier weitermachen'},
pt:{t:'Coloque o Rankora na Tela de Início',q:'Comece aqui',sh:'Compartilhar',ho:'Adicionar à Tela de Início',vm:'Ver Mais',ad:'Adicionar',an:'Cancelar',web:'Abrir como App da Web',s1:'Abra o menu e toque em {x}',s1b:'Toque em {x}',s3:'Toque em {x}',m1:'Se já vir {i}, toque nele',m2:'Fica em "{x}"',m2b:'Não aparece? Role',b:'Abra no Safari',bs:'Toque no menu no canto superior direito e escolha abrir no navegador.',bc:'Copie o link e cole no Safari.',c:'Copiar o link',ok:'Copiado',a:'Esta versão é para iPhone',as:'Abra no Safari em um iPhone ou iPad.',w:'Continuar aqui'}};
var sv=function(d){return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">'+d+'</svg>'},
I={men:sv('<path d="M4 7h16M4 12h16M4 17h10"/>'),pun:sv('<path d="M5 12h.01M12 12h.01M19 12h.01" stroke-width="3.4"/>'),sh:sv('<path d="M12 15V3M8 7l4-4 4 4M7 11H5v10h14V11h-2"/>'),add:sv('<rect x="4" y="4" width="16" height="16" rx="4.5"/><path d="M12 8.5v7M8.5 12h7"/>'),ok:sv('<path d="M5 12.5l4.5 4.5L19 7.5"/>'),tab:sv('<rect x="4" y="8" width="12" height="12" rx="3"/><path d="M9 4h8a3 3 0 0 1 3 3v8"/>'),giu:sv('<path d="M6 9.5l6 6 6-6"/>'),piu:sv('<path d="M12 5v14M5 12h14"/>'),ind:sv('<path d="M15 5l-7 7 7 7"/>')};
/* scene dell'animazione: 0 Safari, 1 menu, 2 foglio Condividi, 3 elenco completo, 4 Aggiungi, 5 icona sulla Home */
var GIRO={v27:[0,1,2,4,5],v26:[0,1,2,3,4,5],v18:[0,3,4,5],pad:[0,2,3,4,5],pad18:[0,3,4,5]};
var CSS=`*{box-sizing:border-box;margin:0;padding:0}
:host{color:#eef1f6;font:16px/1.4 Inter,system-ui,sans-serif;-webkit-text-size-adjust:100%}
button{font:inherit;color:inherit;border:0;background:none;cursor:pointer;-webkit-tap-highlight-color:transparent}button:focus-visible{outline:3px solid #F2C14E;outline-offset:2px}
.gd{--e:6.2px;min-height:100%;max-width:440px;margin:0 auto;padding:calc(18px + env(safe-area-inset-top,0px)) 20px calc(78px + env(safe-area-inset-bottom,0px));position:relative;display:flex;flex-direction:column;justify-content:center}
.bg{position:fixed;inset:0;background:radial-gradient(90% 34% at 50% 24%,rgba(242,193,78,.13),transparent 70%);pointer-events:none}
.gt{display:flex;align-items:center;gap:12px}.gt h1{font:400 30px/1.1 Anton,sans-serif;flex:1;letter-spacing:.2px;text-wrap:balance}.gt>svg{flex:none}
.dm{position:relative;height:calc(38*var(--e));margin:12px 0;border-radius:26px;background:#101318;border:1px solid #22262c;overflow:hidden;flex:none}
.fr{position:absolute;left:50%;bottom:0;transform:translateX(-50%);width:calc(39*var(--e) + 8px);height:calc(35*var(--e));border:4px solid #3a404b;border-bottom:0;border-radius:26px 26px 0 0;overflow:hidden}
.sf{position:absolute;left:0;bottom:0;width:39em;height:76em;font-size:var(--e);background:#050608;overflow:hidden}.sf>*{position:absolute}
.lg{left:15em;bottom:16em;width:9em;border-radius:2em}
.bar{left:1.6em;right:1.6em;bottom:2em;height:5.4em;display:flex;gap:.8em;align-items:center}
.bar i{width:5.2em;height:5.2em;flex:none;border-radius:2.6em;background:#2b2f38;display:grid;place-items:center;position:relative}.bar b{flex:1;min-width:0;height:5.2em;border-radius:2.6em;background:#2b2f38;display:grid;place-items:center;font-weight:500}.bar b span{font-size:1.5em;white-space:nowrap}.bar svg{width:2.4em;height:2.4em}
.v18 .bar{height:5.2em;justify-content:space-between}.v18 .bar i{background:none}.v18 .ub{left:1.6em;right:1.6em;bottom:8em;height:4.6em;border-radius:1.4em;background:#2b2f38;display:grid;place-items:center}.v18 .ub span{font-size:1.5em}
.men{left:1.6em;bottom:8.4em;width:25em;background:#2b2f38;border-radius:2.4em;padding:1em 0;transform:scale(.3);transform-origin:0 100%;opacity:0;transition:transform .32s cubic-bezier(.2,1.1,.4,1),opacity .2s}.v26 .men{left:auto;right:1.6em;transform-origin:100% 100%}
.rg{display:flex;align-items:center;gap:1.2em;height:4.8em;padding:0 1.8em;position:relative;color:#9aa1ac}.rg span{font-size:1.6em;white-space:nowrap}.rg svg{width:2.2em;height:2.2em;flex:none}.rg.on{color:#fff;font-weight:600}.rg u{height:.9em;width:9em;border-radius:1em;background:#4a505c}
.sh,.ag{left:0;right:0;bottom:0;height:33em;background:#1d2027;border-radius:3em 3em 0 0;transform:translateY(104%);transition:transform .42s cubic-bezier(.2,.9,.3,1);padding:2.2em 1.8em}
.cir{display:grid;grid-template-columns:repeat(4,1fr);gap:1em;margin-bottom:2em}.cir>*{display:grid;justify-items:center;align-content:start}.cir i{width:6em;height:6em;border-radius:50%;background:#353a45;display:grid;place-items:center;position:relative}.cir svg{width:2.6em;height:2.6em}.cir span{font-size:1.2em;line-height:1.2;margin-top:.6em;text-align:center;font-weight:600}
.ls{background:#2b2f38;border-radius:2em;padding:.4em 0;opacity:0;transition:opacity .3s}[data-s="3"] .ls{opacity:1}[data-s="3"] .cir .tc::after{display:none}
.hd{display:flex;gap:1.2em;align-items:center;background:#2b2f38;border-radius:2em;padding:1.4em;margin-bottom:1.4em}.hd img{width:5em;height:5em;border-radius:1.15em}.hd b{font-size:1.7em;display:block}.hd small{font-size:1.3em;color:#9aa1ac}
.tp{display:flex;justify-content:space-between;align-items:center;margin-bottom:2em}.tp>span{font-size:1.6em;color:#9aa1ac}.agb{display:grid;place-items:center;height:4.4em;border-radius:2.2em;background:#0A84FF;color:#fff;font-weight:700;padding:0 1.8em;position:relative}.agb span{font-size:1.6em}
.tw{display:flex;justify-content:space-between;align-items:center;background:#2b2f38;border-radius:2em;padding:1.4em 1.8em}.tw span{font-size:1.6em}.tw i{width:5.4em;height:3em;border-radius:1.5em;background:#34C759;position:relative}.tw i::after{content:"";position:absolute;right:.25em;top:.25em;width:2.5em;height:2.5em;border-radius:50%;background:#fff}
.hm{inset:0;background:linear-gradient(165deg,#1f3a5c,#3b2d55 55%,#171a26);opacity:0;transition:opacity .35s;padding:46em 2.8em 0;display:grid;grid-template-columns:repeat(4,1fr);gap:3em 2.2em;align-content:start}.hm i{aspect-ratio:1;border-radius:1.5em;background:rgba(255,255,255,.15)}.ico{position:relative;aspect-ratio:1;transform:scale(0)}.ico img{width:100%;border-radius:1.5em;display:block}.ico span{position:absolute;left:-2em;right:-2em;top:calc(100% + .5em);text-align:center;font-size:1.25em;font-weight:600}
[data-s="1"] .men{transform:none;opacity:1}[data-s="2"] .sh,[data-s="3"] .sh,[data-s="4"] .sh,[data-s="4"] .ag{transform:none}[data-s="5"] .hm{opacity:1}[data-s="5"] .ico{transform:none;transition:transform .5s .3s cubic-bezier(.3,1.7,.5,1)}
.tc::after{content:"";position:absolute;inset:-.45em;border:.32em solid #F2C14E;border-radius:inherit;animation:pu 1.2s ease-in-out infinite}.bar .tc{background:#3a404b!important}.rg.tc::after{inset:.1em .5em;border-radius:1.3em}
@keyframes pu{50%{transform:scale(1.05);opacity:.55}}
.st{list-style:none;display:grid;gap:6px}.st button{width:100%;min-height:62px;display:flex;align-items:center;gap:13px;text-align:left;padding:8px 12px;border-radius:18px;border:1.5px solid transparent;transition:background .25s,border-color .25s}
.k{flex:none;width:44px;height:44px;border-radius:14px;background:#1c2027;display:grid;place-items:center;transition:.25s}.k svg{width:23px;height:23px}.st b{display:block;line-height:1.25;font-weight:650;color:#a7adb7;transition:color .25s}.st small{display:block;font-size:13px;color:#8e949e;margin-top:2px}.st small svg{width:16px;height:16px;vertical-align:-3px;color:#eef1f6}
.st .on button{background:#14171d;border-color:#2c313a}.st .on b{color:#fff}.st .on .k{background:#F2C14E;color:#050608}
.qui{position:fixed;z-index:3;bottom:calc(14px + env(safe-area-inset-bottom,0px));left:16px;display:flex;align-items:center;gap:8px;background:#F2C14E;color:#050608;font-weight:700;font-size:15px;padding:10px 16px;border-radius:16px;animation:su 1.1s ease-in-out infinite;pointer-events:none}.qui svg{width:19px;height:19px}
.qui::after{content:"";position:absolute;width:16px;height:16px;background:inherit;transform:rotate(45deg);bottom:-6px;left:18px;border-radius:3px}
.v26 .qui{left:auto;right:16px}.v26 .qui::after{left:auto;right:18px}.v18 .qui{left:50%;margin-left:-75px;width:150px;justify-content:center;white-space:nowrap}.v18 .qui::after{left:67px}
@keyframes su{50%{transform:translateY(5px)}}
.ip .gd{--e:7px;max-width:540px;padding-top:calc(76px + env(safe-area-inset-top,0px))}.ip .gt h1{font-size:36px}.ip .dm{height:calc(58*var(--e))}.ip .fr{width:calc(62*var(--e) + 8px);height:calc(54*var(--e))}
.ip .sf{width:62em;height:80em;top:0;bottom:auto}.ip .lg{left:26.5em;top:24em;bottom:auto}.ip .bar{top:1.6em;bottom:auto}
.ip .sh{left:auto;right:7em;top:8em;bottom:auto;width:34em;height:36em;border-radius:2.6em;transform:scale(.2);transform-origin:75% 0;opacity:0;transition:transform .32s cubic-bezier(.2,1.1,.4,1),opacity .2s}.ip [data-s="2"] .sh,.ip [data-s="3"] .sh{transform:none;opacity:1}
.ip .ag{left:10em;right:10em;top:14em;bottom:auto;height:32em;border-radius:3em;transform:translateY(200%)}.ip [data-s="4"] .ag{transform:none}.ip .hm{grid-template-columns:repeat(6,1fr);padding:12em 6em 0}
.ip .qui{bottom:auto;top:calc(16px + env(safe-area-inset-top,0px));left:auto;right:72px}.ip .qui::after{bottom:auto;top:-6px;left:auto;right:28px}
.old .cir,.old .tw{display:none}
.fe{min-height:100%;max-width:400px;margin:0 auto;padding:calc(28px + env(safe-area-inset-top,0px)) 24px calc(28px + env(safe-area-inset-bottom,0px));display:flex;flex-direction:column;justify-content:center;position:relative}.fe h1{font:400 34px/1.1 Anton,sans-serif;margin:18px 0 10px}.fe p{color:#a3a6ad;margin-bottom:22px}.fe button{height:56px;border-radius:18px;background:#fff;color:#050608;font-weight:700;margin-top:10px;overflow:hidden;text-overflow:ellipsis;padding:0 12px}.fe .w{background:#181b22;color:#eef1f6}
@media(max-height:700px){.gd{--e:5.2px}}@media(max-height:600px){.gd{--e:4.4px;padding-top:10px}.gt h1{font-size:25px}.gt>svg{width:64px;height:76px}.st button{min-height:54px;padding:4px 12px}}
@media(prefers-reduced-motion:reduce){*,*::after{animation:none!important;transition:none!important}}`;
IRWEB.guida=function(iOS){
 var ua=navigator.userAgent,l=String(navigator.language||'').slice(0,2),t=G[l]||G.en,
 app=iOS&&/Instagram|FBAN|FBAV|TikTok|musical_ly|Bytedance|Line\//i.test(ua),altro=iOS&&!app&&(/CriOS|FxiOS|EdgiOS|OPiOS|OPT\/|DuckDuckGo|GSA\//.test(ua)||!/Version\//.test(ua)),
 v=+(ua.match(/Version\/(\d+)/)||[])[1]||0,pad=/iPad/.test(ua)||!/iPhone|iPod/.test(ua),
 d=pad?(v<26?'pad18':'pad'):v>=27?'v27':v==26?'v26':'v18',old=v<26,
 host=document.createElement('div'),R,tm=0;
 host.id='irg';host.lang=G[l]?l:'en';document.body.appendChild(host);R=host.attachShadow({mode:'open'});
 var ghi=function(u,s){try{return ghisaSVG(u,s,true)}catch(e){return '<img src="icona-180.png" width="84" height="84" alt="">'}};
 if(!iOS||app||altro){
  R.innerHTML='<style>'+CSS+'</style><div class="bg"></div><div class="fe">'+ghi('occhiolino',120)+'<h1>'+(iOS?t.b:t.a)+'</h1><p>'+(app?t.bs:altro?t.bc:t.as)+'</p><button class="c">'+t.c+'</button>'+(iOS?'':'<button class="w">'+t.w+'</button>')+'</div>';
  var c=R.querySelector('.c'),w=R.querySelector('.w');
  c.onclick=function(){try{navigator.clipboard.writeText(IRWEB.base).then(function(){c.textContent=t.ok},function(){c.textContent=IRWEB.base})}catch(x){c.textContent=IRWEB.base}};
  if(w)w.onclick=function(){try{sessionStorage.setItem('ir_web','1')}catch(x){}host.remove()};
  return}
 var img='<img src="icona-180.png" alt="">',k=function(i,on){return '<i'+(on?' class="tc"':'')+'>'+I[i]+'</i>'},ur='<span>'+location.host+'</span>',
 rg=function(i,x){return '<div class="rg on tc">'+I[i]+'<span>'+x+'</span></div>'},no='<div class="rg"><u></u></div>',
 ci=function(n,i,x){var o='';for(var j=0;j<4;j++)o+=j==n?'<div><i class="tc">'+I[i]+'</i><span>'+x+'</span></div>':'<div><i></i></div>';return o},
 bar=pad?k('tab')+'<b>'+ur+'</b>'+k('sh',1)+k('piu'):d=='v27'?k('men',1)+'<b>'+ur+'</b>'+k('tab'):d=='v26'?k('ind')+'<b>'+ur+'</b>'+k('pun',1):k('ind')+k('piu')+k('sh',1)+k('men')+k('tab'),
 st=[[pad||old?'sh':d=='v27'?'men':'pun',(pad||old?t.s1b:t.s1).replace('{x}',t.sh),pad||old?'':t.m1.replace('{i}',I.sh)],['add',t.ho,old||d=='v27'?t.m2b:t.m2.replace('{x}',t.vm)],['ok',t.s3.replace('{x}',t.ad),'']];
 R.innerHTML='<style>'+CSS+'</style><div class="'+(pad?'ip ':'')+d+(old?' old':'')+'" style="height:100%"><div class="bg"></div><div class="gd"><div class="gt"><h1>'+t.t+'</h1>'+ghi('occhiolino',88)+'</div>'+
 '<div class="dm" aria-hidden="true"><div class="fr"><div class="sf" data-s="0">'+img.replace('<img','<img class="lg"')+(d=='v18'?'<div class="ub">'+ur+'</div>':'')+'<div class="bar">'+bar+'</div>'+
 (d=='v27'||d=='v26'?'<div class="men">'+no+rg('sh',t.sh)+no+'</div>':'')+
 '<div class="sh"><div class="cir">'+(d=='v27'?ci(1,'add',t.ho):ci(3,'giu',t.vm))+'</div>'+(d=='v27'?'':'<div class="ls">'+no+rg('add',t.ho)+no+'</div>')+'</div>'+
 '<div class="ag"><div class="tp"><span>'+t.an+'</span><div class="agb tc"><span>'+t.ad+'</span></div></div><div class="hd">'+img+'<div><b>Rankora</b><small>'+location.host+'</small></div></div><div class="tw"><span>'+t.web+'</span><i></i></div></div>'+
 '<div class="hm">'+'<i></i>'.repeat(pad?8:5)+'<div class="ico">'+img+'<span>Rankora</span></div></div></div></div></div>'+
 '<ol class="st">'+st.map(function(x,n){return '<li><button data-g="'+n+'"><span class="k">'+I[x[0]]+'</span><span><b>'+x[1]+'</b>'+(x[2]?'<small>'+x[2]+'</small>':'')+'</span></button></li>'}).join('')+'</ol></div>'+
 '<div class="qui">'+st[0][0].replace(/.+/,function(i){return I[i]})+t.q+'</div></div>';
 /* gira da sola e illumina il passo giusto; ferma se la pagina non si vede o con "riduci movimento" */
 var g=GIRO[d],n=0,sf=R.querySelector('.sf'),li=R.querySelectorAll('.st li'),fermo=matchMedia('(prefers-reduced-motion:reduce)').matches;
 var gira=function(){clearTimeout(tm);if(!host.isConnected)return;var s=g[n];sf.dataset.s=s;li.forEach(function(e,i){e.className=i==(s<2?0:s<4?1:2)?'on':''});
  if(!fermo&&!document.hidden)tm=setTimeout(function(){n=(n+1)%g.length;gira()},s==5?2200:s==2||s==3?2000:1700)};
 R.querySelector('.st').onclick=function(e){var b=e.target.closest('[data-g]');if(b){n=[0,g.indexOf(2)<0?g.indexOf(3):g.indexOf(2),g.indexOf(4)][b.dataset.g];gira()}};
 document.addEventListener('visibilitychange',function(){if(!document.hidden)gira()});gira()};
})();
