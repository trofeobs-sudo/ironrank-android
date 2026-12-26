const {go,ex,lg,st,at}=require('./w1.js');const L=require('./lib.js');const ok=(n,p,i)=>L.ok('w2',n,p,i);
const LANGS=['it','en','es','fr','de','pt'];
const parts={
 a:async()=>{ // superserie + riscaldamento + eq + fastidio + schermata di blocco
  const P=[ex('Panca piana','Petto',3,10),ex('Rematore bilanciere','Dorso medio',3,10),ex('Curl bilanciere','Bicipiti',2,10)];
  const LG=[lg('Panca piana','Petto',8,[{k:80,r:10},{k:80,r:8},{k:80,r:7}]),lg('Panca piana','Petto',4,[{k:80,r:10},{k:80,r:9},{k:80,r:7}],{w:[{k:40,r:10,t:'r'}]}),lg('Rematore bilanciere','Dorso medio',4,[{k:40,r:10},{k:50,r:10},{k:60,r:10}])];
  let r=await go(st(P,LG),{init:1}),{p}=r;await r.start();
  ok('resta: 80 senza abbassare le rip',await r.w(()=>{sgUse(0);let x=JSON.stringify(W.d[0].map(s=>s.r));sgUse(0);return x})=='[10,10,10]',await r.w(()=>JSON.stringify([sugEff(0),W.d[0]])));
  await r.w(()=>{W.sx=0;render()});await p.click('.dnb');await p.waitForTimeout(150);
  ok('fastidio',await r.w(()=>W.d[0].every(s=>s.k==75&&s.o.k==80)),await r.w(()=>JSON.stringify(W.d[0])));await r.sh('dn');
  await r.w(()=>{W.d[0].unshift({k:40,r:10,ok:0,t:'r'},{k:60,r:5,ok:0,t:'r'});W.ss={0:1};render()});await p.waitForTimeout(200);
  ok('riscaldamento + s.o',await r.w(()=>W.d[0].length==5&&W.d[0][0].t=='r'&&!!W.d[0][2].o&&!!W.ss[0]),await r.w(()=>JSON.stringify([W.d[0],W.ss])));await r.sh('ss');
  for(let j=2;j<5;j++){await r.tick(0,j);await r.tick(1,j-2);await r.w(()=>{stopT();render()})}
  ok('superserie non chiude',await r.w(()=>!W.f[0]&&!W.f[1]));
  await r.w(()=>{fin(0);fin(1)});await p.waitForTimeout(100);
  await p.fill('[aria-label^="kg serie 1" i]','20');await p.fill('[aria-label^="Ripetizioni serie 1"]','10');await r.tick(2,0);
  ok('serie dopo riempita',await r.w(()=>W.d[2][1].k=='20'&&W.d[2][1].r=='10'));
  // ultima dalla schermata di blocco
  await r.w(()=>{window.__q=JSON.stringify([{a:'ok',ei:2,j:1,nx:-1,end:Date.now()+9e4}])});
  let e=await r.w(()=>{try{lsPull(1);return ''}catch(e){return e.message}});await p.waitForTimeout(200);
  ok('fine dal blocco',await r.w(()=>W.f[2]==1)&&!!await p.$('.fin2'),[e,await r.w(()=>window.__e)]);
  ok('err a',!r.errs.length,r.errs)},
 b:async()=>{ // ultima = superserie; assistiti; lb; scambio
  const P=[ex('Trazioni assistite','Dorsali',3,8),ex('Panca piana','Petto',2,8),ex('Rematore bilanciere','Dorso medio',2,8)];
  const LG=[lg('Trazioni assistite','Dorsali',4,[{k:40,r:8},{k:30,r:8},{k:30,r:8}]),lg('Panca piana','Petto',4,[{k:60,r:8},{k:61.235,r:8}]),lg('Rematore bilanciere','Dorso medio',3,[{k:50,r:8},{k:50,r:8}]),lg('Lento avanti manubri','Spalle',3,[{k:20,r:8},{k:22,r:8}])];
  let r=await go(st(P,LG,{un:'lb',lg:'en'})),{p}=r;await r.start();
  let g=await r.w(()=>JSON.stringify([sugEff(0).k,assOf('Trazioni assistite')]));await p.click('.sgu');await r.sh('lb');
  ok('assistiti: solo le più leggere',await r.w(()=>!W.d[0][0].o&&!!W.d[0][1].o&&!!W.d[0][2].o&&W.d[0][1].k<30),[g,await r.w(()=>JSON.stringify(W.d[0]))]);
  await r.w(()=>{W.ci=0;swOpen(0);});await p.waitForTimeout(300);await r.w(()=>swApply('Panca inclinata manubri','Petto'));await p.waitForTimeout(500);await r.w(()=>swUndo(0));ok('annulla cambio tiene Usa',await r.w(()=>!!W.d[0][1].o));
  await r.w(()=>{W.d[0].forEach((s,j)=>{if(j<2)s.ok=1});render()});await r.tick(0,2);await r.w(()=>fin(0));
  await r.w(()=>{W.ss={1:1};W.ci=1;render()});await r.tick(1,0);await r.tick(2,0);await r.w(()=>{stopT();render()});await r.tick(1,1);ok('A finita, B no',await r.w(()=>!W.sum&&!document.querySelector('.fin2')));await r.tick(2,1);await p.waitForTimeout(200);
  ok('ultima superserie: chiude tutte e due',await r.w(()=>W.f[1]&&W.f[2]&&S.log.filter(l=>l.t0==W.t0).length==3)&&!!await p.$('.fin2'));await r.sh('ss2');let q=await r.w(()=>JSON.stringify([W.f,W.ci]));
  ok('err b',!r.errs.length,r.errs)},
 c:async()=>{for(const l of LANGS){const P=[ex('Panca piana','Petto',5,8),ex('Lat machine','Dorsali',3,10)];const LG=[lg('Panca piana','Petto',4,[{k:102.5,r:8},{k:102.5,r:8},{k:100,r:8},{k:102.5,r:8},{k:102.5,r:8}])];
  let r=await go(st(P,LG,{lg:l,un:l=='de'?'lb':'kg'}),{w:l=='de'||l=='fr'?320:360,h:640}),{p}=r;await r.start();
  let o=()=>p.evaluate(()=>[...document.querySelectorAll('.sgr2 *,.fin2 *,#tm *,.agbar *,.tmk *')].filter(e=>{let b=e.getBoundingClientRect();return b.width&&(b.right>innerWidth||b.left<0||(!e.classList.contains('sgu')&&e.scrollWidth>e.clientWidth+1&&getComputedStyle(e).display!='inline'))}).map(e=>e.className+':'+e.textContent));
  ok(l+' usa',!(await o()).length,await o());await p.click('.sgu');ok(l+' usata',!(await o()).length,await o());
  await r.w(()=>{W.d[0].forEach((s,j)=>{if(j)s.ok=0});});await r.tick(0,0);await p.waitForTimeout(100);ok(l+' tm',!(await o()).length,await o());await r.sh('l-'+l+'1');
  await p.focus('.kgw input >> nth=4');await p.waitForTimeout(400);ok(l+' tmk',!(await o()).length,await o());await r.sh('l-'+l+'k');
  await r.w(()=>{stopT();W.sk={1:1};W.d[0].forEach((s,j)=>{s.ok=j<4?1:0});document.activeElement.blur();render()});await r.tick(0,4);await p.waitForTimeout(300);await r.sh('l-'+l+'2');ok(l+' fin',!(await o()).length&&!!await p.$('.fin2'),await o());
  await p.click('.f2b');await p.waitForTimeout(300);await p.click('.agr:not(.ind)');await p.waitForTimeout(150);await r.sh('l-'+l+'3');ok(l+' agbar',!(await o()).length,await o());ok('err '+l,!r.errs.length,r.errs);await r.ctx.close()}},
 d:async()=>{ // animazioni accese: il timer sale, scende con la tastiera, risale
  let r=await go(st([ex('Panca piana','Petto',3,8),ex('Lat machine','Dorsali',3,8)],[lg('Panca piana','Petto',4,[{k:60,r:8},{k:60,r:8},{k:60,r:8}])]),{rm:0,wait:5500}),{p}=r;await r.start();await p.waitForTimeout(1200);
  const y=()=>r.w(()=>{let b=$('#tm').getBoundingClientRect(),k=document.querySelector('.tmk');return [Math.round(b.top),Math.round(b.bottom),+getComputedStyle($('#tm')).opacity,+getComputedStyle(k).opacity,getComputedStyle(document.querySelector('.wbar')).visibility]});
  await r.tick(0,0);await p.waitForTimeout(900);let a=await y();ok('su',a[1]==824&&a[2]==1&&a[3]==0&&a[4]=='hidden',a);
  await p.click('[aria-label^="kg serie 2" i]');await p.waitForTimeout(500);let b=await y();ok('giù',b[0]>844&&b[3]==1,b);
  await r.w(()=>document.activeElement.blur());await p.waitForTimeout(900);let c=await y();ok('risale',c[1]==824&&c[2]==1&&c[3]==0,c);
  await p.click('#tm .tmb >> nth=1');ok('+15',await r.w(()=>T.t>95));await p.click('#tm .tmb >> nth=2');await p.waitForTimeout(700);let d=await y();ok('salta',d[4]=='visible'&&!await r.w(()=>document.body.classList.contains('tmr')),d);
  await r.tick(0,1);await r.w(()=>{T.end=Date.now()+1500});await p.waitForTimeout(3600);ok('finito',await r.w(()=>!document.body.classList.contains('tmr')&&$('#tm').style.display=='none'));
  ok('err d',!r.errs.length,r.errs)}};
(async()=>{let k=process.argv[2];await parts[k]();L.done('out/w2'+k+'.json');await L.close()})().catch(async e=>{console.log(e.message.slice(0,1800));await L.close()});
