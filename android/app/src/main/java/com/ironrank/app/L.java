package com.ironrank.app;

import android.content.Context;
import java.util.HashMap;
import org.json.JSONObject;

/** 1.7.0: lingua dei widget e dei canali di notifica. La pagina scrive "lg" nel JSON del widget. */
final class L {
    static boolean en = false;
    private static final HashMap<String, String> EN = new HashMap<>();
    static {
        String[] a = {
            "Il primo rep è il più duro", "The first rep is the hardest",
            "I bicipiti non crescono sul divano", "Biceps don't grow on the couch",
            "Playlist pronta. E tu?", "Playlist's ready. Are you?",
            "Il ferro ti aspetta, dormiglione", "The iron's waiting, sleepyhead",
            "Non farmi saltare il leg day", "Don't make me skip leg day",
            "Il divano ti sta vincendo…", "The couch is winning…",
            "Scuse? Io vedo solo pesi", "Excuses? All I see is weights",
            "Ultima chiamata per il pump", "Last call for the pump",
            "Poche ore! Muovi quel sedere!", "Only hours left! Get moving!",
            "Pump fatto. Streak salva!", "Pump done. Streak saved!",
            "Un altro allenamento in tasca", "Another workout in the bag",
            "Oggi si spinge pesante", "Heavy lifting today",
            "Nuovo PR. Chi ti ferma?", "New PR. Who can stop you?",
            "Sudore fatto. Streak salva", "Sweat done. Streak saved",
            "Alle 18 in palestra, eh?", "Gym at 6, right?",
            "Ti prego, solo 20 minuti", "Please, just 20 minutes",
            "MUOVITI! La streak brucia!", "MOVE IT! The streak is burning!",
            "Riposa: i muscoli crescono ora", "Rest: your muscles are growing now",
            "Il pump non si fa da solo", "The pump won't build itself",
            "allenamenti", "workouts",
            "di fila", "in a row",
            "PROSSIMO", "NEXT",
            "Nessuna scheda", "No plan",
            "Creala nell'app", "Create one in the app",
            "Senza rank", "No rank",
            "Registra un allenamento", "Log a workout",
            "RECORD", "RECORD",
            "Ancora nessuno", "None yet",
            "Batti un tuo massimale", "Beat one of your maxes",
            "NUOVO RECORD", "NEW RECORD",
            "ULTIMO RECORD", "LATEST RECORD",
            "QUESTA SETTIMANA", "THIS WEEK",
            "Settimana perfetta! Sei una macchina", "Perfect week! You're a machine",
            "a rischio", "at risk",
            "quasi", "almost",
            "in corso", "in progress",
            "perfetta", "perfect",
            "Domani tocca", "Tomorrow's workout",
            "Oggi tocca", "Today's workout",
            "Fine recupero", "Rest over",
            "Ti avvisa quando il recupero è finito, anche ad app chiusa", "Tells you when your rest is over, even with the app closed",
            "Promemoria e streak", "Reminders and streak",
            "Promemoria allenamento e streak a rischio, con Ghisa", "Workout reminders and streak at risk, with Ghisa",
            "Riscaldamento", "Warm-up",
            "Serie", "Set",
            "di", "of",
            "Allenamento in corso", "Workout in progress",
            "Segna le serie e vedi il recupero dalla schermata di blocco", "Log sets and see your rest from the lock screen",
            "Allenamento finito", "Workout finished",
            "Tutte le serie sono fatte. Apri il riepilogo per salvarlo.", "All sets done. Open the summary to save it.",
            "Apri il riepilogo", "Open summary",
            "Recupero", "Rest",
            "Poi", "Next",
            "Salta recupero", "Skip rest",
            "Fine", "Finish",
            "Serie fatta", "Set done",
            "Salta", "Skip",
            "Nuovo record", "New record",
            "Serie %d fatta", "Set %d done",
            "✓ Fatta", "✓ Done",
            "Via!", "Go!",
        };
        for (int i = 0; i + 1 < a.length; i += 2) EN.put(a[i], a[i + 1]);
    }

    static void load(Context c) {
        try {
            JSONObject o = new JSONObject(c.getSharedPreferences(IRWidget.PREFS, Context.MODE_PRIVATE).getString("widget", "{}"));
            en = "en".equals(o.optString("lg", "it"));
        } catch (Exception e) { en = false; }
    }

    static String t(String it) {
        if (!en) return it;
        String r = EN.get(it);
        return r != null ? r : it;
    }
}
