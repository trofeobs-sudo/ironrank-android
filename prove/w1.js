const L=require('./lib.js'),ok=(n,p,i)=>L.ok('w1',n,p,i);
const D=864e5,at=+new Date('2026-12-23T18:00:00+01:00');
const ex=(e,g,s,r,o={})=>Object.assign({e,g,s,r,nt:''},o);
const lg=(e,g,d,s,o={})=>Object.assign({d:at-d*D,t0:at-d*D-3e6,e,g,u:'k',s},o);
const st=(plan,log,u={})=>({u:L.user(u),plan:{A:plan},log,ses:[],steps:{},inj:[]});
exports.ex=ex;exports.lg=lg;exports.st=st;exports.at=at;
const go=async(S,o={})=>{let r=await L.open(Object.assign({at,ls:{ir:S},rm:1,h:844,w:390},o));r.p.setDefaultTimeout(4000);r.start=async()=>{await r.p.evaluate(()=>{W={day:'A',t0:Date.now(),pl:S.plan.A.map(x=>JSON.parse(JSON.stringify(x))),d:{},f:{},ci:0};sw();openL('wk')});await r.p.waitForTimeout(400)};r.tick=async(e,j)=>{await r.p.click(`[data-ck="${e}-${j}"]`);await r.p.waitForTimeout(120)};r.w=f=>r.p.evaluate(f);r.sh=n=>r.p.screenshot({path:'out/'+n+'.png'});return r};
exports.go=go;
if(require.main===module)(async()=>{
 const P=[ex('Panca piana','Petto',4,8),ex('Lat machine','Dorsali',3,10),ex('Plank','Addome',2,30,{u:'s'}),ex('Trazioni','Dorsali',3,8)];
 const LG=[lg('Panca piana','Petto',4,[{k:30,r:15},{k:45,r:10},{k:55,r:8},{k:65,r:8}]),lg('Lat machine','Dorsali',4,[{k:80,r:10},{k:80,r:10},{k:80,r:10},{k:50,r:12,t:'d'}]),lg('Plank','Addome',4,[{k:0,r:45},{k:0,r:40}],{u:'s'}),lg('Trazioni','Dorsali',4,[{k:0,r:9},{k:0,r:8},{k:0,r:7}])];
 let r=await go(st(P,LG)),{p}=r;await r.start();
 ok('campi',await r.w(()=>JSON.stringify(Object.values(W.d).map(a=>a.map(s=>s.k+'x'+s.r))))=='[["30x15","45x10","55x8","65x8"],["80x10","80x10","80x10"],["0x45","0x40"],["x9","x8","x7"]]',await r.w(()=>JSON.stringify(W.d)));
 await r.sh('1');await p.click('.sgu');await p.waitForTimeout(150);
 ok('usa',await r.w(()=>W.d[0].map(s=>s.k).join())=='30,45,55,67.5',await r.w(()=>JSON.stringify(W.d[0])));await r.sh('2');
 await p.click('.sgu');ok('annulla',await r.w(()=>JSON.stringify(W.d[0][3]))=='{"k":65,"r":8,"ok":0}',await r.w(()=>JSON.stringify(W.d[0][3])));await p.click('.sgu');
 await p.fill('[aria-label^="kg serie 4" i]','70');ok('badge a mano',(await p.textContent('.sgb'))=='+5',await p.textContent('.sgb'));
 await r.tick(0,0);ok('timer su',await r.w(()=>document.body.className+$('#tm').style.display));await p.waitForTimeout(300);
 ok('kb via dopo spunta',await r.w(()=>!document.body.classList.contains('kb')));await r.sh('3');
 await p.focus('[aria-label^="kg serie 3" i]');await p.waitForTimeout(500);ok('kb',await r.w(()=>document.body.classList.contains('kb')));await r.sh('4');
 await r.w(()=>{T.end=Date.now()+2600});await p.waitForTimeout(400);await r.sh('5');
 // tastiera chiusa con Indietro: finestra piccola e poi grande, campo ancora attivo
 await p.setViewportSize({width:390,height:500});await p.waitForTimeout(200);let k1=await r.w(()=>kbOn());await r.sh('4b');await p.setViewportSize({width:390,height:844});await p.waitForTimeout(200);let k2=await r.w(()=>kbOn()+' '+document.activeElement.tagName);ok('indietro chiude',k1&&k2=='false INPUT',[k1,k2]);
 await p.click('[aria-label^="kg serie 3" i]');ok('ritocco riapre',await r.w(()=>kbOn()));
 for(let j=1;j<4;j++)await r.tick(0,j);
 ok('non salva da solo a metà',await r.w(()=>!W.f[0]));await p.click('text=Completa');await p.waitForTimeout(300);
 ok('va al 2',await r.w(()=>W.ci==1&&W.f[0]==1));await r.sh('6');await p.click('.sgu');await r.sh('7');ok('tutte',await r.w(()=>W.d[1].map(s=>s.k).join())=='82.5,82.5,82.5'||await r.w(()=>W.d[1].map(s=>s.k).join())=='81,81,81',await r.w(()=>W.d[1].map(s=>s.k).join()));
 // sposta dopo con Usa attivo, poi torna
 await r.w(()=>swLater(1));ok('s.o segue',await r.w(()=>!!W.d[3][0].o&&W.pl[3].e=='Lat machine'));
 // ricarica a metà
 await p.reload();await p.waitForTimeout(800);ok('ricarica',await r.w(()=>W.day=='A'&&!!W.d[3][0].o));
 await r.w(()=>{W.ci=1;render()});await r.tick(1,0);await r.tick(1,1);await p.click('text=Completa');await p.waitForTimeout(200);
 ok('corpo libero',await r.w(()=>W.ci==2));for(let j=0;j<3;j++)await r.tick(2,j);await p.click('text=Completa');await p.waitForTimeout(200);
 for(let j=0;j<3;j++)await r.tick(3,j);await p.waitForTimeout(500);
 ok('fine da sola',await r.w(()=>W.f[3]==1&&!!document.querySelector('.fin2')&&!document.querySelector('.wbar')&&$('#tm').style.display!='flex'));await r.sh('8');
 await p.click('.f2b');await p.waitForTimeout(500);await r.sh('9');await p.fill('#agq','plank');await p.waitForTimeout(200);await r.sh('9b');
 await p.fill('#agq','crunch al cavo');await p.waitForTimeout(200);await p.click('.agr:not(.ind)');await p.fill('#agq','corsa');await p.waitForTimeout(200);let hasR=await p.$('.agr:not(.agnew)');if(hasR)await hasR.click();await p.waitForTimeout(150);await r.sh('10');
 await p.click('.aggo');await p.waitForTimeout(500);
 ok('aggiunti',await r.w(()=>W.pl.length==6&&S.plan.A.length==4&&W.ci==4&&W.pl[5].u=='min'&&topL()=='wk'),await r.w(()=>JSON.stringify([W.pl,topL()])));await r.sh('11');
 await p.fill('.exc .kgw input >> nth=0','30');await p.fill('.exc .kgw input >> nth=1','12');for(let j=0;j<3;j++)await r.tick(4,j);await p.click('text=Completa');await p.waitForTimeout(200);
 // annullo: l'esercizio di cardio resta, termina prima
 await p.evaluate(()=>stopT());await p.click('.wtb');await p.waitForTimeout(200);await r.sh('12');await p.click('text=Continua');
 await r.tick(5,0);await p.waitForTimeout(300);ok('di nuovo le scelte',!!await p.$('.fin2'));
 await p.click('text=Modifica');await p.waitForTimeout(200);ok('modifica torna normale',!await p.$('.fin2')&&!!await p.$('.wbar'));await r.tick(5,0);await r.tick(5,0);await p.waitForTimeout(300);ok('e poi scelte',!!await p.$('.fin2'));
 // crea
 await p.click('.f2b');await p.waitForTimeout(400);await p.fill('#agq','Zzz strano');await p.waitForTimeout(200);await p.click('.agnew');await p.waitForTimeout(300);await r.sh('13');await p.click('#agsh .agch >> nth=2');await p.click('.aggo2');await p.waitForTimeout(500);
 ok('crea',await r.w(()=>W.pl.length==7&&S.plan.A.length==4&&topL()=='wk'),await r.w(()=>JSON.stringify([W.pl[6],topL()])));
 await r.w(()=>swSkip(6));await p.waitForTimeout(200);ok('salta l\'ultimo: scelte',!!await p.$('.fin2'));await r.sh('14');
 await p.click('.f2b');await p.waitForTimeout(400);await p.goBack();await p.waitForTimeout(400);ok('indietro',await r.w(()=>topL()=='wk')&&!!await p.$('.fin2'));
 await p.click('.f2a');await p.waitForTimeout(500);ok('streak',await r.w(()=>JSON.stringify(S.ses.at(-1))).then(x=>/"tot":4,"done":4,"ok":true/.test(x)),await r.w(()=>JSON.stringify(S.ses.at(-1))));await r.sh('15');
 ok('log pulito',await r.w(()=>!JSON.stringify(S.log).includes('"o":')));
 ok('errori',!r.errs.length,r.errs);
 L.done('out/w1.json');await L.close()})().catch(async e=>{console.log(e.message.slice(0,600));await L.close()});
