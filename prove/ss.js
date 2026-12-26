const {go,ex,lg,st,at}=require('./w1.js');const L=require('./lib.js');const ok=(n,p,i)=>L.ok('ss',n,p,i);
const P=()=>[ex('Panca piana','Petto',3,8,{k:80}),ex('Croci ai cavi','Petto',3,12),ex('Rematore bilanciere','Dorso medio',3,8),ex('Curl bilanciere','Bicipiti',3,10),ex('Cyclette','Cardio',1,20,{u:'min'})];
const names=()=>JSON.stringify(S.plan.A.map(x=>x.e.split(' ')[0]+(x.ss?'+':'')));
const parts={
a:async()=>{const r=await go(st(P(),[lg('Panca piana','Petto',4,[{k:80,r:8}])]),{init:1}),{p}=r;
 await r.w(()=>{tab='scheda';SS='sch';render()});await p.click('.exr2:has-text("Panca piana")');await p.waitForTimeout(200);
 ok('nessuno',(await p.textContent('.unf'))=='Nessuno');await p.click('.unf');await p.waitForTimeout(300);
 ok('cardio escluso',!(await p.textContent('.uno')).includes('Cyclette'));
 await p.click('.uno button:has-text("Rematore bilanciere")');await p.waitForTimeout(600);
 ok('unita',await r.w(names)=='["Panca+","Rematore","Croci","Curl","Cyclette"]',await r.w(names));
 ok('foglio chiuso',!await p.$('.uno'));await r.sh('ss1');
 await p.click('.exr2:has-text("Curl")');await p.waitForTimeout(200);await p.click('.unf');await p.waitForTimeout(300);
 ok('già in superserie',(await p.$$('.uno button:disabled')).length==2);await r.sh('ss1b');await p.goBack();await p.waitForTimeout(500);ok('indietro chiude',!await p.$('.uno'));
 await p.click('.exr2:has-text("Rematore")');await p.waitForTimeout(200);ok('mostra il compagno',(await p.textContent('.unf'))=='Panca piana');
 await p.click('[aria-label="Sposta giù"]');await p.waitForTimeout(200);
 ok('coppia giù',await r.w(names)=='["Croci","Panca+","Rematore","Curl","Cyclette"]',await r.w(names));
 await p.click('[aria-label="Sposta su"]');await p.waitForTimeout(200);ok('scambio',await r.w(names)=='["Croci","Rematore+","Panca","Curl","Cyclette"]',await r.w(names));
 await p.click('[aria-label="Sposta su"]');await p.waitForTimeout(200);ok('coppia su',await r.w(names)=='["Rematore+","Panca","Croci","Curl","Cyclette"]',await r.w(names));
 ok('pannello segue',await p.$eval('.exr2.o',e=>e.textContent.includes('Rematore')));
 await p.reload();await p.waitForTimeout(700);ok('salvata',await r.w(names)=='["Rematore+","Panca","Croci","Curl","Cyclette"]');
 await r.w(()=>{window.dayIntro=()=>0;sd(0)});await p.waitForTimeout(500);
 ok('parte',!!await p.$('.wss2')&&await r.w(()=>W.ci==0&&!!W.ss[0]));
 await p.locator('[aria-label^="kg serie 1" i]').first().fill('70');await p.locator('[aria-label^="Ripetizioni serie 1" i]').first().fill('8');await r.tick(0,0);
 ok('al secondo senza recupero',await r.w(()=>W.ci==1&&!document.body.classList.contains('tmr')),await r.w(()=>JSON.stringify([W.ci,document.body.className,W.d[0],$('#toast').textContent])));
 ok('stato blocco',await r.w(()=>JSON.stringify(lsState().ex.map(x=>x.pt)))=='[1,0,null,null,null]',await r.w(()=>JSON.stringify(lsState().ex.map(x=>x.pt))));
 await r.tick(1,0);ok('recupero e torna',await r.w(()=>W.ci==0&&document.body.classList.contains('tmr')));await r.sh('ss2');
 await r.w(()=>{stopT();swSkip(1)});await p.waitForTimeout(200);await r.w(()=>{W.ci=0;render()});ok('saltato: normale',!await p.$('.wss2'));
 await r.tick(0,1);ok('resta sul primo',await r.w(()=>W.ci==0&&document.body.classList.contains('tmr')),await r.w(()=>JSON.stringify([W.ci,document.body.className,W.d[0],W.d[1],W.sk])));
 await r.w(()=>{stopT();W.ci=0;swLater(0)});ok('più tardi senza errori',await r.w(()=>W.pl.length==5&&ssPart(4)==null));
 await r.w(()=>{for(let k=0;k<5;k++){W.ci=k;render()}});
 await r.w(()=>{W.sk={};W.ci=1;render()});await p.click('.exm');await p.waitForTimeout(200);ok('menu',!(await p.textContent('.xmn')).includes('Riscaldamento'));
 ok('errori a',!r.errs.length,r.errs)},
b:async()=>{const r=await go(st(P(),[]));const o=await r.w(()=>{const bad=[],R=n=>Math.floor(Math.random()*n),J=JSON.stringify,E=a=>J(a.map(x=>[x.e,x.ss]));
  for(let q=0;q<2000;q++){let a=S.plan.A;while(a.length<4)a.push({e:'N'+q+'-'+a.length,g:'Petto',s:3,r:8,nt:''});
   const i=R(a.length),op=['mv','mv','ss','ss','rm','k','add'][R(7)],b4=E(a),n4=a.filter(x=>x.ss).length,x=a[i];
   if(op=='mv')mv(0,i,R(2)?1:-1);
   if(op=='ss'&&kind(x)!='min'){const k=R(a.length+1)-1,y=a[k],busy=y&&k!=ssW(a,i)&&ssW(a,k)>=0;
    if(k!=i&&!busy&&!(y&&kind(y)=='min')){SSP=[0,i];ssSet(k);const w=ssW(a,a.indexOf(x));if((a[w]||null)!==(y||null))bad.push(['ss',b4,i,k])}}
   if(op=='rm')rmEx(0,i);
   if(op=='k')exKind(0,i,['','min','s','nl'][R(4)]);
   if(op=='add')a.push({e:'Z'+q,g:'Petto',s:3,r:8,nt:''});
   a=S.plan.A;const c=E(a);ssFix(a);if(c!=E(a))bad.push([op,b4,c]);
   if(new Set(a.map(z=>z.e)).size!=a.length)bad.push(['doppio',c]);
   if((op=='mv'||op=='add')&&a.filter(z=>z.ss).length!=n4)bad.push([op+' persa',b4,c]);
   if(a.length>9)a.splice(0,a.length,...a.slice(0,3).map(z=>{delete z.ss;return z}));
   PLO.A=1;tab='scheda';SS='sch';if(q%20==0){render();if(document.querySelectorAll('.uni').length!=S.plan.A.filter(z=>z.ss).length)bad.push(['disegno',E(S.plan.A)])}}
  return bad.slice(0,3)});ok('2000 mosse a caso',!o.length,o);ok('errori b',!r.errs.length,r.errs)},
c:async()=>{for(const l of ['it','en','es','fr','de','pt']){const pl=P();pl[0].ss=1;const r=await go(st(pl,[],{lg:l}),{w:320,h:760}),{p}=r;
 await r.w(()=>{tab='scheda';SS='sch';EE=[0,0];render()});await p.waitForTimeout(200);
 const out=()=>r.w(()=>[...document.querySelectorAll('.uni *,.uno *,.exed *')].filter(e=>{let b=e.getBoundingClientRect();return b.width&&(b.right>innerWidth||b.left<0)}).map(e=>e.className+e.textContent.slice(0,30)));
 ok(l+' scheda',!(await out()).length,await out());await r.sh('ssl-'+l);
 await r.w(()=>ssOpen(0,3));await p.waitForTimeout(300);ok(l+' foglio',!(await out()).length,await out());await r.sh('ssf-'+l);
 if(l!='it'){const t=await p.textContent('.sheet')+await p.textContent('.uni');ok(l+' tradotto',!/Nessuno|Già in/.test(t),t.slice(0,200))}
 ok('err '+l,!r.errs.length,r.errs);await r.ctx.close()}}};
(async()=>{let k=process.argv[2];await parts[k]();L.done('out/ss'+k+'.json');await L.close()})().catch(async e=>{console.log(e.message.slice(0,1200));await L.close()});
