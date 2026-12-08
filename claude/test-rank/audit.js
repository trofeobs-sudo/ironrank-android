const H=require('./h.js');const fs=require('fs');(async()=>{const {b,p,errs}=await H(process.argv[2]);
const r=await p.evaluate(()=>{
 const prof=(sx,w)=>{S.u={n:'T',sx,w,a:25,g:'Salute',lv:'Intermedio',ts:Date.now()-36*2.63e9,wh:[],un:'kg'}};
 // kg needed at 8 reps for threshold j (TH index): bisect
 const need=(e,g,j)=>{let lo=0,hi=690;const rr=k=>{S.log=[{e,g,d:Date.now()-1e6,s:[{k,r:8}]}];RKC={};return rk(g).r};
  let k0=null;for(let k=0;k<=690;k+=5)if(rr(k)>=TH[j]){k0=k;break}if(k0==null)return null;for(let k=Math.max(0,k0-5);k<=k0;k+=.5)if(rr(k)>=TH[j])return k;return k0};
 let out=[];DB.forEach(d=>{if(d.g=='Cardio')return;let l={e:d.n,g:d.g};let kd=kind(l);let row={n:d.n,g:d.g,kd,em:+em(d.n).toFixed(3),b:bwr(d.n),hasF:!!EXF[norm(d.n)]};
  if(kd==''){prof('m',75);row.m=[0,2,5].map(j=>need(d.n,d.g,j));prof('f',60);row.f=[0,2,5].map(j=>need(d.n,d.g,j))}
  out.push(row)});return out});
fs.writeFileSync(process.argv[3],JSON.stringify(r));console.log(r.length,errs);await b.close()})();
