package com.talabatkassala.owner;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class PushService extends FirebaseMessagingService {
  static final String CHANNEL = "orders";
  static final String PREFS = "tk";

  static void saveToken(Context c, String t) {
    c.getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("token", t).apply();
  }

  static String getToken(Context c) {
    return c.getSharedPreferences(PREFS, MODE_PRIVATE).getString("token", "");
  }

  static void ensureChannel(Context c) {
    NotificationManager nm = c.getSystemService(NotificationManager.class);
    if (nm.getNotificationChannel(CHANNEL) != null) return;
    NotificationChannel ch = new NotificationChannel(CHANNEL, "الطلبات الجديدة", NotificationManager.IMPORTANCE_HIGH);
    Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
    if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
    ch.setSound(sound, new AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
    ch.enableVibration(true);
    ch.setVibrationPattern(new long[]{0, 800, 400, 800, 400, 800});
    ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
    nm.createNotificationChannel(ch);
  }

  static void cancelAll(Context c) {
    c.getSystemService(NotificationManager.class).cancelAll();
  }

  @Override
  public void onNewToken(String token) {
    saveToken(this, token);
  }

  @Override
  public void onMessageReceived(RemoteMessage msg) {
    Map<String, String> d = msg.getData();
    String title = d.containsKey("title") ? d.get("title") : "طلب جديد";
    String body = d.containsKey("body") ? d.get("body") : "افتح التطبيق لعرض الطلب";
    ensureChannel(this);
    Intent open = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
    PendingIntent pi = PendingIntent.getActivity(this, 0, open,
        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    Notification n = new NotificationCompat.Builder(this, CHANNEL)
        .setSmallIcon(R.drawable.ic_notify)
        .setContentTitle(title)
        .setContentText(body)
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setCategory(NotificationCompat.CATEGORY_CALL)
        .setAutoCancel(true)
        .setContentIntent(pi)
        .build();
    n.flags |= Notification.FLAG_INSISTENT;
    String no = d.containsKey("orderNo") ? d.get("orderNo") : String.valueOf(System.currentTimeMillis());
    getSystemService(NotificationManager.class).notify(no.hashCode(), n);
  }
}
