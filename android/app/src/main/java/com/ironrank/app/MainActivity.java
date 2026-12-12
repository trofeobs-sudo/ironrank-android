package com.ironrank.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;

import androidx.activity.OnBackPressedCallback;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        // Il plugin aggiunge window.IRNative (memoria nativa, vibrazione, schermo acceso) prima che la pagina si carichi
        registerPlugin(IRNativePlugin.class);
        registerPlugin(IRHealthPlugin.class);
        markStart(getIntent());
        super.onCreate(savedInstanceState);

        NotifReceiver.channels(this);

        // Barre di stato e di navigazione scure con icone chiare
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(false);
        bars.setAppearanceLightNavigationBars(false);

        // Android 15+ disegna sotto le barre: teniamo la pagina dentro lo spazio libero (anche sopra la tastiera)
        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(sys.left, sys.top, sys.right, Math.max(sys.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);

        // Gesto Indietro: torna indietro nella cronologia della pagina (fogli, schermate, schede); alla radice esce
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                WebView wv = getBridge() != null ? getBridge().getWebView() : null;
                if (wv != null && wv.canGoBack()) {
                    wv.goBack();
                } else {
                    moveTaskToBack(true);
                }
            }
        });
    }

    /** Pulsante "Inizia allenamento" del widget: la pagina lo legge con IRNative.takeStart() */
    private void markStart(Intent i) {
        // 2.0.1: com.ironrank.app://auth#... (accesso con Google o link delle email): la pagina lo legge con IRNative.takeAuth()
        if (i != null && Intent.ACTION_VIEW.equals(i.getAction()) && i.getData() != null && "com.ironrank.app".equals(i.getData().getScheme())) {
            getSharedPreferences(IRWidget.PREFS, Context.MODE_PRIVATE).edit().putString("auth", i.getData().toString()).apply();
            i.setAction(Intent.ACTION_MAIN);
            i.setData(null);
        }
        if (i != null && IRWidget.ACTION_START.equals(i.getAction()))
            getSharedPreferences(IRWidget.PREFS, Context.MODE_PRIVATE).edit().putBoolean("start", true).apply();
        // 1.9.0: "Fine" / "Apri il riepilogo" dalla notifica dell'allenamento
        if (i != null && SerieLive.A_FINE.equals(i.getAction())) {
            try { SerieLive.queue(this, new org.json.JSONObject().put("a", "fin")); } catch (Exception ignored) { }
            i.setAction(Intent.ACTION_MAIN);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        boolean fin = intent != null && SerieLive.A_FINE.equals(intent.getAction());
        boolean au = intent != null && Intent.ACTION_VIEW.equals(intent.getAction()) && intent.getData() != null;
        markStart(intent);
        if (au && getBridge() != null) {
            WebView w = getBridge().getWebView();
            w.post(() -> w.evaluateJavascript("window.auPull&&auPull()", null));
        }
        if (fin && getBridge() != null) {
            WebView w = getBridge().getWebView();
            w.post(() -> w.evaluateJavascript("window.lsPull&&lsPull()", null));
        }
        if (intent != null && IRWidget.ACTION_START.equals(intent.getAction()) && getBridge() != null) {
            WebView wv = getBridge().getWebView();
            wv.post(() -> wv.evaluateJavascript("window.irFromWidget&&irFromWidget()", null));
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        IRWidget.updateAll(this);
    }
}
