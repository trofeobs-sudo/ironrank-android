package com.ironrank.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

/** Spiegazione mostrata da Health Connect quando chiede o elenca i permessi di IronRank. */
public class HealthPrivacyActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView t = new TextView(this);
        int p = (int) (24 * getResources().getDisplayMetrics().density);
        t.setPadding(p, p * 2, p, p);
        t.setTextColor(Color.WHITE);
        t.setTextSize(16);
        t.setLineSpacing(0, 1.3f);
        L.load(this);
        t.setText(L.t("Rankora e i tuoi dati di salute")
                + "\n\n" + L.t("Rankora legge da Health Connect (Samsung Health) solo i passi, i minuti di esercizio e le calorie attive di oggi e degli ultimi 7 giorni, per mostrarli nella riga attività e calcolare il Cuore.")
                + "\n\n" + L.t("I dati restano solo su questo telefono: Rankora non li invia a nessuno e non scrive nulla in Health Connect.")
                + "\n\n" + L.t("Puoi togliere il permesso quando vuoi da Health Connect → Autorizzazioni app → Rankora."));
        ScrollView s = new ScrollView(this);
        s.setBackgroundColor(Color.rgb(5, 6, 8));
        s.addView(t);
        setContentView(s);
    }
}
