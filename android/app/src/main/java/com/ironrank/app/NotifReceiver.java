package com.ironrank.app;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONObject;

import java.io.File;

/** Mostra una notifica programmata da IronRank (fine recupero, promemoria, streak a rischio). */
public class NotifReceiver extends BroadcastReceiver {

    static void channels(Context c) {
        L.load(c);
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null) return;
        NotificationChannel r = new NotificationChannel("recupero", L.t("Fine recupero"), NotificationManager.IMPORTANCE_HIGH);
        r.setDescription(L.t("Ti avvisa quando il recupero è finito, anche ad app chiusa"));
        r.enableVibration(true);
        r.setVibrationPattern(new long[]{0, 200, 100, 200});
        nm.createNotificationChannel(r);
        NotificationChannel p = new NotificationChannel("promemoria", L.t("Promemoria e streak"), NotificationManager.IMPORTANCE_DEFAULT);
        p.setDescription(L.t("Promemoria allenamento e streak a rischio, con Ghisa"));
        nm.createNotificationChannel(p);
    }

    // ---------- programmazione: i promemoria restano segnati, perché Android dimentica le sveglie quando il telefono si riavvia ----------

    private static final String KEY = "sveglie";

    private static synchronized JSONObject saved(Context c) {
        try {
            return new JSONObject(c.getSharedPreferences(IRWidget.PREFS, Context.MODE_PRIVATE).getString(KEY, "{}"));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static synchronized void keep(Context c, int id, JSONObject o) {
        try {
            JSONObject a = saved(c);
            if (o == null) {
                if (!a.has("" + id)) return;
                a.remove("" + id);
            } else a.put("" + id, o);
            c.getSharedPreferences(IRWidget.PREFS, Context.MODE_PRIVATE).edit().putString(KEY, a.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    static void forget(Context c, int id) {
        keep(c, id, null);
    }

    /** {id, at (ms), title, text, mood, ch: "recupero"|"promemoria"} */
    static boolean plan(Context c, String json) {
        try {
            JSONObject o = new JSONObject(json);
            int id = o.getInt("id");
            long at = o.getLong("at");
            String ch = o.optString("ch", "promemoria");
            Intent i = new Intent(c, NotifReceiver.class);
            i.putExtra("id", id);
            i.putExtra("title", o.optString("title"));
            i.putExtra("text", o.optString("text"));
            i.putExtra("mood", o.optString("mood", "felice"));
            i.putExtra("ch", ch);
            PendingIntent pi = PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            boolean exact = "recupero".equals(ch) && (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms());
            if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            if ("promemoria".equals(ch)) keep(c, id, o);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Dopo il riavvio del telefono o un aggiornamento dell'app: si rimettono i promemoria non ancora passati. */
    private static void replan(Context c) {
        JSONObject a = saved(c);
        long now = System.currentTimeMillis();
        java.util.List<String> ids = new java.util.ArrayList<>();
        for (java.util.Iterator<String> k = a.keys(); k.hasNext(); ) ids.add(k.next());
        for (String k : ids) {
            JSONObject o = a.optJSONObject(k);
            if (o != null && o.optLong("at", 0) > now) plan(c, o.toString());
            else try { forget(c, Integer.parseInt(k)); } catch (NumberFormatException ignored) { }
        }
    }

    @Override
    public void onReceive(Context c, Intent in) {
        String act = in.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(act) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(act)) {
            replan(c);
            return;
        }
        if (act != null) return;
        if (ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                && android.os.Build.VERSION.SDK_INT >= 33) return;
        channels(c);
        int id = in.getIntExtra("id", 9);
        forget(c, id);
        String ch = in.getStringExtra("ch");
        if (ch == null) ch = "promemoria";
        Intent open = new Intent(c, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 100 + id, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String text = in.getStringExtra("text");
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, ch)
                .setSmallIcon(R.drawable.ic_stat_ironrank)
                .setColor(0xFFF2C14E)
                .setContentTitle(in.getStringExtra("title"))
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setCategory("recupero".equals(ch) ? NotificationCompat.CATEGORY_ALARM : NotificationCompat.CATEGORY_REMINDER)
                .setPriority("recupero".equals(ch) ? NotificationCompat.PRIORITY_HIGH : NotificationCompat.PRIORITY_DEFAULT);
        // dalla 1.8.2 i PNG di Ghisa sono 1120×1024 (per i widget): per l'icona della notifica basta un quarto
        BitmapFactory.Options op = new BitmapFactory.Options();
        op.inSampleSize = 4;
        Bitmap bm = BitmapFactory.decodeFile(new File(new File(c.getFilesDir(), "ghisa"), in.getStringExtra("mood") + ".png").getPath(), op);
        if (bm != null) b.setLargeIcon(bm);
        try {
            NotificationManagerCompat.from(c).notify(id, b.build());
        } catch (SecurityException ignored) {
        }
    }
}
