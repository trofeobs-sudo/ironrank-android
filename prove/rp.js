const {go,ex,lg,st,at}=require('./w1.js'),L=require('./lib.js'),ok=(n,p,i)=>L.ok('rp',n,p,i);const D=864e5;
(async()=>{
 const P=[ex('Panca piana','Petto',4,8),ex('Lat machine','Dorsali',3,10),ex('Croci ai cavi','Petto',3,12),ex('Curl bilanciere','Bicipiti',2,10)];
 const s=(k,r,n)=>Array(n).fill(0).map(()=>({k,r}));
 const LG=d=>[lg('Panca piana','Petto',d,s(80,8,4)),lg('Lat machine','Dorsali',d,s(60,10,3)),lg('Croci ai cavi','Petto',d,s(5,12,3)),lg('Curl bilanciere','Bicipiti',d,s(30,10,2))];
 let r=await go(st(P,LG(4))),{p}=r;await r.start();
 const tt=()=>r.w(()=>Math.round((T.end-Date.now())/1000)),B=n=>p.click('#tm .tmb >> nth='+n);
 await r.tick(0,0);ok('base 90',Math.abs(await tt()-90)<=2,await tt());await B(1);await B(1);await B(1);ok('135',Math.abs(await tt()-135)<=2,await tt());
 await r.tick(0,1);ok('serie dopo 135',Math.abs(await tt()-135)<=2,await tt());await B(2);await p.waitForTimeout(100);
 await r.tick(0,2);ok('dopo Salta 135',Math.abs(await tt()-135)<=2,await tt());
 await p.reload();await p.waitForTimeout(700);await B(0);ok('dopo ricarica -15: 120',await r.w(()=>S.rst['panca piana'])==120,await r.w(()=>JSON.stringify([S.rst,W.rt])));
 await r.w(()=>{T.end=Date.now()+20000;rest(1,T.end)});await B(0);ok('-15 a fine corsa non insegna',await r.w(()=>S.rst['panca piana'])==120);
 await r.w(()=>{W.ci=1;render()});await r.tick(1,0);ok('altro esercizio 90',Math.abs(await tt()-90)<=2,await tt());
 await r.w(()=>{W.d[1][1].t='r';render()});await r.tick(1,1);ok('riscaldamento 60',Math.abs(await tt()-60)<=2,await tt());await B(1);ok('riscaldamento non insegna',await r.w(()=>!S.rst['lat machine']));
 await r.w(()=>{W.rt={e:'panca piana',s:120};rtAdd(-15);rtAdd(-15)});ok('tornato al normale: tolto',await r.w(()=>!('panca piana' in S.rst)));
 await r.w(()=>{S.rst={'panca piana':135,x:5,y:'z',z:900}});ok('backup',await r.w(()=>JSON.stringify(bkS(bkClean(JSON.parse(JSON.stringify(S)))).rst))=='{"panca piana":135}',await r.w(()=>JSON.stringify(bkClean(JSON.parse(JSON.stringify(S))).rst)));
 await r.w(()=>{S.u.g='Forza'});ok('scelta vince su obiettivo',await r.w(()=>restE({e:'Panca Piana'})+','+restE({e:'Squat'}))=='135,120');
 ok('errori',!r.errs.length,r.errs);
 // schermata di blocco
 r=await go(st(P,LG(4)),{init:1});p=r.p;await r.start();
 let z=await r.w(()=>{window.__q=JSON.stringify([{a:'ok',ei:0,j:0,k:80,r:8,nx:0,end:Date.now()+90000},{a:'rest',end:Date.now()+105000,add:1}]);lsPull();return JSON.stringify([W.d[0][0].ok,S.rst,lsState().rx,lsState().ex[0].rs,lsState().ex[1].rs])});ok('blocco',z=='[1,{"panca piana":105},0,105,90]',z);
 // pause
 const sg=async(log,o={},pl=P)=>{let q=await go(st(pl,log,o.u));await q.start();let v=await q.w(()=>W.pl.map((x,i)=>{let g=sugEff(i);return g?g.a+' '+g.k:'-'}).join('|'));return[v,q]};
 for(const [d,e] of [[4,'up 82.5|up 62.5|up 6|up 31'],[20,'up 82.5|up 62.5|up 6|up 31'],[21,'down 75|down 57.5|eq 5|down 29'],[27,'down 75|down 57.5|eq 5|down 29'],[28,'down 72.5|down 55|eq 5|down 27'],[200,'down 72.5|down 55|eq 5|down 27']]){let[v,q]=await sg(LG(d));ok('pausa '+d,v==e,v);
  if(d==28){await q.sh('pausa');let b=await q.w(()=>JSON.stringify([ovd().i,rk('Petto').i]));await q.p.click('.sgu');ok('usa',await q.w(()=>W.d[0].map(s=>s.k).join())=='72.5,72.5,72.5,72.5');await q.p.click('.sgw2');await q.p.waitForTimeout(300);ok('msg',/Lunga pausa: oggi 72,5 kg invece di 80\./.test(await q.p.textContent('body')));await q.sh('pausa2');ok('rank fermo',b==await q.w(()=>JSON.stringify([ovd().i,rk('Petto').i])));
   for(let j=0;j<4;j++)await q.tick(0,j);await q.p.click('text=Completa');await q.p.waitForTimeout(200);ok('dopo il primo, stesso muscolo resta in pausa',await q.w(()=>sugEff(2).a+pauOf(W.pl[2],S.log.find(l=>l.e=='Croci ai cavi').d,W.t0))=='eq0.1',await q.w(()=>JSON.stringify(sugEff(2))));
   for(const l of ['en','es','fr','de','pt'])console.log(l,await q.p.evaluate(l=>{S.u.lg=l;lgApply();return sugW(S.plan.A[0],W.t0).msg+' '+sugW(S.plan.A[2],W.t0).msg+' / '+GA.peso().t.slice(0,160)},l))}
  ok('err',!q.errs.length,q.errs)}
 {let[v]=await sg([...LG(40),lg('Panca piana','Petto',2,s(72.5,8,4))]);ok('tornato: sale; croci e altri ancora in pausa',v=='up 75|down 55|eq 5|down 27',v)}
 {let[v]=await sg([lg('Panca piana','Petto',40,s(80,8,4)),...[33,26,19,12,5].map(d=>lg('Croci ai cavi','Petto',d,s(5,12,3)))]);ok('muscolo allenato: niente pausa',/^up 82.5/.test(v),v)}
 {let[v]=await sg([lg('Trazioni assistite','Dorsali',30,s(20,8,3))],{},[ex('Trazioni assistite','Dorsali',3,8)]);ok('assistite',v=='down 25'||v=='down 27.5'||v=='down 26',v)}
 {let[v]=await sg([lg('Panca piana','Petto',30,s(100*.45359237*2,8,4))],{u:{un:'lb'}});ok('lb',/^down/.test(v)&&Math.abs(+v.split('|')[0].slice(5)/.45359237-180)<.01,v)}
 L.done('out/rp.json');await L.close()})().catch(async e=>{console.log(e.stack.slice(0,900));await L.close()});
