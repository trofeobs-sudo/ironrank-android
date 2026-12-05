package com.ironrank.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Widget nuovi del design (1.2.0): WidgetExtra (contatore, domani, rank, record) e
 * WidgetSettimana ("La settimana di Ghisa", largo 360×170 e quadrato 170×170). Unità del design.
 */
final class WidgetX {

    private WidgetX() {
    }

    private static int c(String h) {
        return Color.parseColor(h);
    }

    private static int a(int col, float op) {
        return (Math.round(op * 255) << 24) | (col & 0x00FFFFFF);
    }

    private static TextPaint tp(float size, boolean black, int col) {
        TextPaint t = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        t.setTypeface(black ? Typeface.create("sans-serif-black", Typeface.NORMAL) : Typeface.create("sans-serif", Typeface.BOLD));
        t.setTextSize(size);
        t.setColor(col);
        return t;
    }

    /** testo su una riga che si rimpicciolisce (fino a min) o si taglia con … per stare in w */
    private static void fit(Canvas cv, String s, float x, float top, float w, TextPaint t, float min) {
        while (t.measureText(s) > w && t.getTextSize() > min) t.setTextSize(t.getTextSize() - 1);
        String e = TextUtils.ellipsize(s, t, w, TextUtils.TruncateAt.END).toString();
        Paint.FontMetrics fm = t.getFontMetrics();
        cv.drawText(e, x, top - fm.ascent * 0.92f, t);
    }

    private static float line(Canvas cv, String s, float x, float top, TextPaint t) {
        Paint.FontMetrics fm = t.getFontMetrics();
        cv.drawText(s, x, top - fm.ascent * 0.92f, t);
        return top + t.getTextSize() * 1.1f;
    }

    private static String spaced(String s) {
        return s.toUpperCase();
    }

    /** fondo arrotondato e livello di ritaglio: restituisce il livello da chiudere */
    private static int frame(Canvas cv, int W, String bg, Paint p) {
        RectF r = new RectF(0, 0, W, 170);
        p.setColor(c(bg));
        cv.drawRoundRect(r, 34, 34, p);
        int layer = cv.saveLayer(r, null);
        p.setColor(Color.BLACK);
        cv.drawRoundRect(r, 34, 34, p);
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        p.setColor(c(bg));
        cv.drawRect(r, p);
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
        return layer;
    }

    private static Bitmap bmp(int W, float scale) {
        return Bitmap.createBitmap(Math.round(W * scale), Math.round(170 * scale), Bitmap.Config.ARGB_8888);
    }

    // ---------------- WidgetExtra ----------------

    static Bitmap extra(Context ctx, String tipo, JSONObject o, int cur, float scale) {
        Bitmap bm = bmp(170, scale);
        Canvas cv = new Canvas(bm);
        cv.scale(scale, scale);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        String bg, mood;
        float ms, mx, my, mr = 0;
        switch (tipo) {
            case "domani": bg = "#2F5BFF"; mood = "sollevamento"; ms = 104; mx = 33; my = 84; break;
            case "rank": bg = "#2B1E4A"; mood = "occhiolino"; ms = 104; mx = 40; my = 84; break;
            case "record": bg = "#178A57"; mood = "trofeo"; ms = 118; mx = 46; my = 72; break;
            default: bg = "#FF7A1A"; mood = "fiero"; ms = 150; mx = 78; my = 40; mr = -14;
        }
        int layer = frame(cv, 170, bg, p);
        WidgetArt.drawGhisa(cv, WidgetArt.ghisa(ctx, mood), mx, my, ms, mr, p);
        p.setXfermode(null);
        cv.restoreToCount(layer);
        int W = Color.WHITE;

        if (tipo.equals("contatore")) {
            WidgetArt.drawFlame(cv, 16, 18, 26, W);
            TextPaint n = tp(String.valueOf(cur).length() > 2 ? 62 : 78, true, W);
            n.setLetterSpacing(-0.04f);
            float y = line(cv, String.valueOf(cur), 14, 44, n);
            TextPaint l = tp(14, true, W);
            y = line(cv, L.t("allenamenti"), 16, y - 2, l);
            line(cv, L.t("di fila"), 16, y - 1, l);
        } else if (tipo.equals("domani")) {
            JSONObject nx = o.optJSONObject("nx");
            TextPaint l = tp(12, true, a(W, 0.8f));
            l.setLetterSpacing(0.08f);
            if (nx == null) {
                line(cv, L.t("PROSSIMO"), 16, 16, l);
                fit(cv, L.t("Nessuna scheda"), 16, 32, 140, tp(22, true, W), 14);
                line(cv, L.t("Creala nell'app"), 16, 60, tp(12, false, a(W, 0.85f)));
            } else {
                line(cv, spaced(nx.optString("t", L.t("Domani tocca"))), 16, 16, l);
                fit(cv, nx.optString("n", ""), 16, 32, 140, tp(28, true, W), 15);
                int e = nx.optInt("e"), s = nx.optInt("s");
                line(cv, e + (L.en ? (e == 1 ? " exercise" : " exercises") : (e == 1 ? " esercizio" : " esercizi")) + (s > 0 ? " · " + s + (L.en ? " sets" : " serie") : ""), 16, 63, tp(12, false, a(W, 0.85f)));
            }
        } else if (tipo.equals("rank")) {
            JSONObject rk = o.optJSONObject("rk");
            Bitmap b = BitmapFactory.decodeFile(new File(new File(ctx.getFilesDir(), "ghisa"), "badge.png").getPath());
            if (b != null && rk != null) cv.drawBitmap(b, null, new RectF(12, 12, 76, 76), p);
            if (rk == null) {
                fit(cv, L.t("Senza rank"), 16, 18, 140, tp(18, true, W), 12);
                line(cv, L.t("Registra un allenamento"), 16, 42, tp(12, false, a(W, 0.85f)));
            } else {
                int col = c(rk.optString("c", "#F2C14E"));
                int pc = Math.max(0, Math.min(100, rk.optInt("p")));
                fit(cv, rk.optString("g"), 80, 18, 78, tp(18, true, W), 11);
                fit(cv, rk.optString("r") + (rk.optBoolean("max") ? "" : " · " + pc + "%"), 80, 40, 78, tp(13, true, col), 10);
                Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
                bp.setColor(a(W, 0.2f));
                cv.drawRoundRect(new RectF(80, 60, 158, 67), 4, 4, bp);
                bp.setColor(col);
                cv.drawRoundRect(new RectF(80, 60, 80 + 78 * pc / 100f, 67), 4, 4, bp);
            }
        } else {
            JSONObject pr = o.optJSONObject("pr");
            TextPaint l = tp(12, true, c("#FFE48A"));
            l.setLetterSpacing(0.08f);
            if (pr == null) {
                line(cv, L.t("RECORD"), 16, 14, l);
                line(cv, L.t("Ancora nessuno"), 16, 32, tp(20, true, W));
                line(cv, L.t("Batti un tuo massimale"), 16, 58, tp(12, false, a(W, 0.9f)));
            } else {
                boolean fresh = false;
                try {
                    fresh = !LocalDate.parse(pr.optString("d")).isBefore(LocalDate.now().minusDays(6));
                } catch (Exception ignored) {
                }
                line(cv, L.t(fresh ? "NUOVO RECORD" : "ULTIMO RECORD"), 16, 14, l);
                fit(cv, pr.optString("k"), 16, 30, 140, tp(32, true, W), 18);
                fit(cv, pr.optString("e"), 16, 68, 140, tp(12, false, a(W, 0.9f)), 10);
            }
        }
        return bm;
    }

    // ---------------- WidgetSettimana ----------------

    static Bitmap week(Context ctx, JSONObject o, boolean quadrato, float scale) {
        int goal = Math.max(1, Math.min(7, o.optInt("goal", 3)));
        Set<String> trained = new HashSet<>();
        JSONArray wd = o.optJSONArray("wd");
        if (wd != null) for (int i = 0; i < wd.length(); i++) trained.add(wd.optString(i));
        LocalDate today = LocalDate.now(), mon = today.with(DayOfWeek.MONDAY);
        char[] k = new char[7];
        int done = 0, remaining = 0;
        for (int i = 0; i < 7; i++) {
            LocalDate d = mon.plusDays(i);
            boolean t = trained.contains(d.toString());
            if (t) done++;
            if (d.isBefore(today)) k[i] = t ? 'd' : 'r';
            else if (d.equals(today)) { k[i] = t ? 'd' : 't'; if (!t) remaining++; }
            else { k[i] = 'f'; remaining++; }
        }
        int need = goal - done;
        String st = need <= 0 ? "perfetta" : need >= remaining ? "rischio" : "corso";
        if (st.equals("rischio")) for (int i = 0; i < 7; i++) if (k[i] == 'r') k[i] = 'm';
        String bg, mood, msg, shortT;
        if (st.equals("perfetta")) {
            bg = "#178A57"; mood = "trofeo"; msg = L.t("Settimana perfetta! Sei una macchina"); shortT = "perfetta";
        } else if (st.equals("rischio")) {
            bg = "#D8561E"; mood = "supplica";
            msg = L.en ? need + (need == 1 ? " workout and " : " workouts and ") + remaining + (remaining == 1 ? " day left. Go." : " days left. Go.")
                : "Mancano " + need + (need == 1 ? " allenamento e " : " allenamenti e ") + remaining + (remaining == 1 ? " giorno. Forza." : " giorni. Forza.");
            shortT = "a rischio";
        } else {
            bg = "#2F5BFF"; mood = "occhiolino";
            msg = L.en ? need + " more for a perfect week" : "Ancora " + need + " e la settimana è perfetta";
            shortT = need == 1 ? "quasi" : "in corso";
        }
        int W = quadrato ? 170 : 360;
        Bitmap bm = bmp(W, scale);
        Canvas cv = new Canvas(bm);
        cv.scale(scale, scale);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        int white = Color.WHITE;
        int layer = frame(cv, W, bg, p);
        Bitmap g = WidgetArt.ghisa(ctx, mood);
        if (!quadrato) WidgetArt.drawGhisa(cv, g, 226, 8, 146, 0, p);
        p.setXfermode(null);
        cv.restoreToCount(layer);

        if (quadrato) {
            // anello a 7 archi
            Paint ap = new Paint(Paint.ANTI_ALIAS_FLAG);
            ap.setStyle(Paint.Style.STROKE);
            ap.setStrokeWidth(11);
            ap.setStrokeCap(Paint.Cap.ROUND);
            RectF ring = new RectF(85 - 70, 77 - 70, 85 + 70, 77 + 70);
            float seg = 360f / 7, gap = 9;
            for (int i = 0; i < 7; i++) {
                ap.setColor(k[i] == 'd' ? white : k[i] == 't' ? c("#FFD84D") : k[i] == 'm' ? 0x40000000 : a(white, 0.25f));
                cv.drawArc(ring, -90 + i * seg + gap / 2, seg - gap, false, ap);
            }
            // Ghisa dentro il cerchio
            RectF circ = new RectF(30, 22, 140, 132);
            Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            cp.setColor(a(white, 0.14f));
            cv.drawOval(circ, cp);
            // ritaglio rotondo con bordo morbido (clipPath non ha antialiasing)
            int cl = cv.saveLayer(circ, null);
            WidgetArt.drawGhisa(cv, g, 29, 30, 112, 0, new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
            Paint mk = new Paint(Paint.ANTI_ALIAS_FLAG);
            mk.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
            cv.drawOval(circ, mk);
            cv.restoreToCount(cl);
            TextPaint t = tp(15, true, white);
            String s = done + "/" + goal + " · " + L.t(shortT);
            t.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = t.getFontMetrics();
            cv.drawText(s, 85, 160 - fm.descent, t);
            return bm;
        }

        // largo: numeri, frase, 7 giorni
        TextPaint big = tp(34, true, white), small = tp(20, true, a(white, 0.75f)), lab = tp(13, false, a(white, 0.85f));
        lab.setLetterSpacing(0.08f);
        Paint.FontMetrics fb = big.getFontMetrics();
        float base = 16 - fb.ascent * 0.92f;
        String dn = String.valueOf(done), gl = "/" + goal;
        cv.drawText(dn, 18, base, big);
        float x = 18 + big.measureText(dn);
        cv.drawText(gl, x, base, small);
        x += small.measureText(gl) + 8;
        cv.drawText(L.t("QUESTA SETTIMANA"), x, base, lab);
        TextPaint mt = tp(15, false, white);
        android.text.StaticLayout sl = android.text.StaticLayout.Builder.obtain(msg, 0, msg.length(), mt, 210)
                .setLineSpacing(0, 1.05f).setMaxLines(2).setEllipsize(TextUtils.TruncateAt.END).build();
        cv.save();
        cv.translate(18, base + 10);
        sl.draw(cv);
        cv.restore();
        String[] L = com.ironrank.app.L.en ? new String[]{"M", "T", "W", "T", "F", "S", "S"} : new String[]{"L", "M", "M", "G", "V", "S", "D"};
        float dy = 170 - 16 - 26 - 3 - 12;
        Paint dp = new Paint(Paint.ANTI_ALIAS_FLAG);
        TextPaint dl = tp(10, true, white);
        dl.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < 7; i++) {
            float cx = 18 + 13 + i * 31, cy = dy + 13;
            char kk = k[i];
            if (kk == 't') {
                dp.setStyle(Paint.Style.STROKE);
                dp.setStrokeWidth(2.5f);
                dp.setPathEffect(new android.graphics.DashPathEffect(new float[]{4, 3}, 0));
                dp.setColor(white);
                cv.drawCircle(cx, cy, 11.75f, dp);
                dp.setPathEffect(null);
                dp.setStyle(Paint.Style.FILL);
            } else {
                dp.setStyle(Paint.Style.FILL);
                dp.setColor(kk == 'd' ? white : a(white, 0.18f));
                cv.drawCircle(cx, cy, 13, dp);
            }
            if (kk == 'd') WidgetArt.drawFlame(cv, cx - 7.5f, cy - 7.5f, 15, c("#FF8A1F"));
            else if (kk == 'm') {
                Paint xp = new Paint(Paint.ANTI_ALIAS_FLAG);
                xp.setColor(a(white, 0.7f));
                xp.setStrokeWidth(1.5f);
                xp.setStrokeCap(Paint.Cap.ROUND);
                cv.drawLine(cx - 3.5f, cy - 3.5f, cx + 3.5f, cy + 3.5f, xp);
                cv.drawLine(cx + 3.5f, cy - 3.5f, cx - 3.5f, cy + 3.5f, xp);
            } else if (kk == 'r') {
                Paint mp = new Paint(Paint.ANTI_ALIAS_FLAG);
                mp.setColor(a(white, 0.75f));
                cv.drawCircle(cx, cy, 5, mp);
                mp.setColor(c(bg));
                cv.drawCircle(cx + 2.6f, cy - 2.2f, 4.2f, mp);
                mp.setColor(a(white, 0.18f));
                cv.drawCircle(cx + 2.6f, cy - 2.2f, 4.2f, mp);
            }
            dl.setColor(a(white, kk == 'f' ? 0.55f : 1f));
            cv.drawText(L[i], cx, cy + 13 + 3 + 9, dl);
        }
        return bm;
    }
}
