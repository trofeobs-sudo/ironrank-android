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
        t.setText(L.en ? "IronRank and your health data\n\n"
                + "IronRank reads from Health Connect (Samsung Health) only steps, exercise minutes and active calories "
                + "for today and the last 7 days, to show them in the activity row and calculate the Heart.\n\n"
                + "The data stays only on this phone: IronRank does not send it to anyone and writes nothing to Health Connect.\n\n"
                + "You can revoke the permission at any time in Health Connect → App permissions → IronRank." : "IronRank e i tuoi dati di salute\n\n"
                + "IronRank legge da Health Connect (Samsung Health) solo i passi, i minuti di esercizio e le calorie attive "
                + "di oggi e degli ultimi 7 giorni, per mostrarli nella riga attività e calcolare il Cuore.\n\n"
                + "I dati restano solo su questo telefono: IronRank non li invia a nessuno e non scrive nulla in Health Connect.\n\n"
                + "Puoi togliere il permesso quando vuoi da Health Connect → Autorizzazioni app → IronRank.");
        ScrollView s = new ScrollView(this);
        s.setBackgroundColor(Color.rgb(5, 6, 8));
        s.addView(t);
        setContentView(s);
    }
}
