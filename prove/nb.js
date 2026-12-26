const {S:SS,go,L,ex,st,lg}=require('./seed.js');const cl=()=>JSON.parse(JSON.stringify(SS));let bad=0;
const ok=(n,c,i)=>{if(!c)bad++;console.log(c?'ok ':'NO ',n,c?'':JSON.stringify(i))};
const wk=async(p,i=0)=>{await p.evaluate(i=>{window.dayIntro=()=>0;sd(i)},i);await p.waitForTimeout(400)};
const box=p=>p.evaluate(()=>document.querySelector('.nbb')?.innerText.replace(/\n/g,' ')||'');const toast=p=>p.evaluate(()=>$('#toast').textContent);
const K=n=>`[aria-label^="kg serie ${n}" i]`,R=n=>`[aria-label^="Ripetizioni serie ${n}" i]`;
const last=(p,e='Panca piana')=>p.evaluate(e=>S.log.filter(l=>l.e==e&&l.t0==W.t0).map(l=>JSON.stringify(l.s)).join(),e);
const fresh=async(S=cl(),o={})=>{const r=await go(S,{wait:300,...o});await wk(r.p);return r};
(async()=>{try{
 let r=await fresh(),p=r.p;
 await p.fill(K(1),'725');await p.click('text=Completa');await p.click('text=Sì, salva tutte 4');await p.waitForTimeout(300);
 ok('salva tutte: chiede',(await box(p)).startsWith('725 kg? Il tuo massimo è 72,5')||(await box(p)).startsWith('725 kg?'),await box(p));ok('non salvato',!(await last(p)),await last(p));await p.screenshot({path:'out/nb1.png'});
 await p.click('text=Correggi');await p.waitForTimeout(200);ok('cursore nel campo',await p.evaluate(()=>document.activeElement.value)=='725');
 await p.fill(K(1),'72,5');await p.click('text=Completa');await p.waitForTimeout(300);ok('corretto e salvato',(await last(p)).startsWith('[{"k":72.5'),await last(p));
 r=await fresh();p=r.p;await p.fill(K(1),'725');await p.click('text=Completa');await p.click('text=Sì, salva tutte 4');await p.click('text=Sì, è giusto');await p.waitForTimeout(300);ok('confermato: salva, una sola domanda',(await last(p)).startsWith('[{"k":700')&&!(await box(p)),await last(p));
 r=await fresh();p=r.p;await p.fill(R(1),'88');await r.tick(0,0);ok('88 rip: chiede',/88 ripetizioni\? Il tuo massimo è \d+\. Se è giusto/.test(await toast(p))&&!(await p.evaluate(()=>W.d[0][0].ok)),await toast(p));await r.tick(0,0);ok('secondo tocco ok',await p.evaluate(()=>W.d[0][0].ok));
 await p.fill(R(1),'8');await r.tick(0,1);await p.fill(K(2),'700');for(const j of [2,3])await r.tick(0,j);await p.evaluate(()=>stopT());await p.click('text=Completa');await p.waitForTimeout(200);ok('cambiato dopo la spunta: chiede',(await box(p)).startsWith('700 kg?'),await box(p));
 await p.click('text=Termina');await p.waitForTimeout(300);await p.click('text=Termina allenamento');await p.waitForTimeout(300);ok('anche da Termina',(await box(p)).startsWith('700 kg?')&&!(await p.evaluate(()=>W.sum)),await box(p));await p.click('text=Sì, è giusto');await p.waitForTimeout(600);ok('poi chiude',await p.evaluate(()=>W.sum)==1);
 r=await fresh();p=r.p;await p.fill(K(1),'725');await p.fill(R(1),'88');await r.tick(0,0);let a=await toast(p);await r.tick(0,0);let b=await toast(p);await r.tick(0,0);ok('tutti e due',/^725 kg/.test(a)&&/^88 rip/.test(b)&&await p.evaluate(()=>W.d[0][0].ok),[a,b]);
 // conteggio
 r=await fresh();p=r.p;for(let j=0;j<4;j++){await r.tick(0,j);await p.evaluate(()=>stopT())}await p.click('text=Termina');await p.waitForTimeout(400);let t=await p.evaluate(()=>document.querySelector('.eas').innerText.replace(/\n+/g,' '));ok('1 su 5',/Hai fatto 1 esercizio su 5\..*mancano 3/.test(t),t);await p.screenshot({path:'out/nb2.png'});
 await p.click('text=Termina allenamento');await p.waitForTimeout(500);ok('streak conta uguale',await p.evaluate(()=>S.ses.at(-1).done)==1);
 r=await fresh();p=r.p;for(let e=0;e<4;e++){await p.evaluate(e=>{W.ci=e;render()},e);let n=await p.evaluate(e=>W.d[e].length,e);for(let j=0;j<n;j++){await r.tick(e,j);await p.evaluate(()=>stopT())}}await p.click('text=Termina');await p.waitForTimeout(400);t=await p.evaluate(()=>document.querySelector('.eas').innerText.replace(/\n+/g,' '));ok('4 su 5 vale',/4 esercizi su 5.*Vale già/.test(t),t);
 // cambia esercizio
 r=await fresh();p=r.p;await p.click('[aria-label="Altre opzioni"]');await p.waitForTimeout(300);await p.click('text=Cambia esercizio');await p.waitForTimeout(500);t=await p.evaluate(()=>[...document.querySelectorAll('.swo b')].slice(0,3).map(x=>x.innerText));ok('manubri prima',t[0]=='Panca piana manubri',t);await p.screenshot({path:'out/nb3.png'});
 await p.click('text=Panca piana manubri');await p.waitForTimeout(400);ok('cambiato',await p.evaluate(()=>W.pl[0].e)=='Panca piana manubri');
 // storico
 r=await go(cl(),{wait:300});p=r.p;await p.evaluate(()=>{he(0);heSet(0,'k','725');heSave()});ok('storico chiede',/molto alto/.test(await toast(p))&&await p.evaluate(()=>S.log[0].s[0].k)<100);await p.evaluate(()=>heSave());ok('storico salva',await p.evaluate(()=>S.log[0].s[0].k)==700);
 // valori normali: nessuna domanda su tutti gli esercizi
 r=await fresh();p=r.p;ok('normali',await p.evaluate(()=>S.log.every(l=>l.s.every(s=>!nbBad(l,s,{k:0,r:0},0,0)||s.k>195))));
 for(const [lg,re,cx] of [['en',/725 kg\? Your best is/,/reps\? Your best/],['es',/¿725 kg\? Tu máximo/,/repeticiones/],['fr',/Ton maximum/,/répétitions/],['de',/Dein Maximum/,/Wiederholungen/],['pt',/Seu máximo/,/repetições/]]){const S=cl();S.u.lg=lg;r=await fresh(S);p=r.p;await p.evaluate(()=>{W.d[0][0].k=725;W.d[0].forEach(s=>s.ok=1);fin(0)});await p.waitForTimeout(200);let x=await box(p);await p.evaluate(()=>{W.nb=null;W.d[0][0].k=60;W.d[0][0].r=88;W.d[0][0].ok=0;tick(0,0)});await p.waitForTimeout(150);let y=await toast(p);ok(lg,re.test(x)&&cx.test(y)&&!/giusto|Correggi/.test(x+y),[x,y]);console.log('   ',x,'|',y);if(r.errs.length)ok('err',0,r.errs)}
 const S=cl();S.u.un='lb';r=await fresh(S);p=r.p;await p.evaluate(()=>{W.d[0][0].k=725;W.d[0].forEach(s=>s.ok=1);fin(0)});console.log(await box(p));
 console.log('falliti',bad)}catch(e){console.log(e.message.slice(0,500))}await L.close()})()
