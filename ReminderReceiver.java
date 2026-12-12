package com.sossou.anglais;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    static final int NOTIF_ID = 1001;

    @Override
    public void onReceive(Context c, Intent i) {
        Scheduler.scheduleAll(c); // reprogramme les prochains appels

        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            Uri ring = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            AudioAttributes aa = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
            NotificationChannel ch = new NotificationChannel("call", "Appels de cours", NotificationManager.IMPORTANCE_HIGH);
            ch.setSound(ring, aa);
            ch.enableVibration(true);
            ch.setVibrationPattern(new long[]{0, 800, 600, 800, 600, 800});
            nm.createNotificationChannel(ch);
        }

        Intent ai = new Intent(c, CallActivity.class);
        ai.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 1, ai,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, "call") : new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.sym_call_incoming)
                .setContentTitle("📞 Cours d'anglais")
                .setContentText("Il est l'heure pour votre cours !")
                .setCategory(Notification.CATEGORY_CALL)
                .setPriority(Notification.PRIORITY_HIGH)
                .setFullScreenIntent(pi, true)
                .setContentIntent(pi)
                .setAutoCancel(true);
        if (Build.VERSION.SDK_INT >= 26) b.setTimeoutAfter(60000);
        Notification n = b.build();
        n.flags |= Notification.FLAG_INSISTENT;
        nm.notify(NOTIF_ID, n);
    }
}
