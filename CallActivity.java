package com.sossou.anglais;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Calendar;
import java.util.Locale;

public class CallActivity extends Activity {
    Speaker sp;
    final Handler h = new Handler(Looper.getMainLooper());
    boolean answered;
    TextView status;
    Button answerBtn, laterBtn, startBtn;
    Runnable auto;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        sp = new Speaker(this);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setBackgroundColor(0xFF102027);
        int pad = Ui.dp(this, 28);
        body.setPadding(pad, Ui.dp(this, 90), pad, pad);

        TextView title = Ui.text(this, "📞 Appel entrant", 28, 0xFFFFFFFF, true);
        title.setGravity(Gravity.CENTER);
        body.addView(title);
        TextView who = Ui.text(this, "Votre professeur d'anglais", 20, 0xFFB0BEC5, false);
        who.setGravity(Gravity.CENTER);
        body.addView(who);
        status = Ui.text(this, timeText(), 18, 0xFF80CBC4, false);
        status.setGravity(Gravity.CENTER);
        body.addView(status);

        answerBtn = Ui.btn(this, "✅ Répondre", Ui.GREEN, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                answer();
            }
        });
        laterBtn = Ui.btn(this, "❌ Plus tard", Ui.RED, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        startBtn = Ui.btn(this, "🎓 Commencer le cours", Ui.BLUE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(CallActivity.this, MainActivity.class);
                in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(in);
                finish();
            }
        });
        startBtn.setVisibility(View.GONE);
        body.addView(answerBtn);
        body.addView(laterBtn);
        body.addView(startBtn);
        setContentView(body);

        auto = new Runnable() {
            @Override
            public void run() {
                answer();
            }
        };
        h.postDelayed(auto, 8000); // réponse automatique après la sonnerie
    }

    String timeText() {
        Calendar c = Calendar.getInstance();
        return String.format(Locale.FRANCE, "%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
    }

    void answer() {
        if (answered) return;
        answered = true;
        h.removeCallbacks(auto);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).cancel(ReminderReceiver.NOTIF_ID);
        answerBtn.setVisibility(View.GONE);
        laterBtn.setVisibility(View.GONE);
        startBtn.setVisibility(View.VISIBLE);
        status.setText("📞 En communication… " + timeText());

        Calendar c = Calendar.getInstance();
        int hr = c.get(Calendar.HOUR_OF_DAY);
        int mi = c.get(Calendar.MINUTE);
        String msg = "Il est l'heure pour votre cours, monsieur " + Prefs.name(this)
                + ". Il est " + hr + " heure" + (hr > 1 ? "s" : "") + (mi > 0 ? " " + mi : "") + ".";
        sp.speakFr(msg, new Runnable() {
            @Override
            public void run() {
                sp.speakEn("Hello! It is time for your English lesson. Let's practice together!", false, new Runnable() {
                    @Override
                    public void run() {
                        status.setText("Prêt ? Appuyez sur « Commencer le cours ».");
                    }
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        h.removeCallbacks(auto);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).cancel(ReminderReceiver.NOTIF_ID);
        sp.shutdown();
        super.onDestroy();
    }
}
