package com.sossou.anglais;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

// Micro animé : s'agite quand on parle (suit le volume de la voix), devient vert si la
// prononciation est bonne, rouge et tremble si elle est mauvaise ou non reconnue.
public class MicView extends View {
    static final int IDLE = 0, LISTEN = 1, SPEAK = 2, GOOD = 3, BAD = 4;
    int state = IDLE;
    float level, shown;
    long stateAt = System.currentTimeMillis();
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public MicView(Context c) {
        super(c);
    }

    void setState(int s) {
        state = s;
        stateAt = System.currentTimeMillis();
        invalidate();
    }

    // rms : environ -2 (silence) à 10 (voix forte)
    void level(float rms) {
        float v = Math.max(0f, Math.min(1f, (rms + 2f) / 12f));
        if (v > level) level = v;
    }

    @Override
    protected void onDraw(Canvas cv) {
        long now = System.currentTimeMillis();
        float dt = now - stateAt;
        float d = getResources().getDisplayMetrics().density;
        float cx = getWidth() / 2f, cy = getHeight() / 2f, base = 30 * d;
        shown += (level - shown) * 0.3f;
        level *= 0.88f;
        int color = state == GOOD || state == SPEAK ? Ui.GREEN : state == BAD ? Ui.RED : Ui.BLUE;
        float pulse = (float) (Math.sin(now / 220.0) + 1) / 2f;
        float r = base;
        if (state == LISTEN) {
            ring(cv, cx, cy, base + (8 + pulse * 10) * d, color, 70);
        } else if (state == SPEAK) {
            for (int i = 1; i <= 3; i++) ring(cv, cx, cy, base + shown * 26 * d * i, color, 110 - i * 28);
            r = base + shown * 6 * d;
        } else if (state == GOOD) {
            float k = Math.min(1f, dt / 600f);
            ring(cv, cx, cy, base + k * 34 * d, color, (int) (120 * (1 - k)));
            r = base * (1f + 0.25f * Math.max(0f, 1f - dt / 400f));
        } else if (state == BAD) {
            cx += (float) Math.sin(dt / 28.0) * 9 * d * Math.max(0f, 1f - dt / 700f);
        }
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        cv.drawCircle(cx, cy, r, p);
        p.setColor(0xFFFFFFFF);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(28 * d);
        String ic = state == GOOD ? "✔" : state == BAD ? "✖" : "🎤";
        cv.drawText(ic, cx, cy + 10 * d, p);
        boolean anim = state == LISTEN || state == SPEAK || dt < 800;
        if (anim) postInvalidateOnAnimation();
    }

    private void ring(Canvas cv, float cx, float cy, float r, int color, int alpha) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        p.setAlpha(Math.max(0, Math.min(255, alpha)));
        cv.drawCircle(cx, cy, r, p);
        p.setAlpha(255);
    }
}
