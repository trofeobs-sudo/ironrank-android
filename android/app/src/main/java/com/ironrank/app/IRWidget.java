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
 * Widget medio (4×2) della Home; IRWidgetSmall è quello quadrato (2×2).
 * Si ridisegna quando cambiano i dati (salvataggio, uscita dall'app), a ogni cambio di fascia oraria
 * (allarme al prossimo orario utile) e comunque ogni 30 minuti.
 */
public class IRWidget extends AppWidgetProvider {
    static final String PREFS = "IRNativePrivate";
    static final String ACTION_START = "com.ironrank.app.START";
    static final String ACTION_TICK = "com.ironrank.app.WIDGET_TICK";
    private static final int[] SOGLIE = {10, 14, 17, 18, 20, 22, 24};

    boolean medio() {
        return true;
    }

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
        for (int id : m.getAppWidgetIds(new ComponentName(c, IRWidget.class))) m.updateAppWidget(id, views(c, true));
        for (int id : m.getAppWidgetIds(new ComponentName(c, IRWidgetSmall.class))) m.updateAppWidget(id, views(c, false));
        scheduleTick(c);
    }

    /** allarme (non esatto) al prossimo cambio di fascia oraria: 10, 14, 17, 18, 20, 22, mezzanotte */
    private static void scheduleTick(Context c) {
        try {
            Calendar now = Calendar.getInstance(), t = (Calendar) now.clone();
            int h = now.get(Calendar.HOUR_OF_DAY), next = 24;
            for (int s : SOGLIE) if (s > h) { next = s; break; }
            t.set(Calendar.MINUTE, 0);
            t.set(Calendar.SECOND, 30);
            t.set(Calendar.MILLISECOND, 0);
            t.set(Calendar.HOUR_OF_DAY, 0);
            t.add(Calendar.HOUR_OF_DAY, next);
            Intent i = new Intent(c, IRWidget.class).setAction(ACTION_TICK);
            PendingIntent pi = PendingIntent.getBroadcast(c, 301, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).setAndAllowWhileIdle(AlarmManager.RTC, t.getTimeInMillis(), pi);
        } catch (Exception ignored) {
        }
    }

    static RemoteViews views(Context c, boolean medio) {
        int cur = 0, left = 3;
        boolean done = false, plan = false, ever = false, restDay = false;
        try {
            JSONObject o = new JSONObject(c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("widget", "{}"));
            cur = o.optInt("cur", 0);
            done = o.optBoolean("today", false);
            plan = o.optBoolean("plan", false);
            ever = o.optBoolean("ever", cur > 0);
            left = o.optInt("left", 3);
            String date = o.optString("date", ""), last = o.optString("last", "");
            LocalDate today = LocalDate.now();
            // dati scritti in un altro giorno: si fanno avanzare
            if (!date.isEmpty()) {
                long passed = ChronoUnit.DAYS.between(LocalDate.parse(date), today);
                if (passed > 0) {
                    done = false;
                    left -= (int) passed;
                    if (left < 0) cur = 0;
                }
            }
            if (!last.isEmpty()) restDay = LocalDate.parse(last).equals(today.minusDays(1));
        } catch (Exception ignored) {
        }
        Calendar now = Calendar.getInstance();
        String key = WidgetArt.pick(cur, done, left, restDay, ever, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.DAY_OF_YEAR));
        float density = c.getResources().getDisplayMetrics().density;
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_ironrank);
        v.setImageViewBitmap(R.id.w_img, WidgetArt.draw(c, key, cur, medio, Math.min(density, 3f)));
        v.setContentDescription(R.id.w_img, "IronRank: " + cur + " allenamenti di fila");
        Intent open = new Intent(c, MainActivity.class)
                .setAction(plan && !done ? ACTION_START : Intent.ACTION_MAIN)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        v.setOnClickPendingIntent(R.id.w_img, PendingIntent.getActivity(c, medio ? 201 : 202, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }
}
