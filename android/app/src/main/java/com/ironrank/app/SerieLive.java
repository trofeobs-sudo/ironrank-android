package com.ironrank.app;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.webkit.WebView;
import android.widget.RemoteViews;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * 1.9.0 — Serie dalla schermata di blocco (tavola SerieBloccoTavola, versione "reale" in bianco e nero).
 * Notifica fissa durante l'allenamento: esercizio, serie, peso × ripetizioni, recupero che scende da solo.
 * I tasti (al massimo 3) funzionano senza sbloccare: la notifica cambia subito qui, e le azioni
 * vanno in coda ("lsq"); la pagina le applica all'allenamento con IRNative.lsTake() (window.lsPull).
 * Stato "ls" (scritto dalla pagina con IRNative.lsShow): {day,t0,rest,re,rx,u,f,ex:[{ei,n,rs,kd,bw,s:[{k,r,ok,t}]}]}
 * La promozione a Live Update di Android 16 (Now Bar / chip in alto) è spenta: vedi NOWBAR.
 */
public class SerieLive extends BroadcastReceiver {

    /**
     * Now Bar / Live Update: spenta il 26 dic 2026 (scelta di Trofeo). One UI la mostra solo per le app nella lista
     * di Samsung; per le altre serve un interruttore nelle Opzioni sviluppatore. Resta la normale notifica con i tasti.
     * Con true tornano la promozione, la guida al primo allenamento e la voce "Now Bar" in Impostazioni.
     */
    static final boolean NOWBAR = false;

    static final int NID = 77;
    static final String CH = "allenamento_live";
    static final String A_OK = "com.ironrank.app.LS_OK", A_DN = "com.ironrank.app.LS_DN", A_UP = "com.ironrank.app.LS_UP",
            A_SK = "com.ironrank.app.LS_SK", A_P15 = "com.ironrank.app.LS_P15", A_SR = "com.ironrank.app.LS_SR",
            A_END = "com.ironrank.app.LS_END";
    static final String A_FINE = "com.ironrank.app.LS_FINE";
    static WeakReference<WebView> web = new WeakReference<>(null);

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(IRWidget.PREFS, Context.MODE_PRIVATE);
    }

    static synchronized JSONObject state(Context c) {
        try {
            String s = sp(c).getString("ls", null);
            return s == null ? null : new JSONObject(s);
        } catch (Exception e) {
            return null;
        }
    }

    static synchronized void save(Context c, JSONObject o) {
        sp(c).edit().putString("ls", o == null ? null : o.toString()).apply();
    }

    static synchronized void queue(Context c, JSONObject a) {
        try {
            JSONArray q = new JSONArray(sp(c).getString("lsq", "[]"));
            // quando è stata fatta e di quale allenamento è: la pagina può leggerla ore dopo, ad allenamento già chiuso
            JSONObject o = state(c);
            a.put("at", System.currentTimeMillis());
            if (o != null && o.optLong("t0", 0) > 0) a.put("t0", o.optLong("t0"));
            q.put(a);
            sp(c).edit().putString("lsq", q.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    static synchronized String take(Context c) {
        String q = sp(c).getString("lsq", "[]");
        sp(c).edit().remove("lsq").apply();
        return q;
    }

    static synchronized boolean pending(Context c) {
        String q = sp(c).getString("lsq", "[]");
        return q.length() > 2;
    }

    // ---------- dalla pagina ----------

    static void show(Context c, String json) {
        try {
            JSONObject o = new JSONObject(json), old = state(c);
            if (old != null) {
                // la pagina non conosce questi due: record della serie appena fatta e "Tocca a te"
                if (old.has("pr")) o.put("pr", old.optLong("pr"));
                if (old.has("go")) o.put("go", old.optString("go"));
                long re = old.optLong("re", 0);
                if (re > 0 && re <= System.currentTimeMillis() + 700 && o.optLong("re", 0) == 0) o.put("go", key(o, cur(o)));
            }
            save(c, o);
            post(c, o, false);
        } catch (Exception ignored) {
        }
    }

    static void hide(Context c) {
        save(c, null);
        cancelAlarm(c);
        NotificationManagerCompat.from(c).cancel(NID);
    }

    // ---------- posizione: primo esercizio/serie non fatti ----------

    private static int[] cur(JSONObject o) {
        JSONArray ex = o.optJSONArray("ex");
        if (ex == null) return null;
        int ce = o.optInt("ce", 0);
        for (int pass = 0; pass < 2; pass++) {
            for (int e = (pass == 0 ? ce : 0); e < ex.length(); e++) {
                JSONArray s = ex.optJSONObject(e).optJSONArray("s");
                for (int j = 0; s != null && j < s.length(); j++) {
                    JSONObject t = s.optJSONObject(j);
                    if (t.optInt("ok") == 0 && t.optInt("sk") == 0) return new int[]{e, j};
                }
            }
        }
        return null;
    }

    /** Peso (in kg) nell'unità scelta: stesse regole di k2u() nella pagina, così app e notifica mostrano lo stesso numero. */
    /** restano serie da fare (riscaldamento escluso) */
    private static boolean left(JSONObject x) {
        JSONArray s = x.optJSONArray("s");
        for (int j = 0; s != null && j < s.length(); j++) {
            JSONObject t = s.optJSONObject(j);
            if (t.optInt("ok") == 0 && t.optInt("sk") == 0 && !"r".equals(t.optString("t"))) return true;
        }
        return false;
    }

    /** Nome stabile della serie in p: gli indici di "ex" scalano quando un esercizio è completato. */
    private static String key(JSONObject o, int[] p) {
        if (p == null) return "";
        JSONObject x = o.optJSONArray("ex").optJSONObject(p[0]);
        return x.optInt("ei") + "-" + x.optJSONArray("s").optJSONObject(p[1]).optInt("j", p[1]);
    }

    private static String num(double k, double f, boolean lb) {
        double x = k * f, d = Math.round(x * 10) / 10.0, q = Math.round(x * 4) / 4.0, r;
        if (Math.abs(x - q) < 0.0006) r = q;
        else if (!lb || Math.abs(x - d) < 0.0006) r = d;
        else r = Math.round(x * 2) / 2.0;
        String s = new java.text.DecimalFormat("0.##", java.text.DecimalFormatSymbols.getInstance(Locale.US)).format(r);
        return L.punto() ? s : s.replace('.', ',');
    }

    /** "80 kg × 8", "× 12", "45 s" */
    private static String what(JSONObject o, JSONObject x, JSONObject s) {
        String kd = x.optString("kd", "");
        String r = s.optString("r", "");
        if ("s".equals(kd)) return r + " s";
        if ("min".equals(kd)) return r + " min";
        double k = s.optDouble("k", Double.NaN);
        String u = o.optString("u", "kg");
        double f = o.optDouble("f", 1);
        if (Double.isNaN(k) || k <= 0) return x.optInt("bw") == 1 ? "× " + r : "– " + u + " × " + r;
        return num(k, f, "lb".equals(u)) + " " + u + " × " + r;
    }

    private static String setLabel(JSONObject x, int j) {
        JSONArray s = x.optJSONArray("s");
        if ("r".equals(s.optJSONObject(j).optString("t"))) return L.t("Riscaldamento");
        int n = 0, tot = 0;
        for (int i = 0; i < s.length(); i++) {
            if ("r".equals(s.optJSONObject(i).optString("t"))) continue;
            tot++;
            if (i <= j) n++;
        }
        return L.t("Serie") + " " + n + " " + L.t("di") + " " + tot;
    }

    // ---------- notifica ----------

    static void channel(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null) return;
        // 1.9.1: il vecchio canale "allenamento" era a importanza bassa; Samsung non lo porta nella Now Bar
        nm.deleteNotificationChannel("allenamento");
        NotificationChannel ch = new NotificationChannel(CH, L.t("Allenamento in corso"), NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription(L.t("Segna le serie e vedi il recupero dalla schermata di blocco"));
        ch.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
        ch.setSound(null, null);
        ch.enableVibration(false);
        ch.setShowBadge(false);
        nm.createNotificationChannel(ch);
    }

    /** "ok" | "no" (aggiornamenti live spenti per l'app) | "na" (Now Bar spenta o Android prima della 16) */
    static String live(Context c) {
        if (!NOWBAR || Build.VERSION.SDK_INT < 36) return "na";
        try {
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            return nm.canPostPromotedNotifications() ? "ok" : "no";
        } catch (Throwable t) {
            return "na";
        }
    }

    static boolean samsung() {
        return "samsung".equalsIgnoreCase(Build.MANUFACTURER);
    }

    /** Opzioni sviluppatore (sui Samsung c'è "Notifiche live per tutte le app"); se sono spente, Info sul telefono. */
    static void openDev(Context c) {
        boolean on = false;
        try {
            on = android.provider.Settings.Global.getInt(c.getContentResolver(), android.provider.Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1;
        } catch (Exception ignored) { }
        Intent i = new Intent(on ? android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS : android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { c.startActivity(i); } catch (Exception e) { openLive(c); }
    }

    static boolean devOn(Context c) {
        try {
            return android.provider.Settings.Global.getInt(c.getContentResolver(), android.provider.Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1;
        } catch (Exception e) {
            return false;
        }
    }

    static void openLive(Context c) {
        Intent i = new Intent(Build.VERSION.SDK_INT >= 36 ? "android.settings.APP_NOTIFICATION_PROMOTION_SETTINGS" : android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
        i.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, c.getPackageName());
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            c.startActivity(i);
        } catch (Exception e) {
            Intent j = new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            j.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, c.getPackageName());
            j.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try { c.startActivity(j); } catch (Exception ignored) { }
        }
    }

    private static PendingIntent act(Context c, String a, int rq) {
        Intent i = new Intent(c, SerieLive.class).setAction(a);
        return PendingIntent.getBroadcast(c, 300 + rq, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent open(Context c, String a, int rq) {
        Intent i = new Intent(c, MainActivity.class).setAction(a);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(c, 320 + rq, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    // ---------- 1.9.1: effetti nella Now Bar (tavola NowBarFx) ----------
    // spunta · segmento · corre · coriandoli · record · conto: solo modello di sistema, aggiornando la notifica

    static final int GREEN = 0xFF5BE08A, GOLD = 0xFFF2C14E;

    /** Ritocchi di un singolo fotogramma dell'effetto. */
    static class Fx {
        android.graphics.Bitmap icon;
        String chip, title;
        int color = 0;
        int segFill = -1; // terzi verdi del segmento della serie appena fatta (1..3)
        int prog = -1;    // avanzamento in terzi (per il manubrio che corre)
    }

    static volatile int seq = 0;

    static void post(Context c, JSONObject o, boolean alert) {
        post(c, o, alert, null);
    }

    static void post(Context c, JSONObject o, boolean alert, Fx fx) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        L.load(c);
        channel(c);
        long now = System.currentTimeMillis();
        long re = o.optLong("re", 0);
        boolean resting = re > now + 500;
        JSONArray ex = o.optJSONArray("ex");
        int[] p = cur(o);
        int lastE = o.optInt("le", -1), lastJ = o.optInt("lj", -1); // ultima serie fatta (per l'effetto segmento)

        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CH)
                .setSmallIcon(R.drawable.ic_stat_ironrank)
                .setColor(fx != null && fx.color != 0 ? fx.color : 0xFFFFFFFF)
                .setColorized(false)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setRequestPromotedOngoing(NOWBAR)
                .setContentIntent(open(c, Intent.ACTION_MAIN, 0));

        boolean record = resting && o.optLong("pr", 0) == re;
        boolean go = p != null && !resting && key(o, p).equals(o.optString("go"));
        if (!NOWBAR) {
            // tavola NotStretta: disegno nostro dentro la cornice di sistema (nome dell'app e icona li mette il telefono)
            views(c, b, o, p, resting, record, go, fx);
            if (resting) scheduleAlarm(c, re); else cancelAlarm(c);
            send(c, b, alert);
            return;
        }

        String chip;
        if (p == null) {
            b.setStyle(new NotificationCompat.BigTextStyle().bigText(L.t("Tutte le serie sono fatte. Apri il riepilogo per salvarlo.")));
            b.setContentTitle(L.t("Allenamento finito"))
                    .setContentText(L.t("Tutte le serie sono fatte. Apri il riepilogo per salvarlo."))
                    .addAction(0, L.t("Apri il riepilogo"), open(c, A_FINE, 1));
            chip = "✓";
            cancelAlarm(c);
        } else {
            JSONObject x = ex.optJSONObject(p[0]);
            JSONObject s = x.optJSONArray("s").optJSONObject(p[1]);
            String name = x.optString("n");
            int done = 0, exTot = 0, exDone = 0;
            // un segmento per serie (lungo 3, così il verde si riempie a terzi); fatte verdi, da fare bianco tenue
            NotificationCompat.ProgressStyle ps = new NotificationCompat.ProgressStyle().setStyledByProgress(false);
            for (int i = 0; i < ex.length(); i++) {
                JSONArray a = ex.optJSONObject(i).optJSONArray("s");
                for (int j = 0; a != null && j < a.length(); j++) {
                    JSONObject t = a.optJSONObject(j);
                    if ("r".equals(t.optString("t"))) continue;
                    boolean ok = t.optInt("ok") == 1;
                    if (ok) done++;
                    if (i == p[0]) { exTot++; if (ok) exDone++; }
                    if (ok && fx != null && fx.segFill > 0 && fx.segFill < 3 && i == lastE && j == lastJ) {
                        ps.addProgressSegment(new NotificationCompat.ProgressStyle.Segment(fx.segFill).setColor(GREEN));
                        ps.addProgressSegment(new NotificationCompat.ProgressStyle.Segment(3 - fx.segFill).setColor(0x55FFFFFF));
                    } else {
                        ps.addProgressSegment(new NotificationCompat.ProgressStyle.Segment(3).setColor(ok ? GREEN : 0x55FFFFFF));
                    }
                }
            }
            ps.setProgress(fx != null && fx.prog >= 0 ? fx.prog : done * 3);
            b.setStyle(ps);
            if (resting) {
                // il tempo che scende sta nel chip / Now Bar; nel pannello Samsung lo attacca al titolo: "Recupero · 1:21"
                b.setContentTitle(L.t("Recupero") + " · ")
                        .setContentText(L.t("Poi") + ": " + name + " · " + setLabel(x, p[1]).replace(" " + L.t("di") + " ", "/") + " · " + what(o, x, s))
                        .setWhen(re).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
                        .addAction(0, "+15 s", act(c, A_P15, 4))
                        .addAction(0, L.t("Salta recupero"), act(c, A_SR, 5))
                        .addAction(0, L.t("Fine"), open(c, A_FINE, 2));
                chip = null;
                scheduleAlarm(c, re);
            } else {
                b.setContentTitle(name + " · " + setLabel(x, p[1]))
                        .setContentText(what(o, x, s))
                        .addAction(0, L.t("Serie fatta"), act(c, A_OK, 1));
                boolean canKg = x.optString("kd", "").isEmpty() && !(x.optInt("bw") == 1 && s.optDouble("k", 0) <= 0);
                String u = o.optString("u", "kg");
                if (canKg) {
                    String st = num(o.optDouble("st", 2.5), o.optDouble("f", 1), "lb".equals(u));
                    b.addAction(0, "−" + st + " " + u, act(c, A_DN, 2)).addAction(0, "+" + st + " " + u, act(c, A_UP, 3));
                } else {
                    b.addAction(0, L.t("Salta"), act(c, A_SK, 6));
                }
                chip = (exDone + 1) + "/" + Math.max(1, exTot);
                cancelAlarm(c);
            }
        }
        if (fx != null) {
            if (fx.chip != null) chip = fx.chip;
            if (fx.title != null) b.setContentTitle(fx.title);
            if (fx.icon != null) b.setLargeIcon(fx.icon);
        }
        // Android 16: Live Update (Now Bar / chip nella barra di stato) se il sistema lo consente
        if (chip != null) b.setShortCriticalText(chip);
        Bundle ex2 = new Bundle();
        ex2.putBoolean("android.requestPromotedOngoing", NOWBAR);
        // 1.9.5: NIENTE "android.ongoingActivityNoti.automation": su One UI 8.5 è la strada di Gemini e la pillola
        // compariva come "Gemini intelligence". Sui Samsung serve Opzioni sviluppatore › "Notifiche live per tutte le app".
        b.addExtras(ex2);
        send(c, b, alert);
    }

    private static void send(Context c, NotificationCompat.Builder b, boolean alert) {
        android.app.Notification n = b.build();
        if (alert) vibrate(c, new long[]{0, 200, 100, 200});
        try {
            NotificationManagerCompat.from(c).notify(NID, n);
        } catch (SecurityException ignored) {
        }
    }

    // ---------- aspetto della notifica (tavola NotStretta) ----------

    /**
     * Testo con il suo colore. Dalla 12 il colore segue il tema (chiaro o scuro) anche a notifica aperta; prima si colora
     * solo il testo speciale (verde, oro) e per gli altri vale il colore scritto nel layout, che segue il tema da solo.
     */
    private static void text(Context c, RemoteViews v, int id, String t, int col, int normal) {
        if (Build.VERSION.SDK_INT >= 31) {
            v.setTextViewText(id, t);
            v.setColor(id, "setTextColor", col);
        } else if (col == normal) {
            v.setTextViewText(id, t);
        } else {
            android.text.SpannableString s = new android.text.SpannableString(t);
            s.setSpan(new android.text.style.ForegroundColorSpan(ContextCompat.getColor(c, col)), 0, t.length(), 0);
            v.setTextViewText(id, s);
        }
    }

    /** Titolo, sottotitolo e numero (o tempo che scende da solo, se end > 0). */
    private static void riga(Context c, RemoteViews v, String tit, int titC, String sub, int subC, String num, long end) {
        text(c, v, R.id.ls_titolo, tit, titC, R.color.ls_testo);
        text(c, v, R.id.ls_sotto, sub, subC, R.color.ls_tenue);
        v.setViewVisibility(R.id.ls_numero, num == null ? View.GONE : View.VISIBLE);
        if (num != null) v.setTextViewText(R.id.ls_numero, num);
        v.setViewVisibility(R.id.ls_tempo, end > 0 ? View.VISIBLE : View.GONE);
        if (end > 0) {
            v.setChronometerCountDown(R.id.ls_tempo, true);
            v.setChronometer(R.id.ls_tempo, SystemClock.elapsedRealtime() + end - System.currentTimeMillis(), null, true);
        } else v.setChronometer(R.id.ls_tempo, SystemClock.elapsedRealtime(), null, false);
    }

    private static void views(Context c, NotificationCompat.Builder b, JSONObject o, int[] p, boolean resting, boolean record, boolean go, Fx fx) {
        RemoteViews small = new RemoteViews(c.getPackageName(), R.layout.ls_riga), big;
        String tit, sub, num = null;
        int titC = R.color.ls_testo, subC = R.color.ls_tenue, icon = R.drawable.ic_stat_ironrank, col = 0xFF343841;
        long end = 0;
        if (p == null) {
            big = new RemoteViews(c.getPackageName(), R.layout.ls_finita);
            tit = L.t("Allenamento finito");
            int n = doneSets(o) + o.optInt("dn", 0);
            long min = (System.currentTimeMillis() - o.optLong("t0", 0)) / 60000;
            sub = (min > 0 && min < 600 ? min + " min · " : "") + (n == 1 ? L.t("1 serie") : L.n("%d serie", n));
            icon = R.drawable.ic_stat_fatta;
            col = GREEN;
            big.setTextViewText(R.id.ls_riepilogo, L.t("Apri il riepilogo"));
            big.setOnClickPendingIntent(R.id.ls_riepilogo, open(c, A_FINE, 1));
            android.graphics.BitmapFactory.Options op = new android.graphics.BitmapFactory.Options();
            op.inSampleSize = 4; // 1120×1024 → 280×256
            android.graphics.Bitmap g = android.graphics.BitmapFactory.decodeFile(new File(new File(c.getFilesDir(), "ghisa"), "trofeo.png").getPath(), op);
            if (g != null) big.setImageViewBitmap(R.id.ls_ghisa, g);
            else big.setViewVisibility(R.id.ls_ghisa, View.GONE);
        } else {
            big = new RemoteViews(c.getPackageName(), R.layout.ls_aperta);
            JSONObject x = o.optJSONArray("ex").optJSONObject(p[0]);
            JSONArray ss = x.optJSONArray("s");
            JSONObject s = ss.optJSONObject(p[1]);
            String name = x.optString("n"), val = what(o, x, s);
            // barra: le serie di questo esercizio (il riscaldamento non conta)
            boolean started = false;
            big.removeAllViews(R.id.ls_barra);
            for (int j = 0; j < ss.length(); j++) {
                JSONObject t = ss.optJSONObject(j);
                boolean ok = t.optInt("ok") == 1;
                started |= ok;
                if ("r".equals(t.optString("t"))) continue;
                RemoteViews sg = new RemoteViews(c.getPackageName(), R.layout.ls_segmento);
                sg.setInt(R.id.ls_seg, "setBackgroundResource", ok ? (record ? R.drawable.ls_seg_record : R.drawable.ls_seg_fatta)
                        : j == p[1] ? R.drawable.ls_seg_attuale : R.drawable.ls_seg_traccia);
                big.addView(R.id.ls_barra, sg);
            }
            big.setViewVisibility(R.id.ls_tasti_serie, resting ? View.GONE : View.VISIBLE);
            big.setViewVisibility(R.id.ls_tasti_recupero, resting ? View.VISIBLE : View.GONE);
            if (resting) {
                tit = record ? L.t("Nuovo record") : fx != null && fx.title != null ? fx.title : L.t("Recupero");
                if (record) titC = R.color.ls_oro;
                // se dopo tocca a un altro esercizio (o a una superserie) serve il nome, altrimenti il peso
                sub = L.t("Poi") + " " + (!started || x.optInt("pt", -1) >= 0 ? name : val);
                end = o.optLong("re", 0);
                // l'icona resta il logo anche nel recupero e dopo un record: lo dicono gia' colore e titolo
                col = record ? GOLD : GREEN;
                big.setTextViewText(R.id.ls_piu15, "+15 s");
                big.setOnClickPendingIntent(R.id.ls_piu15, act(c, A_P15, 4));
                big.setTextViewText(R.id.ls_salta_rec, L.t("Salta"));
                big.setContentDescription(R.id.ls_salta_rec, L.t("Salta recupero"));
                big.setOnClickPendingIntent(R.id.ls_salta_rec, act(c, A_SR, 5));
            } else {
                tit = name;
                sub = (go ? L.t("Tocca a te") + " · " : "") + setLabel(x, p[1]);
                num = val;
                if (go) { subC = R.color.ls_verde; col = GREEN; }
                big.setTextViewText(R.id.ls_fatta, L.t("Serie fatta"));
                big.setOnClickPendingIntent(R.id.ls_fatta, act(c, A_OK, 1));
                boolean kg = x.optString("kd", "").isEmpty() && !(x.optInt("bw") == 1 && s.optDouble("k", 0) <= 0);
                big.setViewVisibility(R.id.ls_meno, kg ? View.VISIBLE : View.GONE);
                big.setViewVisibility(R.id.ls_piu, kg ? View.VISIBLE : View.GONE);
                big.setViewVisibility(R.id.ls_salta, kg ? View.GONE : View.VISIBLE);
                if (kg) {
                    String u = o.optString("u", "kg"), st = num(o.optDouble("st", 2.5), o.optDouble("f", 1), "lb".equals(u));
                    big.setTextViewText(R.id.ls_meno, "−" + st);
                    big.setContentDescription(R.id.ls_meno, "−" + st + " " + u);
                    big.setOnClickPendingIntent(R.id.ls_meno, act(c, A_DN, 2));
                    big.setTextViewText(R.id.ls_piu, "+" + st);
                    big.setContentDescription(R.id.ls_piu, "+" + st + " " + u);
                    big.setOnClickPendingIntent(R.id.ls_piu, act(c, A_UP, 3));
                } else {
                    big.setTextViewText(R.id.ls_salta, L.t("Salta"));
                    big.setOnClickPendingIntent(R.id.ls_salta, act(c, A_SK, 6));
                }
            }
        }
        riga(c, small, tit, titC, sub, subC, num, end);
        riga(c, big, tit, titC, sub, subC, num, end);
        b.setSmallIcon(icon).setColor(col)
                .setContentTitle(tit).setContentText(num == null ? sub : sub + " · " + num)
                .setStyle(new NotificationCompat.DecoratedCustomViewStyle())
                .setCustomContentView(small).setCustomBigContentView(big);
    }

    // ---------- disegni per l'icona grande ----------

    private static android.graphics.Bitmap canvasBmp() {
        return android.graphics.Bitmap.createBitmap(192, 192, android.graphics.Bitmap.Config.ARGB_8888);
    }

    /** "spunta": cerchio verde con la spunta nera */
    static android.graphics.Bitmap checkBmp() {
        android.graphics.Bitmap bm = canvasBmp();
        android.graphics.Canvas cv = new android.graphics.Canvas(bm);
        android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        pt.setColor(GREEN);
        cv.drawCircle(96, 96, 88, pt);
        pt.setColor(0xFF050608);
        pt.setStyle(android.graphics.Paint.Style.STROKE);
        pt.setStrokeWidth(20);
        pt.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        pt.setStrokeJoin(android.graphics.Paint.Join.ROUND);
        android.graphics.Path ph = new android.graphics.Path();
        ph.moveTo(54, 100); ph.lineTo(84, 130); ph.lineTo(140, 68);
        cv.drawPath(ph, pt);
        return bm;
    }

    /** "record": coppa d'oro */
    static android.graphics.Bitmap trophyBmp() {
        android.graphics.Bitmap bm = canvasBmp();
        android.graphics.Canvas cv = new android.graphics.Canvas(bm);
        android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        pt.setColor(0xFF1B1D22);
        cv.drawCircle(96, 96, 92, pt);
        pt.setColor(GOLD);
        cv.drawRoundRect(new android.graphics.RectF(58, 40, 134, 66), 6, 6, pt);
        cv.drawArc(new android.graphics.RectF(58, 18, 134, 118), 0, 180, true, pt);
        pt.setStyle(android.graphics.Paint.Style.STROKE);
        pt.setStrokeWidth(10);
        cv.drawArc(new android.graphics.RectF(34, 48, 70, 92), 90, 180, false, pt);
        cv.drawArc(new android.graphics.RectF(122, 48, 158, 92), 270, 180, false, pt);
        pt.setStyle(android.graphics.Paint.Style.FILL);
        cv.drawRect(88, 112, 104, 138, pt);
        cv.drawRoundRect(new android.graphics.RectF(64, 136, 128, 156), 5, 5, pt);
        return bm;
    }

    /** "coriandoli": 4 fotogrammi, i pezzi verdi esplodono dal centro */
    static android.graphics.Bitmap confettiBmp(int f, boolean pr) {
        android.graphics.Bitmap bm = canvasBmp();
        android.graphics.Canvas cv = new android.graphics.Canvas(bm);
        android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        pt.setColor(0xFF1B1D22);
        cv.drawCircle(96, 96, 92, pt);
        int[] cols = pr ? new int[]{GOLD, 0xFFFFE48A, 0xFFC98A1E, 0xFFFFFFFF, GOLD, 0xFFFFE48A}
                : new int[]{GREEN, 0xFF2FBF6A, 0xFF9AF0B8, 0xFF1F9D55, 0xFFC9F7D9, 0xFFFFFFFF};
        java.util.Random r = new java.util.Random(7);
        float q = (f + 1) / 4f;
        for (int i = 0; i < 28; i++) {
            double an = i / 28.0 * Math.PI * 2 + r.nextDouble() * .4;
            float d = (float) ((22 + r.nextDouble() * 62) * q);
            float x = 96 + (float) Math.cos(an) * d, y = 96 + (float) Math.sin(an) * d + 10 * q * q;
            pt.setColor(cols[i % cols.length]);
            pt.setAlpha(f == 3 ? 150 : 255);
            cv.save();
            cv.rotate((float) (r.nextDouble() * 360 * q), x, y);
            float w = 6 + (i % 3) * 3;
            if (i % 3 == 0) cv.drawCircle(x, y, w / 2 + 1, pt);
            else cv.drawRect(x - w / 2, y - w, x + w / 2, y + w, pt);
            cv.restore();
        }
        return bm;
    }

    /** Dopo "Serie fatta": coriandoli → spunta (o coppa) → stato normale, in circa 2 s. */
    static void celebrate(Context c, BroadcastReceiver.PendingResult pr, int setN, boolean record, boolean lastOfEx) {
        final int my = ++seq;
        final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
        final JSONObject o0 = state(c);
        if (o0 == null) { if (pr != null) pr.finish(); return; }
        final int done3 = doneSets(o0) * 3;
        final String title = record ? L.t("Nuovo record") : setN < 0 ? L.t("Serie fatta") : String.format(L.t("Serie %d fatta"), setN);
        final String chip = record ? "PR" : L.t("✓ Fatta");
        final int col = record ? GOLD : GREEN;
        vibrate(c, record ? new long[]{0, 40, 60, 40, 60, 120} : lastOfEx ? new long[]{0, 40, 70, 60} : new long[]{0, 40});
        // 1.9.4: un solo fotogramma (gli aggiornamenti rapidi andavano a scatti sul Galaxy A57)
        h.post(() -> {
            JSONObject o = state(c);
            if (my != seq || o == null) return;
            Fx fx = new Fx();
            fx.title = title;
            fx.chip = chip;
            fx.color = col;
            fx.icon = record ? trophyBmp() : checkBmp();
            post(c, o, false, fx);
        });
        h.postDelayed(() -> {
            JSONObject o = state(c);
            if (my == seq && o != null) post(c, o, false);
            if (pr != null) pr.finish();
        }, 1800);
    }

    private static int doneSets(JSONObject o) {
        int d = 0;
        JSONArray ex = o.optJSONArray("ex");
        for (int i = 0; ex != null && i < ex.length(); i++) {
            JSONArray a = ex.optJSONObject(i).optJSONArray("s");
            for (int j = 0; a != null && j < a.length(); j++) {
                JSONObject t = a.optJSONObject(j);
                if (!"r".equals(t.optString("t")) && t.optInt("ok") == 1) d++;
            }
        }
        return d;
    }

    /** Fine recupero: chip verde "Via!" con vibrazione, poi torna la serie (1.9.4: niente più 3-2-1 a scatti). */
    static void countdown(Context c, BroadcastReceiver.PendingResult pr) {
        final int my = ++seq;
        final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
        JSONObject o = state(c);
        if (o == null || o.optLong("re", 0) <= 0) { if (pr != null) pr.finish(); return; }
        try {
            o.put("re", 0).put("go", key(o, cur(o)));
            save(c, o);
            queue(c, new JSONObject().put("a", "rest").put("end", 0));
        } catch (Exception ignored) { }
        Fx fx = new Fx();
        fx.chip = L.t("Via!");
        fx.color = GREEN;
        post(c, o, false, fx);
        vibrate(c, new long[]{0, 200, 100, 200});
        pull();
        h.postDelayed(() -> {
            JSONObject o2 = state(c);
            if (my == seq && o2 != null) post(c, o2, false);
            if (pr != null) pr.finish();
        }, 1500);
    }

    static void pull() {
        WebView w = web.get();
        if (w != null) w.post(() -> w.evaluateJavascript("window.lsPull&&lsPull()", null));
    }

    private static void vibrate(Context c, long[] pat) {
        try {
            Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) v.vibrate(VibrationEffect.createWaveform(pat, -1));
        } catch (Exception ignored) {
        }
    }

    // ---------- fine recupero ad app chiusa ----------

    private static PendingIntent endPi(Context c, int flag) {
        Intent i = new Intent(c, SerieLive.class).setAction(A_END);
        return PendingIntent.getBroadcast(c, 399, i, flag | PendingIntent.FLAG_IMMUTABLE);
    }

    static void scheduleAlarm(Context c, long at) {
        if (at <= System.currentTimeMillis()) return; // già negli ultimi 3 s: niente conto (evita giri a vuoto)
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            PendingIntent pi = endPi(c, PendingIntent.FLAG_UPDATE_CURRENT);
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        } catch (Exception ignored) {
        }
    }

    static void cancelAlarm(Context c) {
        try {
            PendingIntent pi = endPi(c, PendingIntent.FLAG_NO_CREATE);
            if (pi != null) {
                ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(pi);
                pi.cancel();
            }
        } catch (Exception ignored) {
        }
    }

    // ---------- tasti della notifica ----------

    @Override
    public void onReceive(Context c, Intent in) {
        String a = in.getAction();
        JSONObject o = state(c);
        if (o == null || a == null) {
            if (o == null) NotificationManagerCompat.from(c).cancel(NID);
            return;
        }
        L.load(c);
        try {
            long now = System.currentTimeMillis();
            int[] p = cur(o);
            JSONArray ex = o.getJSONArray("ex");
            boolean alert = false;
            int celN = -2;
            boolean celPr = false, celLast = false;
            if (A_END.equals(a)) {
                // 3 s alla fine del recupero: conto 3, 2, 1, Via! (poi la pagina ferma il suo timer)
                countdown(c, goAsync());
                return;
            }
            seq++; // un tasto ferma l'effetto in corso
            if (A_P15.equals(a)) {
                long re = Math.max(o.optLong("re", 0), now) + 15000;
                o.put("re", re);
                // la pagina ricorda il recupero dell'esercizio: qui vale subito anche per la serie dopo
                int rx = o.optInt("rx", -1);
                if (rx >= 0 && rx < ex.length()) {
                    JSONObject q = ex.getJSONObject(rx);
                    q.put("rs", Math.min(600, q.optInt("rs", o.optInt("rest", 90)) + 15));
                }
                if (o.has("pr")) o.put("pr", re);
                queue(c, new JSONObject().put("a", "rest").put("end", re).put("add", 1));
            } else if (A_SR.equals(a)) {
                o.put("re", 0);
                queue(c, new JSONObject().put("a", "rest").put("end", 0));
            } else if (p != null) {
                JSONObject x = ex.getJSONObject(p[0]);
                JSONArray ss = x.getJSONArray("s");
                JSONObject s = ss.getJSONObject(p[1]);
                int ei = x.optInt("ei");
                if (A_OK.equals(a)) {
                    boolean noK = !x.optString("kd", "").isEmpty() ? false : (s.isNull("k") || s.optString("k").isEmpty()) && x.optInt("bw") != 1;
                    if (s.optString("r", "").isEmpty() || noK) {
                        // mancano peso o ripetizioni: serve l'app
                        Intent i = new Intent(c, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        try { c.startActivity(i); } catch (Exception ignored) { }
                        return;
                    }
                    s.put("ok", 1);
                    // la serie dopo prende lo stesso peso se è vuota
                    for (int j = p[1] + 1; j < ss.length(); j++) {
                        JSONObject t = ss.getJSONObject(j);
                        if (t.optInt("ok") == 0 && t.optString("t").equals(s.optString("t"))) {
                            if (t.isNull("k") || t.optString("k").isEmpty()) t.put("k", s.opt("k"));
                            break;
                        }
                    }
                    // superserie: dal primo si passa subito al secondo, dopo il secondo recupero e si torna al primo
                    boolean warm = "r".equals(s.optString("t"));
                    int pt = warm ? -1 : x.optInt("pt", -1);
                    boolean toPt = pt >= 0 && pt < ex.length() && left(ex.getJSONObject(pt));
                    if (toPt) o.put("ce", pt);
                    int[] nx = cur(o);
                    if (nx != null) o.put("ce", nx[0]);
                    long re = 0;
                    if (nx != null && !(toPt && pt > p[0])) {
                        int rest = x.optInt("rs", o.optInt("rest", 90));
                        if ("r".equals(s.optString("t"))) rest = Math.min(rest, 60);
                        re = now + rest * 1000L;
                    }
                    o.put("re", re).put("rx", warm ? -1 : p[0]);
                    // effetti: numero della serie, record (peso più alto di sempre), ultima serie dell'esercizio
                    int n = 0;
                    for (int j = 0; j <= p[1]; j++) if (!"r".equals(ss.getJSONObject(j).optString("t"))) n++;
                    celN = warm ? -1 : n;
                    double kk = s.optDouble("k", 0), pk = x.optDouble("pk", 0);
                    if (!warm && x.optString("kd", "").isEmpty() && !Double.isNaN(kk) && !Double.isNaN(pk) && pk > 0 && kk > pk + 0.01) {
                        celPr = true;
                        x.put("pk", kk);
                    }
                    celLast = nx == null || (toPt ? !left(x) : nx[0] != p[0]);
                    o.remove("pr");
                    o.remove("go");
                    if (celPr && re > 0) o.put("pr", re);
                    o.put("le", p[0]).put("lj", p[1]);
                    queue(c, new JSONObject().put("a", "ok").put("ei", ei).put("j", s.optInt("j", p[1]))
                            .put("k", s.opt("k")).put("r", s.opt("r")).put("nx", nx == null ? -1 : ex.getJSONObject(nx[0]).optInt("ei")).put("end", re));
                } else if (A_DN.equals(a) || A_UP.equals(a)) {
                    double st = o.optDouble("st", 2.5) * (A_DN.equals(a) ? -1 : 1);
                    double old = s.optDouble("k", 0);
                    if (Double.isNaN(old)) old = 0;
                    double k = Math.max(0, Math.round((old + st) * 10000) / 10000.0);
                    // cambia questa serie e le seguenti con lo stesso peso
                    for (int j = p[1]; j < ss.length(); j++) {
                        JSONObject t = ss.getJSONObject(j);
                        if (t.optInt("ok") == 1 || !t.optString("t").equals(s.optString("t"))) continue;
                        if (j > p[1] && Math.abs(t.optDouble("k", -1) - old) > 0.001) continue;
                        t.put("k", k);
                        queue(c, new JSONObject().put("a", "k").put("ei", ei).put("j", t.optInt("j", j)).put("k", k));
                    }
                } else if (A_SK.equals(a)) {
                    s.put("sk", 1);
                    int[] nx = cur(o);
                    if (nx != null) {
                        o.put("ce", nx[0]);
                        queue(c, new JSONObject().put("a", "cur").put("nx", ex.getJSONObject(nx[0]).optInt("ei")));
                    }
                }
            }
            save(c, o);
            if (celN != -2) {
                pull();
                celebrate(c, goAsync(), celN, celPr, celLast);
                return;
            }
            post(c, o, alert);
            pull();
        } catch (Exception ignored) {
        }
    }
}
