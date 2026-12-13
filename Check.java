package com.sossou.anglais;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class Check {
    static class Result {
        double score;
        String heard = "";
        List<String> missed = new ArrayList<String>();
    }

    static final String[] NUM = {"zero", "one", "two", "three", "four", "five", "six", "seven", "eight",
            "nine", "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen",
            "seventeen", "eighteen", "nineteen", "twenty", "thirty", "forty", "fifty", "hundred"};

    static final String[] NUMF = {"zero", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit",
            "neuf", "dix", "onze", "douze", "treize", "quatorze", "quinze", "seize",
            "dix sept", "dix huit", "dix neuf", "vingt", "trente", "quarante", "cinquante", "cent"};

    static String norm(String s) {
        return norm(s, false);
    }

    static String norm(String s, boolean fr) {
        s = s.toLowerCase(Locale.ROOT).replace("\u2019", "'").replace("\u0153", "oe").replace("\u00e6", "ae");
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        s = s.replace("-", " ").replaceAll("[^a-z0-9' ]", " ").replaceAll("\\s+", " ").trim();
        StringBuilder sb = new StringBuilder();
        for (String w : s.split(" ")) {
            if (w.matches("\\d+")) {
                int n = Integer.parseInt(w);
                String[] T = fr ? NUMF : NUM;
                if (n <= 20) w = T[n];
                else if (n == 30) w = fr ? "trente" : "thirty";
                else if (n == 40) w = fr ? "quarante" : "forty";
                else if (n == 50) w = fr ? "cinquante" : "fifty";
                else if (n == 100) w = fr ? "cent" : "hundred";
            }
            sb.append(w).append(' ');
        }
        return sb.toString().trim();
    }

    static Result eval(String target, List<String> heard) {
        return eval(target, heard, false);
    }

    static String compact(String s) {
        return s.replace(" ", "").replace("'", "");
    }

    static String stem(String w) {
        w = w.replace("'", "");
        if (w.length() > 3 && w.endsWith("s")) return w.substring(0, w.length() - 1);
        return w;
    }

    // deux mots « assez proches » : accent, prononciation approximative ou petite erreur de la reconnaissance
    static boolean close(String w, String x) {
        if (w.equals(x) || stem(w).equals(stem(x))) return true;
        // le « h » du début n'est pas prononcé par beaucoup de francophones (hi / i, hello / ello)
        if (w.startsWith("h") && w.length() > 1 && w.substring(1).equals(x)) return true;
        if (x.startsWith("h") && x.length() > 1 && x.substring(1).equals(w)) return true;
        int n = Math.max(w.length(), x.length());
        int tol = n >= 8 ? 2 : n >= 4 ? 1 : 0;
        if (n == 3 && w.charAt(0) == x.charAt(0) && w.length() == x.length()) tol = 1;
        return tol > 0 && lev(w, x) <= tol;
    }

    static Result eval(String target, List<String> heard, boolean fr) {
        Result best = null;
        String nt = norm(target, fr);
        String[] tw = nt.split(" ");
        if (heard != null) {
            for (String h : heard) {
                String nh = norm(h, fr);
                String[] hws = nh.split(" ");
                Result r = new Result();
                r.heard = h;
                int ok = 0;
                for (String w : tw) {
                    boolean m = false;
                    for (String x : hws) {
                        if (close(w, x)) {
                            m = true;
                            break;
                        }
                    }
                    if (m) ok++;
                    else r.missed.add(w);
                }
                r.score = (double) ok / tw.length;
                // mots collés ou séparés autrement (« ice cream » / « icecream »)
                String ct = compact(nt), ch = compact(nh);
                if (ct.length() >= 3 && lev(ct, ch) <= (ct.length() >= 8 ? 2 : 1)) {
                    r.score = 1.0;
                    r.missed.clear();
                }
                if (best == null || r.score > best.score) best = r;
            }
        }
        if (best == null) {
            best = new Result();
            best.missed.addAll(Arrays.asList(tw));
        }
        return best;
    }

    static int lev(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[b.length()];
    }
}
