// esegue nella pagina dell'app (WebView di debug) il codice dato e stampa il risultato
const {execSync}=require('child_process');const pid=execSync('adb shell pidof com.ironrank.app').toString().trim().split(' ')[0];
execSync(`adb forward tcp:9333 localabstract:webview_devtools_remote_${pid}`);
(async()=>{const l=await (await fetch('http://127.0.0.1:9333/json')).json(),w=new WebSocket(l.find(x=>x.type=='page').webSocketDebuggerUrl);
 w.onopen=()=>w.send(JSON.stringify({id:1,method:'Runtime.evaluate',params:{expression:process.argv[2],awaitPromise:true,returnByValue:true}}));
 w.onmessage=e=>{const r=JSON.parse(e.data);if(r.id==1){console.log(JSON.stringify(r.result.result.value??r.result));process.exit(0)}}})();
setTimeout(()=>{console.log('TEMPO');process.exit(1)},20000);
