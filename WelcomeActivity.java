package com.sossou.anglais;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class WelcomeActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.WHITE);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Ui.dp(this, 22), Ui.dp(this, 36), Ui.dp(this, 22), 0);

        TextView skip = Ui.text(this, "Passer", 14, Ui.GREY, false);
        skip.setGravity(Gravity.END);
        skip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                go();
            }
        });
        col.addView(skip);
        TextView t1 = Ui.text(this, "Apprenez l'anglais avec", 14, Ui.GREY, false);
        t1.setGravity(Gravity.CENTER);
        col.addView(t1);
        TextView t2 = Ui.text(this, "English Coach", 30, Ui.DARK, true);
        t2.setGravity(Gravity.CENTER);
        col.addView(t2);
        TextView t3 = Ui.text(this, "Des cours simples et rapides, avec prononciation guidée pour mieux mémoriser.", 14, Ui.GREY, false);
        t3.setGravity(Gravity.CENTER);
        col.addView(t3);
        col.addView(new Art(this), new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 360)));
        root.addView(col);

        View purple = new View(this);
        purple.setBackground(Ui.topShape(this, Ui.LAVENDER, 48));
        root.addView(purple, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 150), Gravity.BOTTOM));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16));
        card.setBackground(Ui.shape(this, Ui.DARK, 26));
        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        txt.addView(Ui.text(this, "Commencer", 12, 0xFF9E9EAA, false));
        txt.addView(Ui.text(this, "Bienvenue à\nEnglish Coach", 18, Color.WHITE, true));
        card.addView(txt, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView go = Ui.text(this, "➜", 20, Ui.DARK, true);
        go.setGravity(Gravity.CENTER);
        go.setPadding(0, 0, 0, 0);
        go.setBackground(Ui.oval(Color.WHITE));
        card.addView(go, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                go();
            }
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.dp(this, 280),
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        lp.setMargins(0, 0, Ui.dp(this, 22), Ui.dp(this, 40));
        root.addView(card, lp);
        setContentView(root);
    }

    void go() {
        Prefs.setWelcomed(this);
        finish();
    }
}
