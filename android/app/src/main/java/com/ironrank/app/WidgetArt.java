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
            case "inizio": return light("#B9E45A", "sorpreso", L.t("Il primo rep è il più duro"), "#2E4A0B", "#2E4A0B", "#E6B9E45A");
            case "palestra": return s("#8A57EC", "fiero", L.t("I bicipiti non crescono sul divano"), "#E68A57EC", false);
            case "musica": return s("#5867F2", "musica", L.t("Playlist pronta. E tu?"), "#E65867F2", false);
            case "sveglia": return s("#43277F", "assonnato", L.t("Il ferro ti aspetta, dormiglione"), "#E643277F", false);
            case "nonspezzarla": return s("#1E5FC0", "triste", L.t("Non farmi saltare il leg day"), "#E61E5FC0", true);
            case "sbirciata": return new St("#0E6A4D", "preoccupato", L.t("Il divano ti sta vincendo…"), "#FFFFFF", "#FFFFFF", "#FFFFFF", "#F20E6A4D", true, 210, -20, 8);
            case "braccia": return s("#D8561E", "serio", L.t("Scuse? Io vedo solo pesi"), "#E6D8561E", true);
            case "ultima": return new St("#2B070D", "ultimachance", L.t("Ultima chiamata per il pump"), "#FF4D5E", "#FF4D5E", "#FF4D5E", "#F22B070D", true, 230, -30, 10);
            case "panico": return s("#D53A78", "panico", L.t("Poche ore! Muovi quel sedere!"), "#E6D53A78", true);
            case "fatto": return light("#E6F7EB", "felice", L.t("Pump fatto. Streak salva!"), "#FF8A1F", "#1E6B3A", "#F2E6F7EB");
            case "ritmo": return light("#E2EDFF", "musica", L.t("Un altro allenamento in tasca"), "#FF8A1F", "#2446A8", "#F2E2EDFF");
            case "fuoco": return light("#FFEFD6", "infuocato", n + (L.en ? " in a row. Absolute beast" : " di fila. Sei una bestia"), "#FF7A00", "#9A4A00", "#F2FFEFD6");
            case "massimale": return s("#FF6A2C", "sollevamento", L.t("Oggi si spinge pesante"), "#EBFF6A2C", false);
            case "coppa": return s("#178A57", "trofeo", L.t("Nuovo PR. Chi ti ferma?"), "#EB178A57", false);
            case "fradicio": return s("#1F9BE0", "sudato", L.t("Sudore fatto. Streak salva"), "#EB1F9BE0", false);
            case "occhiolino": return s("#6D35E8", "occhiolino", L.t("Alle 18 in palestra, eh?"), "#EB6D35E8", false);
            case "supplica": return s("#E0457B", "supplica", L.t("Ti prego, solo 20 minuti"), "#EBE0457B", true);
            case "urlo": return s("#D7261E", "urlo", L.t("MUOVITI! La streak brucia!"), "#EBD7261E", true);
            case "relax": return light("#F2E6FF", "occhiali", L.t("Riposa: i muscoli crescono ora"), "#FF8A1F", "#5B2A9A", "#F2F2E6FF");
            default: return s("#B44BD8", "felice", L.t("Il pump non si fa da solo"), "#E6B44BD8", false);
        }
    }

    /**
     * Sceglie lo stato in base a streak, giorno e ora. Dalla 1.2.0 ogni situazione ha più stati adatti
     * che si alternano ogni 45 minuti (slot = blocco di 45 minuti, contato dall'inizio dell'anno).
     */
    static String pick(int cur, boolean done, int left, boolean restDay, boolean ever, int hour, int slot, boolean pr) {
        return rot(pool(cur, done, left, restDay, ever, hour, pr), slot);
    }

    private static String rot(String[] a, int slot) {
        return a[Math.floorMod(slot, a.length)];
    }

    static String[] pool(int cur, boolean done, int left, boolean restDay, boolean ever, int hour, boolean pr) {
        if (!ever) return new String[]{"inizio"};
        if (done) {
            if (pr) return cur >= 30 ? new String[]{"coppa", "fuoco", "fradicio"} : new String[]{"coppa", "fatto", "fradicio", "ritmo"};
            return cur >= 30 ? new String[]{"fuoco", "fradicio", "fuoco", "ritmo"} : new String[]{"fatto", "fradicio", "ritmo"};
        }
        if (cur > 0 && left <= 0) {
            if (hour >= 22) return new String[]{"ultima", "urlo"};
            if (hour >= 20) return new String[]{"panico", "urlo", "supplica"};
            if (hour >= 17) return new String[]{"braccia", "supplica", "massimale"};
            return new String[]{"nonspezzarla", "supplica"};
        }
        if (restDay && hour < 17) return new String[]{"relax"};
        if (cur > 0 && left == 1 && hour >= 20) return new String[]{"sbirciata", "braccia"};
        if (hour < 10) return new String[]{"sveglia"};
        if (hour < 14) return new String[]{"ora", "occhiolino", "massimale"};
        if (hour < 18) return new String[]{"palestra", "massimale", "occhiolino"};
        if (hour < 22) return new String[]{"musica", "massimale", "palestra"};
        return new String[]{"relax"};
    }

    /** Ghisa da file (PNG salvati dalla pagina, con margine: viewBox -40 -10 280 256). */
    static Bitmap ghisa(Context ctx, String mood) {
        File d = new File(ctx.getFilesDir(), "ghisa");
        Bitmap g = BitmapFactory.decodeFile(new File(d, mood + ".png").getPath());
        if (g == null) g = BitmapFactory.decodeFile(new File(d, "felice.png").getPath());
        return g;
    }

    /** Disegna Ghisa come nel design: (mx, my) = angolo in alto a sinistra del suo riquadro 200×236, ms = larghezza. */
    static void drawGhisa(Canvas cv, Bitmap g, float mx, float my, float ms, float rot, Paint p) {
        if (g == null) return;
        float k = ms / 200f;
        boolean pad = Math.abs(g.getWidth() / (float) g.getHeight() - 280f / 256f) < 0.03f;
        cv.save();
        if (rot != 0) cv.rotate(rot, mx + ms / 2f, my + ms * 236f / 400f);
        if (pad) cv.drawBitmap(g, null, new RectF(mx - 40 * k, my - 10 * k, mx + 240 * k, my + 246 * k), p);
        else cv.drawBitmap(g, null, new RectF(mx, my, mx + ms, my + ms * 236f / 200f), p);
        cv.restore();
    }

    static int c(String hex) {
        return Color.parseColor(hex);
    }

    /** medio = formato 360×170, altrimenti 170×170. scale = pixel per unità del design. */
    static Bitmap draw(Context ctx, String key, int num, boolean medio, float scale) {
        return draw(ctx, key, num, medio ? 1 : 2, scale);
    }

    /** formato: 0 = piccolo, 1 = medio (360×170), 2 = grande (170×170 con Ghisa più grande, design WidgetSet2) */
    static Bitmap draw(Context ctx, String key, int num, int formato, float scale) {
        boolean medio = formato == 1, grande = formato == 2;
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

        // Ghisa (1.8.2): sempre intera dal manico alla faccia, si taglia solo la base del corpo.
        // Nel riquadro di Ghisa (200×236) il manico parte a y = 28: qui si fissa dove deve cadere la sua cima.
        int ms = st.ms;
        float mx = st.mx, my = st.my;
        if (medio) {
            ms = 160;
            mx = 360 - ms - 12;
            my = 12 - 28f * ms / 200f;
        } else if (grande) {
            ms = 112;
            mx = (170 - ms) / 2f;
            my = 72 - 28f * ms / 200f;
        }
        p.setColor(c(st.bg));
        cv.drawRect(r, p);
        drawGhisa(cv, ghisa(ctx, st.mood), mx, my, ms, 0, p);

        // sfumatura in alto sotto al testo (solo piccolo: nel grande Ghisa sta sotto al testo)
        if (!medio && !grande) {
            int fc = c(st.fade);
            p.setShader(new LinearGradient(0, 0, 0, 74, fc, fc & 0x00FFFFFF, Shader.TileMode.CLAMP));
            cv.drawRect(0, 0, W, 74, p);
            p.setShader(null);
        }
        p.setXfermode(null);
        cv.restoreToCount(layer);

        // testo: fiamma + numero, frase
        float tx = medio ? 22 : 0, ty = medio ? 28 : (grande ? 9 : 14), tw = medio ? 158 : 170;
        float fs = medio ? 30 : (grande ? 20 : 22), ns = medio ? 42 : (grande ? 24 : 26), mz = medio ? 19 : (grande ? 12 : 13);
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
                .setLineSpacing(0, 1.05f).setMaxLines(grande ? 2 : 3).setEllipsize(android.text.TextUtils.TruncateAt.END).build();
        cv.save();
        cv.translate(medio ? tx : 8, ty + rowH + 4);
        sl.draw(cv);
        cv.restore();
        return bm;
    }

    /**
     * 2.0.2 — widget "congelato" (design "Congelamento della streak", Widget 1): giorno coperto da un congelamento.
     * Fondo azzurro ghiaccio con neve in alto, ghiaccioli e fiocchi, Ghisa dentro il cubo di ghiaccio (ghiaccio.png), "Brrr…".
     * medio = 360×170, altrimenti 170×170 (come il formato grande).
     */
    static Bitmap drawIce(Context ctx, int num, boolean medio, float scale) {
        int W = medio ? 360 : 170, H = 170;
        Bitmap bm = Bitmap.createBitmap(Math.round(W * scale), Math.round(H * scale), Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        cv.scale(scale, scale);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        RectF r = new RectF(0, 0, W, H);
        p.setColor(c("#BFEAFF"));
        cv.drawRoundRect(r, 34, 34, p);
        int layer = cv.saveLayer(r, null);
        p.setColor(Color.BLACK);
        cv.drawRoundRect(r, 34, 34, p);
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        // fondo a 165° (come il CSS: linea che va dall'alto a sinistra verso il basso)
        double a = Math.toRadians(165);
        float dx = (float) Math.sin(a), dy = (float) -Math.cos(a), half = (Math.abs(W * dx) + Math.abs(H * dy)) / 2f;
        p.setShader(new LinearGradient(W / 2f - dx * half, H / 2f - dy * half, W / 2f + dx * half, H / 2f + dy * half,
                new int[]{c("#E9F8FF"), c("#BFEAFF"), c("#86D6FF")}, new float[]{0, .5f, 1}, Shader.TileMode.CLAMP));
        cv.drawRect(r, p);
        p.setShader(null);
        // Ghisa nel cubo
        float gz = medio ? 160 : 112, gl = medio ? W - gz - 14 : (W - gz) / 2f, gt = (medio ? 14 : 72) - 28f * gz / 200f + (medio ? 6 : 4);
        File f = new File(new File(ctx.getFilesDir(), "ghisa"), "ghiaccio.png");
        Bitmap g = BitmapFactory.decodeFile(f.getPath());
        if (g == null) g = ghisa(ctx, "sorpreso");
        drawGhisa(cv, g, gl, gt, gz, 0, p);
        if (!medio) {
            int fc = c("#F2E9F8FF");
            p.setShader(new LinearGradient(0, 36, 0, 80, fc, fc & 0x00FFFFFF, Shader.TileMode.CLAMP));
            cv.drawRect(0, 0, W, 80, p);
            p.setShader(null);
            p.setColor(fc);
            cv.drawRect(0, 0, W, 36, p);
        }
        // ghiaccioli
        p.setColor(c("#A8E3FF"));
        float[][] ic = medio ? new float[][]{{30, 22}, {52, 12}, {118, 26}, {140, 14}, {196, 18}} : new float[][]{{18, 18}, {34, 10}, {146, 20}, {158, 11}};
        for (float[] q : ic) {
            float x = q[0], l = q[1], y = 14;
            Path t = new Path();
            t.moveTo(x - 6, y);
            t.quadTo(x, y + l * 1.15f, x, y + l);
            t.quadTo(x, y + l * 1.15f, x + 6, y);
            t.close();
            cv.drawPath(t, p);
        }
        // neve in alto
        Path sn = new Path();
        sn.moveTo(0, 0);
        sn.lineTo(W, 0);
        sn.lineTo(W, 10);
        int x = W;
        while (x > 0) {
            int st = 22 + ((x * 5) % 17);
            sn.quadTo(x - st / 2f, 18 + ((x * 3) % 8), Math.max(0, x - st), 10);
            x -= st;
        }
        sn.lineTo(0, 0);
        sn.close();
        p.setColor(Color.WHITE);
        cv.drawPath(sn, p);
        // fiocchi
        float[][] fl = medio ? new float[][]{{22, 132, 16}, {184, 40, 12}, {200, 140, 10}} : new float[][]{{12, 134, 14}, {146, 62, 11}};
        for (float[] q : fl) drawFlake(cv, q[0], q[1], q[2], c("#E65CC4F8"));
        p.setXfermode(null);
        cv.restoreToCount(layer);
        // bordo bianco interno (3)
        Paint b = new Paint(Paint.ANTI_ALIAS_FLAG);
        b.setStyle(Paint.Style.STROKE);
        b.setStrokeWidth(3);
        b.setColor(Color.WHITE);
        cv.drawRoundRect(new RectF(1.5f, 1.5f, W - 1.5f, H - 1.5f), 32.5f, 32.5f, b);
        // fiamma di ghiaccio + numero, "Brrr…"
        float fs = medio ? 34 : 22, ns = medio ? 44 : 25, mz = medio ? 19 : 12, ty = medio ? 38 : 16;
        TextPaint tn = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tn.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        tn.setTextSize(ns);
        tn.setColor(c("#0A73B4"));
        String n = String.valueOf(num);
        float nw = tn.measureText(n), rowW = fs + 6 + nw, rowH = Math.max(fs, ns);
        float rx = medio ? 24 : (W - rowW) / 2f;
        drawIceFlame(cv, rx, ty + (rowH - fs) / 2f, fs);
        Paint.FontMetrics fm = tn.getFontMetrics();
        cv.drawText(n, rx + fs + 6, ty + rowH / 2f - (fm.ascent + fm.descent) / 2f, tn);
        TextPaint tm = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tm.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        tm.setFakeBoldText(true);
        tm.setTextSize(mz);
        tm.setColor(c("#0A5E94"));
        String msg = "Brrr…";
        float mw = tm.measureText(msg);
        Paint.FontMetrics mm = tm.getFontMetrics();
        cv.drawText(msg, medio ? 24 : (W - mw) / 2f, ty + rowH + 5 - mm.ascent, tm);
        return bm;
    }

    static void drawFlake(Canvas cv, float x, float y, float size, int color) {
        float k = size / 24f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.6f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(color);
        Path f = new Path();
        f.moveTo(12, 2.5f); f.lineTo(12, 21.5f);
        f.moveTo(3.8f, 7.2f); f.lineTo(20.2f, 16.8f);
        f.moveTo(3.8f, 16.8f); f.lineTo(20.2f, 7.2f);
        f.moveTo(9.2f, 4.6f); f.lineTo(12, 7); f.lineTo(14.8f, 4.6f);
        f.moveTo(9.2f, 19.4f); f.lineTo(12, 17); f.lineTo(14.8f, 19.4f);
        cv.save();
        cv.translate(x, y);
        cv.scale(k, k);
        cv.drawPath(f, p);
        cv.restore();
    }

    /** fiamma di ghiaccio del design (FLP in ironrank.html), riquadro 24×24 */
    static void drawIceFlame(Canvas cv, float x, float y, float size) {
        float k = size / 24f;
        RectF ov = new RectF(5.6f, 6.8f, 18.4f, 19.6f);
        Path f = new Path();
        f.moveTo(12, 1.6f);
        f.cubicTo(13.4f, 5.5f, 18.4f, 7.5f, 18.4f, 13.2f);
        f.arcTo(ov, 0, 180, false);
        f.cubicTo(5.6f, 10.1f, 7.4f, 8.1f, 8.7f, 7.0f);
        f.cubicTo(8.8f, 9.3f, 9.9f, 10.5f, 11.1f, 10.6f);
        f.cubicTo(10.9f, 7, 10.4f, 4.3f, 12, 1.6f);
        f.close();
        Path sh = new Path();
        sh.moveTo(12, 19.6f);
        sh.arcTo(ov, 90, -90, false);
        sh.cubicTo(18.4f, 11.2f, 17.8f, 9.7f, 16.9f, 8.4f);
        sh.cubicTo(17.2f, 9.6f, 17.3f, 10.8f, 17.1f, 12.0f);
        sh.cubicTo(16.6f, 15.7f, 14.1f, 18.2f, 10.4f, 19.2f);
        sh.cubicTo(10.9f, 19.4f, 11.4f, 19.6f, 12, 19.6f);
        sh.close();
        Path hl = new Path();
        hl.moveTo(8.4f, 10.2f);
        hl.cubicTo(7.2f, 11.5f, 6.8f, 13.0f, 7.0f, 14.6f);
        hl.moveTo(9.4f, 16.4f);
        hl.lineTo(9.6f, 16.7f);
        Path dm = new Path();
        dm.moveTo(12.2f, 12.6f);
        dm.lineTo(13.9f, 14.9f);
        dm.lineTo(12.2f, 17.3f);
        dm.lineTo(10.5f, 14.9f);
        dm.close();
        cv.save();
        cv.translate(x, y);
        cv.scale(k, k);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(c("#1CB0F6"));
        cv.drawPath(f, p);
        p.setColor(c("#0E8ED0"));
        cv.drawPath(sh, p);
        p.setColor(c("#B8ECFF"));
        cv.drawPath(dm, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(Color.WHITE);
        p.setStrokeWidth(1.6f);
        cv.drawPath(f, p);
        p.setStrokeWidth(1.7f);
        cv.drawPath(hl, p);
        cv.restore();
    }

    static void drawFlame(Canvas cv, float x, float y, float size, int color) {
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
