package com.sossou.anglais;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import java.util.Random;

public class Art extends View {
    final int mode; // 0 = grande roue (bienvenue), 1 = carte avec emoji
    final boolean bg;
    final int color, seed;
    final String emoji;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public Art(Context c) {
        super(c);
        mode = 0;
        bg = false;
        color = 0;
        seed = 0;
        emoji = "";
    }

    public Art(Context c, boolean bg, int color, String emoji, int seed) {
        super(c);
        mode = 1;
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        this.bg = bg;
        this.color = color;
        this.emoji = emoji;
        this.seed = seed;
    }

    float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas cv) {
        if (mode == 0) wheel(cv, getWidth(), getHeight());
        else card(cv, getWidth(), getHeight());
    }

    void card(Canvas cv, float w, float h) {
        p.setStyle(Paint.Style.FILL);
        if (bg) {
            p.setShader(new android.graphics.LinearGradient(0, 0, w, h, Ui.mix(color, Color.WHITE, 0.35f),
                    Ui.mix(color, Color.BLACK, 0.12f), android.graphics.Shader.TileMode.CLAMP));
            cv.drawRoundRect(new RectF(0, 0, w, h), dp(24), dp(24), p);
            p.setShader(null);
            Path pa = new Path();
            pa.addRoundRect(new RectF(0, 0, w, h), dp(24), dp(24), Path.Direction.CW);
            cv.clipPath(pa);
        }
        Random r = new Random(seed * 31L + 7);
        float cell = h / 6f;
        int cols = Math.max(1, (int) (w / cell));
        for (int i = 0; i < 16; i++) {
            float x = r.nextInt(cols) * cell, y = r.nextInt(6) * cell;
            p.setColor(r.nextBoolean() ? 0x33000000 : 0x66FFFFFF);
            cv.drawRect(x + 2, y + 2, x + cell - 2, y + cell - 2, p);
        }
        // reflet doux en haut, comme du verre
        p.setShader(new android.graphics.LinearGradient(0, 0, 0, h * 0.5f, 0x55FFFFFF, 0x00FFFFFF,
                android.graphics.Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h * 0.5f, p);
        p.setShader(null);
        // disque blanc avec ombre portée, puis l'icône dessus
        float cx = w / 2f, cy = h * 0.5f, rr = h * 0.36f;
        p.setShadowLayer(dp(12), 0, dp(5), 0x66000000);
        p.setColor(0xFFFFFFFF);
        cv.drawCircle(cx, cy, rr, p);
        p.clearShadowLayer();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(3));
        p.setColor(0xFFFFC928);
        cv.drawCircle(cx, cy, rr, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(h * 0.42f);
        p.setColor(Color.BLACK);
        cv.drawText(emoji, cx, cy + h * 0.15f, p);
    }

    void wheel(Canvas cv, float w, float h) {
        float cx = w / 2f, cy = h * 0.40f, R = Math.min(w, h * 0.8f) * 0.34f;
        int purple = 0xFFB9A2F5;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(dp(3));
        p.setColor(purple);
        cv.drawCircle(cx, cy, R, p);
        cv.drawCircle(cx, cy, R * 0.35f, p);
        for (int i = 0; i < 8; i++) {
            double a = Math.toRadians(i * 45 - 90);
            cv.drawLine(cx, cy, cx + (float) (R * Math.cos(a)), cy + (float) (R * Math.sin(a)), p);
        }
        float by = cy + R * 1.5f;
        p.setColor(0xFFFFD600);
        p.setStrokeWidth(dp(7));
        cv.drawLine(cx, cy, cx - R * 0.75f, by, p);
        cv.drawLine(cx, cy, cx + R * 0.75f, by, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(purple);
        cv.drawRoundRect(new RectF(cx - R, by, cx + R, by + dp(12)), dp(6), dp(6), p);
        p.setColor(0xFF7E57C2);
        cv.drawCircle(cx, cy, R * 0.13f, p);

        String letters = "ADHOKFTB";
        int[] cols = {0xFFB9A2F5, 0xFFFFE74C, 0xFF22C55E};
        float s = R * 0.34f;
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(s * 0.7f);
        for (int i = 0; i < 8; i++) {
            double a = Math.toRadians(i * 45 - 90);
            float x = cx + (float) (R * Math.cos(a)), y = cy + (float) (R * Math.sin(a));
            p.setColor(cols[i % 3]);
            cv.drawRoundRect(new RectF(x - s / 2, y - s / 2, x + s / 2, y + s / 2), dp(6), dp(6), p);
            p.setColor(i % 3 == 1 ? 0xFF222222 : Color.WHITE);
            cv.drawText(letters.substring(i, i + 1), x, y + s * 0.25f, p);
        }
        p.setTypeface(Typeface.DEFAULT);
    }
}
