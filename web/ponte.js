/* PONTE WEB: finto IRNative per la web app su iPhone (vedi web/LEGGIMI.md). Va prima di tutto il resto. */
(function(){
if(window.IRNative||(window.Capacitor&&Capacitor.isNativePlatform&&Capacitor.isNativePlatform()))return;
var L=window.localStorage,BK=[],DB=null;
window.IRWEB={base:location.origin+location.pathname.replace(/[^/]*$/,''),v:'@@V@@',app:'com.ironrank.app://auth'};
/* copie di backup: in memoria per leggerle subito, in IndexedDB per ritrovarle (localStorage su iPhone è piccolo) */
try{var q=indexedDB.open('rankora',1);q.onupgradeneeded=function(){q.result.createObjectStore('bk',{keyPath:'n'})};
q.onsuccess=function(){DB=q.result;try{var g=DB.transaction('bk').objectStore('bk').getAll();g.onsuccess=function(){g.result.forEach(function(x){if(!BK.some(function(y){return y.n==x.n}))BK.push(x)});sort()}}catch(e){}}}catch(e){}
function sort(){BK.sort(function(a,b){return b.t-a.t})}
function put(o,del){if(!DB)return;try{var s=DB.transaction('bk','readwrite').objectStore('bk');s.put(o);del.forEach(function(x){s.delete(x.n)})}catch(e){}}
window.IRNative={
 get:function(k){return L.getItem(k)},
 set:function(k,v){try{L.setItem(k,v);return true}catch(e){return false}},
 del:function(k){L.removeItem(k)},
 appVersion:function(){return IRWEB.v},
 bkDir:function(){return 'Rankora'},
 bkWrite:function(n,d){if(!DB)return 'err';var o={n:n,d:d,t:Date.now()};BK.push(o);sort();put(o,BK.splice(5));return 'ok'},
 bkList:function(){return JSON.stringify(BK.map(function(x){return{id:x.n,n:x.n,sz:x.d.length,t:x.t}}))},
 bkRead:function(id){for(var i=0;i<BK.length;i++)if(BK[i].n==id)return BK[i].d;return null},
 /* Google: si lascia la pagina e si torna qui con #access_token=… ; il benvenuto a metà si ritrova (vedi coda.js) */
 openAuth:function(u){try{IRWEB.pausa&&IRWEB.pausa()}catch(e){}location.href=u.replace(encodeURIComponent(IRWEB.app),encodeURIComponent(IRWEB.base));return true},
 takeAuth:function(){if(!/[#?&](access_token|error|error_code)=/.test(location.hash+location.search))return '';var h=location.href;history.replaceState(history.state,'',IRWEB.base);return h}
};
/* l'indirizzo con il gettone di accesso non resta nella barra: si legge subito e si consegna quando l'app lo chiede */
var h0=IRNative.takeAuth();if(h0){var t0=IRNative.takeAuth;IRNative.takeAuth=function(){var h=h0;h0='';return h||t0()}}
})();
