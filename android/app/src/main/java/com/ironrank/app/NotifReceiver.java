package com.ironrank.app;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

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

    @Override
    public void onReceive(Context c, Intent in) {
        if (ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                && android.os.Build.VERSION.SDK_INT >= 33) return;
        channels(c);
        int id = in.getIntExtra("id", 9);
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
