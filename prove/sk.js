// Scheda 2.0.5: creazione, controlla, completa, cambio, riprendi, elimina, backup. node sk.js
const L=require('./lib.js');const D=864e5,at=+new Date('2026-12-24T18:00:00+01:00'),ok=(n,p,i)=>L.ok('sk',n,p,i);
const TXT=`MASSA INVERNO\n\nPUSH\nPanca piana 4x8\nLento avanti manubri 3x10\nCroci ai cavi 3x12\nAlzate laterali 3x15\n\nPULL\nTrazioni 4x6\nRematore bilanciere 4x8\nCurl bilanciere 3x10\n\nLEGS\nSquat 4x8\nLeg press 3x12\nCalf raise fino a cedimento\nLeg curl 3x12`;
const W=ms=>new Promise(r=>setTimeout(r,ms));
(async()=>{for(const rm of [1,0]){
 const {p,errs}=await L.open({at,rm,h:844,w:390,init:1,ls:{ir:{u:L.user(),plan:{},log:[],ses:[]}}});p.setDefaultTimeout(4000);
 const sh=n=>rm?p.screenshot({path:'out/'+n+'.png'}):0,ev=f=>p.evaluate(f),lay=()=>ev(()=>LAY.join());
 await W(4500);await sh('0home');await p.click('text=Crea la tua scheda');await W(600);await sh('1vuota');
 ok('creazione',await p.isVisible('h2:text-is("Crea la tua scheda")'));
 await p.click('.bigc:has-text("Incolla")');await W(400);await p.click('text=Avanti');ok('vuoto resta',await lay()=='tab,imt');
 await p.fill('#ta',TXT);await sh('2incolla');await p.click('.ffix .btn');await W(500);await sh('3controlla');
 ok('nome',await p.inputValue('#pbn')=='Massa inverno',await p.inputValue('#pbn'));
 ok('giorni',await ev(()=>JSON.stringify(Object.entries(PB.p).map(d=>[d[0],d[1].length])))=='[["Push",4],["Pull",3],["Legs",3]]',await ev(()=>JSON.stringify(PB)));
 ok('una riga',await p.locator('.fixl').count()==1);
 // indietro e di nuovo avanti: le modifiche restano
 await p.fill('#pbn','Forza primavera');await p.goBack();await W(500);ok('torna al testo',await lay()=='tab,imt');await p.click('.ffix .btn');await W(400);ok('nome tenuto',await p.inputValue('#pbn')=='Forza primavera');
 // usa con riga fuori: chiede conferma
 await p.click('.ffix .btn');await W(100);ok('avviso',(await p.textContent('.ffix .btn')).startsWith('1 riga'),await p.textContent('.ffix .btn'));
 await p.click('.fixl');await W(400);await sh('4completa');await p.click('.rowb.fxe');await W(400);ok('scegli',await lay()=='tab,imt,pbd,pfx,add',await lay());await sh('5scegli');
 await p.fill('#agq','calf in piedi');await W(200);await p.locator('.agr').first().click();await W(600);ok('torna al foglio',await lay()=='tab,imt,pbd,pfx');await sh('6scelto');
 await p.fill('#fxr','15');await p.click('.fxb .btn');await W(600);
 ok('al suo posto',await ev(()=>PB.p.Legs.map(x=>x.e+x.s+'x'+x.r).join())=='Squat4x8,Leg press3x12,Calf in piedi3x15,Leg curl3x12',await ev(()=>JSON.stringify(PB.p.Legs)));
 ok('barra via',await p.locator('.fixl').count()==0);
 // modifica nella bozza
 await p.click('.exr2:has-text("Leg press")');await W(300);await sh('7modifica');await p.locator('.exed input').first().fill('5');await p.locator('.exed input').first().blur();await W(200);ok('serie bozza',await ev(()=>PB.p.Legs[1].s)==5);
 ok('scheda vera intatta',await ev(()=>JSON.stringify(S.plan))=='{}');
 await p.click('.exed .unf');await W(400);ok('foglio ss',await p.isVisible('.uno'));await p.click('.uno button:has-text("Leg curl")');await W(500);ok('ss bozza',await ev(()=>!!PB.p.Legs[1].ss&&PB.p.Legs[2].e=='Leg curl'));await sh('8ss');
 await p.click('.ffix .btn');await W(900);await sh('9mia');
 ok('usata',await ev(()=>S.pn+'|'+Object.keys(S.plan)+'|'+LAY+'|'+tab+'|'+scrollY)=='Forza primavera|Push,Pull,Legs|tab|scheda|0',await ev(()=>S.pn+'|'+Object.keys(S.plan)+'|'+LAY+'|'+tab+'|'+scrollY));
 ok('bozza via',await ev(()=>localStorage.getItem('ir_pb'))==null);ok('senza passate',!(await ev(()=>(S.old||[]).length)));
 // giorni: apri, menu, rinomina
 ok('Oggi su Push',(await p.textContent('.dc.t')).includes('Push'));
 await p.locator('.dc').nth(1).locator('.dyo').click();await W(300);ok('Pull aperto',await p.locator('.dc').nth(1).locator('.exr2').count()==3);await sh('10aperto');
 await p.locator('.dc').nth(1).locator('.dyo').click();await W(300);ok('Pull chiuso',await p.locator('.dc').nth(1).locator('.exr2').count()==0);
 // pressione lunga
 {const b=await p.locator('.dc').nth(1).locator('.dyo').boundingBox();await p.mouse.move(b.x+60,b.y+20);await p.mouse.down();await W(550);await p.mouse.up();await W(200);ok('pressione lunga',await p.isVisible('.dc .lpm')&&await p.locator('.dc').nth(1).locator('.exr2').count()==0);await sh('11lungo');}
 await p.click('.lpm >> text=Modifica nome');await W(200);await p.fill('#rdn','Schiena');await p.click('.dyh .btn');await W(200);ok('rinominato',await ev(()=>Object.keys(S.plan).join())=='Push,Schiena,Legs');
 // + Giorno
 await p.click('.bt2 >> text=Giorno');await W(400);ok('fuoco sul nome',await ev(()=>document.activeElement.id)=='agn');await p.fill('#agn','Braccia');await p.locator('.agr').nth(2).click();await p.click('.aggo');await W(700);ok('giorno nuovo',await ev(()=>Object.keys(S.plan).join())=='Push,Schiena,Legs,Braccia');ok('aperto',await p.locator('.dc').nth(3).locator('.exr2').count()==1);
 // nome
 await p.click('.hd3 .ibk');await W(200);await sh('12menu');await p.click('.hd3 .lpm >> text=Modifica nome');await W(200);await p.fill('#pnn','Massa');await p.click('.hd3 .btn');await W(200);ok('nome nuovo',await p.textContent('.hd3 h2')=='Massa');
 // allenamenti fatti e cambio
 await ev(()=>{let n=Date.now();S.ses=[5,3,1].map((d,i)=>({t0:n-d*864e5,t1:n-d*864e5+36e5,day:['Push','Schiena','Legs'][i],tot:4,done:4,ok:true}));S.pd=n-6*864e5;S.log=S.ses.map(x=>({d:x.t1,t0:x.t0,e:'Panca piana',g:'Petto',u:'k',s:[{k:80,r:8}]}));save();render()});
 ok('tocca a Braccia',await ev(()=>nextDay())=='Braccia');const st0=await ev(()=>JSON.stringify([streaks().cur,streaks().best,streaks().wk]));
 await p.click('.bt2 >> text=Cambia scheda');await W(500);await sh('13cambia');ok('niente passate',!await p.isVisible('text=Schede passate'));
 await p.click('.sheet .bigc:has-text("mano")');await W(500);await sh('14mano');
 await p.click('text=Scegli esercizi');await W(400);await p.locator('.agr').nth(0).click();await p.locator('.agr').nth(3).click();await p.click('.aggo');await W(700);await sh('15mano');
 ok('bozza due',await ev(()=>PB.p['Giorno A'].length)==2);
 await p.click('.bt2 >> text=Giorno');await W(400);await p.fill('#agn','Push');await p.locator('.agr').nth(5).click();await p.click('.aggo');await W(700);
 // ricarica a metà: la bozza resta
 await p.goBack();await W(500);await p.reload();await W(900);await ev(()=>{tab='scheda';SS='sch';LAY=[];render()});await p.click('.bt2 >> text=Cambia scheda');await W(400);await p.click('.sheet .bigc:has-text("mano")');await W(500);
 ok('bozza ripresa',await ev(()=>Object.keys(PB.p).join())=='Giorno A,Push');await p.click('.ffix .btn');await W(900);await sh('16nuova');
 ok('cambiata',await ev(()=>Object.keys(S.plan).join()+'|'+(S.pn||'')+'|'+S.old.length+'|'+S.old[0].n+'|'+S.old[0].c+'|'+LAY)=='Giorno A,Push||1|Massa|3|',await ev(()=>Object.keys(S.plan).join()+'|'+(S.pn||'')+'|'+S.old.length+'|'+S.old[0].n+'|'+S.old[0].c+'|'+LAY));
 ok('riparte dal primo',await ev(()=>nextDay())=='Giorno A');ok('streak uguale',await ev(()=>JSON.stringify([streaks().cur,streaks().best,0]))==st0.replace(/\d+\]/,'0]'),[st0,await ev(()=>JSON.stringify(streaks()))]);
 ok('storico intatto',await ev(()=>S.log.length+','+S.ses.length)=='3,3');
 // backup andata e ritorno
 ok('backup',await ev(()=>{let c=bkClean(JSON.parse(bkData()));return JSON.stringify([c.plan,c.pn||'',c.pd,c.old,c.nh])==JSON.stringify(JSON.parse(JSON.stringify([S.plan,S.pn||'',S.pd,S.old,S.nh])))}),await ev(()=>{let c=bkClean(JSON.parse(bkData()));return JSON.stringify([c.old,S.old,c.pd,S.pd])}));
 // unione con lo stesso backup: niente doppioni
 ok('unione',await ev(()=>{let a=JSON.stringify([S.plan,S.old,S.nh]);mrg(bkClean(JSON.parse(bkData())));return a==JSON.stringify([S.plan,S.old,S.nh])}));
 ok('unione scheda diversa',await ev(()=>{let k=JSON.stringify(S),b=bkClean(JSON.parse(bkData()));b.plan={X:[{e:'Squat',g:'Quadricipiti',s:3,r:5,u:'',nt:''}]};b.pd=5;b.pn='Altra';b.old=[];mrg(b);let r=Object.keys(S.plan).join()+'|'+S.old.map(o=>o.n);S=JSON.parse(k);return r=='Giorno A,Push|Altra,Massa'}));
 // riprendi
 await p.click('.bt2 >> text=Cambia scheda');await W(400);await p.click('text=Schede passate');await W(500);await sh('17passate');await p.click('text=Riprendi');await W(900);
 ok('ripresa',await ev(()=>S.pn+'|'+Object.keys(S.plan)+'|'+S.old.length+'|'+S.pc+'|'+LAY)=='Massa|Push,Schiena,Legs,Braccia|1|3|',await ev(()=>S.pn+'|'+Object.keys(S.plan)+'|'+S.old.length+'|'+S.pc+'|'+LAY));
 // elimina una passata
 await p.click('.bt2 >> text=Cambia scheda');await W(400);await p.click('text=Schede passate');await W(500);await p.click('.oldc .ibk');await W(150);await p.click('.oldc .ibk');await W(700);ok('passata eliminata',await ev(()=>S.old.length+'|'+LAY)=='0|pcg',await ev(()=>S.old.length+'|'+LAY));await p.goBack();await W(500);
 // elimina scheda
 await p.click('.hd3 .ibk');await W(200);await p.click('text=Elimina scheda');await W(150);await sh('18conferma');await p.click('.lpm .red');await W(400);ok('eliminata',await ev(()=>JSON.stringify(S.plan)+(S.old.length)+(S.pn||''))=='{}0'&&await p.isVisible('h2:text-is("Crea la tua scheda")'));
 ok('streak dopo elimina',await ev(()=>JSON.stringify([streaks().cur,streaks().best,streaks().wk]))==st0);
 await p.reload();await W(700);ok('riavvio',await ev(()=>SBAD)==0);
 ok('errori '+rm,!errs.length,errs)}
 // casi del testo
 const {p}=await L.open({at,ls:{ir:{u:L.user(),plan:{},log:[],ses:[]}}});
 const C=[['Push:\nPanca piana 4x8-10\nPull:\nTrazioni 4x6 recupero 2 min','','Push1,Pull1',0],
 ['Lunedì\nPetto e tricipiti\nPanca piana 4x8\nFrench press 3x10\nMercoledì\nDorso e bicipiti\nTrazioni 4x6\nVenerdì\nGambe\nSquat 5x5','','Petto e tricipiti2,Dorso e bicipiti1,Gambe1',0],
 ['Push\nPetto\nPanca piana 4x8\nTricipiti\nFrench press 3x10\nPull\nDorsali\nTrazioni 4x6\nBicipiti\nCurl bilanciere 3x10','','Push2,Pull2',0],
 ['Programma 2026\nPetto\nPanca piana 4x8\nSpalle\nAlzate laterali 3x15','Programma 2026','Petto1,Spalle1',0],
 ['Panca piana\n4x8\nCroci ai cavi\n3 x 12','','Giorno A2',0],
 ['Giorno A\nPanca piana 4x8\nPlank finché reggi\nTrazioni a corpo libero\nGiorno B\nSquat 4x8\nStretching','','Giorno A1,Giorno B1',3],
 ['Panca e accessori\nPanca piana 5x5\nCroci ai cavi 3x12\n\nSquat day\nSquat 5x5','','Panca e accessori2,Squat day1',0],
 ['Panca piana 4x8, Croci ai cavi 3x12\nAddominali a piacere','','Giorno A2',1],
 ['Push: Panca piana 4x8\nLeg press: 4x10','','Push2',0]];
 for(const [t,n,d,b] of C){const r=await p.evaluate(t=>{let r=parsePlan(t,'Giorno A'),c={};r.out.forEach(o=>c[o.day]=(c[o.day]||0)+1);return [r.name,Object.entries(c).map(x=>x.join('')).join(),r.bad.length,JSON.stringify(r)]},t);ok(t.slice(0,25).replace(/\n/g,'/'),r[0]==n&&r[1]==d&&r[2]==b,r.join(' # '))}
 L.done('out/sk.json');await L.close()})().catch(e=>{console.log('STOP',e.message.slice(0,600));L.done('out/sk.json');process.exit(1)})
