package com.example.fridgewise.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import androidx.core.app.NotificationCompat;
import com.example.fridgewise.R;
import com.example.fridgewise.activities.MainActivity;

public class CookingTimerReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String recipeTitle = intent.getStringExtra("recipeTitle");
        if (recipeTitle == null || recipeTitle.trim().isEmpty()) {
            recipeTitle = "Your Dish";
        }

        // 1. Direct Loud Beep + Alarm Sound (Plays even on media/alarm stream)
        try {
            ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_ALARM, 100);
            toneGen.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 1500);
        } catch (Exception ignored) { }

        try {
            Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (soundUri == null) {
                soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            MediaPlayer mp = new MediaPlayer();
            mp.setDataSource(context.getApplicationContext(), soundUri);
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            mp.prepare();
            mp.start();
            // 3 seconds baad automatically stop kar dein
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                try {
                    if (mp.isPlaying()) mp.stop();
                    mp.release();
                } catch (Exception ignored) { }
            }, 3500);
        } catch (Exception ignored) { }

        // 2. Strong Vibration Pattern
        long[] vibratePattern = new long[]{0, 600, 250, 600, 250, 600};
        try {
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(vibratePattern, -1));
                } else {
                    vibrator.vibrate(vibratePattern, -1);
                }
            }
        } catch (Exception ignored) { }

        // 3. Fresh High-Priority Notification Channel (v2 so Android applies sound & vibration!)
        String channelId = "cooking_timer_v2";
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        Uri notifSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "Cooking Timer Alarms", NotificationManager.IMPORTANCE_HIGH);
            channel.enableVibration(true);
            channel.setVibrationPattern(vibratePattern);
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .build();
            channel.setSound(notifSound, attrs);
            manager.createNotificationChannel(channel);
        }

        Intent openIntent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 999, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("⏰ Cooking Timer Finished!")
                .setContentText(recipeTitle + " is ready! Check your stove/oven now.")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setSound(notifSound)
                .setVibrate(vibratePattern)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        manager.notify(7777, builder.build());
    }
}