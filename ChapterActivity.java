package com.sossou.anglais;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class ChapterActivity extends Activity {
    int ci, tab;
    Course.Chapter c;
    LinearLayout content, list;
    Button start;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ci = getIntent().getIntExtra("ch", 0);
        if (!Prefs.unlocked(this, ci)) {
            android.widget.Toast.makeText(this, Prefs.lockMsg(this, ci), android.widget.Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        c = Course.list().get(ci);
        int col = Course.color(ci);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(col);

        FrameLayout top = new FrameLayout(this);
        top.addView(new Art(this, false, col, Course.ICONS[ci], ci + 3),
                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        TextView back = Ui.text(this, "‹", 26, Ui.DARK, true);
        back.setGravity(Gravity.CENTER);
        back.setPadding(0, 0, 0, Ui.dp(this, 3));
        back.setBackground(Ui.oval(Color.WHITE));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(Ui.dp(this, 42), Ui.dp(this, 42), Gravity.TOP | Gravity.START);
        blp.setMargins(Ui.dp(this, 18), Ui.dp(this, 40), 0, 0);
        top.addView(back, blp);
        root.addView(top, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 240)));

        FrameLayout sheet = new FrameLayout(this);
        sheet.setBackground(Ui.topShape(this, Color.WHITE, 34));
        ScrollView sv = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Ui.dp(this, 22), Ui.dp(this, 22), Ui.dp(this, 22), Ui.dp(this, 110));
        sv.addView(content);
        sheet.addView(sv);

        start = Ui.btn(this, "Commencer la leçon", Ui.ORANGE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int tot = Course.totalSteps(c);
                int mp = Prefs.maxpos(ChapterActivity.this, ci);
                launch(mp > 0 && mp < tot - 1 ? mp : 0);
            }
        });
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        slp.setMargins(Ui.dp(this, 22), 0, Ui.dp(this, 22), Ui.dp(this, 22));
        sheet.addView(start, slp);
        root.addView(sheet, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fill();
    }

    void launch(int step) {
        Intent in = new Intent(this, LessonActivity.class);
        in.putExtra("ch", ci);
        in.putExtra("start", step);
        startActivity(in);
    }

    TextView chip(String s) {
        TextView t = Ui.text(this, s, 12, Ui.DARK, true);
        t.setPadding(Ui.dp(this, 10), Ui.dp(this, 5), Ui.dp(this, 10), Ui.dp(this, 5));
        t.setBackground(Ui.shape(this, 0xFFFFF1A8, 14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 0, Ui.dp(this, 8), 0);
        t.setLayoutParams(p);
        return t;
    }

    void fill() {
        if (content == null) return;
        content.removeAllViews();
        int pr = Prefs.progress(this, ci);
        content.addView(Ui.text(this, c.title, 24, Ui.DARK, true));
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.addView(chip("⏱ " + Course.minutes(c) + " min"));
        chips.addView(chip(c.notions.size() + " notions"));
        chips.addView(chip(pr + " %"));
        content.addView(chips);
        Bar bar = new Bar(this, Ui.BLUE, 0xFFE3DDF7);
        bar.set(0);
        bar.animateTo(pr);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 8));
        lp.setMargins(0, Ui.dp(this, 12), 0, Ui.dp(this, 8));
        content.addView(bar, lp);
        content.addView(Ui.text(this, c.goal + ".", 14, Ui.GREY, false));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        String[] names = {"Leçons", "Exercices", "Examen"};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            LinearLayout one = new LinearLayout(this);
            one.setOrientation(LinearLayout.VERTICAL);
            TextView t = Ui.text(this, names[i], 15, i == tab ? Ui.DARK : 0xFFB0B0BC, i == tab);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 8));
            one.addView(t);
            View line = new View(this);
            line.setBackgroundColor(i == tab ? Ui.GOLD : 0xFFE9E8F0);
            one.addView(line, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, i == tab ? 3 : 1)));
            one.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    tab = k;
                    fill();
                }
            });
            tabs.addView(one, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        content.addView(tabs);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, Ui.dp(this, 14), 0, 0);
        content.addView(list);
        fillList();

        start.setText(pr <= 0 ? "Commencer la leçon" : pr >= 100 ? "Refaire le chapitre" : "Continuer la leçon");
    }

    void fillList() {
        int mp = Prefs.maxpos(this, ci);
        if (tab == 0) {
            for (int i = 0; i < c.notions.size(); i++) {
                Course.Notion n = c.notions.get(i);
                boolean done = mp >= Course.notionStart(c, i + 1);
                list.addView(row((i + 1) + ". " + n.title, n.items.size() + " mots / phrases" + (done ? "  ✔" : ""), Course.notionStart(c, i)));
            }
        } else if (tab == 1) {
            for (int i = 0; i < c.notions.size(); i++) {
                Course.Notion n = c.notions.get(i);
                boolean done = mp >= Course.notionStart(c, i + 1);
                list.addView(row("Interrogation — " + n.title, LessonActivity.QN + " questions • 18/20 pour continuer" + (done ? "  ✔" : ""), Course.quizStart(c, i)));
            }
        } else {
            list.addView(row("Examen de fin de chapitre",
                    LessonActivity.QN + " questions • 18/20 pour valider" + (Prefs.done(this, ci) ? "  ✔ validé" : ""),
                    Course.examStart(c)));
        }
    }

    View row(String title, String sub, final int step) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        r.setBackground(Ui.outline(this, Color.WHITE, 0xFFE4E2EE, 18));
        r.setElevation(Ui.dp(this, 3));
        TextView play = Ui.text(this, "▶", 13, Ui.DARK, true);
        play.setGravity(Gravity.CENTER);
        play.setPadding(0, 0, 0, 0);
        play.setBackground(Ui.oval(Ui.GOLD));
        r.addView(play, new LinearLayout.LayoutParams(Ui.dp(this, 38), Ui.dp(this, 38)));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Ui.dp(this, 12), 0, 0, 0);
        TextView t = Ui.text(this, title, 15, Ui.DARK, true);
        t.setPadding(0, 0, 0, 0);
        col.addView(t);
        TextView s = Ui.text(this, sub, 12, Ui.GREY, false);
        s.setPadding(0, Ui.dp(this, 2), 0, 0);
        col.addView(s);
        r.addView(col, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, Ui.dp(this, 10));
        r.setLayoutParams(lp);
        // on ne saute pas d'étape : il faut avoir réussi (18/20) l'interrogation précédente
        final boolean locked = !Prefs.pinUnlocked(this) && step > Prefs.maxpos(this, ci);
        if (locked) {
            r.setAlpha(0.5f);
            t.setText("🔒 " + title);
        }
        r.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (locked) {
                    android.widget.Toast.makeText(ChapterActivity.this,
                            "🔒 Terminez d'abord les leçons et les interrogations précédentes (18/20 minimum).",
                            android.widget.Toast.LENGTH_LONG).show();
                    return;
                }
                launch(step);
            }
        });
        return r;
    }
}
