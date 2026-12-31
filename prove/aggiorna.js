// "Cerca aggiornamenti": API di GitHub che risponde, bloccata, tutto fermo, senza rete
const N=require('./nat.js'),L=require('./lib.js'),fs=require('fs'),path=require('path'),ok=(n,p,i)=>L.ok('aggiorna',n,p,i);
const NOV=fs.readFileSync(path.join(__dirname,'..','NOVITA.md'),'utf8'),H={'access-control-allow-origin':'*'},U='https://github.com/trofeobs-sudo/ironrank-android/releases/download/';
// strada di riserva: versione e novità vere del repo, così la prova vale per ogni uscita
const V=fs.readFileSync(path.join(__dirname,'..','VERSIONE'),'utf8').trim(),VV=[...NOV.matchAll(/^Rankora (\d+\.\d+\.\d+)$/gm)].map(m=>m[1]),ATT=VV.slice(0,VV.indexOf('2.0.5')).join(),NOTA=NOV.split('\n')[1].slice(2);
const rel=v=>({tag_name:'v'+v,body:'Rankora '+v+'\n- Nota '+v,assets:[{name:'Rankora-'+v+'.apk',size:5e6,browser_download_url:U+'v'+v+'/Rankora-'+v+'.apk'}]});
async function giro(cur,api,raw,x={}){const d=N.data(.1);d.u.lg=x.lg||'it';const {p,c,errs}=await N.open({ls:{ir:d,ir_spo:'0'}});
 const go=(m,r)=>m===0?r.abort():typeof m=='number'?r.fulfill({status:m,headers:H,body:'{}'}):0;
 await c.route('https://api.github.com/**',r=>go(api,r)||(typeof api=='number'?0:r.fulfill({headers:H,contentType:'application/json',body:JSON.stringify(/latest$/.test(r.request().url())?rel(api):[rel(api),rel('2.0.6')])})));
 await c.route('https://raw.githubusercontent.com/**',r=>go(raw,r)||(typeof raw=='number'?0:r.fulfill({headers:H,body:/VERSIONE$/.test(r.request().url())?raw+'\n':NOV})));
 if(x.off)await c.setOffline(true);
 const r=await p.evaluate(async([cur,w])=>{IRNative.appVersion=()=>cur;IRNative.startUpdate=(u,n)=>{window.__u=[u,n]};document.querySelector('#toast').textContent='';if(w){W.day='Giorno A';W.sum=null}await updCheck(w?0:1);const u=document.querySelector('#upd'),o={toast:document.querySelector('#toast').textContent,foglio:u?u.innerText:'',rel:UPD?UPD.rel.map(x=>x.v):[],wait:Math.round((Date.now()-UPDT)/6e4),dopo:window.UPDW};if(u){document.querySelector('#updb').click();o.u=window.__u}return o},[cur,x.w]);
 r.errs=errs.slice();await c.close();return r}
(async()=>{let r=await giro('2.0.5','2.0.7',0);ok('API: foglio con le versioni nuove',/2\.0\.7/.test(r.foglio)&&r.rel.join()=='2.0.7,2.0.6'&&/4[.,]8 MB/.test(r.foglio)&&!r.errs.length,r);
 r=await giro('2.0.7','2.0.7',0);ok('API: già aggiornata',/ultima versione \(2\.0\.7\)/.test(r.toast)&&!r.foglio,r);
 ok('novità in cima = versione da pubblicare',VV[0]==V&&NOTA.length>10,{V,VV:VV.slice(0,3),NOTA});
 for(const m of [403,429,0]){r=await giro('2.0.5',m,V);ok('API '+m+': la trova lo stesso, con novità e indirizzo giusti',r.foglio.includes('Rankora '+V)&&r.rel.join()==ATT&&r.foglio.includes(NOTA)&&!/Note tecniche|updLast/.test(r.foglio)&&r.u[0]==U+'v'+V+'/Rankora-'+V+'.apk'&&!r.errs.length,r);
  r=await giro(V,m,V);ok('API '+m+': già aggiornata',r.toast.includes('ultima versione ('+V+')')&&!r.foglio,r)}
 r=await giro('2.0.6',403,'2.0.7',{w:1});ok('durante l\'allenamento aspetta la fine',!r.foglio&&r.dopo===1,r);
 r=await giro('2.0.6',403,500);ok('tutto fermo: non dà la colpa a internet e riprova presto',/riprova tra poco/.test(r.toast)&&r.wait==330,r);
 r=await giro('2.0.6',0,0,{off:1});ok('senza rete: serve internet',/serve internet/.test(r.toast),r);
 for(const lg of ['en','es','fr','de','pt']){r=await giro('2.0.6',403,500,{lg});ok('messaggio tradotto: '+lg,r.toast&&!/riprova tra poco/.test(r.toast),r)}
 fs.mkdirSync(path.join(__dirname,'out'),{recursive:true});L.done(path.join(__dirname,'out','aggiorna.json'));await N.close();process.exit(0)})();
