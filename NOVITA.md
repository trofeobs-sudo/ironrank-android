Rankora 2.0.8
- Fine allenamento: se il rank complessivo scende perché hai allenato un muscolo nuovo, ora l'app te lo dice.
- Notifica dell'allenamento: durante il recupero resta il logo dell'app.
- Correzione: in Progressi e Scheda il tasto bianco non sfarfalla più quando cambi voce.
- Correzione: "Cerca aggiornamenti" poteva dire "serve internet" anche con la connessione attiva.
- Correzione: pillole dei muscoli in "Recupero" di nuovo della misura giusta.

Note tecniche (31 dic 2026, avviso account nel Profilo, non ancora pubblicato)
- `svCard` in `vProf`: per chi si allena già ma non ha un account con email, oppure ha un'email da confermare (`svKind`). Non c'è dove manca `IRN.openAuth`.
- La X lo nasconde 30 giorni (Store `ir_sv`); i due casi si contano a parte. Tocco: `svGo` allarga la riga fino alla schermata account, `svPre`/`svPost` in `popL` la fanno rientrare.
- Schermata nuova `AUV.v='nc'`: "Non hai ancora confermato la tua email", `svSend` manda un link nuovo, "Cambia email". Ci porta anche la riga in Impostazioni.
- Collegato: avviso verde per 3,4 secondi al posto del messaggio in alto (`svDone`, `svOk`).
- Prova: `prove/avviso.js`.

Note tecniche 2.0.8 (31 dic 2026, testi e web app)
- Parole spezzate nei riquadri di Percorso: "Gesamtvolumen" ora "Volumen gesamt", "entrenamientos" più piccolo.
- Web app: `web/stile.css` ferma le intestazioni (`.wtop`, `.wt2`, `.agtop`) sotto l'orologio e copre la fascia in alto a pagina scorsa (`.gsc`); Condividi sta tutto nello schermo.
- Prova: `web/safari/fondo.py` (34 finestre con `ricco.json`, testi tagliati e parole spezzate).

Note tecniche (30 dic 2026, voci in alto e notifica)
- `segPill`: muove il `::before` della voce scelta. Prima muoveva una copia (`.sgp`) e alla fine la toglieva: il tasto vero ripartiva da trasparente (`transition:all`) e il bianco spariva per un attimo. Prova: `voci` in `prove/animazioni.js`.
- `SerieLive.views`: nel recupero l'icona è sempre `ic_stat_ironrank`, anche dopo un record (tolta `ic_stat_record`). La spunta resta solo ad allenamento finito.

Note tecniche (29 dic 2026, controllo aggiornamenti)
- `updLast`: prima l'API di GitHub, poi `VERSIONE` e `NOVITA.md` da main. L'API ha un limite per indirizzo IP e ogni errore diventava "serve internet".
- In NOVITA.md il titolo di ogni versione deve restare "Rankora X.Y.Z" con le righe subito sotto: le legge anche l'app.
- Prova: `prove/aggiorna.js`.

Note tecniche (29 dic 2026, media del complessivo)
- `avgNew`/`avgCard` nel riepilogo: `W.v0` = media alla partenza, `W.n0` = muscoli senza rank alla partenza. Compare solo se la media scende e c'è un muscolo nuovo.
- `.rcb` è la pillola del recupero: il riquadro "Da riconfermare" l'aveva riusata nella 2.0.7. Ora è `.rcn`.
- Prova: `prove/rank.js`.

Rankora 2.0.7
- Rank più preciso: conta il peso che avevi quel giorno. Obiettivo e problemi fisici non lo cambiano più.
- Rank complessivo: media dei soli muscoli allenati, da 5 in su.
- Un orologio segna i rank da riconfermare dopo 90 giorni, con la serie da rifare. Il rank non scende.
- Allenamento: tocca i trattini in alto e vedi tutti gli esercizi del giorno.
- App più fluida: finestre, schermate e dati di Oggi si aprono e si chiudono in modo graduale.

Note tecniche 2.0.7 (29 dic 2026, rank e schermate)
- `sc` = `sc0` calcolato col peso del giorno della serie (`bwAt`, storico `u.wh`), riportato al peso di oggi: chi lo divide per `bwU()` ottiene il rapporto di quel giorno. Prima del primo peso scritto vale il primo.
- Tolti `injMul` (×1,2/×1,4 per problemi fisici) e `gf` (obiettivo), anche da `gapFor`. Il problema fisico salva ancora la streak.
- Principianti: `bnR`. Il bonus porta fino a Oro (`BCAP`); da lì la barra va dai kg con cui sei entrato in Oro a quelli veri di Platino. Prima restava ferma al 99%.
- Esercizio della libreria spostato a mano di muscolo (`gm`): per il rank conta nel suo muscolo (`rkG`, `rkL`). Quelli scritti a mano contano dove li metti.
- `ovr`: media dei muscoli con un rank, minimo `OVM` = 5. Il primo allenamento di un muscolo nuovo può abbassare la media.
- "Da riconfermare": `cfAll`/`cfOf`, in memoria con `RKC`. Rifare la stessa serie basta sempre; niente avviso sui muscoli con un problema segnato.
- Elenco esercizi: livello `wl` (`wlOpen`, `wlGo`, `wlSheet`), chiusura e trascinamento di Cambia esercizio. − Serie e + Serie animate da `sgFx`.
- Prova: `prove/rank.js`.

Note tecniche 2.0.7 (28 dic 2026)
- "Cosa c'è di nuovo" (`REL_NOTES`) nella 2.0.6 mostrava ancora le righe della 2.0.5: va cambiato a ogni versione, con le 6 lingue.
- Prima apertura: `warm` prepara le altre tre schede (`.wrm`, disegnate ma invisibili) quando non si muove niente: a logo fermo durante l'apertura animata, dopo 0,9 s senza, e di nuovo a giorno cambiato, perché `rkSig` svuota i calcoli. Un tocco la rimanda. Tolte le sfocature dalle entrate `up` e `pop2` e le larghezze animate dalle barre (ora `scaleX`).
- Cambio scheda: aspetto di prima; `go` muove subito la barra e sfuma la pagina, `goDo` disegna la nuova quando quella di prima è già sparita. `TGO` = ultima scheda toccata, `TBK` = si sta tornando a Oggi.
- Fogli che si chiudono: `shOut`, chiamata da `paint` per ogni foglio che sparisce, da qualunque strada. Schermate intere: `opIn`. Voci in alto (La mia scheda / Ghisa…): `segPill`. Giorno in Oggi: `dayGo`; tendina: `ogT`; calendario e anni: `fxIn`.
- Finestra "Oggi" (`HCW.v` = big): `hcGrow(b,a,k)` porta cerchio, icone e numeri dalla riga `.actr` al loro posto nella finestra e ritorno; `hcGeo` misura i posti prima che partano le animazioni (`HCM`). Sfondo scuro senza sfocatura solo qui: sfocare tutto lo schermo mentre si muove pesa sui telefoni.
- Modulo per scrivere i dati a mano: si apre e si chiude con `pseT(1/0)`, non più con `PSE=…;render()`.
- `closeL`: la chiusura di riserva dopo 350 ms ora conta le chiusure (`PN`); prima, chiudendo e riaprendo in fretta, chiudeva la schermata appena aperta.
- Prove: `prove/animazioni.js` e, con il motore di Safari, `web/safari/animazioni.py`.

Rankora 2.0.6
- Streak animata a fine allenamento, con traguardi da condividere a 10, 25, 50, 100 e 200.
- Dati salute: ora anche da Google Health o dai passi del telefono, oltre a Samsung Health.
- Allenamento: recupero ricordato per ogni esercizio, peso più basso dopo una pausa ed esercizi simili in cima quando ne cambi uno.
- Scheda: nuove animazioni, ricerca degli esercizi e "Incolla il testo" più precisi.
- Correzioni: serie dalla notifica sempre salvate, promemoria dopo il riavvio, richieste di amicizia da accettare e immagini da condividere nella tua lingua.

Note tecniche 2.0.6
- Immagini da condividere nelle 6 lingue (28 dic 2026): storia, adesivo e card del profilo avevano le scritte in italiano in ogni lingua, perché il canvas non passa dalla traduzione della pagina. Ora ogni scritta di `SHL`/`shData` usa `trS` (il nome della persona no); `max` stringe quelle lunghe.
- Amici ricontrollata (26 dic 2026): i dati degli altri passano SEMPRE da `amFr`/`amSn` (colore, numeri, date, id della forma giusta) prima di finire nella pagina; sul server lo stesso controllo è in `amici-sicurezza.sql` (vale anche per la 2.0.5). `amDemo` non cancella più `AM.acc`: quello che c'era resta in `AM.kp` e torna con `amOut`; nell'esempio niente codice né inviti.
- Amici, sincronizzazione: `amSync` anche all'apertura, tornando nell'app e quando torna la rete (prima solo a fine allenamento o aprendo Amici). `AMV` cambia a ogni mia azione: una risposta partita prima si butta e si rifà. Il nome cambiato nel Profilo va anche agli amici. Pallino (`nd`, `sgd`) su Progressi e Amici con richieste ricevute.
- Amici, richieste mandate: `AM.st` = [{id,n,c}], riga "In attesa" con Annulla (`amSent`, `amCancel`); il server le dice in `sent` e le toglie con `am_cancel` (in `amici-conferma.sql`). I fogli sono il livello `amsh`: si aprono con `amOpen`, si chiudono con `amShut` o con Indietro. `amCdN` pulisce il codice (trattini, messaggio incollato). Prova: `prove/amici2.js`.
- Streak nel riepilogo (26 dic 2026): `STK` prende il posto di "Vale per la streak". `STK.val` dà il numero solo se l'allenamento vale ed è il primo valido del giorno (altrimenti resta la riga di prima); `STK.on`, chiamata da `render`, disegna fiamma e numero una volta sola (`W.stkd`), poi si muove solo la fiamma. Traguardi e colori in `FL`: 10 rossa, 25 rosa, 50 viola, 100 verde, 200 dorata. Condividi apre `shr` con `SHF` = `stk` (storia) o `stks` (adesivo). `data-own` = elemento che `moNode` non tocca. Con `LM()` falso si vede solo lo stato finale. Prova: `prove/streak.js`.
- Coda della notifica (26 dic 2026): ogni azione di `SerieLive.queue()` porta `at` (quando) e `t0` (di quale allenamento). Alla partenza `lsTk`/`lsApply` la applicano PRIMA di decidere se chiudere un allenamento fermo da 3 ore: prima `autoClose` la ignorava, le serie segnate ad app chiusa si perdevano e finivano spuntate nell'allenamento dopo. Le azioni di un altro allenamento si scartano.
- Rete per gli errori (26 dic 2026): primo `<script>` della pagina, indipendente dal resto. `irLog(e,dove)` segna gli ultimi 5 errori in `ir_err` (solo sul telefono), `irFail` apre "Qualcosa è andato storto" (Riprova, Salva i tuoi dati, Invia l'errore) se l'app non parte (`IROK` mai messo) o se `render` fallisce due volte in 300 ms. Un errore dentro un tasto si segna e basta.
- Prove automatiche (26 dic 2026): cartella `prove/`, lavoro `prove` in `build.yml`; l'APK si compila solo se passano.
- Promemoria dopo un riavvio (26 dic 2026): `NotifReceiver.plan` li tiene anche in "sveglie" (IRNativePrivate) e li rimette a BOOT_COMPLETED e dopo un aggiornamento dell'app.
- Salvataggio non riuscito (26 dic 2026): `set` risponde subito, poi `checkDisk` fa un `commit()` vuoto fuori dalla pagina; se la scrittura è fallita chiama `saveKo()` (avviso, al massimo uno al minuto).
- Amici con conferma (26 dic 2026): chi usa un codice manda una richiesta (`AM.st` = in attesa), l'altro la vede in Amici e risponde (`amReqs`, `amAns`, funzione `am_answer` sul server). Serve `amici-conferma.sql`, da eseguire SOLO dopo la pubblicazione: le versioni vecchie non mostrano le richieste. Con il server di prima tutto resta com'era (amici subito).
- Impostazioni > Notifiche (26 dic 2026): con le notifiche attive l'esempio copriva tutto lo schermo e ora e tono non si potevano scegliere (dalla 2.0.1). `.nb` del benvenuto (position:fixed) vinceva su `.ntp .nb`: la classe dell'esempio ora è `.ntb`.
- Notifica dell'allenamento (26 dic 2026, tavola NotStretta): `SerieLive.views()` con layout nostri (`ls_riga`, `ls_aperta`, `ls_finita`, `ls_segmento`) dentro `DecoratedCustomViewStyle`; nome dell'app e icona li mette il telefono. L'icona piccola e il suo colore dicono lo stato: manubrio, spunta verde nel recupero, coppa oro per il record. Colori in `ls_colori` (chiaro e scuro). La barra mostra le serie dell'esercizio anche nel recupero: una barra del tempo si fermerebbe ad app chiusa. Nello stato "ls": `pr` = fine del recupero in cui mostrare "Nuovo record", `go` = serie per cui mostrare "Tocca a te" (li scrive solo `SerieLive`, `show()` li conserva), `dn` = serie degli esercizi già completati, per il totale finale. Il vecchio aspetto resta solo con `NOWBAR = true`. Provata su emulatori Android 11 e 16, non su un Samsung.
- Now Bar spenta (26 dic 2026): `SerieLive.NOWBAR = false`. Niente promozione a Live Update, niente guida al primo allenamento, niente voce "Now Bar" in Impostazioni (`lsLive()` risponde "na", `lsSam()` vuoto). Resta la notifica con i tasti, anche sulla schermata di blocco. Per riaccenderla basta `true`.
- Cambia esercizio (24 dic 2026): senza ricerca l'elenco è ordinato da `swSim`: stesso movimento (`SWF`, famiglie per muscolo), stessa inclinazione, attrezzo diverso, già fatti, esercizi comuni; scendono varianti della stessa postazione, versioni particolari (`SWV`), elastico ed esercizi già nell'allenamento di oggi. Prima: già fatti, poi ordine alfabetico.
- Numeri fuori dal solito (24 dic 2026): il controllo c'era solo sulla ✓ e solo sui kg; "Sì, salva tutte" e i numeri cambiati dopo la ✓ lo saltavano. Ora `nbGate` controlla ogni salvataggio dell'allenamento (`fin`, `wEnd`, `endW`, `swOpen`) e apre `nbBox` nella card (Correggi / Sì, è giusto). Limite: 2,5 volte il massimo dell'esercizio, per kg e ripetizioni (ripetizioni solo sopra 30, secondi 180, minuti 120). `s.w`: 1/2 chiesto, 4/8 confermato. Vale anche modificando un allenamento passato (`heSave`). Senza domanda: `autoClose`, che salva da solo un allenamento dimenticato.
- "Termini qui?": conta anche gli esercizi con serie spuntate ma senza Completa (`wHas`), che venivano già salvati; la streak usa lo stesso conto di `recSes`.
- Ricerca esercizi (24 dic 2026): `xFind` in Aggiungi esercizio e Cambia esercizio. Ogni nome (6 lingue, inglese, `EXALIAS`, `XAL`) diventa radici comuni: `XPH` espressioni, `XSY` sinonimi, `XGR` muscoli, `XEQ` attrezzi. Vale l'inizio di parola, l'ordine non conta, gli errori di battitura si correggono; senza risultati esatti propone i simili ("Forse cercavi"), e se i filtri nascondono tutto cerca fuori dai filtri. Per un modo di dire nuovo basta aggiungerlo in `XAL` (con * davanti se è una parola generica che deve proporre quell'esercizio per primo). L'indice si prepara a pezzetti con `xWarm`. `exMatch` non è cambiato: rank e storico restano identici.
- Incolla il testo (24 dic 2026): `plSpec` legge serie, ripetizioni, piramidali, "max", tempi, carichi, RPE/RIR/%, recuperi; `plTab` le tabelle; `xBest` riconosce il nome (`sure` 2 esatto, 1 sicuro, 0 incerto). Parole in più senza significato per l'app vanno nella nota ("fermo"). Una variante che non c'è nell'elenco resta com'è scritta; un nome sconosciuto diventa una riga gialla, con serie e ripetizioni già messe. "A1/A2", "Superserie:" e "X + Y" diventano superserie. Il recupero scritto (`rc` nella bozza) finisce in `S.rst` quando si usa la scheda. Nomi già usati nella scheda o nello storico (`XOWN`) non si toccano.
- Animazioni della Scheda (24 dic 2026): `paint()` chiama `skPre` prima del ridisegno (posizioni di giorni ed esercizi, chiave `data-sk`) e `skPost` dopo: ogni elemento va dalla posizione di prima alla nuova, chi arriva compare, chi va via resta un attimo come copia `.skg` e sfuma. I comandi della Scheda chiamano solo `render()`. Vale per la Scheda, Controlla/Crea a mano e Schede passate. Con `data-sk` `moKids` sposta l'elemento invece di riscriverlo. `skNew` accende gli esercizi appena aggiunti; `skFw` fa entrare di lato la schermata successiva. Niente animazioni se `LM()` è falso.
- Dati salute (24 dic 2026): finestra al centro `vHc` (livello `hc`, `HCW.v` = pick, wait, ok, miss, big, set) per Google Health (`g`, com.fitbit.FitbitMobile), Samsung Health (`s`) o solo telefono (`t`). La fonte sta in `ir_hs` e si legge solo quella; vuota = collegati con la 2.0.5, come prima. `ir_hc` = '0' dopo Scollega o "Cancella tutto": non si ricollega da sola. Google Health scrive in Health Connect solo le kcal totali: le attive sono totali meno basali stimate. `S.hm` = giorni corretti a mano da collegati: la lettura può solo alzarli.
- Animazioni della finestra: `hcFx` (ingresso, altezza, icone che si uniscono, cerchi), `hcOut` (uscita e riga in Oggi), `hcNum` (numeri che salgono), tutte con `skAn` dopo `render()`.
- Recupero per esercizio (24 dic 2026): −15/+15 (`tmAdj`) cambiano il recupero in corso e quello di quell'esercizio per le volte dopo, anche nei prossimi allenamenti: `S.rst` = {nome: secondi, 15–600}, nel backup. `W.rt` = esercizio e durata del recupero in corso, null dopo il riscaldamento. Salta non cambia niente; nelle superserie conta il secondo esercizio. Il +15 della schermata di blocco vale allo stesso modo (`rs` e `rx` in `lsState`, `SerieLive`).
- Peso suggerito dopo una pausa (24 dic 2026): `pauOf` = giorni di fila senza allenare quel muscolo dall'ultima volta dell'esercizio. Da 21 giorni −5%, da 28 in su −10% (`PAU`), arrotondato al passo dell'esercizio (sui pesi piccoli può restare uguale); negli assistiti sale l'aiuto. Rank, record e serie già scritte non cambiano.
- Scheda del muscolo: la percentuale del volume non compare finché quel muscolo non è stato allenato nella settimana (prima "−100%").
- Risposte di Ghisa (24 dic 2026): `GA` riscritto. I pesi vengono solo da `sugW` ("Cosa alleno oggi?", "Devo aumentare il peso?", "Cosa posso migliorare?"), quindi dicono sempre la stessa cosa del Suggerito, pause comprese (`pau`). `stuckL` = esercizi fermi (né massimale né peso migliori nelle ultime 3 volte). I muscoli secondari contano come nel rank (`indS`, `hitG`); quelli con un problema segnato non vengono mai spinti (niente "Pochi", "Punto debole" o rank da attaccare). Il mese scorso si confronta alla stessa data; il primo rank non è una salita.
- `PRB`: con un problema "non superare X" (era "resta a X"). `refEx` e `gapFor` ignorano le serie fuori scala. `ghisaOk` toglie dalle notifiche le frasi fuori posto ("Primo allenamento", "Buongiorno" di sera, "Poche ore").

Rankora 2.0.5
- Scheda: la crei incollando il testo o a mano, la cambi quando vuoi e ritrovi quelle passate. Ora ci sono anche le superserie.
- Allenamento: ogni serie riparte dai pesi dell'ultima volta, con un timer più comodo e un nuovo finale.
- Rank: tutti i 462 esercizi ricontrollati, con soglie più vicine ai carichi reali.
- Samsung Health: passi del giorno completi e aggiornati più spesso.
- Correzioni: backup online senza account, mappa muscolare, pulsanti del profilo e schermate più fluide.

Note tecniche 2.0.5
- Note legali (24 dic 2026): Privacy allineata al sito nelle 6 lingue (account con Google, email e password o senza account; backup e Amici su Supabase in Irlanda; diritti). Contatto: rankora.supportteam@gmail.com. Se cambia un testo qui, cambiarlo anche nel sito.
- Scheda (24 dic 2026): una sola scheda in uso, con nome `S.pn` e inizio `S.pd` (`S.pa`/`S.pc` = primo inizio e allenamenti di prima, se ripresa). Quelle passate stanno in `S.old` [{n,a,b,c,p:[[giorno,esercizi]]}], in un elenco perché il server riordina le chiavi. `plNew` archivia quella in uso e mette la nuova; storico, record e rank non cambiano. `nextDay` guarda solo gli allenamenti da `S.pd`. `S.nh` ricorda quanti giorni aveva ogni scheda: `streaks` conta le pause e le settimane di prima con la scheda di allora.
- Creazione: bozza `PB` (`ir_pb`, resta se si esce) nella schermata `pbd`, da testo (`pbNext`) o a mano (`pbHand`). I comandi della Scheda lavorano su `PL()`: la bozza se è aperta, altrimenti `S.plan`; salvano con `plSv`. Righe non capite in `PB.bad`, foglio Completa `pfx` (`FX`), esercizio scelto con `AG.one`. `skDone` chiude insieme tutte le schermate aperte.
- `parsePlan`: una riga senza numeri che è un esercizio non diventa più un giorno e non sparisce; primo titolo = nome della scheda; muscoli come titoletti dentro Push/Pull/Giorno 1; nome e serie su due righe. Importare non aggiunge più giorni a quelli già presenti.
- Backup: `bkClean`/`bkS`/`mrg` portano anche i campi nuovi e `x.ss` (le superserie si perdevano nel ripristino). Unendo due schede diverse resta quella del telefono, l'altra va tra le passate.
- Samsung Health (24 dic 2026): Samsung scrive i passi del giorno in un record solo 00:00–23:59; la lettura "fino ad adesso" ne contava solo la quota di ore già passata. Ora passi, minuti e kcal attive si leggono fino a mezzanotte, e il record lungo (≥12 ore) si prende intero (`HealthDays.kt`, prove in `HealthDaysTest`). Totali e basali restano fino ad adesso, perché Health Connect riempie le ore vuote con le basali. Per i passi, se ci sono dati Samsung valgono solo quelli (Android conta anche i passi del telefono e le due fonti si potevano sommare).
- Letture in parallelo, ognuna indipendente (`parziale` se una manca), limite di 10 s. Nel JS: `hcSync` legge solo oggi, i 7 giorni alla prima lettura, a giorno cambiato e ogni 30 minuti; parte subito all'apertura (prima dopo 1,5 s), ogni minuto con l'app aperta, e se fallisce riprova dopo 0,5, 2 e 5 s. "Collegato" resta in `ir_hc`. In Impostazioni "dati delle HH:MM" è l'ora in cui Samsung ha scritto gli ultimi passi (`fino`).
- Esercizi e rank (23 dic 2026): ricontrollati tutti i 462. Riferimenti Strength Level aggiunti in `claude/test-rank/ref.js` (35 con carico, 28 a ripetizioni): fuori scala da 180 a 83 su 2.607 prove (quasi tutti novizi sui pesi leggeri, voluto). `EXF`: circa 140 fattori rifatti (addominali, corpo libero, isometrie, deltoidi posteriori, cavi). Affondi, step-up, split squat e squat bulgaro generici contano il peso del corpo (`b` 0,8), prima senza kg non davano rank. Le versioni con bilanciere o manubri restano a carico.
- Muscoli: abductor machine, abduttori ai cavi e pull through → Glutei; sumo squat manubrio → Quadricipiti; stacco sumo manubrio → Lombari; rematori per deltoidi posteriori → Spalle; i 5 esercizi con curl → Bicipiti (è il curl che limita il carico). Le serie già salvate si spostano da sole all'apertura (`mig`), tranne dove il muscolo è scelto a mano. Nuove righe in `SEC`.
- Spalle (24 dic 2026, richiesta di Trofeo): alzate laterali, frontali e posteriori un po' più severe del riferimento in basso e nel mezzo, uguali in alto (avanzato ed elite), allo stesso modo con manubri, cavi e macchina. Prima quelle ai cavi erano più facili del riferimento. Presse invariate.
- Pesi leggeri: l'aiuto del 10% del peso corporeo in `sc` si ferma sotto Bronzo (2 kg di alzate ai cavi davano Bronzo). `bwf` usa per gli esercizi dell'elenco la stessa quota del rank. Attrezzi corretti in `EQX`.
- Superserie nella Scheda: `x.ss=1` = unito all'esercizio subito dopo (solo coppie, mai a minuti); `ssFix` toglie i legami non più validi, `ssW` dice il compagno, `mv` sposta la coppia intera e dentro la coppia scambia i due, `rmEx` scioglie. Foglio `ssp` (`ssOpen`/`ssSet`). All'avvio `sd` riempie `W.ss`. Se uno dei due è saltato per oggi la coppia si scioglie (`ssUp`). Tolti la voce "Riscaldamento e superserie", il suo foglio e le serie R calcolate da sole: il riscaldamento si segna dal numero della serie. Schermata di blocco: `lsState` manda `pt` (posizione del compagno) e `SerieLive` alterna come l'app.
- Pesi (`initSets`, `pvOf`, `pvS`): ogni serie parte da kg e ripetizioni della seduta precedente (secondi e minuti compresi; i drop set non si copiano, le serie in più ripetono l'ultima). La riga `sgRow` sostituisce "Ultima volta" e "Il peso sale": Usa (`sgUse`) cambia solo le serie più pesanti (le più leggere negli assistiti, tutte se sono pari) e ritoccando torna indietro. I valori di prima stanno sulla serie (`s.o`), quindi seguono spostamenti, cambi e riscaldamento; nel log non finiscono. "Ho un fastidio" abbassa solo le serie sopra il peso consigliato.
- Timer: `#tm` è staccato dal fondo; `body.tmr` = recupero in corso (nasconde Annulla/Termina), `body.kb` = si sta scrivendo in un campo della card (`kbIn`, `kbRe`): la barra scende e i secondi compaiono in `.tmk`, al posto dei trattini. Su Android il tasto Indietro chiude la tastiera senza togliere il cursore: lo si capisce dall'altezza della finestra.
- Fine allenamento: `tick` chiama `wEnd` quando tutti gli esercizi sono completi, saltati o spuntati per intero (`wLast`), anche dalla schermata di blocco (`lsPull`); `.fin2` = Termina allenamento / Aggiungi esercizio. L'elenco si apre con `AG.w` ("Solo per oggi"): gli esercizi vanno solo in `W.pl` con `xt:1`, la scheda non cambia e non entrano nel conto della streak (`recSes`, `endSheet`).
- `render()` non riscrive più tutta la pagina: `paint()` confronta il nuovo HTML con quello a schermo e aggiorna solo ciò che cambia (`moKids`/`moNode`). Si riscrive tutto solo se cambia la schermata (`scrK`) o se serve l'animazione di ingresso (`anim`). Le classi in `MO1` (animazioni una volta sola) fanno sostituire l'elemento.
- I fogli (`FGL`, `SSH`) non spostano la pagina; chiudendo una schermata si torna al punto di prima (`LYS`). Ghisa segue un orologio unico (`ghSync`).
- Recupero: i pulsanti usavano la classe `rc` del riepilogo finale e ne prendevano l'animazione; ora `rcb`.
- Mappa: muscolo senza rank `MOFF` (#262A31), prima era quasi uguale al Ferro.
- Profilo: dopo l'animazione di ingresso la card copriva i pulsanti in alto; ora `.pft` sta sopra e l'animazione non lascia livelli (`backwards`).
- Traduzioni: aggiunti i testi che restavano in italiano o tradotti a metà nelle altre lingue (volume nella scheda del muscolo, menu e modifica degli esercizi in Scheda, importazione, ripristino, passi, "Prossimo" nel riepilogo). I segnaposto dentro una `textarea` non passano da `trDom`: vanno scritti con `I(it,en)`.
- Scheda: il "Tipo" lo decide l'app dall'esercizio (`exKA`). La scelta a mano ("Come si segna": Peso e ripetizioni, Solo ripetizioni, Secondi, Minuti) sta sotto "Altre opzioni" (`exKH`, `EKO`); è già aperta per i nomi che l'app non riconosce e quando è diversa da quella automatica.
- Testi: circa 140 scritte accorciate o tolte, tabella approvata il 23 dic 2026. Regole: se basta il titolo niente descrizione; una frase sola; sempre rank (non grado), record (non PR), allenamento (non seduta); niente formule né dettagli interni. Problemi fisici nella riga del peso: `PRB(zona, kg)`. Numeri con il punto delle migliaia: `nfG`. Senza rete il messaggio è uno solo: "Sei offline. Riprova tra poco."

Rankora 2.0.4
- Allenamento rifatto: schermata più pulita, nuova animazione di partenza e note su ogni esercizio.
- 144 esercizi nuovi, ognuno col suo disegno: ora sono 462, anche con l'elastico.
- Nuove lingue: spagnolo, francese, tedesco e portoghese. Si scelgono in Impostazioni › Lingua.
- Correzioni a rank, allenamento e backup online, più affidabile con due telefoni.

Note tecniche 2.0.4
- Allenamento (design "Allenamento rifatto"): tolte riga serie/streak, legenda R/D/C, chip 60/90/120/180 e Copia ultima; il "=" nel campo kg diventa una riga sotto ("Il peso resta ›"); pulsanti [−][+][Completa]; Completa con serie scritte e non spuntate chiede "Salva solo N / Sì, salva tutte"; Termina con esercizi mancanti apre "Termini qui?" con quanti ne mancano per la streak; il foglio "Prima di iniziare" non si apre più da solo: è la voce "Riscaldamento e superserie" del menu ⋯; il recupero è una barra in basso con −15, +15 e Salta.
- Animazione di partenza: solo il corpo davanti, tutti i muscoli del giorno uno dopo l'altro; quelli dietro (glutei, dorsali, femorali…) sono le loro forme viste da dietro, con alone e bordo tratteggiato che pulsa. Nessun testo. Il cronometro parte alla fine; la domanda della schermata di blocco arriva dopo l'animazione.
- Note: testo libero fino a 200 caratteri, una per esercizio e valida in tutte le schede (S.nts), nella card dell'allenamento e in cima alla pagina esercizio. Vanno nel backup.
- Oggi: "Oggi · N esercizi" con nome del giorno e muscoli, lista a tendina. Riquadro attività vuoto nascosto (resta Collega Samsung Health / Scrivi a mano).
- Profilo: Attività apre una pagina con tutti gli anni (chip anno, allenamenti, ore, settimane attive, 12 mesi a quadretti).
- Scheda: giorni chiudibili (aperto quello di oggi), Importa da testo in fondo quando la scheda c'è già. Impostazioni: la scritta in fondo dice "Dati sul telefono, con una copia nel backup online" se il backup online è acceso. Pagina esercizio: "da nov 2025" se non è quest'anno. Percorso: la settimana vuota in corso è tratteggiata ("in corso") invece di "0,0". Progressi: griglia dei rank a 2 colonne, nomi interi. Aggiungi esercizio: nomi su due righe. Telefoni piccoli: meno righe che vanno a capo in Impostazioni e Profilo.
- Ghisa: tolto il codice della chat con l'AI e della lettura della scheda da foto (usava la stessa AI e non aveva più pulsanti dalla 2.0.3). Restano le domande stabilite, con risposte calcolate sul telefono. Tolta la frase su Claude dalla privacy; corretta l'unità in lb in una risposta inglese.
- Esercizi: 144 nuovi da Open Exercise Art (`NEWX3`, 120 da palestra e 24 con l'elastico), nomi it/en, muscolo, attrezzo e fattori rank stimati a partire da esercizi simili. Elastico e pochi altri sono senza carico (niente rank). `EXKD` e `BWX` danno tipo (kg, secondi, senza carico) e quota di corpo libero dei nuovi senza leggerli dal nome. Nuovo filtro attrezzo "Elastico". 5 disegni del pacchetto erano doppioni: niente voce nuova; Leg press orizzontale e Push down monolaterale hanno ora il disegno giusto.
- Corpo libero: 27 esercizi (squat a corpo libero, sit-up, nordic curl, muscle-up, V-up, glute bridge…) chiedevano i kg anche senza zavorra; ora bastano le ripetizioni (`bwf` usa la quota di `EXF`). Le serie già salvate restano com'erano; massimale stimato e record di questi esercizi contano anche il peso del corpo. Rank invariati.
- Riconoscimento: "inclinata" e "declinata" non si confondono più ("panca inclinata" diventava Panca declinata). Test rank invariati (1.328/1.335).
- Correzioni del test completo (22 dic 2026, 23 errori). Rank: 0 kg non dà più rank (il minimo del 10% del peso corporeo resta solo per i pesi leggeri veri, `k*2.5`); una serie fuori scala non conta nemmeno per i muscoli secondari; Stacco e curl con bilanciere e 3; isometrie del collo senza rank (`i:0`).
- Backup e ripristino: tornano anche note (`nts`), attrezzi degli esercizi creati (`cxa`) e inizio dei congelamenti (`frzFrom`), con `bkS`; "Unisci" passa da `mrg()` e rimette le sedute in ordine. Il muscolo scelto a mano (`gm`) si salva anche nel log e `mig()` lo riporta sulle serie vecchie.
- Backup online: prima di `bk_put` un account con email legge `bk_mine` (`obPull`); se la copia l'ha scritta un altro telefono (`ir_ob.st` diverso) unisce ciò che manca, senza far tornare gli esercizi cancellati qui (`S.rm`, `S.lc`). `po` conserva l'ordine dei giorni, che jsonb riordina. Il rinnovo della sessione non perde più email e tipo di account. "Cancella tutto" stacca il telefono dall'account: la copia online resta.
- Dati rovinati: all'apertura si sistemano, l'originale resta in `ir_bad` e lo storico si riprende dalla copia online (`ir_ob.lost`).
- Esercizi assistiti: i kg sono l'aiuto. Il consiglio lo riduce, i record premiano meno aiuto, il volume non lo conta (`assL`, `vk`).
- Allenamento: cambio esercizio nella scheda con il tipo giusto (e Annulla rimette tutto), "Ho un fastidio" segue l'esercizio spostato, niente serie con 0 ripetizioni, rinominare il giorno durante l'allenamento. Totale allenamenti uguale ovunque (`nSes`); tolto l'ultimo esercizio va via anche l'allenamento; nessun record a parità di massimale.
- Scheda: "Leg press: 4x10", "4x8 Panca piana" e "Panca 80kg 4x8" si capiscono; i giorni chiamati solo con un numero diventano "Giorno N".
- Testi rimasti in italiano (inglese soprattutto) tradotti; scritte tagliate sugli schermi piccoli sistemate.

Rankora 2.0.3
- Nevica su Rankora: fiocchi leggeri in Oggi fino all'8 gennaio. Si spengono da Impostazioni.
- Gli esercizi scritti a mano si capiscono molto meglio: "panca con manubri", plurali ed errori di battitura.
- Corpo libero: anche le ripetizioni oltre 15 ora fanno salire il rank.
- Rank più giusti per trazioni, esercizi con un manubrio e farmer walk.

Note tecniche 2.0.3
- Riconoscimento esercizi a parole (exTokM): toglie con/al/da, sinonimi e plurali (EXSYN), attrezzo (EXEQ) e muscolo (EXMU); 168/168 frasi di prova (prima 118). Ricerca di Aggiungi esercizio a parole. Se l'attrezzo scritto non c'è nell'esercizio trovato, il fattore viene dal nome scritto.
- Corpo libero: e1rB, ripetizioni oltre 15 all'82% di Epley (fino a 150).
- Ricalibrazioni: trazioni donna x .74 in tutte le prese; panca/lento/croci monolaterali manubrio, farmer walk .8. Test rank invariati (1.328/1.335).
- Tolto "Da foto" (Crea scheda o Importa da testo); "Crea la mia scheda" apre Aggiungi esercizio; benvenuto senza "scheda consigliata"; rotella età non si schiaccia sugli schermi bassi; due frasi inglesi corrette.
- Neve di Natale in Oggi (design NatOggi): ~15 fiocchi piccoli e trasparenti dietro al saluto, si fermano quando scorri. Dal 20 dicembre 2026 all'8 gennaio 2027 compresi, poi spariscono da soli. Interruttore "Neve di Natale" in Impostazioni › App (ir_xmo), visibile solo in quei giorni. Seguono Riduci animazioni e Animazione di apertura.
- Berretto di Ghisa, regalo, sfida dei 12 giorni, apertura e coriandoli di Natale: disegnati e provati, ma tolti su richiesta di Trofeo (20 dic). Restano nella storia del ramo (commit b1dfe53).

Rankora 2.0.2
- Streak più resistente: allenarsi con costanza ora ha un vantaggio in più.
- Codici amico: la casella accetta anche i codici più lunghi.
- App più veloce: le schermate si aprono subito anche con tanti allenamenti salvati.
- Si apre senza attese anche con poca rete, e i caratteri restano gli stessi offline.
- Note di aggiornamento più brevi: solo le novità della nuova versione.

Note tecniche 2.0.2
- Velocità: i rank restano in memoria finché non cambiano storico, profilo, problemi fisici o giorno (prima si ricalcolavano a ogni tocco); un solo passaggio sullo storico per tutti i muscoli; nomi puliti, fattori esercizio e peso corporeo degli esercizi tenuti in memoria. Oggi/Progressi/Profilo su telefono medio simulato: da ~110 ms a ~10 ms con 1 anno di dati, da ~270 ms a ~13 ms con 3 anni. Test dei rank (calibrazione 1.335, suite, casi limite) identici a prima.
- Caratteri Anton e Inter dentro l'app (latin e latin-ext, ~220 KB): niente più attesa di Google Fonts all'apertura (prima, con rete lenta, schermo nero finché la rete rispondeva). Privacy: tolto Google Fonts dai collegamenti a internet, aggiunto l'accesso con Google.
- Allenamento in corso (ir_w) e recupero (ir_t) in un file di memoria a parte (IRLive), scritti solo se cambiati: prima ogni ridisegno riscriveva tutta la memoria con lo storico. Lettura di riserva dalla posizione vecchia per gli allenamenti iniziati con la 2.0.1.
- Cambio scheda in basso più rapido (dissolvenza da 150 a 90 ms).
- Congelamento della streak (design "Congelamento della streak", Barra A + Widget 1): 1 congelamento ogni 4 allenamenti di fila, massimo 2 da parte, usato in automatico quando la pausa supera quella permessa dalla scheda (un congelamento per ogni giorno in più). Nessuna scritta e nessun contatore: si vede solo quando viene usato.
- Quando un congelamento è in uso: barra della streak in Oggi azzurra con neve, ghiaccioli, fiamma di ghiaccio e Ghisa nel cubo; i giorni saltati coperti diventano caselle di ghiaccio nella settimana; widget azzurro con Ghisa nel cubo di ghiaccio e "Brrr…". Torna normale al primo allenamento.
- Vale solo per le pause che si spezzano dal giorno dell'aggiornamento in poi (S.frzFrom): nessuna streak vecchia torna in vita da sola. I congelamenti si calcolano dalla storia, quindi passano con backup e ripristino.

Rankora 2.0.1
- Nuovo benvenuto, con Ghisa che ti segue passo per passo.
- Account con Google o con email: ritrovi tutto su un nuovo telefono.
- Puoi continuare anche senza account.

Rankora 2.0.0
- Nuova schermata Aggiungi esercizio: cerchi per nome, filtri per muscolo e attrezzo, vedi i tuoi ultimi pesi e ne aggiungi più di uno alla volta.
- Ogni esercizio ha il suo disegno, e ci sono 108 esercizi nuovi: ora sono 318.
- Backup online automatico: i tuoi dati si salvano da soli. Con il codice di recupero (Impostazioni › Backup) li riavrai su un nuovo telefono.
- Corretta in inglese la scritta del sesso, che compariva come "Bad".

Note tecniche 2.0.0
- Aggiungi esercizio a tutto schermo (design "Ridisegna aggiungi esercizio con icone", versione B con Open-Exercise-Art): ricerca in italiano e inglese, chip muscolo e attrezzo, Usati di recente con "Ultima: kg × rip", esercizi già nel giorno spenti, scelta multipla con serie × ripetizioni, "Crea" con foglio Nuovo esercizio (nome, muscolo, attrezzo; l'attrezzo degli esercizi creati va in S.cxa). Cardio = minuti, isometrie = secondi in automatico.
- Disegni: Open Exercise Art / Alex Mollard, CC BY-SA 4.0 (in Licenze). 282 WebP 112 px in window.OEI (~580 KB). Farmer walk, Pendulum squat, V-squat, Plate pinch ed esercizi creati: mappa muscoli + simbolo attrezzo.
- 108 esercizi nuovi (NEWX2: gruppo, nome, inglese, attrezzo, disegno, fattori rank). Tirate al mento ai cavi/manubri/multipower in Spalle come la Tirate al mento di prima. Senza carico (elastico, bird dog, dead bug, fire hydrant, donkey kick, tibiali). Test rank: calibrazione 1328/1335 (i 7 "no" voluti), suite e casi limite tutti ok.

Rankora 1.9.9 (confluita nella 2.0.0)
- Backup online automatico: i dati si salvano da soli sul server di Rankora quando apri l'app, a fine allenamento e quando esci dall'app (solo se sono cambiati). Si spegne in Impostazioni › Backup › Online.
- Codice di recupero (Impostazioni › Backup › Codice di recupero): serve per riavere i dati su un nuovo telefono o dopo una reinstallazione, da Ripristina o dal benvenuto con "Ho già un backup". Con il recupero passano anche il profilo e gli amici.
- Il ripristino non parte mai durante un allenamento e prima salva una copia dei dati del telefono.
- Inglese: la scritta del sesso "Male" compariva come "Bad".
- Privacy e termini aggiornati con backup online e Amici.

Rankora 1.9.8 (pubblicata 12 dic 2026)
- Sezione Amici SEMPLICE (Progressi › Amici, design v3; 12 dic Trofeo ha messo in pausa streak di squadra, sfide e cariche): lista amici (avatar, "allenato oggi/ieri/N giorni fa", badge rank), il tuo codice tipo TRF 482 con Invita, foglio Aggiungi (codice grande, Manda a un amico, campo "hai un codice?" con anteprima dell'amico), profilo amico (rank e barra verso il prossimo, allenamenti totali, questa settimana, record del mese, calendario degli ultimi 5 mesi), Rimuovi dal menu ⋯, schermata vuota.
- Il codice di streak e sfide resta nel file ma non è usato.
- Server: Supabase, account legato al telefono (accesso anonimo). Schema in /mnt/project-files/amici/supabase.sql, solo RPC am_*. Gli amici vedono solo nome, colore e amSnap() (allenamenti e volume per giorno, rank, record).
- "Prova con amici di esempio": amici finti locali per provarla senza account.
- Nativo: IRNative.shareText per mandare il codice.

Rankora 1.9.7
- Feedback a fine allenamento (design feedback-allenamento, versione B): sotto il box della streak Ghisa chiede "Com'è andato l'allenamento?" con Bene / Discreto / Male; cambiano faccia e frase di Ghisa; con Male chip facoltativi (Stanchezza, Dormito poco, Dolore, Poco tempo, Carichi pesanti, Testa altrove). È SOLO UN APPUNTO: salvato sulla seduta (S.ses[].fb, .fc) e mostrato nel calendario, non cambia i pesi suggeriti. Tradotto in inglese.
- Aggiornamento durante l'allenamento: ir_w e ir_t si scrivono subito su disco (commit), il foglio automatico dell'aggiornamento aspetta la fine dell'allenamento, prima di scaricare si salva lo stato; al riavvio l'allenamento si riapre con il recupero e la Now Bar.
- Scheda: il tasto rosso del cestino (scorrendo la riga) era più alto della riga e la tagliava. Causa: le classi .swc/.swr del foglio Cambia esercizio (1.9.3) coprivano quelle delle righe della Scheda; ora il foglio usa .xwr e la regola .swc vecchia è tolta.
- Nomi degli esercizi: tolti i numeri dell'elenco incollato ("4. Pectoral machine" → "Pectoral machine") anche quando sono separati da virgole; le schede e lo storico già salvati vengono puliti all'apertura.

Rankora 1.9.6
- Allenamento in corso in vetro (tavole AllenamentoVetro ed EffettiAllenamento): stesso layout, card/campi/pulsanti con vetro leggero, sfondo #07080B con 3 aloni che si muovono, riflesso che passa sulla card, barra Annulla/Termina in vetro.
- Pillola del recupero in vetro scuro (non più bianca): sale ed esce con un'animazione, ultimi 3 s in rosso che pulsano, "Via!" verde a fine recupero.
- Spunta: scintille (oro per il record), campi kg/rip che si illuminano, prossima spunta che respira, contatore serie che pulsa. Esercizio salvato: trattino in alto che si riempie, card nuova che entra, "Dopo" che si illumina.
- Tutto si spegne con "Riduci animazioni" del telefono o con gli effetti spenti in Impostazioni.

Rankora 1.9.5
- Now Bar sui Samsung: tolta la chiave "automation" della 1.9.4, che su One UI 8.5 faceva comparire la pillola come "Gemini Intelligence" (strada di Gemini, non dell'app).
- Ora la serie compare nella Now Bar con il nome Rankora dopo aver attivato Opzioni sviluppatore › "Notifiche live per tutte le app": al primo allenamento (e in Impostazioni › Allenamento › Now Bar) Rankora mostra i passi e apre la pagina giusta.

Rankora 1.9.4
- Now Bar sui Samsung (Galaxy A57, One UI 8.5): la notifica dell'allenamento aggiunge la chiave Samsung che permette alle app di terzi di comparire come notifica live nella Now Bar e sulla schermata di blocco.
- Effetti della Now Bar semplificati (andavano a scatti e si sovrapponevano): dopo una serie un solo cambio con spunta verde e "✓ Fatta" (coppa e "PR" per un record), segmenti delle serie fatte verdi, "Via!" con vibrazione a fine recupero. Tolti coriandoli a fotogrammi, manubrio che corre e conto 3-2-1.
- Menu ⋯ e foglio Cambia esercizio più morbidi; il foglio si chiude anche trascinandolo giù.
- Corretto: la conferma di Annulla in allenamento usciva dal pulsante su schermi stretti.

Rankora 1.9.3
- Cambio esercizio in allenamento (tavola CambioMenu/Scegli/Scrivi/Fatto): tasto ⋯ sulla card con Cambia esercizio, Fallo più tardi (in fondo alla lista) e Salta per oggi (non conta per la streak).
- Cambia esercizio: ricerca, filtro stesso muscolo / tutti i muscoli, badge del livello raggiunto con quell'esercizio, ultima volta e attrezzo; nome scritto a mano con scelta del muscolo; interruttore "Cambia anche nella scheda" spento di base.
- Le serie già spuntate restano salvate sul vecchio esercizio; le mancanti passano al nuovo col suo peso consigliato. "Al posto di X · solo oggi" con Annulla (toglie anche il salvataggio parziale).

Rankora 1.9.2
- Rank ricalibrati con 2.269 test su carichi reali (Strength Level): bicipiti più difficili (curl con bilanciere e cavi +10%, manubri un po' meno), alzate laterali più giuste, dip alla macchina corretta (contava il peso corporeo e regalava Campione), squat bulgaro con manubri, panca inclinata manubri, military seduto, shoulder press macchina e leg curl sdraiato riallineati; chest press, pectoral e shoulder press macchina più giuste per le donne.
- Muscoli secondari: gli esercizi composti contano anche per i muscoli che aiutano, con una quota (leg press e squat → glutei ×0,7; stacco → femorali e glutei; panca → tricipiti e spalle; trazioni e lat → bicipiti; rematori → dorsali). Anche il recupero dei glutei parte dopo la leg press.
- Valori sicuri: kg vuoti, negativi, non numerici o oltre 700 kg, ripetizioni a zero e serie impossibili (oltre 3,5 volte l'intermedio) non contano più; peso, età e dati rovinati non fanno più crashare il calcolo.

Rankora 1.9.1
- Now Bar: la notifica dell'allenamento chiede di comparire come aggiornamento live nella schermata di blocco; la prima volta Rankora apre l'interruttore "Aggiornamenti live" dell'app (anche in Impostazioni › Allenamento › Now Bar).
- Effetti nella Now Bar (tavola NowBarFx): coriandoli e spunta verde dopo una serie, segmento della serie che si riempie di verde, manubrio che corre sulla barra, coppa d'oro e "PR" per un nuovo record, conto 3-2-1 e "Via!" a fine recupero.
- Timer del recupero non più attaccato al titolo ("Recupero · 1:21").
