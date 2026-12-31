// avvio con orologio finto e rete bloccata/finta
const {chromium}=require('playwright');
const APP=process.env.APP||require('path').join(__dirname,'..','ironrank.html');
let B;
exports.APP=APP;
exports.open=async function(o={}){B=B||await chromium.launch({args:['--proxy-server=127.0.0.1:9','--host-resolver-rules=MAP * ~NOTFOUND']});
 const ctx=await B.newContext({viewport:{width:o.w||360,height:o.h||780},locale:o.loc||'it-IT',timezoneId:o.tz||'Europe/Rome',reducedMotion:o.rm===0?'no-preference':'reduce'});
 const p=await ctx.newPage();const errs=[];p.on('pageerror',e=>errs.push(e.message));
 const body=require('fs').readFileSync(o.app||APP);if(o.srv)await ctx.route('https://**',o.srv);else await ctx.route('https://**',r=>r.abort());await ctx.route('https://app.test/**',r=>/\/sb\//.test(r.request().url())?(o.srv?o.srv(r):r.abort()):r.fulfill({contentType:'text/html; charset=utf-8',body}));
 await p.addInitScript(({at,ls})=>{const RD=Date;let k=/^off:/.test(window.name)?window.name.slice(4):null;let off=k!=null?+k:(at?at-RD.now():0);window.name='off:'+off;
  class D extends RD{constructor(...a){if(a.length)super(...a);else super(RD.now()+off)}static now(){return RD.now()+off}}
  window.Date=D;if(k==null)localStorage.setItem('ir_amsb',JSON.stringify({url:'https://app.test/sb',key:'finta'}));window.__set=t=>{off=t-RD.now();window.name='off:'+off};window.__adv=ms=>{off+=ms;window.name='off:'+off};
  if(ls&&k==null){for(const q in ls)localStorage.setItem(q,typeof ls[q]=='string'?ls[q]:JSON.stringify(ls[q]))}},{at:o.at||0,ls:o.ls||null});
 if(o.init)await p.addInitScript(()=>{window.IRNative={lsTake:()=>{let q=window.__q||'[]';window.__q='[]';return q},all:()=>JSON.stringify(Object.fromEntries(Object.entries(localStorage))),get:k=>localStorage.getItem(k),set:(k,v)=>localStorage.setItem(k,v),del:k=>localStorage.removeItem(k)}});
 if(o.auth)await p.addInitScript(()=>Object.assign(window.IRNative,{openAuth:u=>{window.__au=u;return true},takeAuth:()=>{let a=window.__ret||'';window.__ret='';return a},openMail:()=>true,bkWrite:()=>'ok',bkList:()=>'[]',bkDir:()=>'Download/Rankora'}));
 await p.goto('https://app.test/');await p.waitForFunction(()=>typeof render=='function'&&typeof S!='undefined');await p.waitForTimeout(o.wait||150);
 if(process.env.ORC){p.on('console',m=>{if(m.text().startsWith('MOBAD'))console.log(m.text().slice(0,900))});await p.evaluate(require('./oracle.js'))}
 return {p,ctx,errs}};
exports.close=()=>B&&B.close();
exports.user=(x={})=>Object.assign({n:'Prova',sx:'m',w:78,a:27,g:'Ipertrofia',lv:'Intermedio',lg:'it',un:'kg',nt:0},x);
const T=exports.T=[];exports.ok=(cat,name,pass,info)=>{T.push({cat,name,pass:!!pass,info:pass?undefined:info});if(!pass)console.log('NO  ['+cat+'] '+name+(info!==undefined?' -> '+(typeof info=='string'?info:JSON.stringify(info)).slice(0,400):''))};
exports.done=(f)=>{const c={};T.forEach(t=>{c[t.cat]=c[t.cat]||[0,0];c[t.cat][0]++;if(!t.pass)c[t.cat][1]++});console.log(JSON.stringify(c),'totale',T.length,'falliti',T.filter(t=>!t.pass).length);require('fs').writeFileSync(f,JSON.stringify(T))};
