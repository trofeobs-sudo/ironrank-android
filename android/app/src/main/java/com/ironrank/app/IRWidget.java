package com.ironrank.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;

/**
 * Widget medio (4×2) della Home; IRWidgetSmall è quello quadrato (2×2). Dalla 1.2.0 anche i widget
 * speciali (IRWidgetStreak, IRWidgetNext, IRWidgetRank, IRWidgetRecord) e la settimana (IRWidgetWeek, IRWidgetWeekSmall):
 * ogni classe dice il suo tipo con kind().
 * Si ridisegna quando cambiano i dati (salvataggio, uscita dall'app), ogni 45 minuti (lo stato cambia),
 * a ogni cambio di fascia oraria e comunque ogni 30 minuti (updatePeriodMillis).
 */
public class IRWidget extends AppWidgetProvider {
    static final String PREFS = "IRNativePrivate";
    static final String ACTION_START = "com.ironrank.app.START";
    static final String ACTION_TICK = "com.ironrank.app.WIDGET_TICK";
    private static final int[] SOGLIE = {10, 14, 17, 18, 20, 22, 24};
    static final int GIRO = 45; // minuti tra un cambio di stato e l'altro

    boolean medio() {
        return true;
    }

    String kind() {
        return medio() ? "medio" : "grande";
    }

    private static final Class<?>[] TUTTI = {IRWidget.class, IRWidgetSmall.class, IRWidgetStreak.class, IRWidgetNext.class,
            IRWidgetRank.class, IRWidgetRecord.class, IRWidgetWeek.class, IRWidgetWeekSmall.class};
    private static final String[] TIPI = {"medio", "grande", "contatore", "domani", "rank", "record", "settimana", "settimanaq"};

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        updateAll(c);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) {
        updateAll(c);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        if (ACTION_TICK.equals(i.getAction())) updateAll(c);
        else super.onReceive(c, i);
    }

    static void updateAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int i = 0; i < TUTTI.length; i++) {
            try {
                int[] ids = m.getAppWidgetIds(new ComponentName(c, TUTTI[i]));
                if (ids.length == 0) continue;
                RemoteViews v = views(c, TIPI[i]);
                for (int id : ids) m.updateAppWidget(id, v);
            } catch (Exception ignored) {
            }
        }
        scheduleTick(c);
    }

    /** allarme (non esatto) al primo tra: prossimo blocco di 45 minuti, cambio di fascia oraria (10, 14, 17, 18, 20, 22), mezzanotte */
    private static void scheduleTick(Context c) {
        try {
            Calendar now = Calendar.getInstance(), t = (Calendar) now.clone();
            int h = now.get(Calendar.HOUR_OF_DAY), min = h * 60 + now.get(Calendar.MINUTE), next = 24;
            for (int s : SOGLIE) if (s > h) { next = s; break; }
            int nextMin = Math.min(next * 60, (min / GIRO + 1) * GIRO);
            t.set(Calendar.MINUTE, 0);
            t.set(Calendar.SECOND, 30);
            t.set(Calendar.MILLISECOND, 0);
            t.set(Calendar.HOUR_OF_DAY, 0);
            t.add(Calendar.MINUTE, nextMin);
            Intent i = new Intent(c, IRWidget.class).setAction(ACTION_TICK);
            PendingIntent pi = PendingIntent.getBroadcast(c, 301, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).setAndAllowWhileIdle(AlarmManager.RTC, t.getTimeInMillis(), pi);
        } catch (Exception ignored) {
        }
    }

    static RemoteViews views(Context c, boolean medio) {
        return views(c, medio ? "medio" : "grande");
    }

    static RemoteViews views(Context c, String tipo) {
        int cur = 0, left = 3;
        boolean done = false, plan = false, ever = false, restDay = false, pr = false, frz = false;
        JSONObject o = new JSONObject();
        try {
            o = new JSONObject(c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("widget", "{}"));
            L.en = "en".equals(o.optString("lg", "it"));
            cur = o.optInt("cur", 0);
            done = o.optBoolean("today", false);
            plan = o.optBoolean("plan", false);
            ever = o.optBoolean("ever", cur > 0);
            left = o.optInt("left", 3);
            // 2.0.2: giorno coperto da un congelamento (fzb = congelamenti da parte all'ultimo allenamento)
            frz = o.optBoolean("frz", false);
            int fzb = o.optInt("fzb", 0);
            String date = o.optString("date", ""), last = o.optString("last", "");
            LocalDate today = LocalDate.now();
            // dati scritti in un altro giorno: si fanno avanzare
            pr = o.optString("prOggi", "").equals(today.toString());
            if (!date.isEmpty()) {
                long passed = ChronoUnit.DAYS.between(LocalDate.parse(date), today);
                if (passed > 0) {
                    done = false;
                    // "domani tocca" scritto ieri dopo l'allenamento: oggi è "oggi tocca"
                    JSONObject nx = o.optJSONObject("nx");
                    if (nx != null && o.optBoolean("today", false)) nx.put("t", L.t("Oggi tocca"));
                    left -= (int) passed;
                    frz = left < 0 && -left <= fzb && cur > 0;
                    if (left < 0 && !frz) cur = 0;
                }
            }
            if (!last.isEmpty()) restDay = LocalDate.parse(last).equals(today.minusDays(1));
        } catch (Exception ignored) {
        }
        Calendar now = Calendar.getInstance();
        int slot = now.get(Calendar.DAY_OF_YEAR) * (1440 / GIRO) + (now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)) / GIRO;
        // 1.8.2: si disegna 1,5 volte più grande della densità (il widget sulla Home è spesso più largo di 170 dp
        // e prima veniva ingrandito, quindi sfocato); il launcher poi lo riduce e resta nitido.
        float density = Math.min(c.getResources().getDisplayMetrics().density * 1.5f, 4.5f);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_ironrank);
        android.graphics.Bitmap img;
        boolean start = false;
        switch (tipo) {
            case "contatore": case "domani": case "rank": case "record":
                img = WidgetX.extra(c, tipo, o, cur, density);
                start = tipo.equals("domani");
                break;
            case "settimana": case "settimanaq":
                img = WidgetX.week(c, o, tipo.equals("settimanaq"), density);
                break;
            default: {
                String key = frz && !done && cur > 0 ? "gelo" : WidgetArt.pick(cur, done, left, restDay, ever, now.get(Calendar.HOUR_OF_DAY), slot, pr);
                img = key.equals("gelo") ? WidgetArt.drawIce(c, cur, tipo.equals("medio"), density)
                        : WidgetArt.draw(c, key, cur, tipo.equals("medio") ? 1 : 2, density);
                start = true;
            }
        }
        v.setImageViewBitmap(R.id.w_img, img);
        v.setContentDescription(R.id.w_img, "Rankora: " + cur + (L.en ? " workouts in a row" : " allenamenti di fila"));
        Intent open = new Intent(c, MainActivity.class)
                .setAction(start && plan && !done ? ACTION_START : Intent.ACTION_MAIN)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        v.setOnClickPendingIntent(R.id.w_img, PendingIntent.getActivity(c, 200 + java.util.Arrays.asList(TIPI).indexOf(tipo) + (start && plan && !done ? 20 : 0), open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }
}
