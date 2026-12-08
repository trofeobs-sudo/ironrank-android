const H=require('./h.js');const fs=require('fs');
(async()=>{const {b,p,errs}=await H(process.argv[2]);
const out=await p.evaluate(()=>{const GN=['Ferro','Bronzo','Argento','Oro','Platino','Diamante','Campione'];const T=[];
 const prof=o=>{S.u=Object.assign({n:'T',sx:'m',w:75,a:25,g:'Salute',lv:'Intermedio',ts:Date.now()-36*2.63e9,wh:[]},o||{})};
 const R=(log,g)=>{S.log=log;RKC={};let x=rk(g);return x};const L=(e,g,k,r,d)=>({e,g,d:d||Date.now()-1e6,s:[{k,r}]});
 const add=(cat,desc,got,exp,ok)=>T.push({cat,desc,got,exp,ok:!!ok});
 /* A. monotonia: più kg / più rip non abbassano mai il rank */
 prof();DB.forEach(d=>{if(d.g=='Cardio')return;let l={e:d.n,g:d.g};let kd=kind(l);if(kd=='nl'||kd=='min')return;
  if(assOf(d.n)){let prev=1e9,bad=null;for(let k=0;k<=100;k+=5){let x=R([L(d.n,d.g,k,8)],d.g);if(x.r>prev+1e-9){bad=k;break}prev=x.r}add('Monotonia kg',d.n+': più aiuto (kg di contrappeso) = rank uguale o più basso',bad==null?'ok':'sale a '+bad,'mai su',bad==null)}else{let prev=-1,bad=null,cut=null;for(let k=0;k<=300;k+=5){let x=R([L(d.n,d.g,kd=='s'?0:k,kd=='s'?Math.max(1,k):8)],d.g);if(cut!=null){if(x.r!=0){bad=k;break}continue}if(x.r<prev-1e-9){if(x.r==0&&prev>3){cut=k;continue}bad=k;break}prev=x.r}
  add('Monotonia kg',d.n+': da 0 a 300 '+(kd=='s'?'secondi':'kg')+' il rank non scende'+(cut!=null?' (da '+cut+' kg la serie è fuori scala e viene ignorata)':''),bad==null?'ok':'scende a '+bad,'mai giù',bad==null)}
  let prev=-1,bad=null;for(let r=1;r<=30;r++){let x=R([L(d.n,d.g,kd=='s'?0:Math.max(2,Math.round(40/em(d.n))),r)],d.g);if(x.r<prev-1e-9){bad=r;break}prev=x.r}
  add('Monotonia rip',d.n+': da 1 a 30 rip il rank non scende',bad==null?'ok':'scende a '+bad+' rip','mai giù',bad==null)});
 /* B. muscoli secondari */
 const sec=[['Leg press',200,'Quadricipiti','Glutei'],['Leg press orizzontale',150,'Quadricipiti','Glutei'],['Leg press orizzontale monopodalica',70,'Quadricipiti','Glutei'],['Squat',100,'Quadricipiti','Glutei'],['Hack squat',120,'Quadricipiti','Glutei'],['Squat bulgaro manubri',25,'Quadricipiti','Glutei'],['Stacco da terra',140,'Lombari','Femorali'],['Stacco da terra',140,'Lombari','Glutei'],['Stacco rumeno',100,'Femorali','Glutei'],['Panca piana',80,'Petto','Tricipiti'],['Panca piana',80,'Petto','Spalle'],['Military press',50,'Spalle','Tricipiti'],['Lat machine',70,'Dorsali','Bicipiti'],['Trazioni',10,'Dorsali','Bicipiti'],['Rematore bilanciere',70,'Dorso medio','Dorsali'],['Panca presa stretta',70,'Tricipiti','Petto'],['Hip thrust',120,'Glutei','Femorali']];
 ['m','f'].forEach(sx=>{prof({sx,w:sx=='m'?75:60});sec.forEach(([e,k,g1,g2])=>{let kk=sx=='m'?k:Math.round(k*.6);let a=R([L(e,g1,kk,8)],g1),c=R([L(e,g1,kk,8)],g2),sh=secSh({e,g:g1},g2);
  let ok=sh>0&&c.r>0&&c.r<=a.r*sh+1e-6&&Math.abs(c.r-a.r*sh)<1e-6;add('Muscoli secondari',`${sx=='m'?'Uomo 75':'Donna 60'}: ${e} ${kk} kg×8 conta anche per ${g2} (quota ${sh})`,`${g1} ${GN[dg(a)]} (${a.r.toFixed(2)}) → ${g2} ${GN[dg(c)]} (${c.r.toFixed(2)})`,`${g2} = ${sh} × ${g1}`,ok)})});
 /* secondari: non contano se il nome è escluso; il diretto vince se più forte; non contano per gruppi a caso */
 prof();[['Sissy squat','Quadricipiti','Glutei',0],['Squat fitball a parete','Quadricipiti','Glutei',0],['Pulldown braccia tese','Dorsali','Bicipiti',0],['Croci manubri panca piana','Petto','Tricipiti',0],['Pectoral machine','Petto','Spalle',0],['Leg extension','Quadricipiti','Glutei',0],['Calf alla leg press','Polpacci','Glutei',0],['Curl bilanciere','Bicipiti','Dorsali',0],['Leg press','Quadricipiti','Femorali',0],['Dip su panca','Tricipiti','Petto',0],['Tirate al mento','Spalle','Tricipiti',0]].forEach(([e,g1,g2])=>{let c=R([L(e,g1,60,8)],g2);add('Muscoli secondari',`${e} NON conta per ${g2}`,c.r==0?'non conta':'conta '+c.r.toFixed(2),'non conta',c.r==0)});
 {let c=R([L('Leg press','Quadricipiti',300,8),L('Hip thrust','Glutei',140,8)],'Glutei'),d=R([L('Hip thrust','Glutei',140,8)],'Glutei');add('Muscoli secondari','Glutei: hip thrust forte + leg press → vale il migliore dei due',c.r.toFixed(2),'= max',Math.abs(c.r-Math.max(d.r,R([L('Leg press','Quadricipiti',300,8)],'Glutei').r))<1e-9)}
 /* recupero: leg press affatica anche i glutei */
 {S.log=[L('Leg press','Quadricipiti',150,8,Date.now()-2*36e5)];let r=recOf('Glutei');add('Recupero','Leg press 2 ore fa: glutei in recupero',r.s==0?'in recupero':'stato '+r.s,'in recupero',r.s==0);
  r=recOf('Adduttori');add('Recupero','Leg press 2 ore fa: adduttori (quota 0,4) NON in recupero',r.s==0?'in recupero':'liberi','liberi',r.s!=0);
  S.log=[L('Panca piana','Petto',80,8,Date.now()-2*36e5)];r=recOf('Tricipiti');add('Recupero','Panca 2 ore fa: tricipiti in recupero',r.s==0?'in recupero':'liberi','in recupero',r.s==0);
  r=recOf('Bicipiti');add('Recupero','Panca 2 ore fa: bicipiti liberi',r.s==0?'in recupero':'liberi','liberi',r.s!=0)}
 /* C. profili diversi: stessa serie, peso/età/sesso/esperienza */
 [[{},'base'],[{w:50},'50 kg'],[{w:120},'120 kg'],[{a:16},'16 anni'],[{a:45},'45 anni'],[{a:60},'60 anni'],[{a:75},'75 anni'],[{sx:'f',w:60},'donna 60'],[{ts:Date.now()},'principiante (oggi)'],[{ts:Date.now()-6*2.63e9},'6 mesi'],[{g:'Forza'},'obiettivo Forza'],[{g:'Ipertrofia'},'obiettivo Ipertrofia'],[{g:'Dimagrimento'},'obiettivo Dimagrimento']].forEach(([o,lbl])=>{prof(o);
  [['Panca piana','Petto',80,8],['Squat','Quadricipiti',100,8],['Curl manubri','Bicipiti',16,10],['Leg press','Quadricipiti',200,10]].forEach(([e,g,k,r])=>{let x=R([L(e,g,k,r)],g);add('Profili',`${lbl}: ${e} ${k} kg×${r}`,`${GN[dg(x)]} (${x.r.toFixed(2)})`,'valore finito, grado 0–6',isFinite(x.r)&&dg(x)>=0&&dg(x)<=6)})});
 /* tendenze attese tra profili */
 {const rr=o=>{prof(o);return R([L('Panca piana','Petto',80,8)],'Petto').r};
  add('Profili','Più pesante = rank più basso a parità di kg',rr({w:100}).toFixed(2)+' < '+rr({w:70}).toFixed(2),'vero',rr({w:100})<rr({w:70}));
  add('Profili','Donna = rank più alto a parità di kg',rr({sx:'f'}).toFixed(2)+' > '+rr({}).toFixed(2),'vero',rr({sx:'f'})>rr({}));
  add('Profili','60 anni = rank più alto a parità di kg',rr({a:60}).toFixed(2)+' > '+rr({}).toFixed(2),'vero',rr({a:60})>rr({}));
  prof({ts:Date.now()});let big=R([L('Panca piana','Petto',140,8)],'Petto');prof();let big2=R([L('Panca piana','Petto',140,8)],'Petto');add('Profili','Bonus principianti non va oltre Oro (140 kg×8: uguale a un esperto)',big.r.toFixed(2)+' = '+big2.r.toFixed(2),'uguale',Math.abs(big.r-big2.r)<1e-9)}
 /* D. schede a caso con dati sporchi: niente errori, rank sempre validi */
 let seed=7;const rnd=()=>(seed=(seed*16807)%2147483647)/2147483647;const junk=[0,-5,'','abc',null,undefined,NaN,Infinity,'12,5','  40 ',9999,1e9,-0.5,'💪'];
 const EX=DB.filter(d=>d.g!='Cardio');
 for(let t=0;t<300;t++){prof({sx:rnd()<.5?'m':'f',w:40+Math.round(rnd()*90),a:14+Math.round(rnd()*60),g:['Forza','Ipertrofia','Tonificazione','Dimagrimento','Resistenza','Salute'][Math.floor(rnd()*6)],ts:Date.now()-rnd()*60*2.63e9});
  let log=[];let n=3+Math.floor(rnd()*8);for(let i=0;i<n;i++){let d=EX[Math.floor(rnd()*EX.length)];let s=[];for(let j=0;j<1+Math.floor(rnd()*5);j++){let dirty=rnd()<.15;s.push({k:dirty?junk[Math.floor(rnd()*junk.length)]:Math.round(rnd()*150*2)/2,r:dirty&&rnd()<.5?junk[Math.floor(rnd()*junk.length)]:1+Math.floor(rnd()*20)})}log.push({e:d.n,g:d.g,d:Date.now()-rnd()*90*864e5,s})}
  let bad=null;try{S.log=log;RKC={};GR.forEach(g=>{let x=rk(g);if(!isFinite(x.r)||x.r<0||x.i<-1||x.i>6||x.r>3.6)bad=g+' '+x.r})}catch(e){bad='ERRORE '+e}
  add('Schede a caso',`Scheda ${t+1}: ${n} esercizi, ${S.u.sx=='m'?'uomo':'donna'} ${S.u.w} kg ${S.u.a} anni, ${S.u.g}`,bad?bad:'tutti i 15 rank validi','nessun errore',!bad)}
 /* E. errori di battitura evidenti non danno Campione */
 prof();[['Panca piana','Petto',800,8],['Curl manubri','Bicipiti',180,10],['Leg press','Quadricipiti',2000,10],['Alzate laterali','Spalle',100,12],['Squat','Quadricipiti',90,800]].forEach(([e,g,k,r])=>{let x=R([L(e,g,k,r),L(e,g,k>200?100:20,8)],g);add('Errori di battitura',`${e} ${k} kg×${r} (errore) + una serie normale`,`${GN[dg(x)]} (${x.r.toFixed(2)})`,'non Campione',dg(x)<6)});
 return T});
fs.writeFileSync(process.argv[3],JSON.stringify(out));let c={};out.forEach(t=>{c[t.cat]=c[t.cat]||[0,0];c[t.cat][0]++;if(t.ok)c[t.cat][1]++});console.log(c,'errori pagina',errs);out.filter(t=>!t.ok).slice(0,40).forEach(t=>console.log('KO',t.cat,t.desc,'|',t.got));await b.close()})();
