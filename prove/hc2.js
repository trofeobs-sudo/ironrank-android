// lettura e riprove (come samsung-health/hc.js, adattato alla finestra nuova). LIB=.../prova-2.0.5/lib.js node hc.js
const L=require('./lib.js');const at=new Date('2026-12-23T18:30:00+01:00').getTime();
const u=L.user(),base=(x={})=>({ir:{u:{...u,...(x.u||{})},plan:{Petto:[{e:'Panca piana',g:'Petto',s:3,r:8}]},log:[],ses:[],steps:x.steps||{}},...(x.hc?{ir_hc:'1'}:{})});
const K='2026-12-23',full=p=>({giorni:{[K]:{passi:p,minuti:119,kcal:816},'2026-12-22':{passi:9000}},fino:at-6e5});
async function boot(ls,mode,x={}){let {p,errs}=await L.open({at,ls,loc:x.loc});
 // il ponte arriva dopo l'avvio: si imita l'app chiamando hcSync come fa lei
 await p.evaluate(m=>{window.C=[];window.M=m;window.IronRankNative={
  healthRead:n=>{C.push(n);let m=M.shift?M.shift():M;if(m===undefined)m=window.LAST;window.LAST=m;return m=='hang'?new Promise(()=>{}):m&&m.err?Promise.reject({code:m.err}):Promise.resolve(m)},
  healthConnect:()=>{let m=window.CM;return m.err?Promise.reject({code:m.err}):Promise.resolve(m)}}},mode);
 return {p,errs}}
const home=p=>p.evaluate(()=>document.querySelector('#app').innerText),st=p=>p.evaluate(()=>({s:S.steps['2026-12-23'],C,HCOK,HCB,k:localStorage.getItem('ir_hc')}));
const sync=p=>p.evaluate(()=>hcSync());
const T={
async base(){let {p,errs}=await boot(base({hc:1}),[full(3400),full(3450)]);
 L.ok('avvio','niente Collega se già collegato',!/La tua salute/.test(await home(p)));
 await sync(p);let r=await st(p);L.ok('lettura','prima lettura 7 giorni',r.C[0]==7,r);L.ok('lettura','passi salvati',r.s==3400,r);L.ok('lettura','a schermo',/3[.,]?400/.test(await home(p)));
 await sync(p);r=await st(p);L.ok('lettura','seconda solo oggi',r.C[1]==1,r);L.ok('lettura','aggiornata',r.s==3450);
 await p.evaluate(()=>__adv(31*6e4));await sync(p);r=await st(p);L.ok('lettura','dopo 30 min di nuovo 7',r.C[2]==7,r);
 L.ok('errori','nessuno',!errs.length,errs)},
async ritenta(){let {p}=await boot(base({hc:1,steps:{[K]:2000}}),[{err:'lettura'},{err:'errore'},full(3400)]);await sync(p);L.ok('ritenta','valore vecchio resta',(await st(p)).s==2000);await p.waitForTimeout(3000);let r=await st(p);L.ok('ritenta','riuscita alla terza',r.s==3400&&r.C.length==3&&r.HCOK==1,r);await p.waitForTimeout(5500);L.ok('ritenta','poi si ferma',(await st(p)).C.length==3)},
async limite(){let {p}=await boot(base({hc:1}),{err:'errore'});await sync(p);await p.waitForTimeout(9000);let r=await st(p);L.ok('ritenta','al massimo 4 letture',r.C.length==4,r);L.ok('ritenta','resta collegato',r.HCOK==1)},
async parziale(){let {p}=await boot(base({hc:1}),[{...full(3400),parziale:true},full(3401)]);await sync(p);await p.waitForTimeout(900);let r=await st(p);L.ok('parziale','salva e rilegge tutto',r.s==3401&&r.C.join()=='7,7',r)},
async doppia(){let {p}=await boot(base({hc:1}),'hang');await p.evaluate(()=>{hcSync();hcSync();hcTick()});let r=await st(p);L.ok('doppia','una lettura alla volta',r.C.length==1,r);
 await p.evaluate(f=>{window.CM=f;return hcConnect('s')},full(3500));r=await st(p);L.ok('doppia','Collega passa anche se una lettura è bloccata',r.s==3500&&!r.HCB,r)},
async revoca(){let {p}=await boot(base({hc:1}),{err:'no'});await sync(p);let r=await st(p);L.ok('revoca','torna Collega',r.HCOK==0&&r.k==null&&/La tua salute/.test(await home(p)),r);await p.waitForTimeout(800);L.ok('revoca','non insiste',(await st(p)).C.length==1)},
async connetti(){let {p}=await boot(base(),full(1));L.ok('connetti','prima c\'è Collega',/La tua salute/.test(await home(p)));
 await p.evaluate(()=>{window.CM={giorni:{}};return hcConnect('s')});
 await p.evaluate(f=>{window.CM=f;return hcConnect('s')},full(3400));L.ok('connetti','collegato',/Sei connesso/.test(await p.textContent('#toast')));L.ok('connetti','resta in memoria',(await st(p)).k=='1');
 await p.evaluate(()=>{window.CM={err:'denied'};return hcConnect('s')});L.ok('connetti','negato',/permesso/.test(await p.textContent('#toast'))&&(await st(p)).HCOK==0)},
async scrive(){let {p}=await boot(base({hc:1}),[full(3400)]);await p.evaluate(()=>{PSE=1;render()});L.ok('a mano','modulo senza Collega',!/La tua salute/.test(await home(p)));await p.fill('#stp','1234');await sync(p);L.ok('a mano','il campo non si tocca',await p.inputValue('#stp')=='1234')},
async cancella(){let {p,errs}=await boot(base({hc:1}),[full(3400)]);await sync(p);await p.evaluate(()=>rs('all'));let r=await p.evaluate(()=>[HCOK,localStorage.getItem('ir_hc'),hcSync.full]);L.ok('cancella','scollegato',r[0]==0&&r[1]=='0'&&!r[2],r);await sync(p);L.ok('cancella','nessun errore senza profilo',!errs.length,errs)},
async kcal(){let {p}=await boot(base({hc:1}),[{giorni:{[K]:{passi:1,kcalTot:2000,kcalBmr:1500}}}]);await sync(p);L.ok('kcal','totali meno basali',await p.evaluate(()=>S.kcal['2026-12-23'])==500)}};
(async()=>{let r=await Promise.allSettled(Object.entries(T).map(([n,f])=>f().catch(e=>L.ok('crash',n,false,e.message))));L.done('out/hc.json');process.exit()})();
