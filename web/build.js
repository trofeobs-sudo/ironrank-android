// crea web/dist dalla stessa ironrank.html dell'app Android. Si ferma se un punto di aggancio non c'è più.
const fs=require('fs'),path=require('path'),crypto=require('crypto');const D=__dirname,O=path.join(D,'dist'),R=f=>fs.readFileSync(path.join(D,f),'utf8');
let h=fs.readFileSync(path.join(D,'..','ironrank.html'),'utf8');
const one=(a,b)=>{const n=h.split(a).length-1;if(n!=1)throw new Error('aggancio trovato '+n+' volte: '+a.slice(0,80));h=h.replace(a,()=>b)};
['function vSet()','function hcOpen(v)','function obJump(ns,k)','function onb()','async function shareSave()','function bkGo()','async function auF(m,path,body,tok)','async function auSignup()','function vAu()',"const AURD='com.ironrank.app://auth'",'onclick="auMailApp()"','let OB={s:0','function rest(n,end,add)','const LEGAL='].forEach(a=>{if(h.split(a).length!=2)throw new Error('cambiato in ironrank.html: '+a)});
const ver=(h.match(/IR_VER='([\d.]+)'/)||[])[1];if(!ver)throw new Error('IR_VER non trovata');
const hash=crypto.createHash('sha256').update(h+['ponte.js','guida.js','testi.js','coda.js','stile.css','sw.js','build.js'].map(R).join('')).digest('hex').slice(0,8);
// maximum-scale=1: su iPhone evita lo zoom da solo quando si tocca una casella
one('<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">',`<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, viewport-fit=cover">
<meta name="robots" content="noindex"><meta name="referrer" content="no-referrer"><meta name="theme-color" content="#050608"><meta name="format-detection" content="telephone=no">
<meta name="apple-mobile-web-app-capable" content="yes"><meta name="mobile-web-app-capable" content="yes"><meta name="apple-mobile-web-app-title" content="Rankora"><meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">
<link rel="manifest" href="manifest.webmanifest"><link rel="apple-touch-icon" href="icona-180.png"><link rel="icon" href="icona-192.png">
<style>${R('stile.css')}</style><script>${R('ponte.js').replace('@@V@@',ver+' web '+hash.slice(0,4))}</script>`);
const i=h.lastIndexOf('</body>');if(i<0)throw new Error('manca </body>');h=h.slice(0,i)+`<script>\n${R('guida.js')}</script><script>\n${R('testi.js')}</script><script>\n${R('coda.js')}</script>`+h.slice(i);
fs.rmSync(O,{recursive:true,force:true});fs.mkdirSync(O);fs.writeFileSync(path.join(O,'index.html'),h);
fs.writeFileSync(path.join(O,'sw.js'),R('sw.js').replace('@@H@@',hash));
const a=fs.readFileSync(path.join(D,'..','ironrank.html'),'utf8').match(/url:'(https:\/\/[a-z]+\.supabase\.co)',key:'([\w-]+)'/);if(!a)throw new Error('Supabase non trovato');
fs.writeFileSync(path.join(O,'account.html'),R('account.html').replace('@@URL@@',a[1]).replace('@@KEY@@',a[2]));
fs.writeFileSync(path.join(O,'manifest.webmanifest'),JSON.stringify({id:'./',name:'Rankora',short_name:'Rankora',start_url:'./',scope:'./',display:'standalone',orientation:'portrait',background_color:'#050608',theme_color:'#050608',icons:[192,512].map(s=>({src:`icona-${s}.png`,sizes:`${s}x${s}`,type:'image/png'}))}));
[180,192,512].forEach(s=>fs.copyFileSync(path.join(D,`icona-${s}.png`),path.join(O,`icona-${s}.png`)));
console.log('web/dist pronta: '+ver+' web '+hash.slice(0,4)+', '+(h.length/1e6).toFixed(1)+' MB');
