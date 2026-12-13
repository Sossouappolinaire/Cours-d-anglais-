package com.sossou.anglais;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

public class Prefs {
    static SharedPreferences p(Context c) {
        return c.getSharedPreferences("anglais", Context.MODE_PRIVATE);
    }

    static String name(Context c) {
        return p(c).getString("name", "Sossou Constant");
    }

    static void setName(Context c, String n) {
        p(c).edit().putString("name", n).apply();
    }

    // 0 homme adulte, 1 garçon, 2 femme adulte, 3 fille
    static int voice(Context c) {
        return p(c).getInt("voice", 2);
    }

    static void setVoice(Context c, int v) {
        p(c).edit().putInt("voice", v).apply();
    }

    // vitesse de la voix du professeur (1.0 = normale) : lent 0.5 ... rapide 1.7
    static final float[] SPEEDS = {0.5f, 0.65f, 0.8f, 1.0f, 1.2f, 1.4f, 1.7f};

    static int speedIdx(Context c) {
        return Math.max(0, Math.min(SPEEDS.length - 1, p(c).getInt("speedIdx", 3)));
    }

    static float speed(Context c) {
        return SPEEDS[speedIdx(c)];
    }

    static void setSpeedIdx(Context c, int i) {
        p(c).edit().putInt("speedIdx", Math.max(0, Math.min(SPEEDS.length - 1, i))).apply();
    }

    static String speedLabel(Context c) {
        return Math.round(speed(c) * 100) + " %";
    }

    static Set<String> times(Context c) {
        return new TreeSet<String>(p(c).getStringSet("times", new HashSet<String>()));
    }

    static void setTimes(Context c, Set<String> t) {
        p(c).edit().putStringSet("times", new HashSet<String>(t)).apply();
    }

    static boolean done(Context c, int ch) {
        return p(c).getBoolean("done" + ch, false);
    }

    // un chapitre s'ouvre seulement quand l'examen du précédent est validé (18/20)
    static boolean unlocked(Context c, int ch) {
        return ch <= 0 || p(c).getBoolean("pinUnlocked", false) || done(c, ch - 1);
    }

    // empreinte SHA-256 du code PIN à 6 chiffres (le code n'est pas écrit en clair dans l'appli)
    static final String PIN_HASH = "779beda834128503a46f33baa54a23721fac4ca53bba01952d9eb0ab234bea4b";

    static boolean tryPin(Context c, String pin) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(pin.trim().getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            if (sb.toString().equals(PIN_HASH)) {
                p(c).edit().putBoolean("pinUnlocked", true).apply();
                return true;
            }
        } catch (Exception e) {
            // ignoré
        }
        return false;
    }

    // fenêtre « code de déverrouillage » ; onOk est lancé quand le code est bon
    static void askPin(final android.app.Activity a, final Runnable onOk) {
        final android.widget.EditText et = new android.widget.EditText(a);
        et.setHint("Code à 6 chiffres");
        et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        et.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(6)});
        et.setTextSize(24);
        et.setGravity(android.view.Gravity.CENTER);
        final android.app.AlertDialog dlg = new android.app.AlertDialog.Builder(a)
                .setTitle("🔒 Cours verrouillé")
                .setMessage("Entrez le code de déverrouillage (6 chiffres) pour ouvrir tous les cours, ou réussissez l'examen du chapitre précédent.")
                .setView(et)
                .setPositiveButton("Déverrouiller", null)
                .setNegativeButton("Annuler", null)
                .create();
        dlg.setOnShowListener(x -> dlg.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (tryPin(a, et.getText().toString())) {
                dlg.dismiss();
                android.widget.Toast.makeText(a, "🔓 Tous les cours sont déverrouillés.", android.widget.Toast.LENGTH_LONG).show();
                if (onOk != null) onOk.run();
            } else {
                et.setText("");
                et.setError("Code incorrect");
            }
        }));
        dlg.show();
    }

    static String lockMsg(Context c, int ch) {
        return "🔒 Chapitre verrouillé. Réussissez d'abord l'examen de fin du chapitre " + ch
                + " (18/20 minimum), ou entrez le code de déverrouillage.";
    }

    static int best(Context c, int ch) {
        return p(c).getInt("best" + ch, -1);
    }

    static void saveResult(Context c, int ch, int pct) {
        SharedPreferences.Editor e = p(c).edit();
        if (pct > best(c, ch)) e.putInt("best" + ch, pct);
        if (pct >= 90) e.putBoolean("done" + ch, true);
        e.apply();
    }

    static boolean welcomed(Context c) {
        return p(c).getBoolean("welcomed", false);
    }

    static void setWelcomed(Context c) {
        p(c).edit().putBoolean("welcomed", true).apply();
    }

    static int maxpos(Context c, int ch) {
        return p(c).getInt("maxpos" + ch, 0);
    }

    static void setMaxpos(Context c, int ch, int v) {
        if (v > maxpos(c, ch)) p(c).edit().putInt("maxpos" + ch, v).apply();
    }

    static int progress(Context c, int ch) {
        int tot = Course.totalSteps(Course.list().get(ch));
        return Math.min(100, maxpos(c, ch) * 100 / Math.max(1, tot - 1));
    }
}
