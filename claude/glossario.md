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
| 1.9.8 | Amici semplice (lista, codice, profilo amico) | pubblicata |
| 1.9.9 | backup online automatico su Supabase con codice di recupero | confluita nella 2.0.0 |
| 2.0.0 | **Aggiungi esercizio** a tutto schermo (layer "add", `vAdd`/`agBody`/`agRow`/`agSheet`, stato `AG`: d, q, f muscolo, a attrezzo, sel, s, r, nw): ricerca it+en, chip muscolo/attrezzo (`exEq`), Usati di recente con "Ultima" (`agLast`), scelta multipla, Crea (attrezzo in `S.cxa`). Disegni Open Exercise Art (`window.OEI` WebP 112 px, `OEAMAP`, `exIc`; senza disegno `exMapIc`). **108 esercizi nuovi** (`NEWX2`, con EXF e inglese): totale 318 | pubblicata |
| 2.0.2 | **congelamento della streak** (in `streaks()`: `FRZ_OGNI` 4, `FRZ_MAX` 2, `S.frzFrom`; ritorna `frz`, `fzb`, `fd`, `lf`): barra `.skl.fzA` con `FZ.cap`/`FZ.icicles`, `iceFlame`, `ghCube`; casella `.wd2.fzd`; widget `WidgetArt.drawIce` con `ghiaccio.png` (`ghIceSVG`), JSON widget `frz`/`fzb`; codici amico più lunghi, note di aggiornamento solo della versione nuova | sul ramo |
| 2.0.4 | allenamento rifatto: niente riga meta/legenda/chip recupero/Copia ultima; riga del perché del peso `.wrn`; [−][+][Completa] con `finAsk`/`faBox` (serie scritte non spuntate); Termina → `endAsk`/`endSheet` "Termini qui?"; Riscaldamento e superserie solo dal menu ⋯ (`wuCan`/`wuOpen`, W.wu); recupero nella barra in basso (−15 +15 Salta). Animazione di partenza: solo corpo davanti, muscoli dietro (`BACKG`) specchiati con alone e tratteggio, cronometro parte dopo, lsLiveAsk dopo l'animazione. **Note** per esercizio (`S.nts`, `ntGet`/`ntRow`/`ntOpen`/`ntSave`, max 200, in card e pagina esercizio). Oggi a tendina (`OGT`), **Attività di tutti gli anni** (layer "atv", `vAtv`, `ATY`), giorni della Scheda chiudibili (`PLO`) e Importa da testo in fondo, scritta dati che segue il backup, "da nov 2025", settimana in corso "in corso", griglia rank a 2 colonne, nomi su 2 righe in Aggiungi esercizio | sul ramo |
| 1.8.x | altre lingue | da fare |

## Schermate
- **Benvenuto:** nome, sesso, peso, età, obiettivo, livello, esperienza, promemoria, "Tutto pronto" con Crea la mia scheda / Vai alla home (porta a Oggi).
- **Barra in basso:** Oggi · Scheda (con Ghisa) · Progressi · Profilo.
- **Oggi:** data (→ calendario), saluto, badge complessivo, settimana a 7 caselle, attività (passi, minuti attivi, kcal), streak, Inizia allenamento, esercizi del giorno.
- **Allenamento:** un esercizio alla volta, serie con kg/rip/✓, riscaldamento, superserie, "Ti mancano X kg", recupero con anello e +15s/Salta, fine allenamento, rank up.
- **Scheda:** giorni ed esercizi, import Da testo; segmento **Ghisa** (coach a domande pronte: analizza scheda, cosa migliorare, prossimo rank, mese, cosa alleno oggi, devo aumentare il peso, recupero/problemi fisici).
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
- Congelamento (2.0.2): 1 ogni 4 allenamenti di fila, massimo 2 da parte, usato da solo quando la pausa supera quella della scheda (1 per giorno in più). Mai scritto né contato nell'app: si vede solo quando è in uso (barra azzurra con neve e ghiaccioli, caselle di ghiaccio nella settimana, widget con Ghisa nel cubo e "Brrr…"). Vale per le pause dal giorno dell'aggiornamento (`S.frzFrom`).
- Peso consigliato: doppia progressione (prima le ripetizioni al massimo della scheda, poi si sale di peso).
- Backup: automatico settimanale in Download/IronRank (giallo dopo 7 giorni), manuale quando vuoi.

## Ghisa
- Mascotte kettlebell giallo oro, 13+ umori. Coach a domande stabilite (`GQ`, `GA`, `spAsk`): risposte calcolate sul telefono, nessuna AI (codice AI tolto nella 2.0.4).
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
- `S.plan` schede per giorno · `S.log` serie registrate · `S.ses` sedute · `S.inj` problemi fisici · `S.nts` note per esercizio (nome normalizzato → testo) · `S.steps`/`S.amin`/`S.kcal` attività.
- Nell'APK i dati stanno nella memoria nativa (`window.IRNative`); nella webapp in localStorage.

## Note legali
Privacy, Termini d'uso e Licenze in `LEGAL.it` / `LEGAL.en`. Sono **bozze**: da far controllare prima di una pubblicazione sugli store. Licenze: Open Exercise Art / Alex Mollard (disegni degli esercizi, CC BY-SA 4.0, dalla 2.0.0), react-native-body-highlighter (MIT), Anton e Inter (OFL 1.1), Capacitor (MIT), AndroidX/Health Connect e Kotlin (Apache 2.0).

## Esercizi (318)
Elenco del database `DB` in `ironrank.html`, con il nome inglese mostrato quando la lingua è English e l'attrezzo usato nei filtri di Aggiungi esercizio. Chi scrive un nome diverso viene riconosciuto lo stesso (alias e nomi inglesi). Il disegno (Open Exercise Art) è in `OEAMAP`; ★ = nuovo nella 2.0.0, ◇ = senza disegno (mappa muscoli).

### Petto (Chest) · 33

| Italiano | English | Attrezzo |
|---|---|---|
| Panca piana | Bench press | Bilanciere |
| Panca inclinata manubri | Incline dumbbell press | Manubri |
| Croci ai cavi | Cable fly | Cavi |
| Chest press | Chest press | Macchina |
| Dip alle parallele | Parallel bar dips | Corpo libero |
| Push-up | Push-up | Corpo libero |
| Pectoral machine | Pec deck | Macchina |
| Panca piana manubri | Dumbbell bench press | Manubri |
| Panca inclinata bilanciere | Incline bench press | Bilanciere |
| Panca declinata | Decline bench press | Bilanciere |
| Panca declinata manubri | Decline dumbbell press | Manubri |
| Panca piana multipower | Smith machine bench press | Multipower |
| Panca inclinata multipower | Smith machine incline press | Multipower |
| Chest press inclinata | Incline chest press | Macchina |
| Croci manubri panca piana | Dumbbell fly | Manubri |
| Croci panca inclinata manubri | Incline dumbbell fly | Manubri |
| Croci ai cavi dal basso | Low cable fly | Cavi |
| Floor press | Floor press | Bilanciere |
| Push-up piedi rialzati | Decline push-up | Corpo libero |
| Push-up sulle ginocchia | Knee push-up | Corpo libero |
| Dip assistite | Assisted dips | Corpo libero |
| Panca piana presa larga ★ | Wide-grip bench press | Bilanciere |
| Chest press declinata ★ | Decline chest press | Macchina |
| Croci ai cavi su panca ★ | Flat bench cable fly | Cavi |
| Croci manubri panca declinata ★ | Decline dumbbell fly | Manubri |
| Panca manubrio monolaterale ★ | Single-arm dumbbell bench press | Manubri |
| Panca inclinata manubri presa neutra ★ | Neutral-grip incline dumbbell press | Manubri |
| Croci monolaterali panca piana ★ | Single-arm dumbbell fly | Manubri |
| Push-up presa larga ★ | Wide push-up | Corpo libero |
| Push-up inclinati ★ | Incline push-up | Corpo libero |
| Push-up zavorrati ★ | Weighted push-up | Corpo libero |
| Dip ★ | Dips | Corpo libero |
| Dip zavorrate ★ | Weighted dips | Corpo libero |

### Dorsali (Lats) · 22

| Italiano | English | Attrezzo |
|---|---|---|
| Trazioni | Pull-up | Corpo libero |
| Lat machine | Lat pulldown | Macchina |
| Lat machine avanti | Front lat pulldown | Macchina |
| Lat machine presa inversa | Reverse-grip lat pulldown | Macchina |
| Lat pulley | Lat pulldown | Cavi |
| Pullover ai cavi | Cable pullover | Cavi |
| Trazioni presa inversa | Chin-up | Corpo libero |
| Trazioni presa neutra | Neutral-grip pull-up | Corpo libero |
| Trazioni assistite | Assisted pull-up | Corpo libero |
| Lat machine presa stretta | Close-grip lat pulldown | Macchina |
| Lat machine monolaterale | Single-arm lat pulldown | Macchina |
| Lat machine presa neutra | Neutral-grip lat pulldown | Macchina |
| Lat machine convergente | Converging lat pulldown | Macchina |
| Pullover manubrio | Dumbbell pullover | Manubri |
| Pulldown braccia tese | Straight-arm pulldown | Cavi |
| Trazioni zavorrate ★ | Weighted pull-up | Corpo libero |
| Trazioni inverse zavorrate ★ | Weighted chin-up | Corpo libero |
| Trazioni presa larga supina ★ | Wide-grip chin-up | Corpo libero |
| Trazioni negative ★ | Negative pull-up | Corpo libero |
| Trazioni inverse assistite ★ | Assisted chin-up | Corpo libero |
| Pullover bilanciere ★ | Barbell pullover | Bilanciere |
| Muscle-up ★ | Muscle-up | Corpo libero |

### Dorso medio (Mid back) · 22

| Italiano | English | Attrezzo |
|---|---|---|
| Rematore bilanciere | Barbell row | Bilanciere |
| Rematore manubrio | Dumbbell row | Manubri |
| Pulley basso | Seated cable row | Cavi |
| Pulley basso triangolo | Seated cable row (V-bar) | Cavi |
| T-bar row | T-bar row | Macchina |
| Rematore al cavo | Cable row | Cavi |
| Chest supported row | Chest-supported row | Corpo libero |
| Rematore manubrio panca inclinata | Incline bench dumbbell row | Manubri |
| Rematore manubri | Dumbbell row (two arms) | Manubri |
| Pendlay row | Pendlay row | Bilanciere |
| Rematore presa inversa | Reverse-grip row | Bilanciere |
| Rematore multipower | Smith machine row | Multipower |
| Rematore alla macchina | Machine row | Macchina |
| Low row monolaterale | Single-arm low row | Macchina |
| Seal row | Seal row | Manubri |
| Meadows row | Meadows row | Manubri |
| Rematore inverso | Inverted row | Corpo libero |
| Rematore agli anelli ★ | Ring row | Corpo libero |
| Rematore manubrio deltoide posteriore ★ | Dumbbell rear delt row | Manubri |
| Rematore bilanciere al petto alto ★ | Barbell rear delt row | Bilanciere |
| Band pull apart ★ | Band pull-apart | Corpo libero |
| Alzate a T ★ | Prone T raise | Manubri |

### Spalle (Shoulders) · 37

| Italiano | English | Attrezzo |
|---|---|---|
| Shoulder press | Shoulder press | Corpo libero |
| Military press | Military press | Bilanciere |
| Alzate laterali | Lateral raise | Manubri |
| Alzate posteriori | Rear delt raise | Manubri |
| Arnold press | Arnold press | Manubri |
| Face pull | Face pull | Cavi |
| Lento avanti manubri | Seated dumbbell press | Manubri |
| Extrarotazioni stile L in piedi bastone | Standing L external rotation (stick) | Corpo libero |
| Croci inverse busto 90° seduto 2 manubri | Seated bent-over reverse fly | Manubri |
| Volare seduto 2 manubri | Seated bent-over lateral raise | Manubri |
| Shoulder press macchina | Machine shoulder press | Macchina |
| Military press seduto | Seated military press | Bilanciere |
| Lento dietro | Behind-the-neck press | Bilanciere |
| Push press | Push press | Bilanciere |
| Lento multipower | Smith machine shoulder press | Multipower |
| Alzate laterali ai cavi | Cable lateral raise | Cavi |
| Alzate laterali macchina | Machine lateral raise | Macchina |
| Alzate frontali manubri | Dumbbell front raise | Manubri |
| Alzate frontali disco | Plate front raise | Disco |
| Reverse pec deck | Reverse pec deck | Macchina |
| Tirate al mento | Upright row | Bilanciere |
| Landmine press | Landmine press | Bilanciere |
| Pike push-up | Pike push-up | Corpo libero |
| Handstand push-up | Handstand push-up | Corpo libero |
| Tirate al mento ai cavi ★ | Cable upright row | Cavi |
| Tirate al mento manubri ★ | Dumbbell upright row | Manubri |
| Tirate al mento multipower ★ | Smith machine upright row | Multipower |
| Lento in piedi manubri ★ | Standing dumbbell press | Manubri |
| Shoulder press panca inclinata ★ | Incline dumbbell shoulder press | Manubri |
| Lento manubrio monolaterale ★ | Single-arm dumbbell shoulder press | Manubri |
| Alzate frontali ai cavi ★ | Cable front raise | Cavi |
| Alzate posteriori ai cavi ★ | Bent-over cable rear delt raise | Cavi |
| Croci inverse ai cavi ★ | Cable rear delt fly | Cavi |
| Alzate posteriori sdraiato ★ | Lying rear delt raise | Manubri |
| Croci inverse manubri ★ | Dumbbell reverse fly | Manubri |
| Intrarotazioni ai cavi ★ | Cable internal rotation | Cavi |
| Pike push-up piedi rialzati ★ | Feet-elevated pike push-up | Corpo libero |

### Bicipiti (Biceps) · 28

| Italiano | English | Attrezzo |
|---|---|---|
| Curl bilanciere | Barbell curl | Bilanciere |
| Curl manubri | Dumbbell curl | Manubri |
| Curl a martello | Hammer curl | Manubri |
| Curl panca scott | Preacher curl | Bilanciere |
| Curl ai cavi | Cable curl | Cavi |
| Curl panca inclinata 1 manubrio | Single-arm incline curl | Manubri |
| Curl hammer al cavo basso corda | Rope cable hammer curl | Cavi |
| Curl EZ | EZ-bar curl | Bilanciere |
| Curl alternato manubri | Alternating dumbbell curl | Manubri |
| Curl concentrato | Concentration curl | Manubri |
| Curl spider | Spider curl | Bilanciere |
| Curl alla macchina | Machine curl | Macchina |
| Curl Bayesian al cavo | Bayesian cable curl | Cavi |
| Curl scott manubrio | Dumbbell preacher curl | Manubri |
| Curl 21 | 21s curl | Bilanciere |
| Drag curl | Drag curl | Bilanciere |
| Curl panca inclinata ★ | Incline dumbbell curl | Manubri |
| Curl manubri seduto ★ | Seated dumbbell curl | Manubri |
| Curl a martello alternato ★ | Alternating hammer curl | Manubri |
| Curl a martello incrociato ★ | Cross-body hammer curl | Manubri |
| Curl scott a martello ★ | Hammer preacher curl | Manubri |
| Curl scott ai cavi ★ | Cable preacher curl | Cavi |
| Curl scott bilanciere ★ | Barbell preacher curl | Bilanciere |
| Curl ai cavi alti ★ | High cable curl | Cavi |
| Curl ai cavi sopra la testa ★ | Overhead cable curl | Cavi |
| Curl bilanciere presa stretta ★ | Close-grip barbell curl | Bilanciere |
| Curl EZ presa stretta ★ | Close-grip EZ-bar curl | Bilanciere |
| Curl Zottman ★ | Zottman curl | Manubri |

### Tricipiti (Triceps) · 25

| Italiano | English | Attrezzo |
|---|---|---|
| French press | Skull crusher | Bilanciere |
| French press panca piana 1 manubrio | Single-arm lying triceps extension | Manubri |
| Push down ai cavi | Cable pushdown | Cavi |
| Estensioni al cavo alto | Overhead cable extension | Cavi |
| Estensioni sopra la testa | Overhead extension | Corpo libero |
| Panca presa stretta | Close-grip bench press | Bilanciere |
| Dip su panca | Bench dips | Corpo libero |
| Push down corda | Rope pushdown | Cavi |
| Push down monolaterale | Single-arm pushdown | Cavi |
| Skull crusher | Skull crusher | Bilanciere |
| Kickback manubrio | Dumbbell kickback | Manubri |
| Dip alla macchina | Machine dips | Macchina |
| JM press | JM press | Bilanciere |
| Estensioni alla macchina | Machine triceps extension | Macchina |
| Push-up presa stretta | Close-grip push-up | Corpo libero |
| Push down barra a V ★ | V-bar pushdown | Cavi |
| Push down presa inversa ★ | Reverse-grip pushdown | Cavi |
| Estensioni ai cavi sdraiato ★ | Lying cable triceps extension | Cavi |
| Estensioni ai cavi in ginocchio ★ | Kneeling cable triceps extension | Cavi |
| Skull crusher manubri ★ | Dumbbell skull crusher | Manubri |
| Estensioni panca inclinata manubri ★ | Incline dumbbell triceps extension | Manubri |
| French press declinata EZ ★ | Decline EZ-bar skull crusher | Bilanciere |
| French press seduto bilanciere ★ | Seated overhead barbell extension | Bilanciere |
| Panca presa stretta multipower ★ | Smith machine close-grip bench press | Multipower |
| Tate press ★ | Tate press | Manubri |

### Quadricipiti (Quads) · 35

| Italiano | English | Attrezzo |
|---|---|---|
| Squat | Squat | Bilanciere |
| Squat fitball a parete | Wall ball squat | Corpo libero |
| Leg press | Leg press | Macchina |
| Leg press orizzontale | Horizontal leg press | Macchina |
| Leg press orizzontale monopodalica | Single-leg horizontal leg press | Macchina |
| Leg extension | Leg extension | Macchina |
| Affondi | Lunges | Corpo libero |
| Hack squat | Hack squat | Macchina |
| Squat bulgaro | Bulgarian split squat | Corpo libero |
| Front squat | Front squat | Bilanciere |
| Squat multipower | Smith machine squat | Multipower |
| Goblet squat | Goblet squat | Manubri |
| Pendulum squat ◇ | Pendulum squat | Macchina |
| Belt squat | Belt squat | Macchina |
| V-squat ◇ | V-squat | Macchina |
| Affondi con manubri | Dumbbell lunges | Manubri |
| Affondi camminati | Walking lunges | Corpo libero |
| Squat bulgaro manubri | Dumbbell Bulgarian split squat | Manubri |
| Step-up | Step-up | Corpo libero |
| Leg extension monopodalica | Single-leg extension | Macchina |
| Sissy squat | Sissy squat | Bilanciere |
| Pistol squat | Pistol squat | Bilanciere |
| Squat a corpo libero | Bodyweight squat | Corpo libero |
| Split squat ★ | Split squat | Corpo libero |
| Affondi indietro ★ | Reverse lunge | Corpo libero |
| Affondi con bilanciere ★ | Barbell lunge | Bilanciere |
| Affondi laterali ★ | Lateral lunge | Corpo libero |
| Affondi incrociati ★ | Curtsy lunge | Corpo libero |
| Squat bulgaro multipower ★ | Smith machine Bulgarian split squat | Multipower |
| Hack squat multipower ★ | Smith machine hack squat | Multipower |
| Leg press piedi stretti ★ | Narrow-stance leg press | Macchina |
| Step-up con bilanciere ★ | Barbell step-up | Bilanciere |
| Goblet squat talloni rialzati ★ | Heel-elevated goblet squat | Manubri |
| Zercher squat ★ | Zercher squat | Bilanciere |
| Landmine squat ★ | Landmine squat | Bilanciere |

### Femorali (Hamstrings) · 15

| Italiano | English | Attrezzo |
|---|---|---|
| Stacco rumeno | Romanian deadlift | Bilanciere |
| Leg curl | Leg curl | Macchina |
| Standing leg curl | Standing leg curl | Macchina |
| Nordic curl | Nordic curl | Corpo libero |
| Stacco a gambe tese | Stiff-leg deadlift | Bilanciere |
| Stacco rumeno manubri | Dumbbell Romanian deadlift | Manubri |
| Stacco rumeno monopodalico | Single-leg Romanian deadlift | Bilanciere |
| Leg curl sdraiato | Lying leg curl | Macchina |
| Leg curl seduto | Seated leg curl | Macchina |
| Glute ham raise | Glute ham raise | Macchina |
| Leg curl fitball | Stability ball leg curl | Macchina |
| Stacco rumeno kettlebell ★ | Kettlebell Romanian deadlift | Kettlebell |
| Stacco rumeno multipower ★ | Smith machine Romanian deadlift | Multipower |
| Stacco rumeno landmine ★ | Landmine Romanian deadlift | Bilanciere |
| Pull through ai cavi ★ | Cable pull-through | Cavi |

### Glutei (Glutes) · 16

| Italiano | English | Attrezzo |
|---|---|---|
| Hip thrust | Hip thrust | Bilanciere |
| Bridge a terra con piastra | Plate glute bridge | Disco |
| Glute kickback ai cavi | Cable glute kickback | Cavi |
| Hip thrust macchina | Machine hip thrust | Macchina |
| Glute bridge bilanciere | Barbell glute bridge | Bilanciere |
| Hip thrust monopodalico | Single-leg hip thrust | Corpo libero |
| Kickback alla macchina | Machine glute kickback | Macchina |
| Swing kettlebell | Kettlebell swing | Kettlebell |
| Hip thrust manubrio ★ | Dumbbell hip thrust | Manubri |
| Glute bridge ★ | Glute bridge | Corpo libero |
| Frog pump ★ | Frog pump | Corpo libero |
| Hyperextension per glutei ★ | Glute-focused back extension | Macchina |
| Donkey kick ★ | Donkey kick | Corpo libero |
| Fire hydrant ★ | Fire hydrant | Corpo libero |
| Passi laterali con elastico ★ | Banded lateral walk | Corpo libero |
| Stacco sumo manubrio ★ | Dumbbell sumo deadlift | Manubri |

### Polpacci (Calves) · 12

| Italiano | English | Attrezzo |
|---|---|---|
| Calf in piedi | Standing calf raise | Bilanciere |
| Calf seduto | Seated calf raise | Macchina |
| Calf machine seduto | Seated calf machine | Macchina |
| Calf alla leg press | Leg press calf raise | Macchina |
| Calf multipower | Smith machine calf raise | Multipower |
| Donkey calf | Donkey calf raise | Corpo libero |
| Calf monopodalico | Single-leg calf raise | Corpo libero |
| Calf a corpo libero | Bodyweight calf raise | Corpo libero |
| Calf in piedi bilanciere ★ | Barbell standing calf raise | Bilanciere |
| Calf seduto bilanciere ★ | Barbell seated calf raise | Bilanciere |
| Calf seduto monopodalico ★ | Single-leg seated calf raise | Manubri |
| Tibiali al muro ★ | Wall tibialis raise | Corpo libero |

### Addome (Abs) · 26

| Italiano | English | Attrezzo |
|---|---|---|
| Crunch | Crunch | Corpo libero |
| Plank | Plank | Corpo libero |
| Leg raise | Leg raise | Corpo libero |
| Ab wheel | Ab wheel | Corpo libero |
| Crunch ai cavi | Cable crunch | Cavi |
| Criss cross a terra | Criss cross crunch | Corpo libero |
| Crunch inverso | Reverse crunch | Corpo libero |
| Sit-up | Sit-up | Corpo libero |
| Leg raise alla sbarra | Hanging leg raise | Corpo libero |
| Toes to bar | Toes to bar | Corpo libero |
| Dragon flag | Dragon flag | Corpo libero |
| Russian twist | Russian twist | Corpo libero |
| Crunch alla macchina | Machine crunch | Macchina |
| Wood chop ai cavi | Cable wood chop | Cavi |
| Plank laterale | Side plank | Corpo libero |
| Hollow hold | Hollow hold | Corpo libero |
| Knee raise alla sbarra ★ | Hanging knee raise | Corpo libero |
| Knee raise alla sedia romana ★ | Captain's chair knee raise | Macchina |
| Crunch su panca declinata ★ | Decline crunch | Corpo libero |
| Sit-up su panca declinata ★ | Decline sit-up | Corpo libero |
| V-up ★ | V-up | Corpo libero |
| Dead bug ★ | Dead bug | Corpo libero |
| Pallof press ★ | Pallof press | Cavi |
| Russian twist zavorrato ★ | Weighted Russian twist | Disco |
| Rollout con bilanciere ★ | Barbell rollout | Bilanciere |
| Flessioni laterali manubrio ★ | Dumbbell side bend | Manubri |

### Lombari (Lower back) · 12

| Italiano | English | Attrezzo |
|---|---|---|
| Stacco da terra | Deadlift | Bilanciere |
| Hyperextension | Back extension | Macchina |
| Good morning | Good morning | Bilanciere |
| Superman a terra | Superman | Corpo libero |
| Stacco sumo | Sumo deadlift | Bilanciere |
| Stacco trap bar | Trap bar deadlift | Bilanciere |
| Rack pull | Rack pull | Bilanciere |
| Reverse hyperextension | Reverse hyperextension | Macchina |
| Stacco multipower ★ | Smith machine deadlift | Multipower |
| Stacco con manubri ★ | Dumbbell deadlift | Manubri |
| Good morning multipower ★ | Smith machine good morning | Multipower |
| Bird dog ★ | Bird dog | Corpo libero |

### Trapezi (Traps) · 6

| Italiano | English | Attrezzo |
|---|---|---|
| Shrug manubri | Dumbbell shrug | Manubri |
| Shrug bilanciere | Barbell shrug | Bilanciere |
| Alzate a Y | Y raise | Corpo libero |
| Shrug alla macchina | Machine shrug | Macchina |
| Shrug multipower | Smith machine shrug | Multipower |
| Shrug ai cavi | Cable shrug | Cavi |

### Adduttori (Adductors) · 7

| Italiano | English | Attrezzo |
|---|---|---|
| Adductor machine | Adductor machine | Macchina |
| Abductor machine | Abductor machine | Macchina |
| Adduttori ai cavi | Cable hip adduction | Cavi |
| Copenhagen plank | Copenhagen plank | Corpo libero |
| Abduttori ai cavi | Cable hip abduction | Cavi |
| Sumo squat manubrio | Dumbbell sumo squat | Manubri |
| Cossack squat ★ | Cossack squat | Corpo libero |

### Avambracci (Forearms) · 8

| Italiano | English | Attrezzo |
|---|---|---|
| Wrist curl | Wrist curl | Bilanciere |
| Reverse curl | Reverse curl | Bilanciere |
| Farmer walk ◇ | Farmer walk | Corpo libero |
| Wrist curl manubri | Dumbbell wrist curl | Manubri |
| Reverse wrist curl | Reverse wrist curl | Bilanciere |
| Dead hang | Dead hang | Corpo libero |
| Plate pinch ◇ | Plate pinch | Disco |
| Curl inverso con disco ★ | Reverse plate curl | Disco |

### Cardio (Cardio) · 14

| Italiano | English | Attrezzo |
|---|---|---|
| Bike seduto | Seated bike | Cardio |
| Corsa su tappeto | Treadmill run | Cardio |
| Ellittica | Elliptical | Cardio |
| Vogatore | Rowing machine | Cardio |
| Cyclette | Stationary bike | Cardio |
| Mountain climber | Mountain climber | Cardio |
| Camminata inclinata | Incline walk | Cardio |
| Stair climber | Stair climber | Cardio |
| Corda | Jump rope | Cardio |
| Air bike ★ | Air bike | Cardio |
| SkiErg ★ | SkiErg | Cardio |
| Battle rope ★ | Battle ropes | Cardio |
| Burpee ★ | Burpees | Cardio |
| Jumping jack ★ | Jumping jacks | Cardio |
