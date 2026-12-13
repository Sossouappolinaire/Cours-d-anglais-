package com.sossou.anglais;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.View;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class LessonActivity extends Activity {
    static final int QN = 10;     // questions par interrogation / examen
    static final int PASS = 18;   // note minimale sur 20 pour continuer
    static final int PTS = 2;     // points par question (10 x 2 = 20)

    // kind : 0 intro de notion, 1 leçon, 2 question, 3 résultat de l'examen, 4 résultat d'une interrogation
    static class Step {
        int kind, qtype, correct, qnum, from, notion;
        String[] item, options;
        String title, sub, phase;
    }

    interface OnHeard {
        void run(Check.Result r);
    }

    Course.Chapter c;
    int ci, pos, okNow, totNow;
    final List<Integer> quizNotes = new ArrayList<Integer>();
    int examNote = -1;
    final List<Step> steps = new ArrayList<Step>();
    Speaker sp;
    SpeechRecognizer rec;
    TextView tvEn, tvFr;
    Speaker.Range hlEn, hlFr;
    LinearLayout body;
    TextView fb;
    Runnable afterPerm;
    boolean answered;
    int attempts;          // essais ratés sur la question en cours (2 chances)
    int retryEmpty;        // relance automatique si rien n'a été compris
    Bar bar;
    ProgressBar lb;
    float lastPct;
    final Handler h = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ci = getIntent().getIntExtra("ch", 0);
        c = Course.list().get(ci);
        sp = new Speaker(this);
        body = new LinearLayout(this);
        setContentView(Ui.page(this, body));
        buildSteps();
        pos = Math.max(0, Math.min(getIntent().getIntExtra("start", 0), steps.size() - 1));
        show();
    }

    @Override
    protected void onDestroy() {
        destroyRec();
        sp.shutdown();
        super.onDestroy();
    }

    // ---------- construction du parcours ----------
    static Step head(String t, String s) {
        Step x = new Step();
        x.kind = 0;
        x.title = t;
        x.sub = s;
        return x;
    }

    static Step teach(String[] it) {
        Step x = new Step();
        x.kind = 1;
        x.item = it;
        return x;
    }

    // types : 1 traduire (réponse en anglais), 2 écouter et répéter, 3 lire à voix haute,
    // 4 dictée orale, 5 phrase à remettre dans l'ordre, 6 mot manquant. Réponse toujours en anglais.
    static int typeFor(String[] it, int k) {
        int[] cyc = it[0].trim().split("\\s+").length >= 3 ? new int[]{3, 1, 2, 5, 6, 4} : new int[]{3, 1, 2, 4};
        return cyc[k % cyc.length];
    }

    static Step question(String[] it, List<String[]> pool, int type, String phase) {
        Step s = new Step();
        s.kind = 2;
        s.item = it;
        s.qtype = type;
        s.phase = phase;
        if (type != 6) return s;
        if (type == 6) {
            String[] w = it[0].split(" ");
            int idx = 0, best = 0;
            for (int i = 0; i < w.length; i++) {
                int len = w[i].replaceAll("[^A-Za-z']", "").length();
                if (len > best) {
                    best = len;
                    idx = i;
                }
            }
            String right = w[idx].replaceAll("[^A-Za-z']", "");
            List<String> opts6 = new ArrayList<String>();
            opts6.add(right);
            List<String[]> sh6 = new ArrayList<String[]>(pool);
            Collections.shuffle(sh6);
            for (String[] o : sh6) {
                for (String x : o[0].split(" ")) {
                    String cx = x.replaceAll("[^A-Za-z']", "");
                    boolean dup = false;
                    for (String e : opts6) if (e.equalsIgnoreCase(cx)) dup = true;
                    if (cx.length() >= 3 && !dup && opts6.size() < 4) opts6.add(cx);
                }
                if (opts6.size() >= 4) break;
            }
            if (opts6.size() < 3) return question(it, pool, 3, phase);
            w[idx] = w[idx].replace(right, "_____");
            s.sub = String.join(" ", w);
            Collections.shuffle(opts6);
            s.options = opts6.toArray(new String[0]);
            s.correct = opts6.indexOf(right);
            return s;
        }
        int f = (type == 0) ? 1 : 0;
        String right = it[f];
        List<String> opts = new ArrayList<String>();
        opts.add(right);
        List<String[]> sh = new ArrayList<String[]>(pool);
        Collections.shuffle(sh);
        for (String[] o : sh) {
            if (opts.size() >= 4) break;
            if (!opts.contains(o[f])) opts.add(o[f]);
        }
        Collections.shuffle(opts);
        s.options = opts.toArray(new String[0]);
        s.correct = opts.indexOf(right);
        return s;
    }

    // 10 questions orales tirées d'une liste (les éléments se répètent avec un autre type si besoin)
    List<Step> buildQuiz(List<String[]> source, List<String[]> pool, String phase) {
        List<String[]> sh = new ArrayList<String[]>(source);
        Collections.shuffle(sh);
        List<Step> out = new ArrayList<Step>();
        for (int k = 0; k < QN; k++) {
            String[] it = sh.get(k % sh.size());
            Step q = question(it, pool, typeFor(it, k), phase);
            q.qnum = k + 1;
            out.add(q);
        }
        return out;
    }

    void buildSteps() {
        List<String[]> pool = c.all();
        for (int i = 0; i < c.notions.size(); i++) {
            Course.Notion n = c.notions.get(i);
            steps.add(head("Notion " + (i + 1) + "/" + c.notions.size() + " : " + n.title,
                    n.intro));
            for (String[] it : n.items) steps.add(teach(it));
            int from = steps.size();
            steps.addAll(buildQuiz(n.items, pool, "Interrogation"));
            Step qr = new Step();
            qr.kind = 4;
            qr.from = from;
            qr.notion = i;
            steps.add(qr);
        }
        steps.add(head("📝 Examen de fin de chapitre", "Cet examen comporte dix questions orales, posées en anglais. Écoutez, puis répondez en anglais avec votre voix. Chaque question vaut deux points : la note est sur vingt, et il faut dix-huit sur vingt pour valider le chapitre."));
        int exFrom = steps.size();
        steps.addAll(buildQuiz(pool, pool, "Examen"));
        Step r = new Step();
        r.kind = 3;
        r.from = exFrom;
        steps.add(r);
    }

    // ---------- affichage ----------
    String say(String[] it) {
        if (it[1].startsWith("Lettre ")) return it[1].charAt(7) + ". " + it[0];
        return it[0];
    }

    String shown(String[] it) {
        if (it[1].startsWith("Lettre ")) return it[1].charAt(7) + " — " + it[0];
        return it[0];
    }

    void show() {
        sp.stop();
        destroyRec();
        answered = false;
        attempts = 0;
        retryEmpty = 0;
        fb = null;
        mic = null;
        board = null;
        tvEn = tvFr = null;
        hlEn = hlFr = null;
        body.removeAllViews();
        Step s = steps.get(pos);
        header();
        if (s.kind == 0) showHead(s);
        else if (s.kind == 1) showTeach(s);
        else if (s.kind == 2) showQ(s);
        else if (s.kind == 4) showQuizResult(s);
        else showResult(s);
    }

    void header() {
        Prefs.setMaxpos(this, ci, pos);
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = Ui.text(this, "‹", 34, Ui.DARK, true);
        back.setPadding(0, 0, Ui.dp(this, 14), 0);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        top.addView(back);
        bar = new Bar(this, Ui.BLUE, 0xFFE3DDF7);
        top.addView(bar, new LinearLayout.LayoutParams(0, Ui.dp(this, 10), 1f));
        float pct = pos * 100f / Math.max(1, steps.size() - 1);
        TextView pc = Ui.text(this, Math.round(pct) + " %", 13, Ui.DARK, true);
        pc.setPadding(Ui.dp(this, 12), 0, 0, 0);
        top.addView(pc);
        body.addView(top);
        bar.set(lastPct);
        bar.animateTo(pct);
        lastPct = pct;
        body.addView(Ui.text(this, c.title + "  •  étape " + (pos + 1) + "/" + steps.size(), 13, Ui.GREY, false));
        // réglage de la vitesse de la voix : curseur de 1 % à 170 % + boutons 🐢 / 🐇 (pas de 10)
        LinearLayout spd = new LinearLayout(this);
        spd.setOrientation(LinearLayout.HORIZONTAL);
        spd.setGravity(Gravity.CENTER_VERTICAL);
        final TextView lab = Ui.text(this, "🔊 Vitesse : " + Prefs.speedLabel(this), 14, Ui.DARK, true);
        lab.setGravity(Gravity.CENTER);
        TextView slower = Ui.text(this, "🐢", 18, Ui.DARK, true);
        TextView faster = Ui.text(this, "🐇", 18, Ui.DARK, true);
        int pd = Ui.dp(this, 10);
        slower.setPadding(pd, pd, pd, pd);
        faster.setPadding(pd, pd, pd, pd);
        slower.setBackground(Ui.outline(this, Color.WHITE, 0xFFE4E2EE, 18));
        faster.setBackground(Ui.outline(this, Color.WHITE, 0xFFE4E2EE, 18));
        final android.widget.SeekBar sk = new android.widget.SeekBar(this);
        sk.setMax(Prefs.SPEED_MAX - Prefs.SPEED_MIN);
        sk.setProgress(Prefs.speedPct(this) - Prefs.SPEED_MIN);
        sk.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(android.widget.SeekBar view, int p, boolean fromUser) {
                if (!fromUser) return;
                Prefs.setSpeedPct(LessonActivity.this, p + Prefs.SPEED_MIN);
                lab.setText("🔊 Vitesse : " + Prefs.speedLabel(LessonActivity.this));
            }

            @Override public void onStartTrackingTouch(android.widget.SeekBar view) { }

            @Override
            public void onStopTrackingTouch(android.widget.SeekBar view) {
                sp.speakEn("This is my speed.", false, null);
            }
        });
        slower.setOnClickListener(v -> changeSpeed(-10, lab, sk));
        faster.setOnClickListener(v -> changeSpeed(10, lab, sk));
        spd.addView(slower);
        spd.addView(sk, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        spd.addView(faster);
        body.addView(lab);
        body.addView(spd);
        lb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        lb.setIndeterminate(true);
        lb.setVisibility(View.INVISIBLE);
        body.addView(lb, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 6)));
    }

    void changeSpeed(int d, TextView lab, android.widget.SeekBar sk) {
        int cur = Prefs.speedPct(this);
        int i = Math.max(Prefs.SPEED_MIN, Math.min(Prefs.SPEED_MAX, cur + d));
        if (i == cur) {
            android.widget.Toast.makeText(this, d < 0 ? "Vitesse minimale" : "Vitesse maximale", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        Prefs.setSpeedPct(this, i);
        sk.setProgress(i - Prefs.SPEED_MIN);
        lab.setText("🔊 Vitesse : " + Prefs.speedLabel(this));
        sp.speakEn(d < 0 ? "I will speak more slowly." : "I will speak faster.", false, null);
    }

    // bonne réponse : on passe tout seul à l'étape suivante, sans appuyer sur Suivant
    void autoNext(final Step from) {
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (pos < steps.size() && steps.get(pos) == from) next();
            }
        }, 700);
    }

    void next() {
        if (pos < steps.size() - 1) {
            pos++;
            show();
        }
    }

    static final int YEL_BG = 0xFFFFE74C, RED_BG = 0xFFFFCDD2, RED_FG = 0xFFB71C1C;

    // surligne dans le texte affiché le mot que la voix est en train de lire
    // (jaune pour l'anglais, rouge pour le français)
    Speaker.Range hl(final TextView tv, final String full, final int offset, final int bg, final int fg) {
        return new Speaker.Range() {
            @Override
            public void on(int st, int en, int total) {
                if (tv == null) return;
                if (st < 0 || total <= 0) {
                    tv.setText(full);
                    return;
                }
                int len = full.length();
                int region = len - offset;
                if (region <= 0) return;
                int a = offset + (total == region ? st : Math.round(st * (float) region / total));
                int b = offset + (total == region ? en : Math.round(en * (float) region / total));
                a = Math.max(offset, Math.min(len - 1, a));
                b = Math.max(a + 1, Math.min(len, b));
                while (a > offset && !Character.isWhitespace(full.charAt(a - 1))) a--;
                while (b < len && !Character.isWhitespace(full.charAt(b))) b++;
                android.text.SpannableString ss = new android.text.SpannableString(full);
                ss.setSpan(new android.text.style.BackgroundColorSpan(bg), a, b, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ss.setSpan(new android.text.style.ForegroundColorSpan(fg), a, b, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ss.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), a, b, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                tv.setText(ss);
            }
        };
    }

    void showHead(final Step s) {
        body.addView(Ui.text(this, s.title, 24, Ui.BLUE, true));
        final String pre = "🧑‍🏫 ";
        final String full = pre + s.sub;
        final TextView tv = Ui.text(this, full, 16, Ui.DARK, false);
        tv.setLineSpacing(0, 1.15f);
        LinearLayout card = Ui.card(this, Ui.GOLD, 0xFFFFFBE6);
        card.addView(tv);
        body.addView(card);
        final Speaker.Range r = hl(tv, full, pre.length(), RED_BG, RED_FG);
        body.addView(Ui.btn(this, "🔊 Réécouter l'explication", Ui.BLUE, v -> sp.speakFr(s.sub, null, r)));
        body.addView(Ui.btn(this, "Commencer ➜", Ui.GREEN, v -> next()));
        h.postDelayed(() -> {
            if (pos < steps.size() && steps.get(pos) == s) sp.speakFr(s.sub, null, r);
        }, 500);
    }

    void showTeach(final Step s) {
        body.addView(new Art(this, true, Course.color(ci), Course.ICONS[ci], pos),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 130)));
        body.addView(Ui.text(this, "📖 Leçon", 14, Ui.BLUE, true));
        LinearLayout lc = Ui.card(this, Ui.GOLD, Color.WHITE);
        lc.addView(Ui.text(this, "🇬🇧 En anglais :", 13, Ui.GREY, false));
        final String enTxt = shown(s.item);
        final String frTxt = "🇫🇷 En français : " + s.item[1];
        tvEn = Ui.text(this, enTxt, 32, Ui.BLUE, true);
        tvFr = Ui.text(this, frTxt, 18, Ui.GREY, false);
        lc.addView(tvEn);
        lc.addView(tvFr);
        body.addView(lc);
        hlEn = hl(tvEn, enTxt, 0, YEL_BG, Ui.DARK);
        hlFr = hl(tvFr, frTxt, "🇫🇷 En français : ".length(), RED_BG, RED_FG);
        fb = Ui.text(this, "Listen, then tap 🎤 and repeat.\n(Écoutez, puis répétez.)", 16, Color.DKGRAY, false);
        body.addView(fb);
        body.addView(Ui.btn(this, "🔊 Listen", Ui.BLUE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sp.speakEn(say(s.item), false, null, hlEn);
            }
        }));
        body.addView(Ui.btn(this, "🧑‍🏫 Explanation + pronunciation", Ui.GREEN, v -> lessonSpeech(s.item)));
        body.addView(Ui.btn(this, "🐢 Listen slowly", Ui.GREY, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sp.speakEn(say(s.item), true, null, hlEn);
            }
        }));
        body.addView(Ui.btn(this, "🎤 Repeat", Ui.GREEN, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listen(s.item[0], new OnHeard() {
                    @Override
                    public void run(Check.Result r) {
                        teachFeedback(r, s.item);
                    }
                });
            }
        }));
        body.addView(Ui.btn(this, "Next ➜", Ui.ORANGE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                next();
            }
        }));
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (pos < steps.size() && steps.get(pos) == s) lessonSpeech(s.item);
            }
        }, 500);
    }

    void lessonSpeech(final String[] it) {
        final String fr;
        if (it[1].startsWith("Lettre ")) {
            int d = it[1].indexOf("—");
            fr = "Lettre " + it[1].charAt(7) + ", comme " + (d >= 0 ? it[1].substring(d + 1).trim() : "") + ".";
        } else {
            fr = "En français : " + it[1] + ".";
        }
        sp.speakEn("Listen.", false, () ->
                sp.speakEn(say(it), false, () ->
                        sp.speakFr(fr, () ->
                                sp.speakEn("Now you. Repeat after me.", false, null), hlFr), hlEn));
    }

    void teachFeedback(Check.Result r, final String[] it) {
        if (fb == null) return;
        String t = "You said: « " + (r.heard.isEmpty() ? "…" : r.heard) + " »\n";
        if (r.score >= 0.6) {
            fb.setTextColor(Ui.GREEN);
            fb.setText(t + "✅ Excellent! Good pronunciation.\n(Bonne prononciation.)");
            final Step cs = steps.get(pos);
            sp.speakEn("Excellent! Very good.", false, () -> autoNext(cs));
        } else {
            fb.setTextColor(Ui.RED);
            String m = r.missed.isEmpty() ? "" : "\nWork on: " + String.join(", ", r.missed);
            fb.setText(t + "❌ Not quite." + m + "\nListen, then repeat. (Écoutez, puis répétez.)");
            sp.speakEn("Not quite. Listen carefully.", false, () ->
                    sp.speakEn(say(it), true, () ->
                            sp.speakEn(say(it), false, () ->
                                    sp.speakEn("Your turn. Repeat.", false, null), hlEn), hlEn));
        }
    }

    void score(boolean ok, boolean exam) {
        totNow++;
        if (ok) okNow++;
    }

    void showQLegacy(final Step s) {
        final boolean exam = "Examen".equals(s.phase);
        body.addView(Ui.text(this, exam ? "📝 Examen" : "✏️ Interrogation", 14, Ui.ORANGE, true));
        fb = Ui.text(this, "", 16, Color.DKGRAY, false);

        final Button nb = Ui.btn(this, "Next ➜", Ui.ORANGE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!answered) {
                    answered = true;
                    score(false, exam);
                }
                next();
            }
        });

        if (s.qtype == 4) {
            body.addView(Ui.text(this, "✍️ Dictée — écoutez, puis écrivez en anglais :", 16, Ui.GREY, false));
            body.addView(Ui.btn(this, "🔊 Listen", Ui.BLUE, v -> sp.speakEn(s.item[0], false, null)));
            body.addView(Ui.btn(this, "🐢 Listen slowly", Ui.GREY, v -> sp.speakEn(s.item[0], true, null)));
            final EditText et = new EditText(this);
            et.setHint("Écrivez ici");
            et.setSingleLine(true);
            et.setTextSize(18);
            et.setBackground(Ui.outline(this, Color.WHITE, 0xFFE4E2EE, 18));
            et.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 12));
            body.addView(et);
            body.addView(fb);
            body.addView(Ui.btn(this, "Valider ✔", Ui.GREEN, v -> {
                if (answered) return;
                answered = true;
                boolean ok = Check.norm(et.getText().toString()).equals(Check.norm(s.item[0]));
                score(ok, exam);
                fb.setTextColor(ok ? Ui.GREEN : Ui.RED);
                fb.setText(ok ? "✅ Bien écrit !" : "❌ Il fallait écrire : " + s.item[0]);
                if (ok) sp.speakEn("Well written!", false, null);
                else sp.speakEn(s.item[0], true, null);
            }));
            body.addView(nb);
            h.postDelayed(() -> {
                if (pos < steps.size() && steps.get(pos) == s) sp.speakEn(s.item[0], false, null);
            }, 500);
            return;
        }

        if (s.qtype == 5) {
            body.addView(Ui.text(this, "🧩 Remettez les mots dans l'ordre :", 16, Ui.GREY, false));
            body.addView(Ui.text(this, "= " + s.item[1], 20, Ui.BLUE, true));
            final TextView built = Ui.text(this, " ", 22, Ui.DARK, true);
            built.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
            built.setBackground(Ui.outline(this, Color.WHITE, 0xFFE4E2EE, 18));
            built.setMinHeight(Ui.dp(this, 56));
            body.addView(built);
            final String[] w = s.item[0].split(" ");
            List<String> shuffled = new ArrayList<String>(Arrays.asList(w));
            Collections.shuffle(shuffled);
            final List<String> chosen = new ArrayList<String>();
            final List<Button> chips = new ArrayList<Button>();
            Flow flow = new Flow(this);
            for (final String word : shuffled) {
                final Button chip = new Button(this);
                chip.setText(word);
                chip.setAllCaps(false);
                chip.setTextSize(16);
                chip.setTextColor(Ui.DARK);
                chip.setMinHeight(Ui.dp(this, 44));
                chip.setMinimumHeight(Ui.dp(this, 44));
                chip.setMinWidth(0);
                chip.setMinimumWidth(0);
                chip.setBackground(Ui.shape(this, Ui.LAVENDER, 18));
                ViewGroup.MarginLayoutParams mp = new ViewGroup.MarginLayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mp.setMargins(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
                chip.setOnClickListener(v -> {
                    if (answered) return;
                    chosen.add(word);
                    chip.setEnabled(false);
                    chip.setAlpha(0.3f);
                    built.setText(String.join(" ", chosen));
                });
                chips.add(chip);
                flow.addView(chip, mp);
            }
            body.addView(flow);
            body.addView(fb);
            body.addView(Ui.btn(this, "↺ Effacer", Ui.GREY, v -> {
                if (answered) return;
                chosen.clear();
                built.setText(" ");
                for (Button b2 : chips) {
                    b2.setEnabled(true);
                    b2.setAlpha(1f);
                }
            }));
            body.addView(Ui.btn(this, "Valider ✔", Ui.GREEN, v -> {
                if (answered) return;
                if (chosen.size() < w.length) {
                    fb.setTextColor(Ui.RED);
                    fb.setText("Utilisez tous les mots.");
                    return;
                }
                answered = true;
                boolean ok = Check.norm(String.join(" ", chosen)).equals(Check.norm(s.item[0]));
                score(ok, exam);
                fb.setTextColor(ok ? Ui.GREEN : Ui.RED);
                fb.setText(ok ? "✅ Phrase correcte !" : "❌ La bonne phrase : " + s.item[0]);
                sp.speakEn(say(s.item), false, null);
            }));
            body.addView(nb);
            return;
        }

        if (s.qtype == 3) {
            body.addView(Ui.text(this, "🎤 Lisez à voix haute :", 16, Ui.GREY, false));
            final String q3 = shown(s.item);
            final TextView tv3 = Ui.text(this, q3, 30, Ui.BLUE, true);
            LinearLayout c3 = Ui.card(this, Ui.GOLD, Color.WHITE);
            c3.addView(tv3);
            c3.addView(Ui.text(this, "= " + s.item[1], 17, Ui.GREY, false));
            body.addView(c3);
            final Speaker.Range h3 = hl(tv3, q3, 0, YEL_BG, Ui.DARK);
            body.addView(fb);
            body.addView(Ui.btn(this, "🔊 Listen to the model", Ui.BLUE, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sp.speakEn(say(s.item), false, null, h3);
                }
            }));
            body.addView(Ui.btn(this, "🎤 Speak", Ui.GREEN, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listen(s.item[0], new OnHeard() {
                        @Override
                        public void run(Check.Result r) {
                            boolean ok = r.score >= 0.6;
                            if (!answered) {
                                answered = true;
                                score(ok, exam);
                            }
                            if (fb == null) return;
                            fb.setTextColor(ok ? Ui.GREEN : Ui.RED);
                            fb.setText("You said: « " + (r.heard.isEmpty() ? "…" : r.heard) + " »\n"
                                    + (ok ? "✅ Well pronounced!" : "❌ Try again, or go to the next one. (À améliorer.)"));
                            if (!ok) sp.speakEn(say(s.item), true, null);
                        }
                    });
                }
            }));
            body.addView(nb);
            return;
        }

        if (s.qtype == 0) body.addView(Ui.text(this, "Que signifie en français :", 16, Ui.GREY, false));
        if (s.qtype == 1) body.addView(Ui.text(this, "Comment dit-on en anglais :", 16, Ui.GREY, false));
        if (s.qtype == 2) body.addView(Ui.text(this, "Écoutez, puis choisissez ce que vous entendez :", 16, Ui.GREY, false));
        if (s.qtype == 6) {
            body.addView(Ui.text(this, "✏️ Complétez la phrase :", 16, Ui.GREY, false));
            body.addView(Ui.text(this, s.sub, 26, Ui.BLUE, true));
            body.addView(Ui.text(this, "= " + s.item[1], 16, Ui.GREY, false));
        }
        if (s.qtype == 0) body.addView(Ui.text(this, shown(s.item), 28, Ui.BLUE, true));
        if (s.qtype == 1) body.addView(Ui.text(this, s.item[1], 24, Ui.BLUE, true));
        if (s.qtype == 2) {
            body.addView(Ui.btn(this, "🔊 Listen", Ui.BLUE, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sp.speakEn(say(s.item), false, null);
                }
            }));
            h.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (pos < steps.size() && steps.get(pos) == s) sp.speakEn(say(s.item), false, null);
                }
            }, 500);
        }
        body.addView(fb);
        final Button[] bs = new Button[s.options.length];
        for (int i = 0; i < s.options.length; i++) {
            final int k = i;
            bs[i] = Ui.btn(this, s.options[i], Ui.BLUE, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (answered) return;
                    answered = true;
                    boolean ok = k == s.correct;
                    score(ok, exam);
                    for (int j = 0; j < bs.length; j++) {
                        bs[j].setBackground(Ui.round(LessonActivity.this,
                                j == s.correct ? Ui.GREEN : (j == k ? Ui.RED : Ui.GREY)));
                    }
                    fb.setTextColor(ok ? Ui.GREEN : Ui.RED);
                    fb.setText(ok ? "✅ Bonne réponse !" : "❌ Réponse : " + s.options[s.correct]);
                    nb.setVisibility(View.VISIBLE);
                    if (ok) sp.speakEn("Correct! Well done.", false, null);
                    else sp.speakEn(say(s.item), false, null);
                }
            });
            body.addView(bs[i]);
        }
        nb.setVisibility(View.GONE);
        body.addView(nb);
    }


    // ---------- interrogations / examens ORAUX ----------
    // La question est posée en anglais par la voix, l'utilisateur répond avec sa voix,
    // l'audio est transformé en texte par SpeechRecognizer puis corrigé par Check.
    static class Oral {
        String ask1;            // question dite en anglais
        String ask2en, ask2fr;  // contenu dit après la question (anglais ou français)
        String title, sub;      // ce qui est affiché
        String target;          // réponse attendue
        String lang = "en-US";  // langue dans laquelle l'utilisateur répond
        double min = 0.6;       // score minimal pour réussir
        boolean frAnswer;
        boolean canSlow;        // bouton « écouter lentement »
    }

    static String frTarget(String f) {
        f = f.replaceAll("\\(.*?\\)", " ");
        int i = f.indexOf('/');
        if (i > 0) f = f.substring(0, i);
        return f.trim();
    }

    boolean cur(Step s) {
        return pos < steps.size() && steps.get(pos) == s;
    }

    Oral oralFor(Step s) {
        Oral o = new Oral();
        String[] it = s.item;
        boolean letter = it[1].startsWith("Lettre ");
        int t = s.qtype;
        if (t == 0) t = 1;
        if (letter && (t == 1 || t == 5 || t == 6)) t = 3;
        switch (t) {
            case 0:
                o.ask1 = "What does " + it[0] + " mean in French?";
                o.title = shown(it);
                o.sub = "Répondez en français.";
                o.target = frTarget(it[1]);
                o.lang = "fr-FR";
                o.frAnswer = true;
                break;
            case 1:
                o.ask1 = "How do you say this in English? Say it out loud.";
                o.ask2fr = it[1];
                o.title = it[1];
                o.sub = "Répondez en anglais.";
                o.target = it[0];
                break;
            case 2:
                o.ask1 = "Listen carefully. Then say what you hear.";
                o.ask2en = say(it);
                o.title = "🎧 Écoutez, puis répétez ce que vous entendez.";
                o.sub = "Le texte est caché.";
                o.target = it[0];
                o.canSlow = true;
                break;
            case 3:
                o.ask1 = "Listen and repeat.";
                o.ask2en = say(it);
                o.title = shown(it);
                o.sub = "= " + it[1];
                o.target = it[0];
                o.min = 0.5;
                o.canSlow = true;
                break;
            case 4:
                o.ask1 = "Dictation. Listen, then say the whole sentence.";
                o.ask2en = say(it);
                o.title = "✍️ Dictée orale";
                o.sub = "Le texte est caché. Redites la phrase entendue.";
                o.target = it[0];
                o.canSlow = true;
                break;
            case 5: {
                List<String> sh = new ArrayList<String>(Arrays.asList(it[0].split(" ")));
                Collections.shuffle(sh);
                o.ask1 = "Put these words in the right order, and say the sentence.";
                o.ask2en = String.join(", ", sh);
                o.title = String.join("  /  ", sh);
                o.sub = "= " + it[1];
                o.target = it[0];
                break;
            }
            default: {
                String right = s.options[s.correct];
                o.ask1 = "Which word is missing?";
                o.ask2en = s.sub.replace("_____", "blank");
                o.title = s.sub;
                o.sub = "= " + it[1] + "\nDites le mot manquant.";
                o.target = right;
                o.min = 0.5;
                break;
            }
        }
        return o;
    }

    void showQ(final Step s) {
        final boolean exam = "Examen".equals(s.phase);
        final Oral o = oralFor(s);
        body.addView(Ui.text(this, (exam ? "📝 Examen oral" : "✏️ Interrogation orale") + "  •  Question " + s.qnum + "/" + QN, 14, Ui.ORANGE, true));
        body.addView(Ui.text(this, "🎙️ Écoutez la question, puis répondez à voix haute en anglais. Note sur 20 : il faut " + PASS + " pour continuer.", 15, Ui.GREY, false));
        body.addView(Ui.text(this, o.title, o.title.length() > 40 ? 22 : 28, Ui.BLUE, true));
        body.addView(Ui.text(this, o.sub, 16, Ui.GREY, false));
        fb = Ui.text(this, "", 16, Color.DKGRAY, false);
        body.addView(fb);

        final Button nb = Ui.btn(this, "Passer ➜", Ui.ORANGE, v -> {
            if (!answered) {
                answered = true;
                score(false, exam);
            }
            next();
        });

        final Runnable listenNow = () -> h.postDelayed(() -> {
            if (cur(s)) micAnswer(s, o, exam, nb);
        }, 350);

        final Runnable ask = () -> {
            if (o.ask2fr != null) sp.speakEn(o.ask1, false, () -> sp.speakFr(o.ask2fr, listenNow));
            else if (o.ask2en != null) sp.speakEn(o.ask1, false, () -> sp.speakEn(o.ask2en, false, listenNow));
            else sp.speakEn(o.ask1, false, listenNow);
        };

        body.addView(Ui.btn(this, "🔁 Réécouter la question", Ui.BLUE, v -> {
            destroyRec();
            ask.run();
        }));
        if (o.canSlow) {
            body.addView(Ui.btn(this, "🐢 Listen slowly", Ui.GREY, v -> {
                destroyRec();
                sp.speakEn(o.ask2en, true, null);
            }));
        }
        body.addView(Ui.btn(this, "🎤 Answer", Ui.GREEN, v -> micAnswer(s, o, exam, nb)));
        final LinearLayout typed = new LinearLayout(this);
        typed.setOrientation(LinearLayout.VERTICAL);
        typed.setVisibility(View.GONE);
        final EditText et = new EditText(this);
        et.setHint("Écrivez votre réponse");
        et.setSingleLine(true);
        et.setTextSize(18);
        et.setBackground(Ui.outline(this, Color.WHITE, 0xFFE4E2EE, 18));
        et.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 12));
        typed.addView(et);
        typed.addView(Ui.btn(this, "Valider ✔", Ui.GREEN, v -> {
            String t = et.getText().toString().trim();
            if (t.isEmpty()) return;
            Check.Result r = Check.eval(o.target, java.util.Collections.singletonList(t), o.frAnswer);
            grade(s, o, exam, nb, r);
        }));
        body.addView(Ui.btn(this, "⌨️ Micro indisponible ? Écrire la réponse", Ui.GREY,
                v -> typed.setVisibility(typed.getVisibility() == View.GONE ? View.VISIBLE : View.GONE)));
        body.addView(typed);
        body.addView(nb);
        h.postDelayed(() -> {
            if (cur(s)) ask.run();
        }, 500);
    }

    void micAnswer(final Step s, final Oral o, final boolean exam, final Button nb) {
        listen(o.target, o.lang, new OnHeard() {
            @Override
            public void run(Check.Result r) {
                grade(s, o, exam, nb, r);
            }
        });
    }

    void grade(final Step s, final Oral o, final boolean exam, final Button nb, Check.Result r) {
        if (!cur(s) || fb == null) return;
        boolean ok = r.score >= o.min;
        boolean counted = !answered;
        boolean secondChance = false;
        if (counted) {
            if (ok || attempts >= 1) {
                answered = true;
                score(ok, exam);
            } else {
                attempts++;
                secondChance = true;   // première tentative ratée : on ne note pas, on laisse réessayer
            }
        }
        nb.setText("Next ➜");
        String heard = "You said: « " + (r.heard.isEmpty() ? "…" : r.heard) + " »\n";
        if (ok) {
            fb.setTextColor(Ui.GREEN);
            fb.setText(heard + "✅ Correct!" + (counted ? "" : " (déjà noté)"));
            sp.speakEn("Correct! Well done.", false, () -> autoNext(s));
        } else if (secondChance) {
            fb.setTextColor(Color.rgb(224, 138, 0));
            fb.setText(heard + "🙂 Presque ! Vous avez une 2e chance : appuyez sur 🎤 et répétez doucement.");
            sp.speakEn("Almost. Try once more.", false, null);
        } else {
            fb.setTextColor(Ui.RED);
            fb.setText(heard + "❌ Not quite. Expected answer: " + o.target
                    + "\nAppuyez sur 🎤 pour vous entraîner ou sur Suivant.");
            if (o.frAnswer) sp.speakEn("Not quite. The answer is:", false, () -> sp.speakFr(o.target, null));
            else sp.speakEn("Not quite. Listen:", false, () -> sp.speakEn(o.target, true, null));
        }
    }

    void regen(int from, List<String[]> source, String phase) {
        List<Step> qs = buildQuiz(source, c.all(), phase);
        for (int i = 0; i < qs.size(); i++) steps.set(from + i, qs.get(i));
        okNow = 0;
        totNow = 0;
        pos = from;
        lastPct = 0;
        show();
    }

    void showQuizResult(final Step s) {
        final int note = okNow * PTS;
        final boolean pass = note >= PASS;
        body.addView(Ui.text(this, "Résultat de l'interrogation", 24, Ui.BLUE, true));
        body.addView(Ui.text(this, "Note : " + note + "/20", 34, pass ? Ui.GREEN : Ui.RED, true));
        body.addView(Ui.text(this, okNow + " bonnes réponses sur " + QN + "  •  minimum pour continuer : " + PASS + "/20", 16, Color.DKGRAY, false));
        if (pass) {
            quizNotes.add(note);
            body.addView(Ui.text(this, "🎉 Bravo ! Vous pouvez continuer.", 20, Ui.GREEN, true));
            sp.speakEn("Well done! You scored " + note + " out of 20. Let's continue.", false, null);
            body.addView(Ui.btn(this, "Continuer ➜", Ui.GREEN, v -> {
                okNow = 0;
                totNow = 0;
                next();
            }));
        } else {
            body.addView(Ui.text(this, "Il faut au moins " + PASS + "/20 pour continuer. Revoyez la leçon, puis refaites l'interrogation.", 18, Ui.RED, true));
            sp.speakEn("You scored " + note + " out of 20. You need " + PASS + " to continue. Try again!", false, null);
            body.addView(Ui.btn(this, "🔁 Refaire l'interrogation", Ui.ORANGE, v ->
                    regen(s.from, c.notions.get(s.notion).items, "Interrogation")));
            body.addView(Ui.btn(this, "📖 Revoir la leçon de cette notion", Ui.BLUE, v -> {
                okNow = 0;
                totNow = 0;
                pos = Math.max(0, s.from - 1 - c.notions.get(s.notion).items.size());
                show();
            }));
        }
        body.addView(Ui.btn(this, "🏠 Retour au menu", Ui.GREY, v -> finish()));
    }

    void showResult(final Step s) {
        final int note = okNow * PTS;
        final boolean pass = note >= PASS;
        examNote = note;
        Prefs.saveResult(this, ci, note * 5);
        body.addView(Ui.text(this, "Résultats du chapitre", 26, Ui.BLUE, true));
        for (int i = 0; i < quizNotes.size(); i++)
            body.addView(Ui.text(this, "Interrogation " + (i + 1) + " : " + quizNotes.get(i) + "/20", 17, Color.DKGRAY, false));
        body.addView(Ui.text(this, "Examen : " + note + "/20", 34, pass ? Ui.GREEN : Ui.RED, true));
        if (pass) {
            body.addView(Ui.text(this, "🎉 Chapitre validé ! Passez au suivant.", 20, Ui.GREEN, true));
            sp.speakEn("Congratulations! You passed the exam with " + note + " out of 20.", false, null);
        } else {
            body.addView(Ui.text(this, "Il faut " + PASS + "/20 pour valider. Refaites l'examen pour progresser.", 18, Ui.RED, true));
            sp.speakEn("You scored " + note + " out of 20. You need " + PASS + ". Keep practicing and try again!", false, null);
            body.addView(Ui.btn(this, "🔁 Refaire l'examen", Ui.ORANGE, v -> regen(s.from, c.all(), "Examen")));
        }
        body.addView(Ui.btn(this, "🔁 Refaire tout le chapitre", Ui.BLUE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent again = new Intent(LessonActivity.this, LessonActivity.class);
                again.putExtra("ch", ci);
                finish();
                startActivity(again);
            }
        }));
        body.addView(Ui.btn(this, "🏠 Retour au menu", Ui.GREY, v -> finish()));
    }

    // ---------- reconnaissance vocale ----------
    int sessionId;          // change à chaque nouvelle écoute : les anciens minuteurs et rappels sont ignorés
    String accText = "";    // ce que l'utilisateur a dit jusqu'ici (il peut parler lentement, en plusieurs fois)
    String partialText = "";
    long lastEvent;         // dernier moment où l'utilisateur a parlé

    void killRec() {
        if (rec != null) {
            try {
                rec.cancel();
                rec.destroy();
            } catch (Exception e) {
                // ignoré
            }
            rec = null;
        }
    }

    void destroyRec() {
        killRec();
        sessionId++;
    }

    void listen(final String target, final OnHeard cb) {
        listen(target, "en-US", cb);
    }

    MicView mic;
    TextView board;   // petit tableau noir : ce que l'appli entend vraiment
    OnHeard dlgCb;
    String dlgTarget;
    boolean dlgFr;
    int retryBusy;
    boolean dialogTried;   // la fenêtre vocale Google a déjà servi de secours pour cette tentative

    void micState(int st) {
        if (mic != null) mic.setState(st);
    }

    void msg(String text, int color) {
        if (fb == null) return;
        fb.setTextColor(color);
        fb.setText(text);
    }

    void attachMic() {
        if (mic != null && mic.getParent() != null) return;
        mic = new MicView(this);
        android.view.ViewGroup g = body;
        int idx = body.getChildCount();
        if (fb != null && fb.getParent() instanceof android.view.ViewGroup) {
            g = (android.view.ViewGroup) fb.getParent();
            idx = g.indexOfChild(fb);
        }
        g.addView(mic, idx, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 110)));
        board = new TextView(this);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xFF1F2623);
        bg.setCornerRadius(Ui.dp(this, 10));
        bg.setStroke(Ui.dp(this, 5), 0xFF9A6B3A);   // cadre en bois
        board.setBackground(bg);
        board.setTextColor(Color.WHITE);
        board.setTypeface(android.graphics.Typeface.create("casual", android.graphics.Typeface.NORMAL));
        board.setTextSize(26);
        board.setGravity(Gravity.CENTER);
        board.setMinHeight(Ui.dp(this, 90));
        int pd = Ui.dp(this, 14);
        board.setPadding(pd, pd, pd, pd);
        board.setText("✍️ Ici s'écrit ce que j'entends");
        board.setTextColor(0x88FFFFFF);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bl.setMargins(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
        g.addView(board, idx + 1, bl);
    }

    // écrit à la craie blanche ce que la reconnaissance a entendu
    void chalk(String t) {
        if (board == null) return;
        if (t == null || t.trim().isEmpty()) {
            board.setTextColor(0x88FFFFFF);
            board.setText("… (rien entendu)");
        } else {
            board.setTextColor(Color.WHITE);
            board.setText(t.trim());
        }
    }

    // nouvelle écoute demandée par l'utilisateur
    void listen(final String target, final String lang, final OnHeard cb) {
        sessionId++;
        accText = "";
        partialText = "";
        retryBusy = 0;
        lastEvent = System.currentTimeMillis();
        listenInner(target, lang, cb);
    }

    static String altLang(String lang) {
        return lang.equals("en-US") ? "en-GB" : lang.equals("en-GB") ? "en-US" : lang;
    }

    // relance l'écoute sans effacer ce qui a déjà été dit
    void restart(final String target, final String lang, final OnHeard cb, final int sid, long delay) {
        killRec();
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (sid == sessionId) listenInner(target, lang, cb);
            }
        }, delay);
    }

    List<String> candidates(List<String> alts, String extra) {
        ArrayList<String> out = new ArrayList<String>();
        String full = (accText + " " + (extra == null ? "" : extra)).trim();
        if (!full.isEmpty()) out.add(full);
        if (alts != null) out.addAll(alts);
        return out;
    }

    // l'utilisateur a fini (silence assez long, ou réponse déjà parfaite) : on juge
    void finishHeard(String target, String lang, OnHeard cb, List<String> alts) {
        killRec();
        sessionId++;
        if (lb != null) lb.setVisibility(View.INVISIBLE);
        chalk(accText);
        Check.Result r = Check.eval(target, candidates(alts, null), lang.startsWith("fr"));
        dialogTried = false;
        micState(r.score >= 0.6 ? MicView.GOOD : MicView.BAD);
        cb.run(r);
    }

    void listenInner(final String target, final String lang, final OnHeard cb) {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            afterPerm = new Runnable() {
                @Override
                public void run() {
                    listen(target, lang, cb);
                }
            };
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
            return;
        }
        attachMic();
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            listenDialog(target, lang, cb);
            return;
        }
        sp.stop();
        killRec();
        final int sid = sessionId;
        final boolean fr = lang.startsWith("fr");
        final long waitMs = Prefs.waitSec(this) * 1000L;
        micState(MicView.LISTEN);
        rec = SpeechRecognizer.createSpeechRecognizer(this);
        final boolean[] early = {false};
        rec.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(android.os.Bundle p) {
                if (sid != sessionId) return;
                micState(MicView.LISTEN);
                if (accText.isEmpty()) {
                    msg("🎤 Speak now… (parlez maintenant)", Ui.BLUE);
                    if (board != null) {
                        board.setTextColor(0x88FFFFFF);
                        board.setText("✍️ Ici s'écrit ce que j'entends");
                    }
                }
            }

            @Override
            public void onBeginningOfSpeech() {
                if (sid != sessionId) return;
                lastEvent = System.currentTimeMillis();
                micState(MicView.SPEAK);
                msg("👂 I hear you… (je vous entends)", Ui.GREEN);
            }

            @Override
            public void onRmsChanged(float v) {
                if (sid == sessionId && mic != null) mic.level(v);
            }

            @Override public void onBufferReceived(byte[] b) { }

            @Override
            public void onEndOfSpeech() {
                if (sid != sessionId) return;
                micState(MicView.LISTEN);
                msg("⏳ J'attends la suite… (" + Prefs.waitSec(LessonActivity.this) + " s de silence avant de valider)", Ui.BLUE);
            }

            @Override
            public void onPartialResults(android.os.Bundle p) {
                if (sid != sessionId) return;
                ArrayList<String> l = p.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (l == null || l.isEmpty() || l.get(0).isEmpty()) return;
                lastEvent = System.currentTimeMillis();
                partialText = l.get(0);
                String shown = (accText + " " + partialText).trim();
                msg("👂 « " + shown + " »", Ui.GREEN);
                chalk(shown);
                // réponse déjà parfaite : on n'attend pas la fin du silence
                if (!early[0] && Check.eval(target, candidates(l, partialText), fr).score >= 0.95) {
                    early[0] = true;
                    accText = shown;
                    partialText = "";
                    finishHeard(target, lang, cb, l);
                }
            }

            @Override public void onEvent(int t, android.os.Bundle p) { }

            @Override
            public void onError(int e) {
                if (sid != sessionId) return;
                if (lb != null) lb.setVisibility(View.INVISIBLE);
                if (e == SpeechRecognizer.ERROR_RECOGNIZER_BUSY && retryBusy < 1) {
                    retryBusy++;
                    restart(target, lang, cb, sid, 400);
                    return;
                }
                retryBusy = 0;
                if (e == SpeechRecognizer.ERROR_NO_MATCH || e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                    long now = System.currentTimeMillis();
                    if (!partialText.isEmpty()) {
                        accText = (accText + " " + partialText).trim();
                        partialText = "";
                        lastEvent = now;
                    }
                    boolean spoke = !accText.isEmpty();
                    if (now - lastEvent < waitMs) {
                        // encore dans le temps de silence permis : on continue d'écouter
                        if (spoke) {
                            chalk(accText);
                            msg("⏳ J'attends la suite… (silence de " + Prefs.waitSec(LessonActivity.this) + " s avant de valider)", Ui.BLUE);
                            armTimer(target, lang, cb, sid, waitMs);
                        } else {
                            msg("🔁 Je réécoute… parlez maintenant. (I'm listening)", Ui.BLUE);
                        }
                        restart(target, spoke ? lang : altLang(lang), cb, sid, 150);
                        return;
                    }
                    if (spoke) {
                        finishHeard(target, lang, cb, null);
                        return;
                    }
                }
                if (e == SpeechRecognizer.ERROR_NO_MATCH && !dialogTried) {
                    // le service intégré n'entend rien : fenêtre vocale de Google, plus fiable
                    dialogTried = true;
                    destroyRec();
                    listenDialog(target, lang, cb);
                    return;
                }
                if (e == SpeechRecognizer.ERROR_NO_MATCH) {
                    chalk("");
                    micState(MicView.BAD);
                    msg("❌ I didn't understand the sound. Speak louder and slower, then tap 🎤 again.\n(Son non compris : parlez plus fort et plus lentement, micro près de la bouche. Si vous avez des écouteurs, retirez-les.)", Ui.RED);
                } else if (e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                    chalk("");
                    micState(MicView.BAD);
                    msg("🔇 I heard nothing. Tap 🎤 and speak. (Je n'ai rien entendu.)", Ui.RED);
                } else if (e == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                    micState(MicView.BAD);
                    msg("Micro refusé : activez la permission Microphone dans les paramètres de l'application.", Ui.RED);
                } else {
                    // réseau, langue indisponible, service absent… : fenêtre vocale Google
                    destroyRec();
                    listenDialog(target, lang, cb);
                }
            }

            @Override
            public void onResults(android.os.Bundle res) {
                if (sid != sessionId) return;
                retryBusy = 0;
                if (lb != null) lb.setVisibility(View.INVISIBLE);
                ArrayList<String> l = res.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                String best = (l == null || l.isEmpty()) ? "" : l.get(0).trim();
                partialText = "";
                if (!best.isEmpty()) {
                    accText = (accText + " " + best).trim();
                    lastEvent = System.currentTimeMillis();
                }
                chalk(accText);
                Check.Result r = Check.eval(target, candidates(l, null), fr);
                if (r.score >= 0.95 || accText.isEmpty()) {
                    if (accText.isEmpty()) {
                        // rien reconnu : même traitement que NO_MATCH
                        onError(SpeechRecognizer.ERROR_NO_MATCH);
                        return;
                    }
                    finishHeard(target, lang, cb, l);
                    return;
                }
                // pas encore parfait : l'utilisateur parle peut-être lentement, on attend la fin du silence
                msg("⏳ J'attends la suite… « " + accText + " » (silence de " + Prefs.waitSec(LessonActivity.this) + " s avant de valider)", Ui.BLUE);
                micState(MicView.LISTEN);
                armTimer(target, lang, cb, sid, waitMs);
                restart(target, lang, cb, sid, 150);
            }
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH);   // meilleur pour les mots et phrases courtes
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, lang);
        i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2500);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2000);
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 8);
        // aide la reconnaissance : on lui indique la phrase attendue (Android 13+, ignoré avant)
        ArrayList<String> bias = new ArrayList<String>();
        bias.add(target);
        i.putExtra("android.speech.extra.BIASING_STRINGS", bias);
        // pas de EXTRA_PREFER_OFFLINE : sinon échec quand la langue hors ligne n'est pas installée
        if (accText.isEmpty()) msg("🎤 Speak now… (parlez maintenant)", Ui.BLUE);
        rec.startListening(i);
    }

    // minuteur : si plus rien n'est dit pendant le temps réglé, on valide ou on refuse ce qui a été dit
    void armTimer(final String target, final String lang, final OnHeard cb, final int sid, long waitMs) {
        final long marker = lastEvent;
        long delay = Math.max(200, waitMs - (System.currentTimeMillis() - marker) + 100);
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (sid == sessionId && lastEvent == marker && !accText.isEmpty()) finishHeard(target, lang, cb, null);
            }
        }, delay);
    }

    // solution de secours : la fenêtre vocale de Google (fonctionne même quand le service intégré échoue)
    void listenDialog(String target, String lang, OnHeard cb) {
        dlgCb = cb;
        dlgTarget = target;
        dlgFr = lang.startsWith("fr");
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang);
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, dlgFr ? "Parlez en français" : "Speak English");
        try {
            startActivityForResult(i, 2);
        } catch (Exception e) {
            micState(MicView.BAD);
            msg("Reconnaissance vocale indisponible. Vérifiez internet et que l'application Google est installée, ou utilisez le bouton ⌨️ pour écrire.", Ui.RED);
        }
    }

    @Override
    protected void onActivityResult(int rc, int res, Intent data) {
        super.onActivityResult(rc, res, data);
        if (rc != 2) return;
        dialogTried = false;
        OnHeard cb = dlgCb;
        dlgCb = null;
        ArrayList<String> l = data == null ? null : data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (res == RESULT_OK && l != null && !l.isEmpty() && cb != null) {
            chalk(l.get(0));
            Check.Result r = Check.eval(dlgTarget, l, dlgFr);
            micState(r.score >= 0.6 ? MicView.GOOD : MicView.BAD);
            cb.run(r);
        } else {
            micState(MicView.BAD);
            msg("🔇 I heard nothing. Tap 🎤 and try again. (Rien entendu, réessayez.)", Ui.RED);
        }
    }

    @Override
    public void onRequestPermissionsResult(int rc, String[] p, int[] g) {
        if (rc == 1) {
            if (g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED && afterPerm != null) {
                Runnable r = afterPerm;
                afterPerm = null;
                r.run();
            } else if (fb != null) {
                fb.setText("Micro refusé : activez la permission Microphone dans les paramètres de l'application.");
            }
        }
    }
}
