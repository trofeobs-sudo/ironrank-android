package com.ironrank.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.webkit.WebView;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;

import androidx.core.content.FileProvider;

import com.getcapacitor.Plugin;
import com.getcapacitor.annotation.CapacitorPlugin;

import org.json.JSONArray;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/**
 * Espone window.IRNative alla pagina, in modo SINCRONO (come localStorage):
 * get/set/del sulla memoria dell'app (SharedPreferences "CapacitorStorage",
 * la stessa di Capacitor Preferences), che resta tra un aggiornamento e l'altro.
 */
@CapacitorPlugin(name = "IRNative")
public class IRNativePlugin extends Plugin {

    @Override
    public void load() {
        getBridge().getWebView().addJavascriptInterface(new Api(getActivity(), getBridge().getWebView()), "IRNative");
    }

    public static class Api {
        private final Activity act;
        private final WebView wv;
        private final SharedPreferences prefs;
        private final SharedPreferences priv;
        private volatile File updFile = null;

        Api(Activity act, WebView wv) {
            this.act = act;
            this.wv = wv;
            this.prefs = act.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
            this.priv = act.getSharedPreferences(IRWidget.PREFS, Context.MODE_PRIVATE);
        }

        private void js(final String code) {
            wv.post(() -> wv.evaluateJavascript(code, null));
        }

        // ---------- NOTIFICHE ----------

        @JavascriptInterface
        public String notifState() {
            boolean on = NotificationManagerCompat.from(act).areNotificationsEnabled();
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(act, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) on = false;
            return on ? "ok" : "no";
        }

        /** Chiede il permesso notifiche; se Android non mostra più la richiesta apre le impostazioni dell'app. */
        @JavascriptInterface
        public String askNotif() {
            if ("ok".equals(notifState())) return "ok";
            boolean asked = priv.getBoolean("notifAsked", false);
            if (Build.VERSION.SDK_INT >= 33 && (!asked || ActivityCompat.shouldShowRequestPermissionRationale(act, Manifest.permission.POST_NOTIFICATIONS))) {
                priv.edit().putBoolean("notifAsked", true).apply();
                act.runOnUiThread(() -> ActivityCompat.requestPermissions(act, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 77));
                return "chiesto";
            }
            act.runOnUiThread(() -> {
                Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                i.putExtra(Settings.EXTRA_APP_PACKAGE, act.getPackageName());
                act.startActivity(i);
            });
            return "impostazioni";
        }

        /** {id, at (ms), title, text, mood, ch: "recupero"|"promemoria"} */
        @JavascriptInterface
        public boolean schedule(String json) {
            try {
                JSONObject o = new JSONObject(json);
                int id = o.getInt("id");
                long at = o.getLong("at");
                String ch = o.optString("ch", "promemoria");
                Intent i = new Intent(act, NotifReceiver.class);
                i.putExtra("id", id);
                i.putExtra("title", o.optString("title"));
                i.putExtra("text", o.optString("text"));
                i.putExtra("mood", o.optString("mood", "felice"));
                i.putExtra("ch", ch);
                PendingIntent pi = PendingIntent.getBroadcast(act, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                AlarmManager am = (AlarmManager) act.getSystemService(Context.ALARM_SERVICE);
                boolean exact = "recupero".equals(ch) && (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms());
                if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public void cancel(int id) {
            try {
                Intent i = new Intent(act, NotifReceiver.class);
                PendingIntent pi = PendingIntent.getBroadcast(act, id, i, PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
                if (pi != null) {
                    ((AlarmManager) act.getSystemService(Context.ALARM_SERVICE)).cancel(pi);
                    pi.cancel();
                }
                NotificationManagerCompat.from(act).cancel(id);
            } catch (Exception ignored) {
            }
        }

        /** Immagine PNG di Ghisa per un umore (icona grande delle notifiche e widget). */
        @JavascriptInterface
        public void setGhisa(String mood, String b64) {
            try {
                if (!mood.matches("[a-z]{2,20}")) return;
                File dir = new File(act.getFilesDir(), "ghisa");
                dir.mkdirs();
                try (FileOutputStream o = new FileOutputStream(new File(dir, mood + ".png"))) {
                    o.write(Base64.decode(b64, Base64.DEFAULT));
                }
            } catch (Exception ignored) {
            }
        }

        // ---------- WIDGET ----------

        /** {cur, today, oggi, plan} */
        @JavascriptInterface
        public void widget(String json) {
            priv.edit().putString("widget", json).apply();
            IRWidget.updateAll(act);
        }

        /** true se l'app è stata aperta dal pulsante "Inizia" del widget (una volta sola). */
        @JavascriptInterface
        public boolean takeStart() {
            boolean s = priv.getBoolean("start", false);
            if (s) priv.edit().putBoolean("start", false).apply();
            return s;
        }

        // ---------- AGGIORNAMENTI ----------

        /** Scarica l'APK e apre l'installazione di Android. Avvisa la pagina con window.irUpd(stato, percentuale). */
        @JavascriptInterface
        public void startUpdate(final String url, final String name) {
            if (!url.startsWith("https://github.com/") && !url.startsWith("https://objects.githubusercontent.com/")) {
                js("window.irUpd&&irUpd('err',0)");
                return;
            }
            new Thread(() -> {
                try {
                    File dir = new File(act.getCacheDir(), "upd");
                    dir.mkdirs();
                    File[] old = dir.listFiles();
                    if (old != null) for (File f : old) f.delete();
                    File f = new File(dir, name.replaceAll("[^A-Za-z0-9._-]", "_"));
                    HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                    c.setInstanceFollowRedirects(true);
                    c.setConnectTimeout(20000);
                    c.setReadTimeout(30000);
                    int code = c.getResponseCode();
                    if (code / 100 != 2) throw new Exception("http " + code);
                    long tot = c.getContentLengthLong(), got = 0;
                    int last = -1;
                    try (InputStream in = c.getInputStream(); FileOutputStream o = new FileOutputStream(f)) {
                        byte[] b = new byte[65536];
                        int n;
                        while ((n = in.read(b)) > 0) {
                            o.write(b, 0, n);
                            got += n;
                            int pct = tot > 0 ? (int) (got * 100 / tot) : 0;
                            if (pct != last) {
                                last = pct;
                                js("window.irUpd&&irUpd('prog'," + pct + ")");
                            }
                        }
                    }
                    if (tot > 0 && got != tot) throw new Exception("incompleto");
                    updFile = f;
                    installUpdate();
                } catch (Exception e) {
                    js("window.irUpd&&irUpd('err',0)");
                }
            }).start();
        }

        @JavascriptInterface
        public void installUpdate() {
            final File f = updFile;
            if (f == null || !f.exists()) {
                js("window.irUpd&&irUpd('err',0)");
                return;
            }
            act.runOnUiThread(() -> {
                try {
                    if (!act.getPackageManager().canRequestPackageInstalls()) {
                        Intent s = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + act.getPackageName()));
                        act.startActivity(s);
                        js("window.irUpd&&irUpd('perm',100)");
                        return;
                    }
                    Uri uri = FileProvider.getUriForFile(act, act.getPackageName() + ".fileprovider", f);
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setDataAndType(uri, "application/vnd.android.package-archive");
                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                    act.startActivity(i);
                    js("window.irUpd&&irUpd('install',100)");
                } catch (Exception e) {
                    js("window.irUpd&&irUpd('err',0)");
                }
            });
        }

        @JavascriptInterface
        public String get(String key) {
            return prefs.getString(key, null);
        }

        @JavascriptInterface
        public boolean set(String key, String value) {
            prefs.edit().putString(key, value).apply();
            return true;
        }

        @JavascriptInterface
        public void del(String key) {
            prefs.edit().remove(key).apply();
        }

        @JavascriptInterface
        public String appVersion() {
            try {
                return act.getPackageManager().getPackageInfo(act.getPackageName(), 0).versionName;
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public void keepAwake(final boolean on) {
            act.runOnUiThread(() -> {
                if (on) act.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else act.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
        }

        @JavascriptInterface
        public void vibrate(String json) {
            try {
                JSONArray a = new JSONArray(json);
                if (a.length() == 0) return;
                Vibrator v;
                if (Build.VERSION.SDK_INT >= 31) {
                    VibratorManager vm = (VibratorManager) act.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                    v = vm.getDefaultVibrator();
                } else {
                    v = (Vibrator) act.getSystemService(Context.VIBRATOR_SERVICE);
                }
                if (v == null || !v.hasVibrator()) return;
                if (a.length() == 1) {
                    long ms = Math.max(1, a.getLong(0));
                    if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
                    else v.vibrate(ms);
                } else {
                    long[] t = new long[a.length() + 1];
                    t[0] = 0;
                    for (int i = 0; i < a.length(); i++) t[i + 1] = Math.max(0, a.getLong(i));
                    if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createWaveform(t, -1));
                    else v.vibrate(t, -1);
                }
            } catch (Exception ignored) {
            }
        }

        /** Condivide un PNG (base64 senza intestazione) con il foglio di condivisione di Android. */
        @JavascriptInterface
        public boolean shareImage(String b64, String name) {
            try {
                File dir = new File(act.getCacheDir(), "share");
                dir.mkdirs();
                File f = new File(dir, name);
                try (FileOutputStream o = new FileOutputStream(f)) {
                    o.write(Base64.decode(b64, Base64.DEFAULT));
                }
                final Uri uri = FileProvider.getUriForFile(act, act.getPackageName() + ".fileprovider", f);
                act.runOnUiThread(() -> {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("image/png");
                    i.putExtra(Intent.EXTRA_STREAM, uri);
                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    act.startActivity(Intent.createChooser(i, "Condividi"));
                });
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        /** Salva un PNG nella galleria (Immagini/IronRank). Android 10+. */
        @JavascriptInterface
        public boolean saveImage(String b64, String name) {
            if (Build.VERSION.SDK_INT < 29) return false;
            try {
                ContentResolver cr = act.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/IronRank");
                Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return false;
                try (OutputStream o = cr.openOutputStream(uri)) {
                    if (o == null) return false;
                    o.write(Base64.decode(b64, Base64.DEFAULT));
                }
                return true;
            } catch (Exception e) {
                return false;
            }
        }
    }
}
