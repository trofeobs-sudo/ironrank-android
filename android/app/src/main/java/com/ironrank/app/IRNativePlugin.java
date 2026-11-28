package com.ironrank.app;

import android.app.Activity;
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
        getBridge().getWebView().addJavascriptInterface(new Api(getActivity()), "IRNative");
    }

    public static class Api {
        private final Activity act;
        private final SharedPreferences prefs;

        Api(Activity act) {
            this.act = act;
            this.prefs = act.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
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
