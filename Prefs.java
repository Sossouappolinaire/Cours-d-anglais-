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
        return ch <= 0 || done(c, ch - 1);
    }

    static String lockMsg(Context c, int ch) {
        return "🔒 Chapitre verrouillé. Réussissez d'abord l'examen de fin du chapitre " + ch
                + " (18/20 minimum) pour passer à celui-ci.";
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
