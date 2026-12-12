package com.sossou.anglais;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

public class Bar extends View {
    float pct;
    final int fill, track;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public Bar(Context c, int fill, int track) {
        super(c);
        this.fill = fill;
        this.track = track;
    }

    void set(float v) {
        pct = v;
        invalidate();
    }

    void animateTo(float v) {
        ValueAnimator a = ValueAnimator.ofFloat(pct, v);
        a.setDuration(600);
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator x) {
                pct = (Float) x.getAnimatedValue();
                invalidate();
            }
        });
        a.start();
    }

    @Override
    protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight(), r = h / 2f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(track);
        cv.drawRoundRect(new RectF(0, 0, w, h), r, r, p);
        float fw = w * Math.max(0, Math.min(100, pct)) / 100f;
        if (fw > 0) {
            p.setColor(fill);
            cv.drawRoundRect(new RectF(0, 0, Math.max(fw, h), h), r, r, p);
        }
    }
}
