const H=require('./h.js');(async()=>{const {b,p,errs}=await H(process.argv[2]);
const r=await p.evaluate(async()=>{const res=[];S.u={n:'T',sx:'m',w:75,a:25,g:'Forza',lv:'Intermedio',ts:Date.now()-36*2.63e9,wh:[{d:Date.now(),w:75}]};
 S.log=[{e:'Leg press',g:'Quadricipiti',d:Date.now()-3*36e5,t0:1,s:[{k:200,r:10}]},{e:'Panca piana',g:'Petto',d:Date.now()-50*36e5,t0:2,s:[{k:'80',r:'8'},{k:null,r:5}]},{e:null,g:'Petto',d:Date.now()-60*36e5,s:[{k:-3,r:-1}]},{e:'Curl manubri',g:'Bicipiti',d:Date.now()-80*36e5,s:[{k:1e9,r:8},{k:14,r:10}]}];
 for(const t of ['oggi','scheda','prog','prof']){try{tab=t;LAY=['tab'];render();res.push(t+' ok '+document.querySelector('#app').innerHTML.length)}catch(e){res.push(t+' ERR '+e)}}
 try{PS='per';tab='prog';render();res.push('percorso ok')}catch(e){res.push('percorso ERR '+e)}
 try{GR.forEach(g=>recDet(g));res.push('recDet ok')}catch(e){res.push('recDet ERR '+e)}
 try{let h=document.querySelector('#app').innerHTML;res.push('rank glutei: '+GN0(rk('Glutei')))}catch(e){res.push('x '+e)}
 return res;function GN0(x){return ['Ferro','Bronzo','Argento','Oro','Platino','Diamante','Campione'][dg(x)]}});
console.log(r.join('\n'),'\nerrori:',errs);await b.close()})();
