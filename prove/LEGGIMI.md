# Prove automatiche
Partono da sole prima di ogni compilazione (`.github/workflows/build.yml`, lavoro `prove`): se una fallisce due volte di fila l'APK non si compila e la versione non esce.

- Tutte: `cd prove && npm ci && npx playwright install chromium && node tutte.js` (circa 3 minuti). Una sola: `node tutte.js notifica`.
- Un altro file da provare: `APP=/percorso/ironrank.html node tutte.js`.
- Nessuna prova usa la rete: il server degli Amici e del backup è finto (`srv.js`), il ponte con il telefono anche (`nat.js`, `lib.js`).

Cosa controllano: `sim` mesi di uso normale, `odd` numeri assurdi, app chiusa a metà, dati rovinati, `data` account, amici e backup, `notifica` serie segnate dalla notifica ad app chiusa, `emergenza` schermata di emergenza, `giro` tutte le schermate con il ponte del telefono, `amici`/`amici2` richieste di amicizia, dati degli altri controllati, senza rete, tasto Indietro, `nb` numeri fuori dal solito, `streak` fiamma e numero nel riepilogo, traguardi e immagini, `rp` recupero e pausa, `sk`/`ss`/`w1`/`w2` scheda, superserie, allenamento, `hc2` dati salute, `aggiorna` controllo degli aggiornamenti quando GitHub non risponde, `nomi` numero dell'elenco tolto dai nomi degli esercizi e scritte della barra in basso, `rank` regole del rank, "Da riconfermare", elenco esercizi, − Serie e + Serie, `animazioni` cambio scheda e finestra Oggi con le animazioni accese, `avviso` avviso "Salva i tuoi progressi" nel Profilo, con e senza animazioni, `../claude/test-rank` rank.

Quando si cambia un comportamento di proposito, si aggiorna la prova nello stesso commit. Quello che è Android vero (notifiche, widget, sveglie) qui non si prova.
