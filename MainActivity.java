package com.sossou.anglais;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout body, grid;
    Speaker sp;
    String query = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = new Speaker(this);
        if (!Prefs.welcomed(this)) startActivity(new Intent(this, WelcomeActivity.class));
        FrameLayout root = new FrameLayout(this);
        body = new LinearLayout(this);
        ScrollView sv = Ui.page(this, body);
        body.setPadding(Ui.dp(this, 18), Ui.dp(this, 36), Ui.dp(this, 18), Ui.dp(this, 120));
        root.addView(sv);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 68), Gravity.BOTTOM);
        lp.setMargins(Ui.dp(this, 22), 0, Ui.dp(this, 22), Ui.dp(this, 18));
        root.addView(nav(sv), lp);
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        build();
    }

    @Override
    protected void onDestroy() {
        sp.shutdown();
        super.onDestroy();
    }

    View nav(final ScrollView sv) {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackground(Ui.shape(this, Ui.DARK, 34));
        String[] ic = {"🏠", "📈", "⏰", "🎙️"};
        for (int i = 0; i < ic.length; i++) {
            final int k = i;
            TextView t = new TextView(this);
            t.setText(ic[i]);
            t.setTextSize(22);
            t.setGravity(Gravity.CENTER);
            t.setAlpha(i == 0 ? 1f : 0.8f);
            t.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (k == 0) sv.smoothScrollTo(0, 0);
                    else if (k == 1) showProgress();
                    else if (k == 2) startActivity(new Intent(MainActivity.this, RemindersActivity.class));
                    else chooseVoice();
                }
            });
            nav.addView(t, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        }
        return nav;
    }

    void build() {
        body.removeAllViews();
        String nm = Prefs.name(this);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        String ini = "";
        for (String w : nm.trim().split("\\s+")) if (!w.isEmpty() && ini.length() < 2) ini += w.substring(0, 1).toUpperCase(Locale.ROOT);
        TextView av = Ui.text(this, ini, 17, Ui.DARK, true);
        av.setGravity(Gravity.CENTER);
        av.setPadding(0, 0, 0, 0);
        av.setBackground(Ui.oval(Ui.YELLOW));
        head.addView(av, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Ui.dp(this, 12), 0, 0, 0);
        TextView nt = Ui.text(this, nm, 17, Ui.DARK, true);
        nt.setPadding(0, 0, 0, 0);
        nt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rename();
            }
        });
        col.addView(nt);
        TextView st = Ui.text(this, "Objectif : parler anglais en 6 mois", 12, Ui.GREY, false);
        st.setPadding(0, 0, 0, 0);
        col.addView(st);
        head.addView(col, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView bell = new TextView(this);
        bell.setText("🔔");
        bell.setTextSize(18);
        bell.setGravity(Gravity.CENTER);
        bell.setBackground(Ui.outline(this, Color.WHITE, 0xFFE4E2EE, 24));
        bell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RemindersActivity.class));
            }
        });
        head.addView(bell, new LinearLayout.LayoutParams(Ui.dp(this, 46), Ui.dp(this, 46)));
        body.addView(head);

        body.addView(Ui.text(this, "Mes leçons", 28, Ui.DARK, true));
        body.addView(Ui.btn(this, "📚 Liste de tous les chapitres", Ui.ORANGE, v -> showAllChapters()));

        int total = 0;
        int n = Course.list().size();
        for (int i = 0; i < n; i++) total += Prefs.progress(this, i);
        int avg = total / n;
        TextView gp = Ui.text(this, "Progression globale : " + avg + " %", 13, Ui.GREY, false);
        body.addView(gp);
        Bar gb = new Bar(this, Ui.BLUE, 0xFFE3DDF7);
        gb.set(0);
        gb.animateTo(avg);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 8));
        glp.setMargins(0, 0, 0, Ui.dp(this, 12));
        body.addView(gb, glp);

        EditText et = new EditText(this);
        et.setHint("Rechercher une leçon");
        et.setSingleLine(true);
        et.setText(query);
        et.setTextSize(15);
        et.setBackground(Ui.shape(this, 0xFFECEBF3, 26));
        et.setPadding(Ui.dp(this, 20), Ui.dp(this, 14), Ui.dp(this, 20), Ui.dp(this, 14));
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString();
                fillGrid();
            }
        });
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        elp.setMargins(0, Ui.dp(this, 6), 0, Ui.dp(this, 14));
        body.addView(et, elp);

        grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        body.addView(grid);
        fillGrid();
    }

    void fillGrid() {
        grid.removeAllViews();
        List<Course.Chapter> chs = Course.list();
        String q = query.toLowerCase(Locale.ROOT).trim();
        boolean any = false;
        for (int sec = 0; sec < Course.SECTION_NAMES.length; sec++) {
            int from = Course.SECTION[sec];
            int to = Math.min(Course.SECTION[sec + 1], chs.size());
            List<Integer> idx = new ArrayList<Integer>();
            for (int i = from; i < to; i++) {
                Course.Chapter c = chs.get(i);
                if (q.isEmpty() || c.title.toLowerCase(Locale.ROOT).contains(q) || c.goal.toLowerCase(Locale.ROOT).contains(q)) idx.add(i);
            }
            if (idx.isEmpty()) continue;
            any = true;
            grid.addView(Ui.text(this, Course.SECTION_NAMES[sec], 17, Ui.DARK, true));
            for (int k = 0; k < idx.size(); k += 2) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.addView(card(idx.get(k), chs.get(idx.get(k))), cardLp());
                if (k + 1 < idx.size()) row.addView(card(idx.get(k + 1), chs.get(idx.get(k + 1))), cardLp());
                else row.addView(new View(this), cardLp());
                grid.addView(row);
            }
        }
        if (!any) grid.addView(Ui.text(this, "Aucune leçon trouvée.", 15, Ui.GREY, false));
    }

    void showAllChapters() {
        final List<Course.Chapter> chs = Course.list();
        String[] items = new String[chs.size()];
        for (int i = 0; i < chs.size(); i++) {
            items[i] = (!Prefs.unlocked(this, i) ? "🔒 " : Prefs.done(this, i) ? "✔ " : "• ") + (i + 1) + ". " + chs.get(i).title
                    + " — " + Prefs.progress(this, i) + " %";
        }
        new AlertDialog.Builder(this).setTitle("Tous les chapitres (" + chs.size() + ")")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (!Prefs.unlocked(MainActivity.this, which)) {
                            Prefs.askPin(MainActivity.this, () -> {
                                build();
                                Intent in2 = new Intent(MainActivity.this, ChapterActivity.class);
                                in2.putExtra("ch", which);
                                startActivity(in2);
                            });
                            return;
                        }
                        Intent in = new Intent(MainActivity.this, ChapterActivity.class);
                        in.putExtra("ch", which);
                        startActivity(in);
                    }
                }).setNegativeButton("Fermer", null).show();
    }

    LinearLayout.LayoutParams cardLp() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        int m = Ui.dp(this, 6);
        p.setMargins(m, m, m, m);
        return p;
    }

    View card(final int i, Course.Chapter c) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int pd = Ui.dp(this, 8);
        card.setPadding(pd, pd, pd, pd);
        card.setBackground(Ui.shape(this, Course.color(i), 24));
        card.setElevation(Ui.dp(this, 5));
        card.addView(new Art(this, false, Course.color(i), Course.ICONS[i], i),
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 108)));
        Bar bar = new Bar(this, Ui.DARK, 0x55FFFFFF);
        bar.set(Prefs.progress(this, i));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 6));
        blp.setMargins(Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 8));
        card.addView(bar, blp);

        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        pill.setBackground(Ui.shape(this, Ui.DARK, 20));
        LinearLayout tx = new LinearLayout(this);
        tx.setOrientation(LinearLayout.VERTICAL);
        TextView t = Ui.text(this, c.title, 13, Color.WHITE, true);
        t.setPadding(0, 0, 0, 0);
        t.setMaxLines(2);
        t.setEllipsize(TextUtils.TruncateAt.END);
        tx.addView(t);
        TextView m = Ui.text(this, "⏱ " + Course.minutes(c) + " min", 11, 0xFF9E9EAA, false);
        m.setPadding(0, Ui.dp(this, 2), 0, 0);
        tx.addView(m);
        pill.addView(tx, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView ar = Ui.text(this, "➜", 14, Ui.DARK, true);
        ar.setGravity(Gravity.CENTER);
        ar.setPadding(0, 0, 0, 0);
        ar.setBackground(Ui.oval(Color.WHITE));
        pill.addView(ar, new LinearLayout.LayoutParams(Ui.dp(this, 30), Ui.dp(this, 30)));
        card.addView(pill);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!Prefs.unlocked(MainActivity.this, i)) {
                    Prefs.askPin(MainActivity.this, () -> {
                        build();
                        Intent in2 = new Intent(MainActivity.this, ChapterActivity.class);
                        in2.putExtra("ch", i);
                        startActivity(in2);
                    });
                    return;
                }
                Intent in = new Intent(MainActivity.this, ChapterActivity.class);
                in.putExtra("ch", i);
                startActivity(in);
            }
        });
        if (!Prefs.unlocked(this, i)) {
            card.setAlpha(0.55f);
            t.setText("🔒 " + c.title);
        }
        return card;
    }

    void showProgress() {
        StringBuilder sb = new StringBuilder();
        List<Course.Chapter> chs = Course.list();
        for (int i = 0; i < chs.size(); i++) {
            sb.append(Prefs.done(this, i) ? "✔ " : "• ").append(i + 1).append(". ").append(chs.get(i).title)
                    .append(" — ").append(Prefs.progress(this, i)).append(" %");
            if (Prefs.best(this, i) >= 0) sb.append(" (examen : ").append(Prefs.best(this, i) / 5).append("/20)");
            sb.append("\n");
        }
        new AlertDialog.Builder(this).setTitle("Ma progression").setMessage(sb.toString())
                .setPositiveButton("OK", null).show();
    }

    // menu : on choisit séparément qui fait le cours (anglais) et qui explique en français
    void chooseVoice() {
        String[] items = {
                "🇬🇧 Voix du cours (anglais) : " + Speaker.VOICE_NAMES[Prefs.voice(this)],
                "🇫🇷 Voix d'explication (français) : " + Speaker.VOICE_NAMES[Prefs.voiceFr(this)],
                "⏱️ Silence avant de valider ma prononciation : " + Prefs.waitSec(this) + " s"};
        new AlertDialog.Builder(this).setTitle("Voix du professeur")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (which == 2) pickWait();
                        else pickVoice(which == 1);
                    }
                }).setPositiveButton("OK", null).show();
    }

    // temps de silence attendu après que l'utilisateur a parlé, avant que l'appli valide ou refuse
    void pickWait() {
        final int[] vals = {3, 5, 8, 10, 15, 20, 30, 45, 60};
        String[] labels = new String[vals.length];
        int cur = 0;
        for (int i = 0; i < vals.length; i++) {
            labels[i] = vals[i] + " secondes";
            if (vals[i] <= Prefs.waitSec(this)) cur = i;
        }
        new AlertDialog.Builder(this).setTitle("Silence avant de valider")
                .setSingleChoiceItems(labels, cur, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        Prefs.setWaitSec(MainActivity.this, vals[which]);
                    }
                }).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        chooseVoice();
                    }
                }).show();
    }

    void pickVoice(final boolean french) {
        String[] names = Speaker.VOICE_NAMES;
        new AlertDialog.Builder(this)
                .setTitle(french ? "Voix qui explique en français" : "Voix qui fait le cours en anglais")
                .setSingleChoiceItems(names, french ? Prefs.voiceFr(this) : Prefs.voice(this), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (french) {
                            Prefs.setVoiceFr(MainActivity.this, which);
                            sp.speakFr("Bonjour ! Je vais vous expliquer le cours en français.", null);
                        } else {
                            Prefs.setVoice(MainActivity.this, which);
                            sp.speakEn("Hello! I am your English teacher.", false, null);
                        }
                        final int pick = which;
                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                String m = null;
                                if (!french && pick >= 4 && !sp.africanFound)
                                    m = "Aucune voix à accent africain n'est installée sur ce téléphone.\n\nAppuyez sur « Installer la voix », puis choisissez English (Nigeria) et téléchargez-la. En attendant, l'anglais standard est utilisé.";
                                else if ((french || pick < 4) && !sp.exact)
                                    m = (pick == 0 || pick == 1 || pick == 4 ? "Aucune voix masculine " : "Aucune autre voix ") + (french ? "française" : "anglaise") + " n'est installée.\n\nAppuyez sur « Installer la voix », puis téléchargez une voix " + (french ? "French." : "English.");
                                if (m != null) offerVoiceInstall(m);
                            }
                        }, 600);
                    }
                }).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        chooseVoice();
                    }
                }).show();
    }

    // ouvre directement l'écran Google pour télécharger les voix (Android ne permet pas l'installation silencieuse)
    void offerVoiceInstall(String msg) {
        new AlertDialog.Builder(this).setTitle("Voix manquante").setMessage(msg)
                .setPositiveButton("Installer la voix", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        try {
                            startActivity(new Intent(android.speech.tts.TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA));
                        } catch (Exception e) {
                            try {
                                startActivity(new Intent("com.android.settings.TTS_SETTINGS"));
                            } catch (Exception e2) {
                                android.widget.Toast.makeText(MainActivity.this,
                                        "Ouvrez Réglages > Synthèse vocale > Google > Installer les données vocales.",
                                        android.widget.Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                }).setNegativeButton("Plus tard", null).show();
    }

    void rename() {
        final EditText et = new EditText(this);
        et.setText(Prefs.name(this));
        new AlertDialog.Builder(this).setTitle("Votre nom").setView(et)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        String s = et.getText().toString().trim();
                        if (!s.isEmpty()) Prefs.setName(MainActivity.this, s);
                        build();
                    }
                }).setNegativeButton("Annuler", null).show();
    }
}
