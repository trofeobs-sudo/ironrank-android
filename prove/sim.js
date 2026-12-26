const L=require('./lib.js');(async()=>{
const P=[['principiante 2 giorni',2,.8,{lv:'Principiante',g:'Salute',w:82}],['donna 3 giorni',3,.9,{sx:'f',w:58,g:'Tonificazione'}],['intermedio 4 giorni',4,.85,{w:78}],['avanzato 5 giorni',5,.95,{lv:'Avanzato',g:'Forza',w:90}],['6 giorni a settimana',6,.97,{lv:'Avanzato',w:75}],['1 giorno',1,.9,{a:62,w:88}],['7 giorni',7,.9,{sx:'f',w:65,a:19}],['incostante 3 giorni',3,.45,{a:45}]];
const TZ=['Europe/Rome','America/New_York','Pacific/Auckland','Asia/Kolkata'];
let sd=0;for(const [nm,n,pr,u] of P)for(const tz of TZ){sd++;if(process.argv[2]&&(sd-1)%4!=process.argv[2]%4)continue;
 const at=Date.UTC(2026,8,1,9,0,0);const {p,errs,ctx}=await L.open({at,tz,ls:{ir:{u:L.user(Object.assign({ts:at-200*864e5},u)),plan:{},log:[]}}});
 const r=await p.evaluate(({n,pr,seed})=>{let x=seed*7919+13;const rnd=()=>{x=(x*16807)%2147483647;return x/2147483647};const out=[],t=(q,ok,i)=>out.push([q,!!ok,ok?undefined:i]);
  const POOL=[[['Panca piana','Petto',4,8,60],['Lento avanti manubri','Spalle',3,10,16],['Push down ai cavi','Tricipiti',3,12,25]],[['Trazioni','Dorsali',3,6,0],['Rematore bilanciere','Dorso medio',3,8,50],['Curl manubri','Bicipiti',3,10,12]],[['Squat','Quadricipiti',4,6,80],['Leg curl','Femorali',3,12,40],['Plank','Addome',3,60,0]]];
  for(let i=0;i<n;i++)S.plan['Giorno '+(i+1)]=POOL[i%3].map(([e,g,s,r])=>({e,g,s,r,u:kind({e})||''}));save();
  // modello di riferimento della streak, scritto a parte
  const G=Math.max(3,Math.ceil(7/n)+1);const dnum=t0=>{let d=new Date(t0);return Math.round(Date.UTC(d.getFullYear(),d.getMonth(),d.getDate())/864e5)};
  const F0=dnum(Date.now());let days=[],exp=0,mxvol=0,prs=0,bestE={};
  const ref=(today)=>{let ds=[...new Set(days)].sort((a,b)=>a-b),run=0,fz=0,prev=null,best=0;ds.forEach(d=>{if(prev==null)run=1;else if(d-prev<=G)run++;else if(d-prev-G<=fz){fz-=d-prev-G;run++}else run=1;if(run%4==0)fz=Math.min(2,fz+1);best=Math.max(best,run);prev=d});let gap=prev==null?99:today-prev;return{cur:prev!=null&&(gap<=G||gap-G<=fz)?run:0,best,frz:prev!=null&&gap>G&&gap-G<=fz}};
  let di=0,wi=0;const D0=new Date(Date.now());
  for(let d=0;d<240;d++){let dt=new Date(D0.getFullYear(),D0.getMonth(),D0.getDate()+d,[7,13,18,21,23][Math.floor(rnd()*5)],Math.floor(rnd()*59));__set(dt.getTime());
   let want=(d*n%7)<n&&rnd()<pr;
   if(want){wi++;let nd=nextDay(),ks=Object.keys(S.plan);t('giorno successivo della scheda',nd==ks[di%n],[nd,ks[di%n]]);let ix=ks.indexOf(nd);LAY=[];
    sdRun(ix);function sdRun(ix){sd(ix);clearInterval(EL);let vol=0,ns=0,npr=0,full=rnd()>.12;
     W.pl.forEach((ex,ei)=>{let B=POOL[ix%3][ei],kd=kind(ex);if(!full&&ei>0)return;W.d[ei].forEach((s,j)=>{let k=kd?0:Math.round((B[4]*(1+wi/150)*(1-rnd()*.05))/1.25)*1.25,r=kd?40+Math.floor(rnd()*40):B[3]-Math.floor(rnd()*3);s.k=k;s.r=r;s.w=1;tick(ei,j);if(!s.ok)t('serie spuntata',0,[ex.e,s]);vol+=k*r;ns++});
      let v=Math.max(...W.d[ei].map(s=>kd?s.r:exv(ex,{k:+s.k,r:+s.r})));if(bestE[ex.e]&&v>bestE[ex.e]+1e-9){npr++;prs++}bestE[ex.e]=Math.max(bestE[ex.e]||0,v);__adv(6e5);fin(ei)});
     let l0=S.ses.length;endW();stopT();t('una sessione sola salvata',S.ses.length==l0+1,S.ses.length-l0);let se=S.ses[S.ses.length-1];let okk=se.ok;t('vale per la streak solo se completo',okk==full,[okk,full]);if(okk)days.push(dnum(se.t0));exp++;
     let ls=S.log.filter(l=>l.t0==se.t0);t('volume uguale alle serie scritte',Math.abs(ls.reduce((a,l)=>a+l.s.reduce((b,s)=>b+s.k*s.r,0),0)-vol)<1e-6&&ls.reduce((a,l)=>a+l.s.length,0)==ns,[vol,ns]);t('record contati bene',W.pr.length==npr,[W.pr,npr]);
     let h=vSum();t('riepilogo senza NaN',!/NaN|undefined|Infinity/.test(h));RUQ=[];W={day:null,d:{},f:{}};LAY=[]}
    di++}
   let today=dnum(Date.now()),a=streaks(),b=ref(today);t('streak giusta',a.cur==b.cur&&a.best==b.best&&!!a.frz==b.frz,[new Date().toString(),a.cur,a.best,a.frz,b]);
   if(d%30==29){t('record totali',prCount()==prs,[prCount(),prs]);t('allenamenti totali',pst().ses==exp,[pst().ses,exp]);
    for(const tb of['oggi','scheda','prog','prof']){tab=tb;render();t('schermata '+tb+' senza NaN',!/NaN|undefined|Infinity|Invalid/.test(document.body.innerText),(document.body.innerText.match(/.{30}(NaN|undefined|Infinity|Invalid).{30}/s)||[])[0])}tab='oggi';
    let J=JSON.stringify(S);mig();t('riapertura: dati identici',JSON.stringify(S)==J);let c=bkClean(JSON.parse(bkData()));t('backup: allenamenti e scheda identici',c&&JSON.stringify(c.log.map(l=>[l.e,l.d,l.s]))==JSON.stringify(S.log.map(l=>[l.e,l.d,l.s]))&&c.ses.length==S.ses.length&&Object.keys(c.plan).join()==Object.keys(S.plan).join());
    GR.forEach(g=>{let q=rk(g);t('rank valido',q.i>=-1&&q.i<=6&&q.p>=0&&q.p<=100&&isFinite(q.r),q)})}}
  return{out,exp}},{n,pr,seed:sd});
 r.out.forEach(([q,k,i])=>L.ok('Uso normale',nm+' · '+tz+' · '+q,k,i));L.ok('Uso normale',nm+' '+tz+' errori di pagina',!errs.length,errs.slice(0,3));await ctx.close()}
L.done('out/sim'+(process.argv[2]||'')+'.json');await L.close()})()
