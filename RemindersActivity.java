package com.sossou.anglais;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import java.util.Locale;
import java.util.Set;

public class RemindersActivity extends Activity {
    LinearLayout body;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        body = new LinearLayout(this);
        setContentView(Ui.page(this, body));
    }

    @Override
    protected void onResume() {
        super.onResume();
        build();
    }

    boolean notifOk() {
        return Build.VERSION.SDK_INT < 33
                || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    boolean exactOk() {
        if (Build.VERSION.SDK_INT < 31) return true;
        return ((AlarmManager) getSystemService(Context.ALARM_SERVICE)).canScheduleExactAlarms();
    }

    boolean fullOk() {
        if (Build.VERSION.SDK_INT < 34) return true;
        return ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).canUseFullScreenIntent();
    }

    void build() {
        body.removeAllViews();
        body.addView(Ui.text(this, "⏰ Rappels du cours", 24, Ui.BLUE, true));
        body.addView(Ui.text(this, "À l'heure choisie, votre téléphone sonne comme un appel. La voix dit : « Il est l'heure pour votre cours, monsieur "
                + Prefs.name(this) + ", il est … heures ».", 15, Ui.GREY, false));

        Set<String> times = Prefs.times(this);
        if (times.isEmpty()) body.addView(Ui.text(this, "Aucun horaire pour l'instant.", 16, Ui.GREY, false));
        for (final String t : times) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            TextView tv = Ui.text(this, "⏰  " + t, 22, Ui.BLUE, true);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(tv);
            android.widget.Button del = Ui.btn(this, "🗑", Ui.RED, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Scheduler.cancel(RemindersActivity.this, t);
                    Set<String> s = Prefs.times(RemindersActivity.this);
                    s.remove(t);
                    Prefs.setTimes(RemindersActivity.this, s);
                    build();
                }
            });
            del.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 70), LinearLayout.LayoutParams.WRAP_CONTENT));
            row.addView(del);
            body.addView(row);
        }

        body.addView(Ui.btn(this, "➕ Ajouter un horaire", Ui.GREEN, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new TimePickerDialog(RemindersActivity.this, new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker p, int h, int m) {
                        Set<String> s = Prefs.times(RemindersActivity.this);
                        s.add(String.format(Locale.US, "%02d:%02d", h, m));
                        Prefs.setTimes(RemindersActivity.this, s);
                        Scheduler.scheduleAll(RemindersActivity.this);
                        build();
                    }
                }, 19, 0, true).show();
            }
        }));

        body.addView(Ui.text(this, "Autorisations\n" + (notifOk() ? "✔" : "✘") + " Notifications\n"
                + (exactOk() ? "✔" : "✘") + " Alarmes exactes\n"
                + (fullOk() ? "✔" : "✘") + " Affichage plein écran (appel)", 15, Ui.GREY, false));
        body.addView(Ui.btn(this, "🔓 Autoriser les appels", Ui.ORANGE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askNext();
            }
        }));
        body.addView(Ui.btn(this, "📞 Tester l'appel maintenant", Ui.BLUE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(RemindersActivity.this, CallActivity.class));
            }
        }));
    }

    void askNext() {
        Uri pkg = Uri.parse("package:" + getPackageName());
        if (!notifOk()) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 5);
        } else if (!exactOk()) {
            startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkg));
        } else if (!fullOk()) {
            startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pkg));
        } else {
            Scheduler.scheduleAll(this);
        }
    }

    @Override
    public void onRequestPermissionsResult(int rc, String[] p, int[] g) {
        build();
    }
}
