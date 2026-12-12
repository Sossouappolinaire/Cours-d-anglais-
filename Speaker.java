package com.sossou.anglais;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import java.util.Locale;

public class Speaker {
    private TextToSpeech tts;
    private boolean ready;
    private final Context ctx;
    private final Handler h = new Handler(Looper.getMainLooper());
    private Runnable pending, whenReady;
    private int n;
    private boolean askedData;

    public Speaker(Context c) {
        ctx = c.getApplicationContext();
        tts = new TextToSpeech(ctx, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    ready = true;
                    tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                        @Override public void onStart(String id) { }
                        @Override public void onDone(String id) { fire(); }
                        @Override public void onError(String id) { fire(); }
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

    private void fire() {
        h.post(new Runnable() {
            @Override
            public void run() {
                Runnable r = pending;
                pending = null;
                if (r != null) r.run();
            }
        });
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
        if (ready) tts.stop();
    }

    public void shutdown() {
        stop();
        if (tts != null) tts.shutdown();
    }

    private Voice pick(boolean male) {
        Voice fallback = null;
        try {
            for (Voice vo : tts.getVoices()) {
                if (!"en".equals(vo.getLocale().getLanguage()) || vo.isNetworkConnectionRequired()) continue;
                String name = vo.getName().toLowerCase(Locale.ROOT);
                boolean f = name.contains("female");
                boolean m = !f && name.contains("male");
                if ((male && m) || (!male && f)) {
                    if ("US".equals(vo.getLocale().getCountry())) return vo;
                    if (fallback == null) fallback = vo;
                }
            }
        } catch (Exception e) {
            return null;
        }
        return fallback;
    }

    // voix : 0 homme adulte, 1 garçon, 2 femme adulte, 3 fille
    public void speakEn(final String text, final boolean slow, final Runnable done) {
        run(new Runnable() {
            @Override
            public void run() {
                pending = null;
                tts.stop();
                int v = Prefs.voice(ctx);
                boolean male = v <= 1;
                float pitch = v == 0 ? 0.8f : v == 1 ? 1.35f : v == 2 ? 1.0f : 1.4f;
                checkLang(tts.setLanguage(Locale.US));
                Voice vo = pick(male);
                if (vo != null) tts.setVoice(vo);
                tts.setPitch(pitch);
                tts.setSpeechRate(slow ? 0.55f : 0.85f);
                pending = done;
                if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "u" + (n++)) != TextToSpeech.SUCCESS) fire();
            }
        });
    }

    public void speakFr(final String text, final Runnable done) {
        run(new Runnable() {
            @Override
            public void run() {
                pending = null;
                tts.stop();
                checkLang(tts.setLanguage(Locale.FRENCH));
                tts.setPitch(1.0f);
                tts.setSpeechRate(0.95f);
                pending = done;
                if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "u" + (n++)) != TextToSpeech.SUCCESS) fire();
            }
        });
    }
}
