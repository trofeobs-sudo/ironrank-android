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
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.webkit.WebView;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * 1.9.0 — Serie dalla schermata di blocco (tavola SerieBloccoTavola, versione "reale" in bianco e nero).
 * Notifica fissa durante l'allenamento: esercizio, serie, peso × ripetizioni, recupero che scende da solo.
 * I tasti (al massimo 3) funzionano senza sbloccare: la notifica cambia subito qui, e le azioni
 * vanno in coda ("lsq"); la pagina le applica all'allenamento con IRNative.lsTake() (window.lsPull).
 * Stato "ls" (scritto dalla pagina con IRNative.lsShow): {day,t0,rest,re,u,f,ex:[{ei,n,kd,bw,s:[{k,r,ok,t}]}]}
 * Su Android 16 chiede la promozione a Live Update (Now Bar / chip in alto) con il modello di sistema.
 */
public class SerieLive extends BroadcastReceiver {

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
            JSONObject o = new JSONObject(json);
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

    private static String num(double k) {
        double r = Math.round(k * 10) / 10.0;
        String s = r == Math.floor(r) ? String.valueOf((long) r) : String.format(Locale.US, "%.1f", r);
        return L.en ? s : s.replace('.', ',');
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
        return num(k * f) + " " + u + " × " + r;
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

    /** "ok" | "no" (aggiornamenti live spenti per l'app) | "na" (Android prima della 16) */
    static String live(Context c) {
        if (Build.VERSION.SDK_INT < 36) return "na";
        try {
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            return nm.canPostPromotedNotifications() ? "ok" : "no";
        } catch (Throwable t) {
            return "na";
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

    static void post(Context c, JSONObject o, boolean alert) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        L.load(c);
        channel(c);
        long now = System.currentTimeMillis();
        long re = o.optLong("re", 0);
        boolean resting = re > now + 500;
        JSONArray ex = o.optJSONArray("ex");
        int[] p = cur(o);

        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CH)
                .setSmallIcon(R.drawable.ic_stat_ironrank)
                .setColor(0xFFFFFFFF)
                .setColorized(false)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setRequestPromotedOngoing(true)
                .setContentIntent(open(c, Intent.ACTION_MAIN, 0));

        String chip;
        if (p == null) {
            b.setStyle(new NotificationCompat.BigTextStyle().bigText(L.t("Tutte le serie sono fatte. Apri il riepilogo per salvarlo.")));
            // tutte le serie fatte
            b.setContentTitle(L.t("Allenamento finito"))
                    .setContentText(L.t("Tutte le serie sono fatte. Apri il riepilogo per salvarlo."))
                    .addAction(0, L.t("Apri il riepilogo"), open(c, A_FINE, 1));
            chip = "✓";
            cancelAlarm(c);
        } else {
            JSONObject x = ex.optJSONObject(p[0]);
            JSONObject s = x.optJSONArray("s").optJSONObject(p[1]);
            String name = x.optString("n");
            int tot = 0, done = 0, exTot = 0, exDone = 0;
            NotificationCompat.ProgressStyle ps = new NotificationCompat.ProgressStyle().setStyledByProgress(true);
            for (int i = 0; i < ex.length(); i++) {
                JSONArray a = ex.optJSONObject(i).optJSONArray("s");
                int n = 0;
                for (int j = 0; a != null && j < a.length(); j++) {
                    JSONObject t = a.optJSONObject(j);
                    if ("r".equals(t.optString("t"))) continue;
                    n++;
                    tot++;
                    if (t.optInt("ok") == 1) done++;
                    if (i == p[0]) { exTot++; if (t.optInt("ok") == 1) exDone++; }
                }
                if (n > 0) ps.addProgressSegment(new NotificationCompat.ProgressStyle.Segment(n).setColor(0xFFFFFFFF));
            }
            ps.setProgress(done);
            b.setStyle(ps);
            if (resting) {
                // il tempo che scende sta nel chip / Now Bar; nel pannello Samsung lo attacca al titolo: "Recupero · 1:21"
                b.setContentTitle(L.t("Recupero") + " ·\u00A0")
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
                    String st = num(o.optDouble("st", 2.5) * o.optDouble("f", 1));
                    b.addAction(0, "−" + st + " " + u, act(c, A_DN, 2)).addAction(0, "+" + st + " " + u, act(c, A_UP, 3));
                } else {
                    b.addAction(0, L.t("Salta"), act(c, A_SK, 6));
                }
                chip = (exDone + 1) + "/" + Math.max(1, exTot);
                cancelAlarm(c);
            }
        }
        // Android 16: Live Update (Now Bar / chip nella barra di stato) se il sistema lo consente
        if (chip != null) b.setShortCriticalText(chip);
        Bundle ex2 = new Bundle();
        ex2.putBoolean("android.requestPromotedOngoing", true);
        b.addExtras(ex2);
        android.app.Notification n = b.build();
        if (alert) {
            vibrate(c);
        }
        try {
            NotificationManagerCompat.from(c).notify(NID, n);
        } catch (SecurityException ignored) {
        }
    }

    private static void vibrate(Context c) {
        try {
            Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) v.vibrate(VibrationEffect.createWaveform(new long[]{0, 200, 100, 200}, -1));
        } catch (Exception ignored) {
        }
    }

    // ---------- fine recupero ad app chiusa ----------

    private static PendingIntent endPi(Context c, int flag) {
        Intent i = new Intent(c, SerieLive.class).setAction(A_END);
        return PendingIntent.getBroadcast(c, 399, i, flag | PendingIntent.FLAG_IMMUTABLE);
    }

    static void scheduleAlarm(Context c, long at) {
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
            if (A_END.equals(a)) {
                o.put("re", 0);
                alert = true;
                // il recupero è finito mentre l'app era chiusa: la pagina fermerà il suo timer
                queue(c, new JSONObject().put("a", "rest").put("end", 0));
            } else if (A_P15.equals(a)) {
                long re = Math.max(o.optLong("re", 0), now) + 15000;
                o.put("re", re);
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
                    int[] nx = cur(o);
                    if (nx != null) o.put("ce", nx[0]);
                    long re = 0;
                    if (nx != null) {
                        int rest = o.optInt("rest", 90);
                        if ("r".equals(s.optString("t"))) rest = Math.min(rest, 60);
                        re = now + rest * 1000L;
                    }
                    o.put("re", re);
                    queue(c, new JSONObject().put("a", "ok").put("ei", ei).put("j", s.optInt("j", p[1]))
                            .put("k", s.opt("k")).put("r", s.opt("r")).put("nx", nx == null ? -1 : ex.getJSONObject(nx[0]).optInt("ei")).put("end", re));
                } else if (A_DN.equals(a) || A_UP.equals(a)) {
                    double st = o.optDouble("st", 2.5) * (A_DN.equals(a) ? -1 : 1);
                    double old = s.optDouble("k", 0);
                    if (Double.isNaN(old)) old = 0;
                    double k = Math.max(0, Math.round((old + st) * 1000) / 1000.0);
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
            post(c, o, alert);
            WebView w = web.get();
            if (w != null) w.post(() -> w.evaluateJavascript("window.lsPull&&lsPull()", null));
        } catch (Exception ignored) {
        }
    }
}
