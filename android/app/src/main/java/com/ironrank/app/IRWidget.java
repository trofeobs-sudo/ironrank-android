package com.ironrank.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.io.File;
import java.util.Calendar;

/** Widget sulla Home: Ghisa con l'umore giusto, streak, allenamento di oggi, pulsante Inizia. */
public class IRWidget extends AppWidgetProvider {
    static final String PREFS = "IRNativePrivate";
    static final String ACTION_START = "com.ironrank.app.START";

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, views(c));
    }

    static void updateAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, IRWidget.class));
        for (int id : ids) m.updateAppWidget(id, views(c));
    }

    /** stesso criterio di ghisaMood() nella pagina */
    static String mood(int cur, boolean today) {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (cur >= 30) return "infuocato";
        if (today) return "felice";
        if (h >= 21) return "arrabbiato";
        if (h >= 18) return "preoccupato";
        return "felice";
    }

    static RemoteViews views(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_ironrank);
        int cur = 0;
        boolean today = false, plan = false;
        String oggi = "";
        try {
            JSONObject o = new JSONObject(c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("widget", "{}"));
            cur = o.optInt("cur", 0);
            today = o.optBoolean("today", false);
            plan = o.optBoolean("plan", false);
            oggi = o.optString("oggi", "");
        } catch (Exception ignored) {
        }
        v.setTextViewText(R.id.w_streak, cur + (cur == 1 ? " allenamento di fila" : " allenamenti di fila"));
        if (today) {
            v.setTextViewText(R.id.w_label, "Oggi");
            v.setTextViewText(R.id.w_day, "Fatto ✓");
            v.setTextViewText(R.id.w_btn, "Apri IronRank");
        } else if (plan) {
            v.setTextViewText(R.id.w_label, "Oggi tocca");
            v.setTextViewText(R.id.w_day, oggi);
            v.setTextViewText(R.id.w_btn, "Inizia allenamento");
        } else {
            v.setTextViewText(R.id.w_label, "Nessuna scheda");
            v.setTextViewText(R.id.w_day, "Crea la tua scheda");
            v.setTextViewText(R.id.w_btn, "Apri IronRank");
        }
        Bitmap bm = BitmapFactory.decodeFile(new File(new File(c.getFilesDir(), "ghisa"), mood(cur, today) + ".png").getPath());
        if (bm == null) bm = BitmapFactory.decodeFile(new File(new File(c.getFilesDir(), "ghisa"), "felice.png").getPath());
        if (bm != null) {
            v.setImageViewBitmap(R.id.w_ghisa, bm);
            v.setViewVisibility(R.id.w_ghisa, View.VISIBLE);
        } else v.setViewVisibility(R.id.w_ghisa, View.GONE);

        Intent open = new Intent(c, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        v.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(c, 201, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        Intent start = new Intent(c, MainActivity.class).setAction(plan && !today ? ACTION_START : Intent.ACTION_MAIN)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        v.setOnClickPendingIntent(R.id.w_btn, PendingIntent.getActivity(c, 202, start, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return v;
    }
}
