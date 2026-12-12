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
    LinearLayout body;
    TextView fb;
    Runnable afterPerm;
    boolean answered;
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
        fb = null;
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
        lb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        lb.setIndeterminate(true);
        lb.setVisibility(View.INVISIBLE);
        body.addView(lb, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 6)));
    }

    void next() {
        if (pos < steps.size() - 1) {
            pos++;
            show();
        }
    }

    void showHead(final Step s) {
        body.addView(Ui.text(this, s.title, 24, Ui.BLUE, true));
        TextView tv = Ui.text(this, "🧑‍🏫 " + s.sub, 16, Ui.DARK, false);
        tv.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        tv.setBackground(Ui.shape(this, 0xFFEFEAFB, 20));
        body.addView(tv);
        body.addView(Ui.btn(this, "🔊 Réécouter l'explication", Ui.BLUE, v -> sp.speakFr(s.sub, null)));
        body.addView(Ui.btn(this, "Commencer ➜", Ui.GREEN, v -> next()));
        h.postDelayed(() -> {
            if (pos < steps.size() && steps.get(pos) == s) sp.speakFr(s.sub, null);
        }, 500);
    }

    void showTeach(final Step s) {
        body.addView(new Art(this, true, Course.color(ci), Course.ICONS[ci], pos),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 130)));
        body.addView(Ui.text(this, "📖 Leçon", 14, Ui.BLUE, true));
        body.addView(Ui.text(this, "🇬🇧 En anglais :", 13, Ui.GREY, false));
        body.addView(Ui.text(this, shown(s.item), 32, Ui.BLUE, true));
        body.addView(Ui.text(this, "🇫🇷 En français : " + s.item[1], 18, Ui.GREY, false));
        fb = Ui.text(this, "Écoutez, puis appuyez sur 🎤 pour répéter.", 16, Color.DKGRAY, false);
        body.addView(fb);
        body.addView(Ui.btn(this, "🔊 Écouter", Ui.BLUE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sp.speakEn(say(s.item), false, null);
            }
        }));
        body.addView(Ui.btn(this, "🧑‍🏫 Explication + prononciation", Ui.GREEN, v -> lessonSpeech(s.item)));
        body.addView(Ui.btn(this, "🐢 Écouter lentement", Ui.GREY, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sp.speakEn(say(s.item), true, null);
            }
        }));
        body.addView(Ui.btn(this, "🎤 Répéter", Ui.GREEN, new View.OnClickListener() {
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
        body.addView(Ui.btn(this, "Suivant ➜", Ui.ORANGE, new View.OnClickListener() {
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
        String fr;
        if (it[1].startsWith("Lettre ")) {
            int d = it[1].indexOf("—");
            String rest = d >= 0 ? it[1].substring(d + 1).trim() : "";
            fr = "La lettre " + it[1].charAt(7) + ", comme dans " + rest + ".";
        } else {
            fr = "En français, cela veut dire : " + it[1] + ".";
        }
        sp.speakFr(fr + " Voici la prononciation en anglais.", () ->
                sp.speakEn(say(it), false, () -> sp.speakFr("À vous maintenant. Répétez.", null)));
    }

    void teachFeedback(Check.Result r, final String[] it) {
        if (fb == null) return;
        String t = "Vous avez dit : « " + (r.heard.isEmpty() ? "…" : r.heard) + " »\n";
        if (r.score >= 0.8) {
            fb.setTextColor(Ui.GREEN);
            fb.setText(t + "✅ Excellent ! Bonne prononciation.");
            sp.speakFr("Très bien. C'est correct.", null);
        } else {
            fb.setTextColor(Ui.RED);
            String m = r.missed.isEmpty() ? "" : "\nÀ retravailler : " + String.join(", ", r.missed);
            fb.setText(t + "❌ Pas tout à fait." + m + "\nÉcoutez la bonne prononciation, puis répétez.");
            sp.speakFr("Pas tout à fait. Écoutez bien.", new Runnable() {
                @Override
                public void run() {
                    sp.speakEn(say(it), true, new Runnable() {
                        @Override
                        public void run() {
                            sp.speakEn(say(it), false, new Runnable() {
                                @Override
                                public void run() {
                                    sp.speakFr("À vous. Répétez.", null);
                                }
                            });
                        }
                    });
                }
            });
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

        final Button nb = Ui.btn(this, "Suivant ➜", Ui.ORANGE, new View.OnClickListener() {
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
            body.addView(Ui.btn(this, "🔊 Écouter", Ui.BLUE, v -> sp.speakEn(s.item[0], false, null)));
            body.addView(Ui.btn(this, "🐢 Écouter lentement", Ui.GREY, v -> sp.speakEn(s.item[0], true, null)));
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
                if (ok) sp.speakFr("Bien écrit.", null);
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
            body.addView(Ui.text(this, shown(s.item), 30, Ui.BLUE, true));
            body.addView(Ui.text(this, "= " + s.item[1], 17, Ui.GREY, false));
            body.addView(fb);
            body.addView(Ui.btn(this, "🔊 Écouter le modèle", Ui.BLUE, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    sp.speakEn(say(s.item), false, null);
                }
            }));
            body.addView(Ui.btn(this, "🎤 Parler", Ui.GREEN, new View.OnClickListener() {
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
                            fb.setText("Vous avez dit : « " + (r.heard.isEmpty() ? "…" : r.heard) + " »\n"
                                    + (ok ? "✅ Bien prononcé !" : "❌ À améliorer. Réessayez ou passez à la suite."));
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
            body.addView(Ui.btn(this, "🔊 Écouter", Ui.BLUE, new View.OnClickListener() {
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
                    if (ok) sp.speakFr("Bonne réponse.", null);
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
        double min = 0.8;       // score minimal pour réussir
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
                o.min = 0.6;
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
                o.min = 0.99;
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
            body.addView(Ui.btn(this, "🐢 Écouter lentement", Ui.GREY, v -> {
                destroyRec();
                sp.speakEn(o.ask2en, true, null);
            }));
        }
        body.addView(Ui.btn(this, "🎤 Répondre", Ui.GREEN, v -> micAnswer(s, o, exam, nb)));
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
        boolean first = !answered;
        if (first) {
            answered = true;
            score(ok, exam);
        }
        nb.setText("Suivant ➜");
        String heard = "Vous avez dit : « " + (r.heard.isEmpty() ? "…" : r.heard) + " »\n";
        if (ok) {
            fb.setTextColor(Ui.GREEN);
            fb.setText(heard + "✅ Correct !" + (first ? "" : " (la première réponse est celle qui compte)"));
            sp.speakEn("Correct! Well done.", false, null);
        } else {
            fb.setTextColor(Ui.RED);
            fb.setText(heard + "❌ Pas tout à fait. Réponse attendue : " + o.target
                    + "\nAppuyez sur 🎤 pour réessayer" + (first ? "." : " ou sur Suivant."));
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
    void destroyRec() {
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

    void listen(final String target, final OnHeard cb) {
        listen(target, "en-US", cb);
    }

    void listen(final String target, final String lang, final OnHeard cb) {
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
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            if (fb != null) fb.setText("La reconnaissance vocale n'est pas disponible sur cet appareil (installez ou activez Google). Utilisez le bouton ⌨️ pour écrire votre réponse.");
            return;
        }
        sp.stop();
        destroyRec();
        rec = SpeechRecognizer.createSpeechRecognizer(this);
        rec.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(android.os.Bundle p) { }
            @Override public void onBeginningOfSpeech() { }
            @Override public void onRmsChanged(float v) { }
            @Override public void onBufferReceived(byte[] b) { }
            @Override public void onEndOfSpeech() { }
            @Override public void onPartialResults(android.os.Bundle p) { }
            @Override public void onEvent(int t, android.os.Bundle p) { }

            @Override
            public void onError(int e) {
                if (lb != null) lb.setVisibility(View.INVISIBLE);
                if (fb == null) return;
                fb.setTextColor(Ui.RED);
                if (e == SpeechRecognizer.ERROR_NETWORK || e == SpeechRecognizer.ERROR_NETWORK_TIMEOUT
                        || e == 12 || e == 13)
                    fb.setText("Reconnaissance vocale indisponible hors ligne. Connectez-vous à internet, ou téléchargez la langue hors connexion dans les réglages vocaux de Google. Vous pouvez aussi écrire votre réponse avec le bouton ⌨️.");
                else
                    fb.setText("Je n'ai rien entendu. Appuyez sur 🎤 et parlez clairement.");
            }

            @Override
            public void onResults(android.os.Bundle res) {
                if (lb != null) lb.setVisibility(View.INVISIBLE);
                ArrayList<String> l = res.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                cb.run(Check.eval(target, l, lang.startsWith("fr")));
            }
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang);
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
        if (fb != null) {
            fb.setTextColor(Color.DKGRAY);
            fb.setText("🎤 Je vous écoute… parlez maintenant.");
        }
        if (lb != null) lb.setVisibility(View.VISIBLE);
        rec.startListening(i);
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
