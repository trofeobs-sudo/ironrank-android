// rank (2.0.7): peso del giorno, muscolo spostato, niente bonus per problemi fisici e obiettivo, principianti, complessivo, "Da riconfermare"; poi elenco esercizi dell'allenamento e − Serie / + Serie
const {S,L,at}=require('./seed.js');const N=at,D=864e5;
const ok=(n,p,i)=>L.ok('rank',n,p,i),el=(n,p,i)=>L.ok('elenco',n,p,i);
(async()=>{try{
 let {p,errs}=await L.open({at,rm:1,ls:{ir:S}});
 const r=await p.evaluate(()=>{let o={},N=Date.now(),D=864e5;const P=(u,log,inj)=>{S.u=Object.assign({n:'T',sx:'m',w:75,a:25,g:'Forza',lv:'Intermedio',ts:N-36*2.63e9,wh:[]},u||{});S.log=log;S.inj=inj||[];RKC={}},X=(e,g,k,r,d=1,x={})=>Object.assign({e,g,d:N-d*D,s:[{k,r}]},x),R=g=>rk(g).r,wh=[{d:N-200*D,w:80},{d:N-5*D,w:70}];
  let A=X('Panca piana','Petto',80,8,100),T=X('Trazioni','Dorsali',10,8,100);
  P({w:80,wh:[wh[0]]},[A,T]);o.a=[R('Petto'),R('Dorsali')];P({w:70,wh},[A,T]);o.b=[R('Petto'),R('Dorsali')];
  P({w:70,wh},[X('Panca piana','Petto',80,8,1)]);o.c=R('Petto');P({w:70},[X('Panca piana','Petto',80,8,1)]);o.d=R('Petto');
  P({w:70,wh:[wh[1]]},[A]);o.e=R('Petto');o.f=(P({w:70},[A]),R('Petto'));
  P({},[A]);o.i0=R('Petto');P({},[A],[{id:1,z:'spalla',lv:2,t0:N-150*D}]);o.i1=R('Petto');
  o.g=['Forza','Ipertrofia','Tonificazione','Resistenza','Salute'].map(g=>[3,8,14].map(q=>{P({g},[X('Panca piana','Petto',60,q)]);return R('Petto')}).join());
  let Q=(g,x)=>(P({},[X('Dip alle parallele',g,0,10,1,x)]),[R('Petto'),R('Tricipiti')]);o.m=[Q('Petto'),Q('Tricipiti',{gm:1})];o.mz=(P({},[X('Macchina strana di Ugo','Tricipiti',40,10,1,{gm:1})]),R('Tricipiti'));
  o.bn=[0,6,18].map(ms=>{let v=[],pr=-1,su=1;for(let k=30;k<=130;k+=1.25){P({ts:N-ms*2.63e9},[X('Panca piana','Petto',k,8,0)]);let c=rk('Petto'),G=gapFor('Petto',S.log[0],8),f=(P({},[X('Panca piana','Petto',k,8,0)]),rk('Petto'));if(c.r<pr-1e-9)su=0;pr=c.r;if((f.r>=TH[3])!=(c.r>=TH[3]))su='platino a '+k;if(c.r<f.r-1e-9)su='meno di un esperto a '+k;if(dg(c)==3&&dgp(c)>=99&&G&&G.need-G.cur>2.5)su='ferma a '+k}return su});
  let five=[A,X('Squat','Quadricipiti',80,8),X('Curl manubri','Bicipiti',14,10)];P({},[X('Curl manubri','Bicipiti',14,10)]);o.o1=[ovr().oi,document.querySelector('#app')?1:0];P({},five);let c=GR.map(g=>rk(g)).filter(c=>c.r>0).map(c=>c.i<0?c.p/100:c.i+1+c.p/100);o.o2=[c.length>=5,Math.abs(ovr().av-c.reduce((a,b)=>a+b,0)/c.length)<1e-9];
  let F=X('Panca piana','Petto',100,5,95),z=X('Panca piana','Petto',50,8,2);
  P({},[F,z]);o.k=[!!cfOf('Petto'),gN(rk('Petto')),S.log.length,cfOf('Petto')&&setTxt(cfOf('Petto').l,cfOf('Petto').s)];P({},[Object.assign({},F,{d:N-85*D}),z]);o.k2=!!cfOf('Petto');P({},[F,z,X('Panca piana','Petto',100,5,0)]);o.k3=!!cfOf('Petto');P({w:90,wh:[{d:N-200*D,w:75},{d:N-3*D,w:90}]},[F,z,X('Panca piana','Petto',100,5,0)]);o.k4=!!cfOf('Petto');P({},[F,z],[{id:1,z:'spalla',lv:1,t0:N-9*D}]);o.k5=!!cfOf('Petto');P({},[]);o.k6=Object.keys(cfAll()).length;
  return o});
 const q=(a,b)=>Math.abs(a-b)<1e-9;
 ok('dimagrire non cambia i rank vecchi',q(r.a[0],r.b[0])&&q(r.a[1],r.b[1]),[r.a,r.b]);ok('la serie nuova usa il peso nuovo',q(r.c,r.d)&&r.c>r.a[0],[r.c,r.d]);ok('prima del primo peso scritto vale il primo',q(r.e,r.f),[r.e,r.f]);
 ok('un problema fisico non alza il rank',q(r.i0,r.i1),[r.i0,r.i1]);ok('l\'obiettivo non cambia il rank',new Set(r.g).size==1,r.g);
 ok('spostare un esercizio non cambia i rank',q(r.m[0][0],r.m[1][0])&&q(r.m[0][1],r.m[1][1]),r.m);ok('esercizio scritto a mano: vale il muscolo scelto',r.mz>0,r.mz);
 ok('principianti: sale sempre, Platino solo coi kg veri, mai ferma',r.bn.every(x=>x===1),r.bn);
 ok('complessivo: sotto 5 muscoli in costruzione',r.o1[0]==-1,r.o1);ok('complessivo: media dei soli allenati',r.o2.every(Boolean),r.o2);
 ok('da riconfermare dopo 90 giorni, rank fermo',r.k[0]&&r.k[1]=='Platino'&&r.k[2]==2&&r.k[3]=='100 × 5',r.k);ok('85 giorni: niente orologio',!r.k2);ok('rifatta la serie sparisce',!r.k3);ok('rifatta pesando di più: sparisce',!r.k4);ok('con un problema segnato non si chiede',!r.k5);ok('senza storico',r.k6==0);ok('errori',!errs.length,errs);await p.close();
 /* elenco esercizi */
 for(const rm of [0,1])for(const lg of rm?['de']:['it']){let s=JSON.parse(JSON.stringify(S));s.u.lg=lg;let {p,errs}=await L.open({at,rm,w:320,ls:{ir:s}}),t=(rm?'ferme ':'')+lg+' ';const w=ms=>p.waitForTimeout(ms),st=()=>p.evaluate(()=>({ci:W.ci,lay:LAY.join(),sh:document.querySelectorAll('.wls').length,sb:document.querySelectorAll('.shb').length,g:document.querySelectorAll('.skg').length,op:document.querySelector('.wsg').classList.contains('op'),n:W.d[W.ci].length,r:document.querySelectorAll('.wkv .exc .sgw').length,x:document.documentElement.scrollWidth-innerWidth}));
  await p.evaluate(()=>{let e=document.querySelector('#sp');if(e)e.remove();openL('pick');sd(0)});await p.waitForFunction(()=>topL()=='wk'&&!document.querySelector('#di'),null,{timeout:12000});await w(300);let n=await p.evaluate(()=>W.pl.length),a;
  await p.click('.wsg');await w(700);a=await st();el(t+'si apre',a.sh==1&&a.op&&a.lay=='wk,wl'&&a.x<=0&&await p.locator('.wlr').count()==n,a);
  await p.evaluate(()=>render());await w(60);a=await p.evaluate(()=>document.querySelectorAll('.wls').length);el(t+'un ridisegno non lo tocca',a==1);
  await p.click('.wlr:nth-child(3)');await w(900);a=await st();el(t+'va all\'esercizio',a.ci==2&&!a.sh&&!a.sb&&!a.g&&!a.op&&a.lay=='wk',a);
  await p.click('.wsg');await w(600);await p.goBack();await w(700);a=await st();el(t+'Indietro lo chiude e basta',a.lay=='wk'&&!a.sh&&!a.g&&a.ci==2,a);
  await p.click('.wsg');await w(600);await p.mouse.click(160,30);await w(900);a=await st();el(t+'tocco fuori',a.lay=='wk'&&!a.sh&&!a.g,a);
  await p.click('.wsg');await w(600);let b=await p.locator('.wls .grab').boundingBox();await p.mouse.move(160,b.y+3);await p.mouse.down();await p.mouse.move(160,b.y+180,{steps:6});await p.mouse.up();await w(900);a=await st();el(t+'trascinato giù',a.lay=='wk'&&!a.sh&&!a.g,a);
  for(let i=0;i<4;i++){await p.evaluate(()=>wlOpen());await w(70);await p.evaluate(()=>{let e=document.querySelectorAll('.wlr')[1];if(e)wlGo(1,e)});await w(330)}await w(900);a=await st();el(t+'tocchi veloci',a.lay=='wk'&&!a.sh&&!a.sb&&!a.g&&a.ci==1,a);
  let k=a.n;for(let i=0;i<3;i++)await p.evaluate(()=>addSet(W.ci));a=await st();el(t+'+ Serie',a.n==k+3&&a.r==k+3,[k,a]);await p.evaluate(()=>{rmSet(W.ci);addSet(W.ci);rmSet(W.ci);rmSet(W.ci)});await w(60);await p.evaluate(()=>render());await w(700);a=await st();el(t+'− Serie e + Serie di fila',a.n==k+1&&a.r==k+1&&!a.g,[k,a]);
  let an=await p.evaluate(()=>{wlOpen();let v=document.getAnimations().filter(x=>x.effect.target&&x.effect.target.closest('.wls')).length;return v});el(t+(rm?'animazioni ridotte: quasi istantaneo':'il foglio e le righe si animano'),rm?await p.evaluate(()=>getComputedStyle(document.querySelector('.wls')).animationDuration.startsWith('0.01')):an>=n,an);el(t+'errori',!errs.length,errs);await p.close()}
 /* avviso quando un muscolo nuovo abbassa il complessivo; pillole del recupero */
 for(const [lg,w] of [['it',390],['de',320]]){let s=JSON.parse(JSON.stringify(S));s.u.lg=lg;s.log=s.log.filter(l=>l.g!='Polpacci');let {p,errs}=await L.open({at,rm:lg=='it'?0:1,w,ls:{ir:s}});
  await p.evaluate(()=>{let e=document.querySelector('#sp');if(e)e.remove();openL('pick');sd(0)});await p.waitForFunction(()=>topL()=='wk'&&!document.querySelector('#di'),null,{timeout:12000});
  let a=await p.evaluate(()=>{const X=(e,g,k,r)=>({e,g,d:Date.now(),t0:W.t0,s:[{k,r}]});let l0=S.log.slice(),o={v:W.v0,n:W.n0.includes('Polpacci')&&W.n0.length>1,l:W.n0.join()};
   S.log=[...l0,X('Panca piana','Petto',30,5)];RKC={};o.niente=avgNew();S.log=[...l0,X('Calf in piedi','Polpacci',400,8)];RKC={};o.sale=avgNew();
   S.log=[...l0,X('Calf in piedi','Polpacci',5,8)];RKC={};let r=avgNew();o.giu=r&&r.n.join();S.log=[...S.log,(()=>{let g=W.n0.find(g=>g!='Polpacci'&&DB.some(d=>d.g==g))||'Polpacci';o.g2=g;return X(DB.find(d=>d.g==g&&!/corpo/i.test(d.a||'')).n,g,2,8)})()];RKC={};r=avgNew();o.due=r&&r.n.join();S.log.pop();RKC={};
   S.ses=[...(S.ses||[]),{t0:W.t0,t1:Date.now(),d:Date.now(),done:5,tot:5,ok:1}];W.dur=3000;LAY.length=0;render();openL('sum');return o});
  ok(lg+' avviso media: solo se scende per un muscolo nuovo',a.v>0&&a.n&&!a.niente&&!a.sale&&a.giu=='Polpacci'&&a.g2!='Polpacci'&&a.due.split(',').includes('Polpacci')&&a.due.split(',').includes(a.g2),a);
  await p.waitForTimeout(3500);let f=await p.evaluate(()=>{let e=document.querySelector('.fav');if(!e)return null;e.scrollIntoView({block:'center'});return{t:e.innerText,x:e.scrollWidth-e.clientWidth,pg:document.documentElement.scrollWidth-innerWidth}});ok(lg+' avviso media visibile',f&&f.x<=0&&f.pg<=0&&(lg=='it'?/Nuovo nella media: Polpacci/:/Neu im Durchschnitt: Waden/).test(f.t),f);
  await p.screenshot({path:'out/media-'+lg+'.png'});
  let c=await p.evaluate(()=>{LAY.length=0;render();let d=document.createElement('div');d.id='tt';d.innerHTML=vRec();document.body.appendChild(d);let e=d.querySelector('.rcb'),c=getComputedStyle(e);return[c.borderTopLeftRadius,c.marginBottom,c.fontSize]});ok(lg+' pillole del recupero come prima',c.join()=='99px,0px,12.5px',c);ok(lg+' avviso media: nessun errore',!errs.length,errs)}
}catch(e){L.ok('crash','rank',false,e.message)}L.done('out/rank.json');process.exit()})();
