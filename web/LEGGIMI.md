# Rankora per iPhone (web app)

Nasce da `ironrank.html`, lo stesso file dell'app Android, che qui NON si modifica: `node web/build.js` crea `web/dist/`.

- `ponte.js` va in testa: finto `window.IRNative` con solo ciò che un iPhone sa fare (memoria, copie di backup in IndexedDB, accesso con Google). I metodi che mancano spengono da soli widget, notifiche e schermata di blocco.
- `guida.js`: guida per aggiungere l'app alla Home (design in /mnt/project-files/design/guida-home). Riconosce iPad, iOS 27, iOS 26 e precedenti dalla versione di Safari; i nomi dei tasti sono quelli del manuale Apple nelle 6 lingue.
- `testi.js`: privacy della versione iPhone, avviso al primo recupero, statistiche Umami (`/app/guida` = guida aperta, `/app` = aperta dalla Home). Se cambia l'indirizzo del sito va cambiato anche lì.
- `coda.js` va in fondo: passaggi tolti (promemoria, dati salute, vibrazione), accesso da web, uso senza rete.
- `account.html`: dove portano i link delle email (conferma, nuova password). Si apre in Safari, che non vede i dati dell'app sulla Home.
- `sw.js`: uso senza rete. Il nome della cache cambia a ogni build; la versione nuova si vede alla riapertura.
- `icona.svg`: logo A a tutto quadro (gli angoli li taglia iOS).

Prove: `node web/prova.js` (dopo la build; server locale, Supabase finto, schermo iPhone ma motore Chromium: Safari va provato a mano).
Prove con il motore di Safari: `web/safari/` (WebKit su Linux: stesso motore, non un iPhone vero). Hanno trovato i testi sovrapposti nelle immagini da condividere e lo spazio doppio sotto l'orologio.
Per usarla senza aggiungerla alla Home: `?web=1`.

Pubblicazione: `web/dist/` va nella cartella `app/` del sito Netlify → https://rankora.fit/app/ (anche https://rankora-app.netlify.app/app/)
Supabase › Authentication › URL Configuration › Redirect URLs: `https://rankora.fit/app/**` e `https://rankora-app.netlify.app/app/**`

Altre prove con il motore di Safari: `python3 web/safari/lingue.py en 4531 81` (scritte rimaste in italiano in 45 schermate, una lingua per volta) e `python3 web/safari/uso.py` (cinque allenamenti di fila, app chiusa a metà, backup, senza rete).

`python3 web/safari/fondo.py 390 844 4551 71 f_ it`: finestre che si aprono dalle altre, con dieci settimane di allenamenti; segna testi tagliati e parole spezzate (menu dell'esercizio, note e tipo di serie risultano "coperti": è lo sfondo del menu).
