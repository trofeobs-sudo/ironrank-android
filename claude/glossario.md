# IronRank · glossario

Riferimento unico su com'è fatta l'app oggi. **Si aggiorna a ogni versione** (anche se non pubblicata): versione, novità, dati, esercizi. Più dettagli storici in `stato-progetto.md`, `app-android.md`, `backlog.md` e nei `versione-X.Y.Z.md`.

Aggiornato: 10 dicembre 2026 · ultima pubblicata **1.9.7** (main).

**Nome:** dal 5 dic 2026 l'app si chiama **Rankora** (testi, nome sul telefono, widget, notifiche, condivisione). Restano col vecchio nome, apposta, le parti tecniche: ID `com.ironrank.app`, repo `ironrank-android`, chiave di firma, chiavi dei dati salvati (`ir`, `ir_*`), `window.IronRankNative`, cartella e nomi dei backup (`Download/IronRank`, `ironrank-backup-…`, `app:'IronRank'` nel file), così i dati e i backup vecchi continuano a funzionare. Le foto salvate vanno ora in `Immagini/Rankora`.

## Dove sta tutto
- **Codice:** `ironrank.html` (un solo file HTML/CSS/JS) nel repo GitHub `trofeobs-sudo/ironrank-android`. È la fonte più aggiornata; la copia nel progetto può essere vecchia.
- **App Android:** stesso repo, Capacitor 8 + Java/Kotlin, ID `com.ironrank.app`, minSdk 26. Push su `main` con `VERSIONE` nuova = build firmata e Release su GitHub; gli altri rami non si pubblicano.
- **Webapp:** artifact slug `a379d4d1-7ca1-44d8-bc6d-c322f91b1366`. Anteprima privata di prova: slug `89382539-cf1b-4a28-aa41-f1e2bbe88491`.
- **Design:** artifact slug `6938a65a-c255-496e-973f-7fe59fd70c9d` (logo, badge, icone, schermate, effetti, mascotte, widget, Impostazioni).
- **Logo (scelto 5 dic 2026):** logo A, tavola `LogoSoloA` del Design: manubrio bianco con collari oro `#F2C14E` su quadrato scuro arrotondato (rx 23 su 100, sfumatura 160° `#23272E`→`#0B0D10`→`#050608`). Nel codice `logoSVG()` (con `LGP`/`LGR`/`LGB`/`LGC` e `logoTile()`); in Android `ic_launcher_*`, `ic_splash`, `ic_stat_ironrank`. L'esagono resta solo nei badge dei rank.
- **Rilascio:** aggiornare `ironrank.html`, `NOVITA.md` (stile in `novita-stile.md`), `VERSIONE`, `IR_VER` e `REL_NOTES` nel codice; scrivere `claude/versione-X.Y.Z.md`; aggiornare backlog e questo glossario.

## Versioni
| Versione | Contenuto | Stato |
|---|---|---|
| 1.0.0–1.1.0 | APK base, dati nativi, aggiornamenti in app, Samsung Health, notifiche, widget | pubblicate |
| 1.2.0 | widget nuovi (settimana, prossimo, rank, record) | pubblicata |
| 1.4.0 | database a 210 esercizi, nomi tolleranti | pubblicata |
| 1.5.0–1.5.2 | peso consigliato (doppia progressione), backup settimanale, correzioni | pubblicate |
| 1.5.3 | Impostazioni rifatte, tono di Ghisa, vibrazione | pubblicata |
| 1.6.0 | Privacy, Termini, Licenze (bozze) | confluita nella 1.7.0 |
| 1.7.0 | app in inglese (testi, Ghisa, coach, note legali, widget, notifiche), kg/lb, "Vai alla home" a fine benvenuto | pubblicata |
| 1.7.1 | testi italiani rimasti nella versione inglese | confluita nella 1.8.0 |
| 1.8.0 | nuovo nome **Rankora** (era IronRank) e logo A (manubrio con collari oro su quadrato scuro): icona, splash, notifiche, benvenuto, apertura, immagini da condividere | pubblicata |
| 1.8.1 | nuova animazione di apertura (tavola Apertura del Design: luce sulla sbarra, dischi, collari, icona, nome; 2 vibrazioni a 0,9 e 1,05 s; con Riduci animazioni logo in dissolvenza) | pubblicata |
| 1.8.2 | widget più nitidi (disegnati a 1,5× la densità, Ghisa PNG 1120×1024, badge 320) e Ghisa intera nel quadrato e nel largo (manico sotto al testo); ritaglio rotondo morbido nel widget settimana | pubblicata |
| 1.9.0 | serie dalla schermata di blocco: notifica fissa nativa (SerieLive.java, canale "allenamento", id 77) con Serie fatta, ±2,5 kg, recupero con +15 s / Salta recupero / Fine; coda azioni "lsq" applicata da lsPull(); Live Update Android 16 (requestPromotedOngoing); interruttore ir_ls | pubblicata (1.9.3) |
| 1.9.1 | effetti Now Bar (celebrate/countdown in SerieLive: coriandoli bitmap, spunta, segmento verde, tracker manubrio, record pk, conto 3-2-1 con allarme a re-3s); Now Bar: canale "allenamento_live" (importanza alta, muto), ProgressStyle a segmenti, setRequestPromotedOngoing + shortCriticalText, IRNative.lsLive()/lsLiveOpen() verso l'interruttore Aggiornamenti live (una volta, ir_lla); titolo recupero "Recupero · "; coriandoli in app tolti (ckBurst non chiamata) | pubblicata (1.9.3) |
| 1.9.2 | calibrazione rank: bicipiti F 0,59→0,65; muscoli secondari (`SEC`, `secOf`, `scG`: quota del rank dell'esercizio a un altro gruppo, anche per il recupero se ≥0,6); valori sicuri in `sc` (`nv`, `bwU`, `KMAX` 700 kg, `RMAX` 999 rip, serie oltre `RTOP` 3,5× intermedio ignorate); `EXF` corretti: dip alla macchina (b 0, e 0,385), squat bulgaro manubri (e 4, x 0,82), affondi camminati 4,12, shoulder press macchina (0,85, x 0,55), military seduto 0,9, panca inclinata manubri 2,55, leg curl sdraiato 1,8, chest press x 0,5, pectoral x 0,55; secondo giro: curl manubri/alternato 1,9, martello 1,85, alzate laterali 2,8 (x 0,54), calf in piedi x 0,75, curl ai cavi x 0,6, military seduto e shoulder press macchina x 0,55. 2.262 test ok su 2.269. Report: /mnt/project-files/claude/calibrazione/ | ramo claude/project-thread-6whjx2, non pubblicata |
| 1.9.3 | cambio esercizio in allenamento: xmBtn/swOpen/swSheet/swApply/swUndo/swLater/swSkip; W.sw (per Annulla, log parziale del vecchio esercizio), W.sk (saltato per oggi, escluso da tot streak in recSes), layer "swp" | pubblicata (1.9.3) |
| 1.9.4 | Now Bar Samsung: extra "android.ongoingActivityNoti.automation"=true (salta la lista di One UI); effetti ridotti a un fotogramma (spunta/coppa), "Via!" all'allarme di fine recupero; tolti coriandoli a fotogrammi, tracker e 3-2-1 | pubblicata |
| 1.9.5 | tolta "ongoingActivityNoti.automation" (su One UI 8.5 = Gemini intelligence); guida nbHelp() verso Opzioni sviluppatore › Notifiche live per tutte le app (IRNative.lsSam/lsDevOpen, Store ir_lls) | pubblicata 8 dic |
| 1.9.6 | allenamento in vetro: #wamb (aloni), body.wkv, .exsh (riflesso), #tm vetro scuro con .up/.dn/.go ("Via!"), vSpk() scintille + campi .vfl, .ck.nx che respira, .wmeta b.vbm, W.jf (trattino .vfi, card .vin, Dopo .vgl); animazioni solo con body.lm | pubblicata 8 dic |
| 1.9.7 | feedback fine allenamento fbCard/fbSet/fbChip/fbLine (S.ses[].fb, fc; solo appunto), commit nativo per ir_w/ir_t, window.UPDW (foglio aggiornamento dopo l'allenamento), fix .swc/.swr (foglio cambio usa .xwr), exNoNum | pubblicata 10 dic |
| 1.8.x | altre lingue | da fare |

## Schermate
- **Benvenuto:** nome, sesso, peso, età, obiettivo, livello, esperienza, promemoria, "Tutto pronto" con Crea la mia scheda / Vai alla home (porta a Oggi).
- **Barra in basso:** Oggi · Scheda (con Ghisa) · Progressi · Profilo.
- **Oggi:** data (→ calendario), saluto, badge complessivo, settimana a 7 caselle, attività (passi, minuti attivi, kcal), streak, Inizia allenamento, esercizi del giorno.
- **Allenamento:** un esercizio alla volta, serie con kg/rip/✓, riscaldamento, superserie, "Ti mancano X kg", recupero con anello e +15s/Salta, fine allenamento, rank up.
- **Scheda:** giorni ed esercizi, import Da testo / Da foto; segmento **Ghisa** (coach a domande pronte: analizza scheda, cosa migliorare, prossimo rank, mese, cosa alleno oggi, devo aumentare il peso, recupero/problemi fisici).
- **Progressi:** Panoramica (rank complessivo, mappa muscolare Rank/Recupero, griglia gruppi, cuore, come funziona il rank) e Percorso (totali, mese, volume settimanale, Tracker per esercizio).
- **Profilo:** anello col badge, dati, griglia attività 20 settimane, peso, Condividi profilo.
- **Impostazioni (1.5.3):** profilo in alto; Allenamento (obiettivi giornalieri, problemi fisici, Samsung Health); Notifiche (ora promemoria, tono Gentile/Cattivo); App (Lingua, suoni, vibrazione, animazione di apertura); Dati (backup, cancella dati con pressione lunga); piè di pagina con versione, novità, Privacy, Termini, Licenze; easter egg con 7 tocchi sulla versione.

## Rank
- Gradi: Ferro, Bronzo, Argento, Oro, Platino, Diamante, Campione (English: Iron, Bronze, Silver, Gold, Platinum, Diamond, Champion).
- Massimale stimato con Epley (max 15 rip) rapportato a peso corporeo, età, sesso e difficoltà dell'esercizio (`EXF`). Oro = intermedio reale, Campione = elite.
- Manubri: kg per manubrio. Isometrie con tetto. Assistite = peso corporeo − aiuto. Esercizi senza carico e cardio non contano.
- **Muscoli secondari (1.9.2):** gli esercizi composti contano anche per i muscoli che aiutano, con una quota del grado (leg press/squat → glutei 0,7–0,75 e adduttori 0,4; stacco → femorali e glutei 0,7, trapezi 0,4; stacco rumeno → glutei 0,7, lombari 0,5; hip thrust → femorali 0,4; panca/dip/push-up → tricipiti 0,6, spalle 0,5; presa stretta/dip tricipiti → petto 0,6; lenti → tricipiti 0,6; trazioni/lat → bicipiti 0,5, dorso medio 0,6; rematori → dorsali 0,7, bicipiti 0,45). Conta il migliore tra diretto e secondario. Quota ≥0,6 = anche recupero.
- **Valori sicuri (1.9.2):** kg vuoti/negativi/non numerici/oltre 700, rip <1 e serie oltre 3,5× l'intermedio non contano; peso fuori 25–350 kg = 75; età fuori 10–100 = 30.
- Bonus per chi si allena da meno di 2 anni, solo fino a Oro.
- Problema fisico segnalato: rank "congelato" sui muscoli coinvolti, carichi moltiplicati per il livello del problema.
- 15 gruppi: Petto, Dorsali, Dorso medio, Trapezi, Lombari, Spalle, Quadricipiti, Adduttori, Femorali, Glutei, Bicipiti, Tricipiti, Avambracci, Addome, Polpacci. Più il **Cuore** (attività degli ultimi 14 giorni).

## Regole
- Si salvano solo le serie con ✓. Esercizio valido: tutte le serie meno una. Allenamento valido: 80% degli esercizi.
- Streak: giorni di allenamento di fila secondo la scheda; widget e notifiche "a rischio" alle 20 e alle 23.
- Peso consigliato: doppia progressione (prima le ripetizioni al massimo della scheda, poi si sale di peso).
- Backup: automatico settimanale in Download/IronRank (giallo dopo 7 giorni), manuale quando vuoi.

## Ghisa
- Mascotte kettlebell giallo oro, 13+ umori. Coach a domande pronte (niente chat libera nell'APK).
- Tono notifiche: **Gentile** (di base, `GHISA_GENTILE`) o **Cattivo** (`GHISA_TESTI`); in inglese `GHISA_EN.g` / `GHISA_EN.c`.
- Categorie di notifica: promemoria, rischio, ultima, fatto, recupero, record, rank, riposo, ritorno, traguardo.

## Lingue
- `S.u.lg`: `auto` (lingua del telefono; se non disponibile, inglese), `it`, `en`. Pronte: italiano e inglese; spagnolo, francese, tedesco, portoghese "presto".
- Come funziona: dizionario `TX.en` con chiave = testo italiano, regole `TXP.en`, traduzione automatica del contenuto; date e numeri con `Intl` (`LOC()`, `DEC()`). Testi lunghi (note legali, Ghisa, coach) hanno versioni scritte a parte. Widget e canali notifica leggono `lg` (classe Java `L`).

## Unità di peso
- `S.u.un`: `kg` o `lb` (segmentato nel foglio Lingua). Se non scelta: lb solo con lingua automatica e telefono in inglese USA, altrimenti kg.
- I dati restano sempre in kg. Si convertono solo visualizzazione (`fw`, `KG`, `UNL`, arrotondata a 0,5 lb) e inserimento (`kIn`/`kOut`); 1 lb = 0,45359237 kg.
- In lb il peso consigliato sale di 5 lb (bilanciere) o 2,5 lb (manubri, cavi, isolamento); "Ho un fastidio" scende di 10 o 5 lb. Volumi in lb (k lb).

## Dati salvati (chiavi)
- `S.u` profilo: `n` nome, `sx` sesso, `w` peso, `a` età, `g` obiettivo, `lv` livello, `ts` inizio allenamenti, `wh` storico peso, `nt` notifiche, `rh` ora promemoria, `tn` tono (`g`/`c`), `vb` vibrazione (0 = spenta), `lg` lingua, `un` unità (Fase 4).
- `S.plan` schede per giorno · `S.log` serie registrate · `S.ses` sedute · `S.inj` problemi fisici · `S.steps`/`S.amin`/`S.kcal` attività.
- Nell'APK i dati stanno nella memoria nativa (`window.IRNative`); nella webapp in localStorage.

## Note legali
Privacy, Termini d'uso e Licenze in `LEGAL.it` / `LEGAL.en`. Sono **bozze**: da far controllare prima di una pubblicazione sugli store. Licenze: react-native-body-highlighter (MIT), Anton e Inter (OFL 1.1), Capacitor (MIT), AndroidX/Health Connect e Kotlin (Apache 2.0).

## Esercizi (210)
Elenco del database `DB` in `ironrank.html`, con il nome inglese mostrato quando la lingua è English. Chi scrive un nome diverso viene riconosciuto lo stesso (alias e nomi inglesi).

### Petto (Chest) · 21

| Italiano | English |
|---|---|
| Panca piana | Bench press |
| Panca inclinata manubri | Incline dumbbell press |
| Croci ai cavi | Cable fly |
| Chest press | Chest press |
| Dip alle parallele | Parallel bar dips |
| Push-up | Push-up |
| Pectoral machine | Pec deck |
| Panca piana manubri | Dumbbell bench press |
| Panca inclinata bilanciere | Incline bench press |
| Panca declinata | Decline bench press |
| Panca declinata manubri | Decline dumbbell press |
| Panca piana multipower | Smith machine bench press |
| Panca inclinata multipower | Smith machine incline press |
| Chest press inclinata | Incline chest press |
| Croci manubri panca piana | Dumbbell fly |
| Croci panca inclinata manubri | Incline dumbbell fly |
| Croci ai cavi dal basso | Low cable fly |
| Floor press | Floor press |
| Push-up piedi rialzati | Decline push-up |
| Push-up sulle ginocchia | Knee push-up |
| Dip assistite | Assisted dips |

### Dorsali (Lats) · 15

| Italiano | English |
|---|---|
| Trazioni | Pull-up |
| Lat machine | Lat pulldown |
| Lat machine avanti | Front lat pulldown |
| Lat machine presa inversa | Reverse-grip lat pulldown |
| Lat pulley | Lat pulldown |
| Pullover ai cavi | Cable pullover |
| Trazioni presa inversa | Chin-up |
| Trazioni presa neutra | Neutral-grip pull-up |
| Trazioni assistite | Assisted pull-up |
| Lat machine presa stretta | Close-grip lat pulldown |
| Lat machine monolaterale | Single-arm lat pulldown |
| Lat machine presa neutra | Neutral-grip lat pulldown |
| Lat machine convergente | Converging lat pulldown |
| Pullover manubrio | Dumbbell pullover |
| Pulldown braccia tese | Straight-arm pulldown |

### Dorso medio (Mid back) · 17

| Italiano | English |
|---|---|
| Rematore bilanciere | Barbell row |
| Rematore manubrio | Dumbbell row |
| Pulley basso | Seated cable row |
| Pulley basso triangolo | Seated cable row (V-bar) |
| T-bar row | T-bar row |
| Rematore al cavo | Cable row |
| Chest supported row | Chest-supported row |
| Rematore manubrio panca inclinata | Incline bench dumbbell row |
| Rematore manubri | Dumbbell row (two arms) |
| Pendlay row | Pendlay row |
| Rematore presa inversa | Reverse-grip row |
| Rematore multipower | Smith machine row |
| Rematore alla macchina | Machine row |
| Low row monolaterale | Single-arm low row |
| Seal row | Seal row |
| Meadows row | Meadows row |
| Rematore inverso | Inverted row |

### Trapezi (Traps) · 6

| Italiano | English |
|---|---|
| Shrug manubri | Dumbbell shrug |
| Shrug bilanciere | Barbell shrug |
| Alzate a Y | Y raise |
| Shrug alla macchina | Machine shrug |
| Shrug multipower | Smith machine shrug |
| Shrug ai cavi | Cable shrug |

### Lombari (Lower back) · 8

| Italiano | English |
|---|---|
| Stacco da terra | Deadlift |
| Hyperextension | Back extension |
| Good morning | Good morning |
| Superman a terra | Superman |
| Stacco sumo | Sumo deadlift |
| Stacco trap bar | Trap bar deadlift |
| Rack pull | Rack pull |
| Reverse hyperextension | Reverse hyperextension |

### Spalle (Shoulders) · 24

| Italiano | English |
|---|---|
| Shoulder press | Shoulder press |
| Military press | Military press |
| Alzate laterali | Lateral raise |
| Alzate posteriori | Rear delt raise |
| Arnold press | Arnold press |
| Face pull | Face pull |
| Lento avanti manubri | Seated dumbbell press |
| Extrarotazioni stile L in piedi bastone | Standing L external rotation (stick) |
| Croci inverse busto 90° seduto 2 manubri | Seated bent-over reverse fly |
| Volare seduto 2 manubri | Seated bent-over lateral raise |
| Shoulder press macchina | Machine shoulder press |
| Military press seduto | Seated military press |
| Lento dietro | Behind-the-neck press |
| Push press | Push press |
| Lento multipower | Smith machine shoulder press |
| Alzate laterali ai cavi | Cable lateral raise |
| Alzate laterali macchina | Machine lateral raise |
| Alzate frontali manubri | Dumbbell front raise |
| Alzate frontali disco | Plate front raise |
| Reverse pec deck | Reverse pec deck |
| Tirate al mento | Upright row |
| Landmine press | Landmine press |
| Pike push-up | Pike push-up |
| Handstand push-up | Handstand push-up |

### Quadricipiti (Quads) · 23

| Italiano | English |
|---|---|
| Squat | Squat |
| Squat fitball a parete | Wall ball squat |
| Leg press | Leg press |
| Leg press orizzontale | Horizontal leg press |
| Leg press orizzontale monopodalica | Single-leg horizontal leg press |
| Leg extension | Leg extension |
| Affondi | Lunges |
| Hack squat | Hack squat |
| Squat bulgaro | Bulgarian split squat |
| Front squat | Front squat |
| Squat multipower | Smith machine squat |
| Goblet squat | Goblet squat |
| Pendulum squat | Pendulum squat |
| Belt squat | Belt squat |
| V-squat | V-squat |
| Affondi con manubri | Dumbbell lunges |
| Affondi camminati | Walking lunges |
| Squat bulgaro manubri | Dumbbell Bulgarian split squat |
| Step-up | Step-up |
| Leg extension monopodalica | Single-leg extension |
| Sissy squat | Sissy squat |
| Pistol squat | Pistol squat |
| Squat a corpo libero | Bodyweight squat |

### Adduttori (Adductors) · 6

| Italiano | English |
|---|---|
| Adductor machine | Adductor machine |
| Abductor machine | Abductor machine |
| Adduttori ai cavi | Cable hip adduction |
| Copenhagen plank | Copenhagen plank |
| Abduttori ai cavi | Cable hip abduction |
| Sumo squat manubrio | Dumbbell sumo squat |

### Femorali (Hamstrings) · 11

| Italiano | English |
|---|---|
| Stacco rumeno | Romanian deadlift |
| Leg curl | Leg curl |
| Standing leg curl | Standing leg curl |
| Nordic curl | Nordic curl |
| Stacco a gambe tese | Stiff-leg deadlift |
| Stacco rumeno manubri | Dumbbell Romanian deadlift |
| Stacco rumeno monopodalico | Single-leg Romanian deadlift |
| Leg curl sdraiato | Lying leg curl |
| Leg curl seduto | Seated leg curl |
| Glute ham raise | Glute ham raise |
| Leg curl fitball | Stability ball leg curl |

### Glutei (Glutes) · 8

| Italiano | English |
|---|---|
| Hip thrust | Hip thrust |
| Bridge a terra con piastra | Plate glute bridge |
| Glute kickback ai cavi | Cable glute kickback |
| Hip thrust macchina | Machine hip thrust |
| Glute bridge bilanciere | Barbell glute bridge |
| Hip thrust monopodalico | Single-leg hip thrust |
| Kickback alla macchina | Machine glute kickback |
| Swing kettlebell | Kettlebell swing |

### Bicipiti (Biceps) · 16

| Italiano | English |
|---|---|
| Curl bilanciere | Barbell curl |
| Curl manubri | Dumbbell curl |
| Curl a martello | Hammer curl |
| Curl panca scott | Preacher curl |
| Curl ai cavi | Cable curl |
| Curl panca inclinata 1 manubrio | Single-arm incline curl |
| Curl hammer al cavo basso corda | Rope cable hammer curl |
| Curl EZ | Curl EZ |
| Curl alternato manubri | Alternating dumbbell curl |
| Curl concentrato | Concentration curl |
| Curl spider | Curl spider |
| Curl alla macchina | Machine curl |
| Curl Bayesian al cavo | Bayesian cable curl |
| Curl scott manubrio | Dumbbell preacher curl |
| Curl 21 | Curl 21 |
| Drag curl | Drag curl |

### Tricipiti (Triceps) · 15

| Italiano | English |
|---|---|
| French press | Skull crusher |
| French press panca piana 1 manubrio | Single-arm lying triceps extension |
| Push down ai cavi | Cable pushdown |
| Estensioni al cavo alto | Overhead cable extension |
| Estensioni sopra la testa | Overhead extension |
| Panca presa stretta | Close-grip bench press |
| Dip su panca | Bench dips |
| Push down corda | Rope pushdown |
| Push down monolaterale | Single-arm pushdown |
| Skull crusher | Skull crusher |
| Kickback manubrio | Dumbbell kickback |
| Dip alla macchina | Machine dips |
| JM press | JM press |
| Estensioni alla macchina | Machine triceps extension |
| Push-up presa stretta | Close-grip push-up |

### Avambracci (Forearms) · 7

| Italiano | English |
|---|---|
| Wrist curl | Wrist curl |
| Reverse curl | Reverse curl |
| Farmer walk | Farmer walk |
| Wrist curl manubri | Dumbbell wrist curl |
| Reverse wrist curl | Reverse wrist curl |
| Dead hang | Dead hang |
| Plate pinch | Plate pinch |

### Addome (Abs) · 16

| Italiano | English |
|---|---|
| Crunch | Crunch |
| Plank | Plank |
| Leg raise | Leg raise |
| Ab wheel | Ab wheel |
| Crunch ai cavi | Cable crunch |
| Criss cross a terra | Criss cross crunch |
| Crunch inverso | Reverse crunch |
| Sit-up | Sit-up |
| Leg raise alla sbarra | Hanging leg raise |
| Toes to bar | Toes to bar |
| Dragon flag | Dragon flag |
| Russian twist | Russian twist |
| Crunch alla macchina | Machine crunch |
| Wood chop ai cavi | Cable wood chop |
| Plank laterale | Side plank |
| Hollow hold | Hollow hold |

### Polpacci (Calves) · 8

| Italiano | English |
|---|---|
| Calf in piedi | Standing calf raise |
| Calf seduto | Seated calf raise |
| Calf machine seduto | Seated calf machine |
| Calf alla leg press | Leg press calf raise |
| Calf multipower | Smith machine calf raise |
| Donkey calf | Donkey calf |
| Calf monopodalico | Single-leg calf raise |
| Calf a corpo libero | Bodyweight calf raise |

### Cardio (Cardio) · 9

| Italiano | English |
|---|---|
| Bike seduto | Seated bike |
| Corsa su tappeto | Treadmill run |
| Ellittica | Elliptical |
| Vogatore | Rowing machine |
| Cyclette | Stationary bike |
| Mountain climber | Mountain climber |
| Camminata inclinata | Incline walk |
| Stair climber | Stair climber |
| Corda | Jump rope |
