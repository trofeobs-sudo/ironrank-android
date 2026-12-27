// prove della web app: server locale, Supabase finto, schermi iPhone e iPad (motore Chromium, non Safari). node web/build.js && node web/prova.js [cartella immagini]
const {chromium,devices}=require('playwright'),http=require('http'),fs=require('fs'),path=require('path');
const D=path.join(__dirname,'dist'),OUT=process.argv[2],SB='https://qhzdenrxxurqljkoynis.supabase.co',T={html:'text/html; charset=utf-8',js:'text/javascript',png:'image/png',webmanifest:'application/manifest+json'};
let bad=0,n=0;const ok=(t,c,i)=>{n++;if(!c)bad++;console.log((c?'ok  ':'NO  ')+t+(c||i===undefined?'':' -> '+JSON.stringify(i)))};
const srv=http.createServer((q,r)=>{let f=new URL(q.url,'http://x').pathname.replace('/app/','')||'index.html';f=path.join(D,path.basename(f));if(!fs.existsSync(f)){r.writeHead(404);return r.end()}r.writeHead(200,{'Content-Type':T[f.split('.').pop()]});r.end(fs.readFileSync(f))});
const sb={conf:0,calls:[],put:null};
const fake=async r=>{const q=r.request(),u=new URL(q.url()),p=u.pathname,J=(s,b)=>r.fulfill({status:s,contentType:'application/json',headers:{'access-control-allow-origin':'*','access-control-allow-headers':'*','access-control-allow-methods':'*'},body:JSON.stringify(b)});if(q.method()=='OPTIONS')return J(200,{});
 let b={};try{b=q.postDataJSON()||{}}catch(e){}sb.calls.push([q.method(),p,u.searchParams.get('redirect_to'),b]);const user=(id,e)=>({id,email:e,app_metadata:{provider:'email'}}),ses=(id,e)=>({access_token:'t'+id,refresh_token:'r',expires_in:3600,user:user(id,e)});
 if(p=='/auth/v1/signup')return b.email?J(200,{id:'u1',email:b.email,identities:[{}]}):J(200,ses('anon',''));
 if(p=='/auth/v1/token')return b.email?sb.conf?J(200,ses('u1',b.email)):J(400,{msg:'Email not confirmed'}):J(200,ses('u1','a@b.it'));
 if(p=='/auth/v1/user')return J(200,user('u2','google@prova.it'));
 if(p.endsWith('/bk_mine'))return J(200,sb.mine||null);if(p.endsWith('/bk_put')){sb.put=b;return J(200,{t:new Date().toISOString(),code:true})}if(p.endsWith('/bk_code'))return J(200,'RK-AAAA-BBBB-CCCC-DDDD');return J(200,null)};
(async()=>{await new Promise(k=>srv.listen(0,k));const U='http://localhost:'+srv.address().port+'/app/',B=await chromium.launch();
 const open=async(o={})=>{const c=await B.newContext({...devices[o.d||'iPhone 13'],...(o.vp?{viewport:o.vp}:{}),...(o.ua?{userAgent:o.ua}:{}),locale:o.loc||'it-IT',timezoneId:'Europe/Rome',reducedMotion:'reduce'});await c.route(SB+'/**',fake);if(o.casa)await c.addInitScript(()=>Object.defineProperty(navigator,'standalone',{value:true}));
  const p=await c.newPage();p.errs=[];p.on('pageerror',e=>p.errs.push(e.message));await p.goto(U+(o.q||''));await p.waitForTimeout(700);return{c,p}};
 const shot=(p,k)=>OUT&&p.screenshot({path:path.join(OUT,k+'.png')}),txt=p=>p.evaluate(()=>document.getElementById('app').innerText),btn=(p,t)=>p.locator('button:visible',{hasText:t}).first().click();
 // guida
 {const{c,p}=await open();ok('guida su Safari',await p.locator('#irg ol li').count()==4);await shot(p,'guida');await c.close()}
 {const{c,p}=await open({ua:devices['iPhone 13'].userAgent+' Instagram 300.0'});ok('guida dentro Instagram: prima Safari',/Safari/.test(await p.innerText('#irg h1'))&&!await p.locator('#irg ol').count());await shot(p,'guida-instagram');await c.close()}
 {const{c,p}=await open({d:'Pixel 7',loc:'en-US'});ok('Android: versione per iPhone',/iPhone/.test(await p.innerText('#irg h1')));await btn(p,'Continue here');ok('continua',!await p.locator('#irg').count());await c.close()}
 // benvenuto completo con email
 const{c,p}=await open({casa:1});ok('dalla Home niente guida',!await p.locator('#irg').count());ok('niente schermata di blocco',!/blocco/.test(await txt(p)));await shot(p,'benvenuto');
 const N=async()=>{await p.locator('.foot button.btn:visible').click();await p.waitForTimeout(450)};
 await N();await p.fill('#obn','Prova');ok('passo 1 di 8',/Passo 1 di 8/i.test(await txt(p)),(await txt(p)).slice(0,60));await N();await p.locator('[data-f=sx]').first().click();await N();await N();await N();await p.locator('[data-f=g]').first().click();await N();await p.locator('[data-f=lv]').first().click();await N();await p.locator('[data-f=x]').first().click();await N();
 ok('promemoria saltato, account al passo 8',await p.evaluate(()=>OB.s==9&&OB.nt===0)&&/Passo 8 di 8/i.test(await txt(p)),(await txt(p)).slice(0,60));await shot(p,'account');
 await p.evaluate(()=>obGo(-1));await p.waitForTimeout(400);ok('indietro dall\'account torna al 7',await p.evaluate(()=>OB.s)==7);await N();
 await btn(p,"Continua con l'email");await p.waitForTimeout(400);await p.fill('#aue','a@b.it');await p.fill('#aup','Password123');await p.evaluate(()=>auChk());await btn(p,'Crea account');await p.waitForTimeout(500);
 const su=sb.calls.find(x=>x[1]=='/auth/v1/signup'&&x[3].email);ok('la conferma porta ad account.html',su&&su[2]==U+'account.html',su&&su[2]);await shot(p,'controlla-email');
 await btn(p,'Accedi');await p.waitForTimeout(400);ok('prima della conferma resta lì',await p.evaluate(()=>AUV.v)=='chk');
 sb.conf=1;await p.evaluate(()=>window.dispatchEvent(new Event('focus')));await p.waitForTimeout(800);ok('dopo la conferma entra da solo',await p.evaluate(()=>AM.acc&&AM.acc.em=='a@b.it'&&OB.s==10),await p.evaluate(()=>[OB.s,AUV.v,AM.acc&&AM.acc.em]));await shot(p,'tutto-pronto');
 ok('niente riga promemoria',!/Promemoria/.test(await txt(p)));await btn(p,'Vai alla home');await p.waitForTimeout(600);
 // una scheda, un allenamento, backup
 await p.evaluate(()=>{S.plan={'Giorno A':[{e:'Panca piana',g:'Petto',s:3,r:8,u:''}]};S.log=[{e:'Panca piana',g:'Petto',u:'',d:Date.now()-864e5,t0:Date.now()-864e5,s:[{k:60,r:8}]}];save();render()});await p.waitForTimeout(300);await shot(p,'oggi');
 await p.evaluate(()=>obUp(1));await p.waitForTimeout(500);ok('backup online',sb.put&&/Panca piana/.test(JSON.stringify(sb.put)));
 ok('copia nell\'app',await p.evaluate(()=>bkDev(0,'a'))=='ok');await p.locator('.hc0,.actr').first().click();await p.waitForTimeout(300);ok('passi a mano, niente Samsung/Google',await p.locator('#stp').count()==1&&!await p.locator('.hcq').count());ok('niente tasto salute',!await p.locator('.hcl:visible').count());
 await p.evaluate(()=>openL('set'));await p.waitForTimeout(400);let s=await txt(p);ok('Impostazioni senza vibrazione, salute, notifiche',!/Vibrazione|Dati salute|Notifiche|blocco|Cosa c'è di nuovo/.test(s)&&/Online/.test(s)&&/a@b.it/.test(s),s.slice(0,400));if(OUT)await p.screenshot({path:path.join(OUT,'impostazioni.png'),fullPage:true});
 await p.evaluate(()=>closeL());await p.waitForTimeout(500);
 // senza rete
 await p.evaluate(()=>navigator.serviceWorker.ready);await p.reload();await p.waitForTimeout(600);await c.setOffline(true);await p.reload();await p.waitForTimeout(900);ok('si apre senza rete con i dati',await p.evaluate(()=>S.u.n=='Prova'&&S.log.length==1));ok('copia di backup ritrovata',await p.evaluate(()=>bkList().length)>=1);await c.setOffline(false);ok('nessun errore',!p.errs.length,p.errs);await c.close();
 // Google: andata, ritorno, benvenuto a metà
 {const{c,p}=await open({casa:1});let g='';await c.unroute(SB+'/**');await c.route(SB+'/**',r=>{if(/authorize/.test(r.request().url())){g=new URL(r.request().url()).searchParams.get('redirect_to');return r.fulfill({status:302,headers:{location:g+'#access_token=tg&refresh_token=r&expires_in=3600'}})}return fake(r)});
  await p.evaluate(()=>{Object.assign(OB,{s:9,n:'Gino',sx:'m',g:'Forza',lv:'Intermedio',x:0,nt:0});AUV={v:'save'};render()});await btn(p,'Continua con Google');await p.waitForTimeout(3000);
  ok('Google torna alla web app',g==U,g);ok('benvenuto ritrovato, account collegato',await p.evaluate(()=>OB.n=='Gino'&&OB.s==10&&AM.acc&&AM.acc.em=='google@prova.it'),await p.evaluate(()=>[OB.n,OB.s,AM.acc&&AM.acc.em]));ok('gettone fuori dall\'indirizzo',!/token/.test(p.url()));ok('nessun errore',!p.errs.length,p.errs);await c.close()}
 // link delle email
 {const{c,p}=await open({q:'account.html#access_token=x&type=signup'});ok('pagina: confermata',/confermata/.test(await p.innerText('h1')));await p.goto('about:blank');await p.goto(U+'account.html#error=access_denied&error_code=otp_expired');ok('pagina: scaduto',/scaduto/.test(await p.innerText('h1')));await p.goto('about:blank');await p.goto(U+'account.html#access_token=x&type=recovery');await p.fill('#w','Password456');await p.click('#b');await p.waitForTimeout(400);ok('pagina: password cambiata',/cambiata/.test(await p.innerText('h1')));await c.close()}
 // schermi e lingue: niente che esce ai lati
 for(const[k,vp,loc]of[['iphone-se',{width:320,height:568},'de-DE'],['iphone-max',{width:440,height:956},'fr-FR'],['ipad',{width:820,height:1180},'it-IT'],['ipad-steso',{width:1180,height:820},'it-IT'],['ipad-mini',{width:744,height:1133},'es-ES']]){
  const g=await open({vp,loc});ok(k+' guida',await g.p.evaluate(()=>{let e=document.getElementById('irg');return e.scrollWidth<=innerWidth}));await shot(g.p,k+'-guida');await g.c.close();
  const{c,p}=await open({vp,loc,casa:1});await p.evaluate(()=>{S={u:{n:'Prova',sx:'m',w:78,a:27,g:'Forza',lv:'Intermedio',lg:'auto',un:'kg',nt:0},plan:{'Giorno A':[{e:'Panca piana',g:'Petto',s:3,r:8,u:''},{e:'Squat',g:'Quadricipiti',s:3,r:8,u:''}]},log:[{e:'Panca piana',g:'Petto',u:'',d:Date.now()-864e5,t0:Date.now()-864e5,s:[{k:60,r:8}]}],ses:[]};save();location.reload()});await p.waitForTimeout(1200);
  const w=[];for(const t of['oggi','scheda','progressi','profilo']){await p.evaluate(t=>{go(t)},t);await p.waitForTimeout(500);await shot(p,k+'-'+t);const o=await p.evaluate(()=>document.documentElement.scrollWidth-innerWidth);if(o>0)w.push([t,o])}
  await p.evaluate(()=>{go('oggi')});await p.waitForTimeout(400);await p.evaluate(()=>{let b=[...document.querySelectorAll('button')].find(b=>/startW|goW|wkStart|start/.test(b.getAttribute('onclick')||''));window.__b=b&&b.getAttribute('onclick')});
  ok(k+' schermate',!w.length&&!p.errs.length,[w,p.errs]);await c.close()}
 await B.close();srv.close();console.log(n+' prove, '+bad+' non passate');process.exit(bad?1:0)})().catch(e=>{console.error(e);process.exit(1)});
