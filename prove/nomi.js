// numero dell'elenco nel nome ("7. Criss cross a terra") tolto ovunque, e scritte della barra in basso intere. node nomi.js
const L=require('./lib.js');const D=864e5,at=+new Date('2026-12-31T18:00:00+01:00'),ok=(n,p,i)=>L.ok('nomi',n,p,i),C='Criss cross a terra';
const V=['7. ','7.\u00a0','7) ','\u20607. ','\u200b7.\u200b ','\u200e7\u2060. ','7\u2024 ','7\uff0e','7\u00b7 ','7\ufe0f\u20e3 ','\u2466 ','\uff17. ','07. ','12 . ','\u2060'].map(x=>x+C);
const TIENI=['21s curl','90/90 stretch','3-way crunch','1.5 rep squat','2 braccia','Panca 3.0','7','7.','7. 5','T-bar row'];
const st=(e,x={})=>({u:L.user(),plan:{Push:[{e,g:'Addome',s:3,r:15,u:'',nt:''}]},pn:'P',pd:at-60*D,old:[{n:'Vecchia',a:1,b:2,c:0,p:[['A',[{e,g:'Addome',s:3,r:15,u:'',nt:''}]]]}],log:[{d:at-29*D,t0:at-29*D-36e5,e,g:'Addome',u:'',s:[{k:0,r:50}]}],ses:[],rm:[(at-9*D)+'|'+e],nts:{[e.toLowerCase()]:'tappetino'},rst:{[e.toLowerCase()]:45},cxa:{[e.toLowerCase()]:'Corpo libero'},...x});
const NOMI=()=>JSON.stringify([S.plan.Push[0].e,S.old[0].p[0][1][0].e,S.log.map(l=>l.e),(S.rm||[]).map(k=>k.split('|')[1]),S.nts,S.rst,S.cxa]),K=C.toLowerCase(),ATT=r=>JSON.stringify([C,C,[C],r?[C]:[],{[K]:'tappetino'},{[K]:45},{[K]:'Corpo libero'}]);
(async()=>{
 for(const e of V){const {p,ctx,errs}=await L.open({at,ls:{ir:st(e)}});const r=await p.evaluate(NOMI);ok('avvio '+JSON.stringify(e),r==ATT(1),r);
  const q=await p.evaluate(()=>{save();return localStorage.ir});ok('salvato '+JSON.stringify(e),JSON.parse(q).log[0].e==C&&!errs.length,errs);await ctx.close()}
 {const {p,errs}=await L.open({at,ls:{ir:st(C)}}),ev=(f,a)=>p.evaluate(f,a);
  const t=await ev(a=>a.map(exNoNum),TIENI);ok('nomi con numeri veri intatti',JSON.stringify(t)==JSON.stringify(TIENI),t);
  const tot=await ev(()=>DB.filter(x=>exNoNum(x.n)!=x.n).map(x=>x.n));ok('elenco intatto',!tot.length,tot);
  for(const e of [V[0],V[3]]){const b={app:'IronRank',v:2,data:st(e)};
   const u=await ev(b=>{delete S.rm;BI=bkClean(b);bkApply(1);return S.log.length+'|'+S.log[0].e+'|'+S.old.length},b);ok('unione senza doppioni',u=='1|'+C+'|1',u);
   await ev(b=>{BI=bkClean(b);bkApply(0)},b);const r=await ev(NOMI);ok('sostituisci',r==ATT(0),r)}
  for(const e of V.slice(0,-1)){const r=await ev(e=>{return JSON.stringify(parsePlan('Push\n'+e+' 3x15\nPlank 3x30s','A'))},e);ok('incolla '+JSON.stringify(e),r.includes('"e":"'+C+'"'),r)}
  for(const lg of ['it','en','es','fr','de','pt'])for(const w of [320,390]){await p.setViewportSize({width:w,height:780});const r=await ev(lg=>{S.u.lg=lg;LAY=[];tab='oggi';render();return [...document.querySelectorAll('.tabbar button span')].map(s=>{let c=getComputedStyle(s),g=document.createElement('canvas').getContext('2d');g.font=c.font;let m=g.measureText(s.textContent),r=document.createRange();r.selectNodeContents(s);let b=r.getBoundingClientRect(),o=s.getBoundingClientRect(),base=(b.top+b.bottom)/2+(m.fontBoundingBoxAscent-m.fontBoundingBoxDescent)/2;return [s.textContent,+(base+m.actualBoundingBoxDescent-o.bottom).toFixed(2)]})},lg);ok('barra '+lg+' '+w,r.length==4&&r.every(x=>x[1]<=0),r)}
  ok('errori',!errs.length,errs)}
 {const w={day:'Push',t0:at-6e5,la:at-6e4,pl:[{e:V[3],g:'Addome',s:3,r:15,u:'',nt:''}],d:{0:[{k:'',r:'15',ok:1},{k:'',r:'15'}]},f:{},li:{},pr:[V[3]]};
  const {p,errs}=await L.open({at,ls:{ir:st(V[3]),ir_w:w}});const r=await p.evaluate(()=>W.pl&&W.pl[0].e+'|'+W.pr+'|'+W.d[0].length);ok('allenamento a metà',r==C+'|'+C+'|2'&&!errs.length,[r,errs])}
 await L.close();L.done('out/nomi.json')})().catch(e=>{console.log(e);process.exit(1)});
