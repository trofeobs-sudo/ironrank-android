// prove delle 23 correzioni che gli altri giri non coprono
const L=require('./lib.js'),SRV=require('./srv.js'),ok=(n,p,i)=>L.ok('correzioni',n,p,i);
const D0=Date.UTC(2026,11,22,17),day=864e5;
const lg=(i,e,g,k,r,x)=>Object.assign({d:D0-i*day+36e5,t0:D0-i*day,e,g,u:'k',s:[{k,r},{k,r}]},x||{}),se=(i,d='Giorno A')=>({t0:D0-i*day,t1:D0-i*day+36e5,day:d,tot:1,done:1,ok:true});
const pl={Push:[{e:'Panca piana',g:'Petto',s:3,r:8,u:''},{e:'Curl manubri',g:'Bicipiti',s:3,r:10,u:''},{e:'Squat',g:'Quadricipiti',s:3,r:8,u:''}],Pull:[{e:'Trazioni assistite',g:'Dorsali',s:2,r:8,u:''}],Legs:[{e:'Squat',g:'Quadricipiti',s:3,r:8,u:''}]};
const mk=(x={})=>Object.assign({u:L.user({wh:[{d:D0-90*day,w:78}]}),plan:JSON.parse(JSON.stringify(pl)),log:[6,4,2].map(i=>lg(i,'Panca piana','Petto',60,8)),ses:[6,4,2].map(i=>se(i)),sesFrom:D0-200*day,frzFrom:20000},x);
(async()=>{const at=D0+2*36e5;
{const o=await L.open({at,ls:{ir:mk()}}),p=o.p;
 let r=await p.evaluate(()=>{sd(0);RD=0;let i=document.createElement('input');i.id='rdn';i.value='Spinta';document.body.prepend(i);renDay(0);i.remove();return{w:W.day,k:Object.keys(S.plan),st:JSON.parse(Store.get('ir_w')||'{}').day}});ok('rinomino il giorno durante l\'allenamento',r.w=='Spinta'&&r.st=='Spinta'&&r.k.join()=='Spinta,Pull,Legs',r);
 r=await p.evaluate(()=>{let e=W.pl[0].e;W.dn={0:1};W.pre={0:1,1:1};swLater(0);return{dn:W.dn,pre:W.pre,last:W.pl[2].e==e}});ok('"Ho un fastidio" segue l\'esercizio spostato',r.dn[2]==1&&r.dn[0]===undefined&&r.last,r);
 r=await p.evaluate(()=>{let t=[];W.d[0]=[{k:50,r:0,ok:0},{k:50,r:-3,ok:0},{k:-5,r:8,ok:0},{k:50,r:8,ok:0},{k:0,r:8,ok:0}];[0,1,2,3,4].forEach(j=>{tick(0,j);t.push(W.d[0][j].ok?1:0)});return t});ok('0 o meno ripetizioni e kg negativi non si spuntano',r.join()=='0,0,0,1,1',r);
 r=await p.evaluate(()=>{S.log.push({d:1,t0:1,e:'Panca piana',g:'Petto',u:'k',s:[{k:0,r:20}]});S.log.push({d:2,t0:2,e:'Isometria collo laterale',g:'Trapezi',u:'s',s:[{k:0,r:300}]});save();let l=S.log.pop(),z=S.log.pop();return[sc(z,z.s[0]),sc(l,l.s[0]),kind({e:'Isometria collo laterale'}),kind({e:'Isometria collo avanti e indietro'})]});ok('0 kg e isometrie del collo non danno rank',r[0]===0&&r[1]===0&&r[2]=='s'&&r[3]=='s',r);await o.ctx.close()}
{const o=await L.open({at,ls:{ir:mk({log:[lg(4,'Trazioni assistite','Dorsali',30,8),lg(2,'Trazioni assistite','Dorsali',20,8)],ses:[se(4),se(2)]})}}),p=o.p;
 let r=await p.evaluate(()=>{let x=S.plan.Pull[0],a=sugW(x);let b=[pst().vol,prCount(),exv(S.log[0],S.log[0].s[0])<exv(S.log[1],S.log[1].s[0]),lsPk(x.e)];sd(1);W.dn={0:1};let c=sugEff(0);sugDown(0);let D=exData(exKey('Trazioni assistite'));return{a:[a.k,a.lab,a.msg],b,c:[c.k,c.lab],d:W.d[0][0].k,D:[D.best.s.k,D.as]}});ok('assistiti: meno aiuto = meglio, nessun volume',r.a[0]==17.5&&r.a[1]=='Meno aiuto'&&r.b[0]==0&&r.b[1]==1&&r.b[2]&&r.b[3]==0&&r.c[0]==25&&r.d==25&&r.D[0]==20,r);
 for(const lang of['en','es','fr','de','pt']){r=await p.evaluate(async l=>{S.u.lg=l;try{lgSet&&0}catch(e){}LANG=lgRes();W.dn={};W.sx=0;W.ci=0;W.pre={0:1};render();await new Promise(r=>setTimeout(r,150));return document.querySelector('#app').innerText},lang);ok('assistiti tradotto '+lang,!/aiuto|scorsa|sale\b/.test(r),r.slice(0,500))}
 ok('nessun errore',!o.errs.length,o.errs);await o.ctx.close()}
{const o=await L.open({at,ls:{ir:mk()}}),p=o.p;
 let r=await p.evaluate(()=>{HE={i:1};heRm();return{n:S.ses.length,l:S.log.length,t:pst().ses}});ok('tolgo l\'unico esercizio: va via anche l\'allenamento',r.n==2&&r.l==2&&r.t==2,r);
 r=await p.evaluate(({l,s})=>{let B=JSON.parse(bkData());B.data.log.unshift(l);B.data.ses.push(s);B.data.nts={squat:'sedile 4'};BI=bkClean(B);bkApply(1);return{o:S.ses.map(x=>x.t0),nt:S.nts}},{l:lg(20,'Squat','Quadricipiti',90,5),s:se(20)});ok('Unisci: sedute in ordine e note',r.o.length==3&&r.o.every((x,i)=>!i||x>r.o[i-1])&&r.nt.squat,r);
 const tx=[['Leg press: 4x10','Leg press',4,10],['4x8 Panca piana','Panca piana',4,8],['Panca piana 80kg 4x8','Panca piana',4,8],['Panca piana: 3x12','Panca piana',3,12],['3 serie da 10 Squat','Squat',3,10],['Squat: 5x5 rec 3 min','Squat',5,5]];
 for(const[t,e,s,q]of tx){r=await p.evaluate(t=>parsePlan('Push:\n'+t,'G'),t);ok('incollo "'+t+'"',r.out.length==1&&r.out[0].e==e&&r.out[0].s==s&&r.out[0].r==q&&r.out[0].day=='Push',r)}
 r=await p.evaluate(()=>parsePlan('Lunedì: Panca piana 4x8, Croci ai cavi 3x12\nMartedì: 4x8 Squat\n1:\n','G'));ok('incollo giorno e esercizi sulla stessa riga',r.out.map(o=>o.day+o.e).join()=='LunedìPanca piana,LunedìCroci ai cavi,MartedìSquat',r);
 await o.ctx.close()}
{// due telefoni, stesso account
 const sv=SRV();sv.now=()=>Date.now();const bs=sv.route;const a=await L.open({at,ls:{ir:mk()},srv:bs});
 await a.p.evaluate(async()=>{AUV.em='p@x.it';AUV.pw='password12';await auSignup();await new Promise(r=>setTimeout(r,500));await obUp(1)});const bk=()=>Object.values(sv.bk)[Object.values(sv.bk).length-1];
 ok('ordine dei giorni salvato online',bk().data.po&&bk().data.po.join()=='Push,Pull,Legs',bk().data.po);
 // il server vero (jsonb) riordina le chiavi
 bk().data.data.plan=Object.fromEntries(Object.entries(bk().data.data.plan).sort((x,y)=>x[0].length-y[0].length||(x[0]<y[0]?-1:1)));
 const b=await L.open({at,srv:bs});let r=await b.p.evaluate(async()=>{let j=await auF('POST','/auth/v1/token?grant_type=password',{email:'p@x.it',password:'password12'});await auDone(j,'login');await new Promise(r=>setTimeout(r,300));return{k:Object.keys(S.plan),em:AM.acc.em,n:S.log.length}});ok('telefono nuovo: giorni nell\'ordine giusto',r.k.join()=='Push,Pull,Legs'&&r.n==3,r);
 await b.p.evaluate(async()=>{await obUp(1)});
 r=await a.p.evaluate(async()=>{HE={i:0};heRm();S.log.push({d:Date.now(),t0:Date.now(),e:'Squat',g:'Quadricipiti',u:'k',s:[{k:100,r:5}]});save();await obUp();return[S.log.length,OBK().e]});ok('esercizio cancellato: non torna dalla copia online',r[0]==3&&!r[1]&&bk().data.data.log.length==3,r);
 r=await b.p.evaluate(async()=>{S.plan.Extra=[{e:'Squat',g:'Quadricipiti',s:3,r:5,u:''}];save();await obUp();return[S.log.length,S.ses.length]});ok('secondo telefono: riceve l\'allenamento del primo',r[0]>=4,r);
 r=await a.p.evaluate(async()=>{S.u.w=80;save();await obUp();return Object.keys(S.plan)});ok('scheda cambiata sull\'altro telefono: arriva',r.includes('Extra'),r);
 r=await a.p.evaluate(async()=>{__adv(5*36e5);S.u.w=81;save();await obUp();return[OBK().e,AM.acc&&AM.acc.em,AM.acc&&AM.acc.pv]});ok('sessione rinnovata: l\'account resta collegato',!r[0]&&r[1]=='p@x.it',r);
 const n0=bk().data.data.log.length;r=await a.p.evaluate(async()=>{SDEL='all';let t=vDel();rs('all','x');S={u:{n:'Nuovo',w:70,sx:'m',a:30,g:'Forza',wh:[]},plan:{A:[{e:'Squat',g:'Quadricipiti',s:3,r:5,u:''}]},log:[],ses:[]};save();await obUp(1);return{t:/resta nel tuo account/.test(t),em:AM.acc&&AM.acc.em}});
 ok('Cancella tutto: la copia online resta',r.t&&!r.em&&Object.values(sv.bk).some(x=>x.data.data.log.length==n0&&x.data.data.u.n!='Nuovo'),[r,Object.values(sv.bk).map(x=>[x.data.data.u.n,x.data.data.log.length])]);
 // dati rovinati: dopo il profilo nuovo si ritrova la copia online
 await b.p.evaluate(async()=>{await obUp(1);Store.set('ir','{"u":{"n":"Pro')});await b.p.reload();await b.p.waitForFunction(()=>typeof S!='undefined'&&typeof obUp=='function');await b.p.waitForTimeout(300);
 r=await b.p.evaluate(async()=>{let bad=Store.get('ir_bad');S.u={n:'Prova',w:78,sx:'m',a:27,g:'Forza',wh:[]};save();await obUp(1);return{bad,n:S.log.length,l:OBK().lost}});ok('dati rovinati: ritrovo lo storico dalla copia online',r.bad&&r.n>=4&&!r.l,r);
 ok('nessun errore',!a.errs.length&&!b.errs.length,[a.errs,b.errs]);await a.ctx.close();await b.ctx.close()}
L.done('out/fix.json');await L.close()})().catch(e=>{console.log(e);process.exit(1)});
