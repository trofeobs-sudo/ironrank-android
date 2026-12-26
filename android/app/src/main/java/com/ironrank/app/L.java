package com.ironrank.app;

import android.content.Context;
import java.util.HashMap;
import org.json.JSONObject;

/** 1.7.0: lingua dei widget e dei canali di notifica. La pagina scrive "lg" nel JSON del widget.
 *  2.0.4: it, en, es, fr, de, pt. Ogni riga ha i testi nell'ordine di LINGUE; l'italiano fa da chiave. */
final class L {
    private static final String[] LINGUE = {"it", "en", "es", "fr", "de", "pt"};
    /** Indice della lingua in LINGUE (0 = italiano). */
    private static int i = 0;
    private static final HashMap<String, String[]> T = new HashMap<>();
    static {
        String[][] a = {
            {"Il primo rep è il più duro", "The first rep is the hardest", "La primera rep es la más dura", "La première rep est la plus dure", "Die erste Wdh. ist die härteste", "A primeira rep é a mais difícil"},
            {"I bicipiti non crescono sul divano", "Biceps don't grow on the couch", "Los bíceps no crecen en el sofá", "Les biceps ne poussent pas sur le canapé", "Bizeps wächst nicht auf dem Sofa", "Bíceps não cresce no sofá"},
            {"Playlist pronta. E tu?", "Playlist's ready. Are you?", "Playlist lista. ¿Y tú?", "Playlist prête. Et toi ?", "Playlist steht. Und du?", "Playlist pronta. E você?"},
            {"Il ferro ti aspetta, dormiglione", "The iron's waiting, sleepyhead", "El hierro te espera, dormilón", "La fonte t'attend, marmotte", "Das Eisen wartet, Schlafmütze", "O ferro te espera, dorminhoco"},
            {"Non farmi saltare il leg day", "Don't make me skip leg day", "No me hagas saltar el día de pierna", "Ne me fais pas rater le leg day", "Lass mich den Leg Day nicht verpassen", "Não me faça pular o leg day"},
            {"Il divano ti sta vincendo…", "The couch is winning…", "El sofá te está ganando…", "Le canapé est en train de gagner…", "Das Sofa gewinnt gerade…", "O sofá está ganhando…"},
            {"Scuse? Io vedo solo pesi", "Excuses? All I see is weights", "¿Excusas? Yo solo veo pesas", "Des excuses ? Je ne vois que des poids", "Ausreden? Ich sehe nur Gewichte", "Desculpas? Eu só vejo pesos"},
            {"Ultima chiamata per il pump", "Last call for the pump", "Última llamada para el pump", "Dernier appel pour le pump", "Letzter Aufruf für den Pump", "Última chamada para o pump"},
            {"Poche ore! Muovi quel sedere!", "Only hours left! Get moving!", "¡Quedan horas! ¡Mueve ese culo!", "Plus que quelques heures ! Bouge !", "Nur noch Stunden! Beweg dich!", "Poucas horas! Mexa-se!"},
            {"Pump fatto. Streak salva!", "Pump done. Streak saved!", "Pump hecho. ¡Racha a salvo!", "Pump fait. Streak sauvée !", "Pump erledigt. Streak gerettet!", "Pump feito. Sequência salva!"},
            {"Un altro allenamento in tasca", "Another workout in the bag", "Otro entreno en el bolsillo", "Encore une séance dans la poche", "Noch ein Training in der Tasche", "Mais um treino na conta"},
            {"Oggi si spinge pesante", "Heavy lifting today", "Hoy se levanta pesado", "Aujourd'hui, on pousse lourd", "Heute wird schwer gehoben", "Hoje é dia de carga pesada"},
            {"Nuovo PR. Chi ti ferma?", "New PR. Who can stop you?", "Nuevo PR. ¿Quién te para?", "Nouveau PR. Qui t'arrête ?", "Neuer PR. Wer hält dich auf?", "Novo PR. Quem te segura?"},
            {"Sudore fatto. Streak salva", "Sweat done. Streak saved", "Sudor hecho. Racha a salvo", "Sueur versée. Streak sauvée", "Geschwitzt. Streak gerettet", "Suor feito. Sequência salva"},
            {"Alle 18 in palestra, eh?", "Gym at 6, right?", "A las 18 en el gym, ¿eh?", "18 h à la salle, hein ?", "Um 18 Uhr im Gym, ja?", "Às 18h na academia, né?"},
            {"Ti prego, solo 20 minuti", "Please, just 20 minutes", "Porfa, solo 20 minutos", "S'il te plaît, juste 20 minutes", "Bitte, nur 20 Minuten", "Por favor, só 20 minutos"},
            {"MUOVITI! La streak brucia!", "MOVE IT! The streak is burning!", "¡MUÉVETE! ¡La racha arde!", "BOUGE ! La streak brûle !", "LOS! Der Streak brennt!", "ANDA! A sequência está queimando!"},
            {"Riposa: i muscoli crescono ora", "Rest: your muscles are growing now", "Descansa: el músculo crece ahora", "Repose-toi : tes muscles poussent", "Ruh dich aus: Muskeln wachsen jetzt", "Descanse: o músculo cresce agora"},
            {"Il pump non si fa da solo", "The pump won't build itself", "El pump no se hace solo", "Le pump ne se fait pas tout seul", "Der Pump kommt nicht von allein", "O pump não se faz sozinho"},
            {"allenamenti", "workouts", "entrenos", "séances", "Trainings", "treinos"},
            {"di fila", "in a row", "seguidos", "d'affilée", "in Folge", "seguidos"},
            {"PROSSIMO", "NEXT", "PRÓXIMO", "PROCHAIN", "NÄCHSTES", "PRÓXIMO"},
            {"Nessuna scheda", "No plan", "Sin rutina", "Aucun programme", "Kein Plan", "Nenhuma ficha"},
            {"Creala nell'app", "Create one in the app", "Créala en la app", "Crée-le dans l'app", "Erstelle einen in der App", "Crie uma no app"},
            {"Senza rank", "No rank", "Sin rango", "Sans rang", "Kein Rang", "Sem rank"},
            {"Registra un allenamento", "Log a workout", "Registra un entreno", "Enregistre une séance", "Trag ein Training ein", "Registre um treino"},
            {"RECORD", "RECORD", "RÉCORD", "RECORD", "REKORD", "RECORDE"},
            {"Ancora nessuno", "None yet", "Aún ninguno", "Aucun pour l'instant", "Noch keiner", "Nenhum ainda"},
            {"Batti un tuo massimale", "Beat one of your maxes", "Supera uno de tus máximos", "Bats un de tes maxis", "Schlag eines deiner Maxima", "Supere uma carga máxima"},
            {"NUOVO RECORD", "NEW RECORD", "NUEVO RÉCORD", "NOUVEAU RECORD", "NEUER REKORD", "NOVO RECORDE"},
            {"ULTIMO RECORD", "LATEST RECORD", "ÚLTIMO RÉCORD", "DERNIER RECORD", "LETZTER REKORD", "ÚLTIMO RECORDE"},
            {"QUESTA SETTIMANA", "THIS WEEK", "ESTA SEMANA", "CETTE SEMAINE", "DIESE WOCHE", "ESTA SEMANA"},
            {"Settimana perfetta! Sei una macchina", "Perfect week! You're a machine", "¡Semana perfecta! Eres una máquina", "Semaine parfaite ! Quelle machine", "Perfekte Woche! Du bist eine Maschine", "Semana perfeita! Você é uma máquina"},
            {"a rischio", "at risk", "en riesgo", "en danger", "in Gefahr", "em risco"},
            {"quasi", "almost", "casi", "presque", "fast", "quase"},
            {"in corso", "in progress", "en curso", "en cours", "läuft", "em curso"},
            {"perfetta", "perfect", "perfecta", "parfaite", "perfekt", "perfeita"},
            {"Domani tocca", "Tomorrow's workout", "Mañana toca", "Demain", "Morgen dran", "Amanhã é"},
            {"Oggi tocca", "Today's workout", "Hoy toca", "Aujourd'hui", "Heute dran", "Hoje é"},
            {"Fine recupero", "Rest over", "Fin del descanso", "Fin du repos", "Pause vorbei", "Fim do descanso"},
            {"Ti avvisa quando il recupero è finito, anche ad app chiusa", "Tells you when your rest is over, even with the app closed", "Te avisa cuando termina el descanso, aunque la app esté cerrada", "Te prévient quand le repos est fini, même app fermée", "Sagt dir, wenn die Pause vorbei ist, auch bei geschlossener App", "Avisa quando o descanso termina, mesmo com o app fechado"},
            {"Promemoria e streak", "Reminders and streak", "Recordatorios y racha", "Rappels et streak", "Erinnerungen und Streak", "Lembretes e sequência"},
            {"Promemoria allenamento e streak a rischio, con Ghisa", "Workout reminders and streak at risk, with Ghisa", "Recordatorios de entreno y racha en riesgo, con Ghisa", "Rappels de séance et streak en danger, avec Ghisa", "Trainingserinnerungen und Streak in Gefahr, mit Ghisa", "Lembretes de treino e sequência em risco, com o Ghisa"},
            {"Riscaldamento", "Warm-up", "Calentamiento", "Échauffement", "Aufwärmen", "Aquecimento"},
            {"Serie", "Set", "Serie", "Série", "Satz", "Série"},
            {"di", "of", "de", "sur", "von", "de"},
            {"Allenamento in corso", "Workout in progress", "Entreno en curso", "Séance en cours", "Training läuft", "Treino em andamento"},
            {"Segna le serie e vedi il recupero dalla schermata di blocco", "Log sets and see your rest from the lock screen", "Marca las series y mira el descanso desde la pantalla de bloqueo", "Valide tes séries et vois le repos depuis l'écran de verrouillage", "Sätze abhaken und Pause auf dem Sperrbildschirm sehen", "Marque as séries e veja o descanso na tela de bloqueio"},
            {"Allenamento finito", "Workout finished", "Entreno terminado", "Séance terminée", "Training beendet", "Treino concluído"},
            {"Tutte le serie sono fatte. Apri il riepilogo per salvarlo.", "All sets done. Open the summary to save it.", "Todas las series hechas. Abre el resumen para guardarlo.", "Toutes les séries sont faites. Ouvre le résumé pour l'enregistrer.", "Alle Sätze geschafft. Öffne die Übersicht, um es zu speichern.", "Todas as séries feitas. Abra o resumo para salvar."},
            {"Apri il riepilogo", "Open summary", "Abrir resumen", "Ouvrir le résumé", "Übersicht öffnen", "Abrir resumo"},
            {"Recupero", "Rest", "Descanso", "Repos", "Pause", "Descanso"},
            {"Poi", "Next", "Luego", "Ensuite", "Danach", "Depois"},
            {"Salta recupero", "Skip rest", "Saltar descanso", "Passer le repos", "Pause überspringen", "Pular descanso"},
            {"Fine", "Finish", "Terminar", "Terminer", "Beenden", "Concluir"},
            {"Serie fatta", "Set done", "Serie hecha", "Série faite", "Satz fertig", "Série feita"},
            {"Salta", "Skip", "Saltar", "Passer", "Überspringen", "Pular"},
            {"Nuovo record", "New record", "Nuevo récord", "Nouveau record", "Neuer Rekord", "Novo recorde"},
            {"Serie %d fatta", "Set %d done", "Serie %d hecha", "Série %d faite", "Satz %d fertig", "Série %d feita"},
            {"✓ Fatta", "✓ Done", "✓ Hecha", "✓ Faite", "✓ Fertig", "✓ Feita"},
            {"Tocca a te", "Your turn", "Te toca", "À toi", "Du bist dran", "Sua vez"},
            {"Via!", "Go!", "¡Ya!", "C'est parti !", "Los!", "Vai!"},
            {"%d allenamenti di fila", "%d workouts in a row", "%d entrenos seguidos", "%d séances d'affilée", "%d Trainings in Folge", "%d treinos seguidos"},
            {"%d di fila. Sei una bestia", "%d in a row. Absolute beast", "%d seguidos. Eres una bestia", "%d d'affilée. Quelle bête", "%d in Folge. Du Biest", "%d seguidos. Você é uma fera"},
            {"%d esercizio", "%d exercise", "%d ejercicio", "%d exercice", "%d Übung", "%d exercício"},
            {"%d esercizi", "%d exercises", "%d ejercicios", "%d exercices", "%d Übungen", "%d exercícios"},
            {"1 serie", "1 set", "1 serie", "1 série", "1 Satz", "1 série"},
            {"%d serie", "%d sets", "%d series", "%d séries", "%d Sätze", "%d séries"},
            {"Manca %d allenamento e", "%d workout and", "Falta %d entreno y", "Il reste %d séance et", "Noch %d Training und", "Falta %d treino e"},
            {"Mancano %d allenamenti e", "%d workouts and", "Faltan %d entrenos y", "Il reste %d séances et", "Noch %d Trainings und", "Faltam %d treinos e"},
            {"%d giorno. Forza.", "%d day left. Go.", "%d día. ¡Vamos!", "%d jour. Allez !", "%d Tag. Los!", "%d dia. Força!"},
            {"%d giorni. Forza.", "%d days left. Go.", "%d días. ¡Vamos!", "%d jours. Allez !", "%d Tage. Los!", "%d dias. Força!"},
            {"Ancora %d e la settimana è perfetta", "%d more for a perfect week", "%d más y la semana es perfecta", "Encore %d pour une semaine parfaite", "Noch %d bis zur perfekten Woche", "Mais %d e a semana é perfeita"},
            {"LMMGVSD", "MTWTFSS", "LMXJVSD", "LMMJVSD", "MDMDFSS", "STQQSSD"},
            // testo di HealthPrivacyActivity
            {"Rankora e i tuoi dati di salute",
                "Rankora and your health data",
                "Rankora y tus datos de salud",
                "Rankora et tes données de santé",
                "Rankora und deine Gesundheitsdaten",
                "Rankora e seus dados de saúde"},
            {"Rankora legge da Health Connect solo i passi, i minuti di esercizio e le calorie attive di oggi e degli ultimi 7 giorni, per mostrarli nella riga attività e calcolare il Cuore.",
                "Rankora reads from Health Connect only steps, exercise minutes and active calories for today and the last 7 days, to show them in the activity row and calculate the Heart.",
                "Rankora solo lee de Health Connect los pasos, los minutos de ejercicio y las calorías activas de hoy y de los últimos 7 días, para mostrarlos en la fila de actividad y calcular el Corazón.",
                "Rankora lit dans Health Connect uniquement les pas, les minutes d'exercice et les calories actives d'aujourd'hui et des 7 derniers jours, pour les afficher dans la ligne d'activité et calculer le Cœur.",
                "Rankora liest aus Health Connect nur Schritte, Trainingsminuten und aktive Kalorien von heute und den letzten 7 Tagen, um sie in der Aktivitätszeile anzuzeigen und das Herz zu berechnen.",
                "O Rankora lê do Health Connect apenas os passos, os minutos de exercício e as calorias ativas de hoje e dos últimos 7 dias, para mostrá-los na linha de atividade e calcular o Coração."},
            {"I dati restano solo su questo telefono: Rankora non li invia a nessuno e non scrive nulla in Health Connect.",
                "The data stays only on this phone: Rankora does not send it to anyone and writes nothing to Health Connect.",
                "Los datos se quedan solo en este teléfono: Rankora no los envía a nadie ni escribe nada en Health Connect.",
                "Les données restent uniquement sur ce téléphone : Rankora ne les envoie à personne et n'écrit rien dans Health Connect.",
                "Die Daten bleiben nur auf diesem Telefon: Rankora sendet sie an niemanden und schreibt nichts in Health Connect.",
                "Os dados ficam somente neste telefone: o Rankora não os envia a ninguém e não grava nada no Health Connect."},
            {"Puoi togliere il permesso quando vuoi da Health Connect → Autorizzazioni app → Rankora.",
                "You can revoke the permission at any time in Health Connect → App permissions → Rankora.",
                "Puedes quitar el permiso cuando quieras en Health Connect → Permisos de aplicaciones → Rankora.",
                "Tu peux retirer l'autorisation quand tu veux dans Health Connect → Autorisations des applications → Rankora.",
                "Du kannst die Berechtigung jederzeit in Health Connect → App-Berechtigungen → Rankora entziehen.",
                "Você pode remover a permissão quando quiser em Health Connect → Permissões do app → Rankora."},
        };
        for (String[] r : a) T.put(r[0], r);
    }

    static void set(String lg) {
        i = 0;
        for (int k = 0; k < LINGUE.length; k++) if (LINGUE[k].equals(lg)) i = k;
    }

    static void load(Context c) {
        try {
            JSONObject o = new JSONObject(c.getSharedPreferences(IRWidget.PREFS, Context.MODE_PRIVATE).getString("widget", "{}"));
            set(o.optString("lg", "it"));
        } catch (Exception e) { set("it"); }
    }

    static String t(String it) {
        String[] r = T.get(it);
        return r != null ? r[i] : it;
    }

    /** Come t(), con il numero al posto di %d. */
    static String n(String it, int n) {
        return t(it).replace("%d", String.valueOf(n));
    }

    /** Solo l'inglese usa il punto per i decimali. */
    static boolean punto() { return i == 1; }
}
