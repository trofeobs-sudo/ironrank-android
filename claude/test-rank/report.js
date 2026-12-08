const fs=require('fs');const cal=require('./cal-new.json'),calo=require('./cal-old.json'),su=require('./suite-new.json'),eo=require('./edge-old.json'),en=require('./edge-new.json');
const GN=['Ferro','Bronzo','Argento','Oro','Platino','Diamante','Campione'];let N=0,L=[],tot={ok:0,ko:0};
const line=(s,ok)=>{N++;tot[ok?'ok':'ko']++;L.push(`Test ${N}: ${s} → ok ${ok?'sì':'**no**'}`)};
L.push('## 1. Calibrazione con carichi reali (Strength Level)','Per ogni esercizio: il massimale di un principiante, novizio, intermedio, avanzato ed elite (Strength Level), fatto a 5, 8 e 12 ripetizioni. Atteso: Principiante → Bronzo, Novizio → Argento, Intermedio → Oro, Avanzato → Diamante, Elite → Campione. Ok se il grado è giusto o a un passo.','');
cal.forEach((x,i)=>{let o=calo[i];let ch=o&&o.app!=x.app?` (prima ${o.app})`:'';line(`${x.n}, ${x.pl}, ${x.kg} kg × ${x.r} (livello ${x.lv}) → ${x.app}${ch}, atteso ${x.exp}`,Math.abs(x.d)<=1)});
let cats=[...new Set(su.map(t=>t.cat))];cats.forEach((c,ci)=>{L.push('',`## ${ci+2}. ${c}`,'');su.filter(t=>t.cat==c).forEach(t=>line(`${t.desc} → ${t.got} (atteso: ${t.exp})`,t.ok))});
L.push('',`## ${cats.length+2}. Casi limite (valori vuoti, nulli, negativi, fuori scala, caratteri speciali)`,'Atteso: nessun errore e nessun rank assurdo. Tra parentesi com\'era prima.','');
const fx=x=>x[1]=='ERR'?'ERRORE ('+x[2].split(':')[0]+')':(isFinite(x[3])?(x[3]>3.5?'Campione assurdo ('+(+x[3]).toExponential(1)+')':GN[x[1]<0?(x[3]>0?0:0):Math.min(6,x[1]+1)]+' '+(+x[3]).toFixed(2)):'NaN/Infinito');
en.forEach((x,i)=>{let ok=x[1]!='ERR'&&isFinite(x[3])&&x[3]<=3.5;let was=fx(eo[i]);line(`${x[0]} → ${fx(x)} (prima: ${was})`,ok)});
fs.writeFileSync('/mnt/project-files/claude/calibrazione/test-completi.md',`# Rankora · ${N} test di calibrazione e robustezza (8 dic 2026)\n\nRisultato: **${tot.ok} ok, ${tot.ko} no**. Profilo base: 25 anni, si allena da 3 anni (niente bonus), obiettivo Salute.\n\n`+L.join('\n')+'\n');
console.log(N,tot);
// riepilogo KO
const ko=L.filter(l=>l.endsWith('**no**'));console.log(ko.length);ko.slice(0,5).forEach(l=>console.log(l));
