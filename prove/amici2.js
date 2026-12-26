// Amici: dati degli altri controllati, esempio, tasto Indietro, nome, senza rete, richieste in attesa, messaggi, misure
const L=require('./lib.js'),SRV=require('./srv.js'),{S:SEED}=require('./seed.js'),ok=(n,p,i)=>L.ok('amici2',n,p,i);
(async()=>{const at=+new Date('2026-12-26T18:00:00+01:00'),sv=SRV();sv.conf=1;sv.now=()=>at;const w=ms=>new Promise(r=>setTimeout(r,ms));
 const mk=async(n,o={})=>{const h=await L.open(Object.assign({at,srv:sv.route,ls:{ir:Object.assign({plan:{},log:[],ses:[]},o.S,{u:L.user({n,lg:o.lg||'it'})})}},o.o));h.e=(f,a)=>h.p.evaluate(f,a);await h.e(()=>go('prog'));await w(250);h.me=o.no?0:await h.e(async()=>{PS='ami';render();AMX.nm=S.u.n;await amName();return AM.me});return h};
 const txt=h=>h.e(()=>$('#app').innerText),toast=h=>h.e(()=>$('#toast').innerText),back=async h=>{await h.p.goBack();await w(500)};
 const type=async(h,v)=>{await h.p.fill('#amcd',v);await w(650);return h.e(()=>[$('#amcd').value,$('#ampv').innerText])};
 // esempio: l'account resta, niente codice finto
 let d=await mk('Dino',{no:1});let r=await d.e(()=>{AM.acc={id:'x',tok:'t',ref:'r',exp:Date.now()+9e9,em:'dino@x.it',pv:'google'};amSave();PS='ami';render();[...document.querySelectorAll('button')].find(b=>/esempio/.test(b.innerText)).click();return[!!AM.acc,AM.demo,auRow().includes('dino@x.it'),/Invita|TRF/.test($('#app').innerText),!!$('[aria-label="Aggiungi un amico"]')]});ok('esempio: account ancora collegato, nessun invito finto',r[0]&&r[1]&&r[2]&&!r[3]&&!r[4],r);
 await d.p.click('.yr');await w(300);ok('esempio: profilo',/Rimuovi|MARCO|SARA|GIULIA|LUCA/i.test(await txt(d)));await back(d);r=await d.e(()=>{amOut();return[AM.acc&&AM.acc.em,!!AM.demo]});ok('esco: account ancora lì',r[0]=='dino@x.it'&&!r[1],r);
 const a=await mk('Marco',{S:SEED}),b=await mk('Giulia'),x=await mk('X');
 // dati cattivi: niente codice eseguito, in lista, richieste, profilo e anteprima
await x.p.close();
 const J='red"><img src=x onerror="window.PWN=1">',H='<img src=x onerror="window.PWN=1">',bad={r:3,rp:H,n:H,d:{'2026-12-26':[H,H],'"><img src=x onerror="window.PWN=1">':[1,1]},pr:{'2026-12-26':H}};
 sv.prof[x.me.id].color=J;sv.prof[x.me.id].snap=bad;sv.rq.push({a:x.me.id,b:b.me.id});await b.e(async()=>{await amSync(1);render()});ok('richiesta arrivata',/Vuole essere tuo amico/.test(await txt(b)));
 ok('pallino su Progressi e su Amici',await b.e(()=>!!$('.tabbar button.nd')&&!!$('.sgd')));await w(1500);await b.p.screenshot({path:'out/amici-pallino.png'});
 await b.p.click('text=Accetta');await w(600);await b.p.click('.yr');await w(300);await b.e(()=>closeL());await w(450);r=await b.e(async c=>{amOpen('inv');AMX.cd=c;amPeek();await new Promise(r=>setTimeout(r,600));let t=$('#ampv').innerText;amShut();return[t,window.PWN,AM.fr[0].c,AM.fr[0].snap,document.querySelectorAll('#app img[src=x]').length]},x.me.code);
 ok('dati cattivi ripuliti',!r[1]&&!r[4]&&r[2]=='#5B8CF0'&&r[3].n===0&&r[3].rp===0&&/Già amici/.test(r[0]),r);await w(450);ok('pallino spento',await b.e(()=>!$('.tabbar button.nd')&&!$('.sgd')));
 await b.e(j=>{let o=JSON.parse(localStorage.getItem('ir_am'));o.fr[0].c=j;localStorage.setItem('ir_am',JSON.stringify(o))},J);await b.p.reload();await w(500);ok('anche se già salvati sul telefono',await b.e(()=>AM.fr[0].c=='#5B8CF0'));
 await b.e(()=>go('prog'));await w(300);await b.e(()=>{PS='ami';render()});
 // tasto Indietro
 await b.p.click('.yr');await w(300);await b.p.click('[aria-label="Altre opzioni"]');await w(200);await back(b);ok('Indietro nel profilo: chiude solo il foglio',await b.e(()=>topL()=='amf'&&!AMS&&!$('.amsheet')));
 await b.p.click('[aria-label="Altre opzioni"]');await b.p.click('text=Rimuovi');await w(900);ok('Rimuovi: torna alla lista',await b.e(()=>topL()=='tab'&&!$('.amsheet')&&!AM.fr.length&&tab=='prog'),await b.e(()=>[LAY,AMS,tab]));
 await b.p.click('text=Ho un codice');await w(200);await back(b);ok('Indietro da Aggiungi: resto in Amici',await b.e(()=>tab=='prog'&&PS=='ami'&&!$('.amsheet')&&topL()=='tab'));
 // codice
 await b.p.click('text=Ho un codice');await w(200);r=await type(b,b.me.code);ok('il mio codice',/Questo è il tuo codice/.test(r[1]),r);r=await type(b,'ZZZ999');ok('codice che non c\'è',/Nessuno/.test(r[1]),r);
 sv.mode='off';r=await type(b,a.me.code);ok('senza rete',/offline/.test(r[1]),r);sv.mode='ok';r=await type(b,a.me.code.slice(0,3)+'-'+a.me.code.slice(3).toLowerCase());ok('con il trattino',/Marco/.test(r[1]),r);
 r=await type(b,await a.e(()=>amInvTxt()));ok('messaggio incollato',/Marco/.test(r[1])&&r[0]==a.me.code.slice(0,3)+' '+a.me.code.slice(3),r);
 for(const lg of['it','en','es','fr','de','pt'])for(const wd of[320,360,412]){await b.p.setViewportSize({width:wd,height:780});r=await b.e(async lg=>{S.u.lg=lg;render();await new Promise(r=>setTimeout(r,80));let q=$('#ampv button').getBoundingClientRect(),c=$('#ampv .amc').getBoundingClientRect();let n=$('#ampv b').getBoundingClientRect();return[Math.round(c.right-q.right),q.height,n.width>30&&n.right<=q.left]},lg);ok('Aggiungi dentro la card '+lg+' '+wd,r[0]>=8&&r[1]>=40&&r[2],r)}
 await b.p.setViewportSize({width:360,height:780});await b.e(()=>{S.u.lg='it';render()});await b.p.screenshot({path:'out/amici-aggiungi.png'});
 // in attesa, annulla, accetta
 await b.p.click('#ampv button');await w(600);r=await txt(b);ok('resta "In attesa"',/Marco/.test(r)&&/In attesa/.test(r)&&/Annulla/.test(r)&&await b.e(()=>topL()=='tab'),r);await b.p.screenshot({path:'out/amici-attesa.png'});
 r=await b.e(async()=>{await amSync(1);return AM.st.length});ok('anche dopo la sincronizzazione',r==1,r);sv.conf='vecchio';r=await b.e(async()=>{await amSync(1);return AM.st.length});ok('server senza "sent": resta',r==1,r);sv.conf=1;
 await b.p.click('.amsn button');await w(400);ok('Annulla',sv.rq.length==0&&!/In attesa/.test(await txt(b))&&/annullata/.test(await toast(b)));
 await b.e(async c=>{amOpen('inv');AMX.cd=c;amPeek();await new Promise(r=>setTimeout(r,600));await amAdd()},a.me.code);await w(450);
 // l'altro la vede aprendo l'app, senza entrare in Amici
 await a.p.reload();await w(4400);ok('richiesta vista all\'apertura',await a.e(()=>amRq().length==1&&tab=='oggi'&&!!$('.tabbar button.nd')));
 await a.e(()=>amAns(AM.rq[0].id,0));await b.e(()=>amSync(1));ok('rifiutata: sparisce da In attesa',await b.e(()=>AM.st.length==0&&!AM.fr.length));
 await b.e(async c=>{amOpen('inv');AMX.cd=c;amPeek();await new Promise(r=>setTimeout(r,600));await amAdd()},a.me.code);await a.e(async()=>{await amSync(1);await amAns(AM.rq[0].id,1)});await w(300);
 // nome dal Profilo
 await a.e(()=>{SE='n';let i=document.createElement('input');i.id='en';i.value='Marchino';document.body.append(i);seSave();i.remove()});await w(600);ok('nome nuovo sul server',sv.prof[a.me.id].name=='Marchino',sv.prof[a.me.id].name);
 // allenamento senza rete, poi torna la rete; e riaprendo
 const days=()=>Object.keys(sv.prof[a.me.id].snap.d).sort().pop();sv.mode='off';await a.e(async()=>{S.ses.push({day:'Push',t0:Date.now()-36e5,t1:Date.now(),tot:5,done:5,ok:true});save();await amSync(1)});sv.mode='ok';let p0=days();await a.e(()=>window.dispatchEvent(new Event('online')));await w(2100);ok('torna la rete: gli amici vedono l\'allenamento',p0!='2026-12-26'&&days()=='2026-12-26',[p0,days()]);
 // risposta vecchia che arriva dopo la mia azione
 r=await b.e(async()=>{let q=amSync(1);AMV++;let f=AM.fr;await q;return AM.fr.length});ok('sincronizzazione superata: rifatta',r==1,r);
 // profilo: rank del suo colore, pausa lunga, anno
 await b.e(()=>{amSync=async()=>{};AM.fr=amFrs([{id:'q',n:'Alessandro Maria De San',c:'#E2475F',since:'2025-03-02T10:00:00Z',snap:{r:1,rp:40,n:210,d:{},pr:{}}}]);LAY=['tab'];tab='prog';PS='ami';AMX.f='q';render()});ok('fermo da mesi',/fermo da più di 5 mesi/.test(await txt(b)));await b.p.click('.yr');await w(300);r=await b.e(()=>[$('.yrank .bar i').style.background,$('.yhero').innerText]);ok('barra bronzo e anno',/208, 124, 62/.test(r[0])&&/marzo 2025/.test(r[1]),r);await w(400);await b.p.screenshot({path:'out/amici-profilo.png'});
 const Q=['Vuole essere','In attesa','fermo da','Annulla','Già amici','tuo codice'];for(const lg of['en','es','fr','de','pt']){r=await b.e(lg=>{S.u.lg=lg;lgApply();return['fermo da più di 5 mesi','Questo è il tuo codice','In attesa','Già amici','Richiesta annullata','Annulla'].filter(s=>trS(s)==s)},lg);ok('tradotto '+lg,!r.length,r)}
 for(const h of[a,b,d,x])ok('nessun errore',!h.errs.length,h.errs);L.done('out/amici2.json');await L.close();process.exit()})().catch(e=>{console.log('STOP',e.stack.slice(0,800));process.exit(1)});
