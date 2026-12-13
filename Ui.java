package com.sossou.anglais;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class Ui {
    static final int BLUE = 0xFF6C4DE0, GREEN = 0xFF1DBF5A, RED = 0xFFE53935,
            GREY = 0xFF6B6B78, ORANGE = 0xFF1B1B1F, DARK = 0xFF1B1B1F,
            YELLOW = 0xFFFFE74C, GOLD = 0xFFFFC928, LAVENDER = 0xFFB9A2F5, BG = 0xFFF7F6FB;

    static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static TextView text(Context c, String s, int sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, dp(c, 6), 0, dp(c, 6));
        return t;
    }

    static GradientDrawable shape(Context c, int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    static GradientDrawable topShape(Context c, int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        float r = dp(c, radiusDp);
        g.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        return g;
    }

    static GradientDrawable outline(Context c, int fill, int stroke, int radiusDp) {
        GradientDrawable g = shape(c, fill, radiusDp);
        g.setStroke(dp(c, 1), stroke);
        return g;
    }

    static GradientDrawable oval(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    static int mix(int color, int with, float k) {
        int r = Math.round(Color.red(color) * (1 - k) + Color.red(with) * k);
        int g = Math.round(Color.green(color) * (1 - k) + Color.green(with) * k);
        int b = Math.round(Color.blue(color) * (1 - k) + Color.blue(with) * k);
        return Color.rgb(r, g, b);
    }

    // bouton en relief : dégradé du haut (clair) vers le bas (plus sombre)
    static GradientDrawable round(Context c, int color) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{mix(color, Color.WHITE, 0.22f), color, mix(color, Color.BLACK, 0.16f)});
        g.setCornerRadius(dp(c, 28));
        g.setStroke(dp(c, 1), mix(color, Color.BLACK, 0.25f));
        return g;
    }

    // carte blanche avec bande jaune à gauche (effet fiche cartonnée)
    static LayerDrawable accentCard(Context c, int accent, int fill) {
        GradientDrawable back = shape(c, accent, 22);
        GradientDrawable front = new GradientDrawable();
        front.setColor(fill);
        float r = dp(c, 22);
        front.setCornerRadii(new float[]{0, 0, r, r, r, r, 0, 0});
        front.setStroke(dp(c, 1), 0xFFE9E3C8);
        LayerDrawable ld = new LayerDrawable(new android.graphics.drawable.Drawable[]{back, front});
        ld.setLayerInset(1, dp(c, 7), 0, 0, 0);
        return ld;
    }

    // fond d'un bloc de texte : carte en relief
    static LinearLayout card(Context c, int accent, int fill) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(accentCard(c, accent, fill));
        l.setPadding(dp(c, 24), dp(c, 12), dp(c, 16), dp(c, 12));
        l.setElevation(dp(c, 4));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(c, 2), dp(c, 8), dp(c, 2), dp(c, 10));
        l.setLayoutParams(p);
        return l;
    }

    static Button btn(Context c, String s, int color, View.OnClickListener l) {
        Button b = new Button(c);
        boolean yellow = color == ORANGE; // le bouton « suivant » devient jaune
        int fill = yellow ? GOLD : color;
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(yellow ? DARK : Color.WHITE);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextSize(16);
        b.setMinHeight(dp(c, 56));
        b.setMinimumHeight(dp(c, 56));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), round(c, fill), null));
        b.setStateListAnimator(null);
        b.setElevation(dp(c, 4));
        b.setOnClickListener(l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(c, 2), dp(c, 6), dp(c, 2), dp(c, 8));
        b.setLayoutParams(p);
        return b;
    }

    static ScrollView page(Context c, LinearLayout body) {
        ScrollView sv = new ScrollView(c);
        sv.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFFFF8DC, 0xFFF6F2FF, 0xFFECE6FB}));
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(c, 18), dp(c, 30), dp(c, 18), dp(c, 24));
        sv.addView(body);
        return sv;
    }
}
