package com.ironrank.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

import java.io.File;

/**
 * Disegna il widget come nel design (WidgetGhisa.dc.html): 14 stati con colore, umore di Ghisa,
 * fiamma + numero della streak e frase. Formato piccolo 170×170 o medio 360×170 (unità del design).
 */
final class WidgetArt {

    static final class St {
        final String bg, mood, msg, numC, msgC, flame, fade;
        final boolean risk;
        final int ms, mx, my;

        St(String bg, String mood, String msg, String numC, String msgC, String flame, String fade, boolean risk, int ms, int mx, int my) {
            this.bg = bg; this.mood = mood; this.msg = msg; this.numC = numC; this.msgC = msgC; this.flame = flame;
            this.fade = fade; this.risk = risk; this.ms = ms; this.mx = mx; this.my = my;
        }
    }

    private static St s(String bg, String mood, String msg, String fade, boolean risk) {
        return new St(bg, mood, msg, "#FFFFFF", "#FFFFFF", "#FFFFFF", fade, risk, 140, 15, 62);
    }

    private static St light(String bg, String mood, String msg, String numC, String msgC, String fade) {
        return new St(bg, mood, msg, numC, msgC, numC, fade, false, 140, 15, 62);
    }

    static St state(String k, int n) {
        switch (k) {
            case "inizio": return light("#B9E45A", "sorpreso", "Il primo rep è il più duro", "#2E4A0B", "#2E4A0B", "#E6B9E45A");
            case "palestra": return s("#8A57EC", "fiero", "I bicipiti non crescono sul divano", "#E68A57EC", false);
            case "musica": return s("#5867F2", "musica", "Playlist pronta. E tu?", "#E65867F2", false);
            case "sveglia": return s("#43277F", "assonnato", "Il ferro ti aspetta, dormiglione", "#E643277F", false);
            case "nonspezzarla": return s("#1E5FC0", "triste", "Non farmi saltare il leg day", "#E61E5FC0", true);
            case "sbirciata": return new St("#0E6A4D", "preoccupato", "Il divano ti sta vincendo…", "#FFFFFF", "#FFFFFF", "#FFFFFF", "#F20E6A4D", true, 210, -20, 8);
            case "braccia": return s("#D8561E", "serio", "Scuse? Io vedo solo pesi", "#E6D8561E", true);
            case "ultima": return new St("#2B070D", "ultimachance", "Ultima chiamata per il pump", "#FF4D5E", "#FF4D5E", "#FF4D5E", "#F22B070D", true, 230, -30, 10);
            case "panico": return s("#D53A78", "panico", "Poche ore! Muovi quel sedere!", "#E6D53A78", true);
            case "fatto": return light("#E6F7EB", "felice", "Pump fatto. Streak salva!", "#FF8A1F", "#1E6B3A", "#F2E6F7EB");
            case "ritmo": return light("#E2EDFF", "musica", "Un altro allenamento in tasca", "#FF8A1F", "#2446A8", "#F2E2EDFF");
            case "fuoco": return light("#FFEFD6", "infuocato", n + " di fila. Sei una bestia", "#FF7A00", "#9A4A00", "#F2FFEFD6");
            case "relax": return light("#F2E6FF", "occhiali", "Riposa: i muscoli crescono ora", "#FF8A1F", "#5B2A9A", "#F2F2E6FF");
            default: return s("#B44BD8", "felice", "Il pump non si fa da solo", "#E6B44BD8", false);
        }
    }

    /** Sceglie lo stato in base a streak, giorno e ora. */
    static String pick(int cur, boolean done, int left, boolean restDay, boolean ever, int hour, int dayOfYear) {
        if (!ever) return "inizio";
        if (done) return cur >= 30 ? "fuoco" : (dayOfYear % 2 == 0 ? "fatto" : "ritmo");
        if (cur > 0 && left <= 0) {
            if (hour >= 22) return "ultima";
            if (hour >= 20) return "panico";
            if (hour >= 17) return "braccia";
            return "nonspezzarla";
        }
        if (restDay && hour < 17) return "relax";
        if (cur > 0 && left == 1 && hour >= 20) return "sbirciata";
        if (hour < 10) return "sveglia";
        if (hour < 14) return "ora";
        if (hour < 18) return "palestra";
        if (hour < 22) return "musica";
        return "relax";
    }

    private static int c(String hex) {
        return Color.parseColor(hex);
    }

    /** medio = formato 360×170, altrimenti 170×170. scale = pixel per unità del design. */
    static Bitmap draw(Context ctx, String key, int num, boolean medio, float scale) {
        St st = state(key, num);
        int W = medio ? 360 : 170, H = 170;
        Bitmap bm = Bitmap.createBitmap(Math.round(W * scale), Math.round(H * scale), Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        cv.scale(scale, scale);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        // fondo arrotondato (raggio 34): tutto il resto viene ritagliato su questa forma
        RectF r = new RectF(0, 0, W, H);
        p.setColor(c(st.bg));
        cv.drawRoundRect(r, 34, 34, p);
        int layer = cv.saveLayer(r, null);
        p.setColor(Color.BLACK);
        cv.drawRoundRect(r, 34, 34, p);
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));

        // Ghisa
        int ms = st.ms, mx = st.mx, my = st.my;
        if (medio) {
            int big = Math.round(st.ms * 1.12f);
            mx = 360 - big - 6 + (st.mx - 15);
            my = st.my - 8;
            ms = big;
        }
        p.setColor(c(st.bg));
        cv.drawRect(r, p);
        Bitmap g = BitmapFactory.decodeFile(new File(new File(ctx.getFilesDir(), "ghisa"), st.mood + ".png").getPath());
        if (g == null) g = BitmapFactory.decodeFile(new File(new File(ctx.getFilesDir(), "ghisa"), "felice.png").getPath());
        if (g != null) cv.drawBitmap(g, null, new RectF(mx, my, mx + ms, my + ms * 236f / 200f), p);

        // sfumatura in alto sotto al testo (solo piccolo)
        if (!medio) {
            int fc = c(st.fade);
            p.setShader(new LinearGradient(0, 0, 0, 74, fc, fc & 0x00FFFFFF, Shader.TileMode.CLAMP));
            cv.drawRect(0, 0, W, 74, p);
            p.setShader(null);
        }
        p.setXfermode(null);
        cv.restoreToCount(layer);

        // testo: fiamma + numero, frase
        float tx = medio ? 22 : 0, ty = medio ? 28 : 14, tw = medio ? 190 : 170;
        float fs = medio ? 30 : 22, ns = medio ? 42 : 26, mz = medio ? 19 : 13;
        TextPaint tn = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tn.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        tn.setTextSize(ns);
        tn.setColor(c(st.numC));
        String ns_ = String.valueOf(num);
        float nw = tn.measureText(ns_), rowW = fs + 5 + nw;
        float rx = medio ? tx : (W - rowW) / 2f;
        float rowH = Math.max(fs, ns);
        drawFlame(cv, rx, ty + (rowH - fs) / 2f, fs, c(st.flame));
        if (st.risk) {
            Paint b = new Paint(Paint.ANTI_ALIAS_FLAG);
            float bx = rx - 6 + 7.5f, by = ty + (rowH - fs) / 2f + fs + 4 - 7.5f;
            b.setColor(c(st.bg));
            cv.drawCircle(bx, by, 9.5f, b);
            b.setColor(c("#FF3B4E"));
            cv.drawCircle(bx, by, 7.5f, b);
            TextPaint e = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            e.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
            e.setTextSize(11);
            e.setColor(Color.WHITE);
            e.setTextAlign(Paint.Align.CENTER);
            cv.drawText("!", bx, by + 4, e);
        }
        Paint.FontMetrics fm = tn.getFontMetrics();
        float base = ty + rowH / 2f - (fm.ascent + fm.descent) / 2f;
        cv.drawText(ns_, rx + fs + 5, base, tn);

        TextPaint tm = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tm.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        tm.setTextSize(mz);
        tm.setColor(c(st.msgC));
        StaticLayout sl = StaticLayout.Builder.obtain(st.msg, 0, st.msg.length(), tm, Math.round(medio ? tw : tw - 16))
                .setAlignment(medio ? Layout.Alignment.ALIGN_NORMAL : Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(0, 1.05f).setMaxLines(3).build();
        cv.save();
        cv.translate(medio ? tx : 8, ty + rowH + 4);
        sl.draw(cv);
        cv.restore();
        return bm;
    }

    private static void drawFlame(Canvas cv, float x, float y, float size, int color) {
        float k = size / 24f;
        Path f = new Path();
        f.moveTo(12, 2.5f);
        f.cubicTo(13, 6.5f, 17.5f, 8, 17.5f, 13);
        f.cubicTo(17.5f, 16.04f, 15.04f, 18.5f, 12, 18.5f);
        f.cubicTo(8.96f, 18.5f, 6.5f, 16.04f, 6.5f, 13);
        f.cubicTo(6.5f, 10.3f, 8.1f, 8.6f, 9.2f, 7.6f);
        f.cubicTo(9.2f, 9.7f, 10.2f, 10.8f, 11.3f, 10.8f);
        f.cubicTo(11.3f, 7.6f, 10.3f, 5, 12, 2.5f);
        f.close();
        cv.save();
        cv.translate(x, y);
        cv.scale(k, k);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        cv.drawPath(f, p);
        cv.restore();
    }
}
