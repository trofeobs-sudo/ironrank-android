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

import android.content.ContentUris;
import android.database.Cursor;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
        // 2.0.2: allenamento in corso e recupero in un file piccolo a parte: scriverli subito su disco
        // non riscrive più tutto lo storico (chiave "ir", centinaia di KB) a ogni tocco durante l'allenamento.
        private final SharedPreferences live;
        private volatile File updFile = null;

        Api(Activity act, WebView wv) {
            this.act = act;
            this.wv = wv;
            this.prefs = act.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
            this.priv = act.getSharedPreferences(IRWidget.PREFS, Context.MODE_PRIVATE);
            this.live = act.getSharedPreferences("IRLive", Context.MODE_PRIVATE);
            SerieLive.web = new java.lang.ref.WeakReference<>(wv);
        }

        // ---------- 1.9.0: SERIE DALLA SCHERMATA DI BLOCCO ----------

        /** Mostra/aggiorna la notifica dell'allenamento. false se ci sono azioni in coda da applicare prima. */
        @JavascriptInterface
        public boolean lsShow(String json) {
            if (SerieLive.pending(act)) return false;
            SerieLive.show(act.getApplicationContext(), json);
            return true;
        }

        @JavascriptInterface
        public String lsLive() {
            return SerieLive.live(act);
        }

        /** "sam" se è un Samsung con Android 16+ (Now Bar: serve l'opzione sviluppatore), "sam-dev" se le opzioni sviluppatore sono già attive */
        @JavascriptInterface
        public String lsSam() {
            if (!SerieLive.NOWBAR || Build.VERSION.SDK_INT < 36 || !SerieLive.samsung()) return "";
            return SerieLive.devOn(act) ? "sam-dev" : "sam";
        }

        @JavascriptInterface
        public void lsDevOpen() {
            act.runOnUiThread(() -> SerieLive.openDev(act));
        }

        @JavascriptInterface
        public void lsLiveOpen() {
            act.runOnUiThread(() -> SerieLive.openLive(act));
        }

        @JavascriptInterface
        public void lsHide() {
            SerieLive.hide(act.getApplicationContext());
        }

        /** Azioni fatte dalla notifica (JSON array), poi svuota la coda. */
        @JavascriptInterface
        public String lsTake() {
            return SerieLive.take(act);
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
            if (isLive(key)) {
                String v = live.getString(key, null);
                // versioni fino alla 2.0.1: il valore era ancora nella memoria grande
                return v != null ? v : prefs.getString(key, null);
            }
            return prefs.getString(key, null);
        }

        private static boolean isLive(String key) {
            return "ir_w".equals(key) || "ir_t".equals(key);
        }

        @JavascriptInterface
        public boolean set(String key, String value) {
            // 1.9.7: l'allenamento in corso (ir_w) e il recupero (ir_t) si scrivono subito su disco,
            // così sopravvivono anche se un aggiornamento dell'app chiude il processo.
            if (isLive(key)) {
                boolean ok = live.edit().putString(key, value).commit();
                if (ok && prefs.contains(key)) prefs.edit().remove(key).apply();
                return ok;
            }
            prefs.edit().putString(key, value).apply();
            return true;
        }

        @JavascriptInterface
        public void del(String key) {
            if (isLive(key)) {
                if (live.contains(key)) live.edit().remove(key).commit();
                if (prefs.contains(key)) prefs.edit().remove(key).apply();
                return;
            }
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

        /** 2.0.1: indirizzo di ritorno dall'accesso (una volta sola), vedi MainActivity. */
        @JavascriptInterface
        public String takeAuth() {
            String u = priv.getString("auth", "");
            if (!u.isEmpty()) priv.edit().remove("auth").apply();
            return u;
        }

        /** 2.0.1: apre nel browser la pagina di accesso di Supabase (solo quel server). */
        @JavascriptInterface
        public boolean openAuth(String url) {
            if (url == null || !url.startsWith("https://") || !url.contains(".supabase.co/auth/v1/")) return false;
            try {
                act.runOnUiThread(() -> {
                    Intent i = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    act.startActivity(i);
                });
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        /** 2.0.1: apre l'app della posta ("Apri l'email"). */
        @JavascriptInterface
        public boolean openMail() {
            try {
                act.runOnUiThread(() -> {
                    Intent i = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_EMAIL);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    try { act.startActivity(i); } catch (Exception e) {
                        Intent g = act.getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
                        if (g != null) act.startActivity(g);
                    }
                });
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        /** 1.9.8: condivide un testo (codice amico / invito). */
        @JavascriptInterface
        public boolean shareText(String text) {
            try {
                act.runOnUiThread(() -> {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("text/plain");
                    i.putExtra(Intent.EXTRA_TEXT, text);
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
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Rankora");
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

        // ---------- BACKUP (1.5.0) ----------
        // File JSON "ironrank-backup-AAAA-MM-GG-HHMMSS.json" nella cartella pubblica Download/IronRank,
        // visibile in "I miei file". Android 10+: MediaStore (nessun permesso). Android 8-9: file diretto con
        // WRITE_EXTERNAL_STORAGE (chiesto solo se ask=true). Dopo ogni scrittura restano gli ultimi `keep` file.

        private static final String BK_DIR = "IronRank";
        private static final String BK_PREFIX = "ironrank-backup-";

        private static boolean bkNameOk(String n) {
            return n != null && n.matches("ironrank-backup-[0-9-]{10,24}(-[am](-[0-9]{1,6})?)?( \\(\\d+\\))?\\.json");
        }

        private File legacyDir() {
            return new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), BK_DIR);
        }

        private boolean legacyPerm() {
            return ContextCompat.checkSelfPermission(act, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }

        @JavascriptInterface
        public String bkDir() {
            return Environment.DIRECTORY_DOWNLOADS + "/" + BK_DIR;
        }

        @JavascriptInterface
        public String bkWrite(String name, String data, int keep, boolean ask) {
            if (!bkNameOk(name) || data == null) return "err";
            byte[] b = data.getBytes(StandardCharsets.UTF_8);
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentResolver cr = act.getContentResolver();
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                    cv.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                    cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + BK_DIR);
                    cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                    Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    if (uri == null) return "err";
                    try (OutputStream o = cr.openOutputStream(uri)) {
                        if (o == null) throw new Exception("stream");
                        o.write(b);
                    } catch (Exception e) {
                        try { cr.delete(uri, null, null); } catch (Exception ignored) { }
                        return "err";
                    }
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    cr.update(uri, done, null, null);
                } else {
                    if (!legacyPerm()) {
                        if (ask) act.runOnUiThread(() -> ActivityCompat.requestPermissions(act,
                                new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 7302));
                        return "perm";
                    }
                    File dir = legacyDir();
                    if (!dir.isDirectory() && !dir.mkdirs()) return "err";
                    File f = new File(dir, name), tmp = new File(dir, name + ".tmp");
                    try (FileOutputStream o = new FileOutputStream(tmp)) {
                        o.write(b);
                    }
                    if (!tmp.renameTo(f)) { tmp.delete(); return "err"; }
                }
            } catch (Exception e) {
                return "err";
            }
            try { bkPrune(Math.max(1, keep)); } catch (Exception ignored) { }
            return "ok";
        }

        /** Elenco dei backup, dal più nuovo: [{id, n, t, sz}] */
        @JavascriptInterface
        public String bkList() {
            JSONArray a = new JSONArray();
            try {
                for (JSONObject o : bkItems()) a.put(o);
            } catch (Exception ignored) { }
            return a.toString();
        }

        private List<JSONObject> bkItems() throws Exception {
            List<JSONObject> out = new ArrayList<>();
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = act.getContentResolver();
                String[] proj = {MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME,
                        MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.DATE_MODIFIED};
                String sel = MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ? AND " + MediaStore.MediaColumns.DISPLAY_NAME + " LIKE ?";
                String[] args = {Environment.DIRECTORY_DOWNLOADS + "/" + BK_DIR + "/%", BK_PREFIX + "%"};
                try (Cursor c = cr.query(MediaStore.Downloads.EXTERNAL_CONTENT_URI, proj, sel, args,
                        MediaStore.MediaColumns.DISPLAY_NAME + " DESC")) {
                    while (c != null && c.moveToNext()) {
                        String n = c.getString(1);
                        if (!bkNameOk(n)) continue;
                        JSONObject o = new JSONObject();
                        o.put("id", "m:" + c.getLong(0));
                        o.put("n", n);
                        o.put("sz", c.getLong(2));
                        o.put("t", c.getLong(3) * 1000L);
                        out.add(o);
                    }
                }
            } else {
                if (!legacyPerm()) return out;
                File[] fs = legacyDir().listFiles();
                if (fs == null) return out;
                Arrays.sort(fs, (x, y) -> y.getName().compareTo(x.getName()));
                for (File f : fs) {
                    if (!f.isFile() || !bkNameOk(f.getName())) continue;
                    JSONObject o = new JSONObject();
                    o.put("id", "f:" + f.getName());
                    o.put("n", f.getName());
                    o.put("sz", f.length());
                    o.put("t", f.lastModified());
                    out.add(o);
                }
            }
            return out;
        }

        private void bkPrune(int keep) throws Exception {
            List<JSONObject> l = bkItems();
            for (int i = keep; i < l.size(); i++) {
                String id = l.get(i).getString("id");
                try {
                    if (id.startsWith("m:") && Build.VERSION.SDK_INT >= 29) {
                        act.getContentResolver().delete(ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                                Long.parseLong(id.substring(2))), null, null);
                    } else if (id.startsWith("f:")) {
                        new File(legacyDir(), id.substring(2)).delete();
                    }
                } catch (Exception ignored) { }
            }
        }

        /** Contenuto di un backup dell'elenco (null se non si legge). */
        @JavascriptInterface
        public String bkRead(String id) {
            if (id == null) return null;
            InputStream in = null;
            try {
                if (id.startsWith("m:") && Build.VERSION.SDK_INT >= 29) {
                    in = act.getContentResolver().openInputStream(ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                            Long.parseLong(id.substring(2))));
                } else if (id.startsWith("f:")) {
                    String n = id.substring(2);
                    if (!bkNameOk(n)) return null;
                    in = new FileInputStream(new File(legacyDir(), n));
                }
                if (in == null) return null;
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[65536];
                int k, tot = 0;
                while ((k = in.read(buf)) > 0) {
                    tot += k;
                    if (tot > 40_000_000) return null;
                    bo.write(buf, 0, k);
                }
                return new String(bo.toByteArray(), StandardCharsets.UTF_8);
            } catch (Exception e) {
                return null;
            } finally {
                try { if (in != null) in.close(); } catch (Exception ignored) { }
            }
        }
    }
}
