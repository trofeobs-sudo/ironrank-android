/* uso senza rete: tutto dalla copia salvata, la versione nuova arriva alla riapertura */
const C='rankora-@@H@@',F=['./','manifest.webmanifest','icona-180.png','icona-192.png','icona-512.png'];
self.addEventListener('install',e=>e.waitUntil(caches.open(C).then(c=>Promise.all(F.map(u=>fetch(u,{cache:'reload'}).then(r=>{if(!r.ok||r.redirected)throw new Error(u);return c.put(u,r)})))).then(()=>self.skipWaiting())));
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x.startsWith('rankora-')&&x!=C).map(x=>caches.delete(x)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',e=>{const u=new URL(e.request.url),b=new URL('./',self.location);
 if(e.request.method!='GET'||u.origin!=b.origin||!u.pathname.startsWith(b.pathname))return;
 const p=u.pathname.slice(b.pathname.length),k=p==''||p=='index.html'?'./':p;if(!F.includes(k))return;
 e.respondWith(caches.open(C).then(c=>c.match(new URL(k,b).href)).then(r=>r||fetch(e.request)))});
