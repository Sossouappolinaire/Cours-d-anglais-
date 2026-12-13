package com.sossou.anglais;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import java.util.Locale;

public class Speaker {
    // reçoit la portion de texte en cours de lecture (start = -1 quand la lecture est finie)
    public interface Range {
        void on(int start, int end, int total);
    }

    private TextToSpeech tts;
    private boolean ready;
    private final Context ctx;
    private final Handler h = new Handler(Looper.getMainLooper());
    private Runnable pending, whenReady;
    private int n;
    private boolean askedData;

    // suivi de la lecture (surlignage)
    private Range range;
    private String curText = "", curId = "";
    private boolean gotRange;
    private int gen;
    private float curRate = 1f;

    // résultats du dernier choix de voix
    public boolean exact;          // voix du bon genre trouvée
    public boolean africanFound;   // voix à accent africain trouvée

    // voix : 0 homme, 1 garçon, 2 femme, 3 fille, 4 homme africain, 5 femme africaine
    public static final String[] VOICE_NAMES = {"Homme adulte", "Garçon", "Femme adulte", "Fille",
            "Homme africain (Afrique de l'Ouest)", "Femme africaine (Afrique de l'Ouest)"};

    public Speaker(Context c) {
        ctx = c.getApplicationContext();
        tts = new TextToSpeech(ctx, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    ready = true;
                    tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                        @Override
                        public void onStart(final String id) {
                            h.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (id.equals(curId)) startEstimate(gen);
                                }
                            });
                        }

                        @Override
                        public void onRangeStart(final String id, final int start, final int end, int frame) {
                            h.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (!id.equals(curId) || range == null) return;
                                    gotRange = true;
                                    range.on(start, end, curText.length());
                                }
                            });
                        }

                        @Override public void onDone(String id) { finished(id); }
                        @Override public void onError(String id) { finished(id); }
                    });
                    if (whenReady != null) {
                        final Runnable r = whenReady;
                        whenReady = null;
                        h.post(r);
                    }
                }
            }
        });
    }

    private void finished(final String id) {
        h.post(new Runnable() {
            @Override
            public void run() {
                if (!id.equals(curId)) return;
                clearRange();
                Runnable r = pending;
                pending = null;
                if (r != null) r.run();
            }
        });
    }

    private void fire() {
        h.post(new Runnable() {
            @Override
            public void run() {
                clearRange();
                Runnable r = pending;
                pending = null;
                if (r != null) r.run();
            }
        });
    }

    private void clearRange() {
        gen++;
        if (range != null) {
            Range r = range;
            range = null;
            r.on(-1, -1, 0);
        }
    }

    // si le téléphone n'envoie pas les positions des mots, on les estime selon la durée
    private void startEstimate(final int g) {
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (g != gen || gotRange || range == null) return;
                tick(g, System.currentTimeMillis() - 500);
            }
        }, 500);
    }

    private void tick(final int g, final long start) {
        if (g != gen || range == null) return;
        int total = curText.length();
        if (total == 0) return;
        int pos = (int) ((System.currentTimeMillis() - start) / 1000f * 13f * curRate);
        if (pos >= total) return;
        int a = pos, b = pos;
        while (a > 0 && !Character.isWhitespace(curText.charAt(a - 1))) a--;
        while (b < total && !Character.isWhitespace(curText.charAt(b))) b++;
        range.on(a, Math.max(b, a + 1), total);
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                tick(g, start);
            }
        }, 100);
    }

    private void run(Runnable r) {
        if (ready) r.run();
        else whenReady = r;
    }

    // voix absente (hors ligne) : propose d'installer les données vocales une seule fois
    private void checkLang(int r) {
        if ((r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) && !askedData) {
            askedData = true;
            try {
                android.content.Intent in = new android.content.Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA);
                in.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(in);
            } catch (Exception e) {
                // ignoré
            }
        }
    }

    public void stop() {
        pending = null;
        whenReady = null;
        clearRange();
        if (ready) tts.stop();
    }

    public void shutdown() {
        stop();
        if (tts != null) tts.shutdown();
    }

    // codes des voix Google (ex. en-us-x-iol-local) dont le genre est connu
    private static final String[] MALE_CODES = {"iol", "iom", "tpd", "gbb", "gbd", "rjs", "aub", "aud", "end", "frb", "frd"};
    private static final String[] FEMALE_CODES = {"sfg", "tpc", "tpf", "iob", "iog", "gba", "gbc", "fis", "afh", "aua", "auc", "ene", "fra", "frc"};
    private static final String[] AFRICA = {"NG", "GH", "KE", "TZ", "ZA"};

    // 1 = homme, 2 = femme, 0 = inconnu
    private static int gender(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.contains("female")) return 2;
        if (n.contains("male")) return 1;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("-x-([a-z]{3})").matcher(n);
        if (m.find()) {
            String c = m.group(1);
            for (String x : MALE_CODES) if (x.equals(c)) return 1;
            for (String x : FEMALE_CODES) if (x.equals(c)) return 2;
        }
        return 0;
    }

    private static int africaRank(String country) {
        for (int i = 0; i < AFRICA.length; i++) if (AFRICA[i].equals(country)) return i;
        return -1;
    }

    private int match; // 2 = genre sûr, 1 = genre inconnu, 0 = genre opposé / aucune voix

    // choisit la meilleure voix installée pour la langue, le genre et l'accent demandés
    private Voice pick(String lang, boolean male, boolean african) {
        match = 0;
        Voice a = null, b = null, c = null;
        int sa = -1, sb = -1, sc = -1;
        try {
            java.util.Set<Voice> all = tts.getVoices();
            if (all == null) return null;
            for (Voice vo : all) {
                if (!lang.equals(vo.getLocale().getLanguage())) continue;
                String country = vo.getLocale().getCountry();
                int rank = africaRank(country);
                if (african && rank < 0) continue;
                int sc0 = (vo.isNetworkConnectionRequired() ? 0 : 10);
                if (african) sc0 += AFRICA.length - rank;
                else sc0 += "US".equals(country) ? 2 : "GB".equals(country) || "FR".equals(country) ? 1 : 0;
                int g = gender(vo.getName());
                if (g == (male ? 1 : 2)) { if (sc0 > sa) { sa = sc0; a = vo; } }
                else if (g == 0) { if (sc0 > sb) { sb = sc0; b = vo; } }
                else { if (sc0 > sc) { sc = sc0; c = vo; } }
            }
        } catch (Exception e) {
            return null;
        }
        if (a != null) { match = 2; return a; }
        if (b != null) { match = 1; return b; }
        if (c != null) { match = 0; return c; }
        return null;
    }

    private void begin(String text, float rate, Range r, String id) {
        pending = null;
        clearRange();
        range = r;
        curText = text;
        curRate = rate;
        curId = id;
        gotRange = false;
    }

    // voix qui parle anglais : lit le cours (réglage « Voix du cours »)
    public void speakEn(String text, boolean slow, Runnable done) {
        speakEn(text, slow, done, null);
    }

    public void speakEn(final String text, final boolean slow, final Runnable done, final Range hl) {
        run(new Runnable() {
            @Override
            public void run() {
                tts.stop();
                int v = Prefs.voice(ctx);
                boolean african = v >= 4;
                boolean male = v == 0 || v == 1 || v == 4;
                boolean child = v == 1 || v == 3;
                Locale loc = Locale.US;
                africanFound = false;
                if (african) {
                    String[] cc = {"NG", "GH", "KE", "TZ", "ZA"};
                    for (String c : cc) {
                        Locale l = new Locale("en", c);
                        int ok = tts.isLanguageAvailable(l);
                        if (ok >= TextToSpeech.LANG_AVAILABLE) { loc = l; africanFound = true; break; }
                    }
                }
                checkLang(tts.setLanguage(loc));
                Voice vo = pick("en", male, african);
                if (african && vo == null) {
                    africanFound = false;
                    vo = pick("en", male, false); // aucune voix africaine : on retombe sur l'anglais standard
                } else if (african) {
                    africanFound = true;
                }
                boolean set = vo != null && tts.setVoice(vo) == TextToSpeech.SUCCESS;
                if (!set) match = 0;
                exact = set && match == 2;
                float pitch;
                if (male) pitch = match == 2 ? 0.95f : match == 1 ? 0.88f : 0.7f;
                else pitch = match == 2 ? 1.0f : match == 1 ? 1.05f : 1.3f;
                if (child) pitch *= 1.3f;
                float rate = Math.max(0.01f, Math.min(2.5f, (slow ? 0.55f : 0.85f) * Prefs.speed(ctx)));
                tts.setPitch(pitch);
                tts.setSpeechRate(rate);
                String id = "u" + (n++);
                begin(text, rate, hl, id);
                pending = done;
                if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) != TextToSpeech.SUCCESS) fire();
            }
        });
    }

    public void speakFr(String text, Runnable done) {
        speakFr(text, done, null);
    }

    public void speakFr(final String text, final Runnable done, final Range hl) {
        run(new Runnable() {
            @Override
            public void run() {
                tts.stop();
                int v = Prefs.voiceFr(ctx);
                boolean male = v == 0 || v == 1 || v == 4;
                checkLang(tts.setLanguage(Locale.FRENCH));
                Voice vo = pick("fr", male, false);
                if (vo != null && match >= 1) tts.setVoice(vo);
                exact = vo != null && match == 2;
                float pitch = (male && match < 2) ? 0.8f : 1.0f;
                if (v == 1 || v == 3) pitch *= 1.25f;
                tts.setPitch(pitch);
                float frRate = Math.max(0.01f, Math.min(2.5f, 0.95f * Prefs.speed(ctx)));
                tts.setSpeechRate(frRate);
                String id = "u" + (n++);
                begin(text, frRate, hl, id);
                pending = done;
                if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) != TextToSpeech.SUCCESS) fire();
            }
        });
    }
}
