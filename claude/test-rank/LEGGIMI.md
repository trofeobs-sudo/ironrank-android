# Test dei rank (1.9.2)
Servono Node e Playwright. Da questa cartella:
- `node cal.js ../../ironrank.html cal-new.json` · calibrazione su Strength Level (`ref.js`)
- `node suite.js ../../ironrank.html suite-new.json` · monotonia, secondari, recupero, profili, schede a caso, errori di battitura
- `node edge.js ../../ironrank.html edge-new.json` · casi limite
- `node ui.js ../../ironrank.html` · pagine aperte con dati rovinati
- `report.js` scrive l'elenco completo (serve anche `cal-old.json` ed `edge-old.json` dalla versione precedente).
