package com.example.fridgewise.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.example.fridgewise.R;
import com.example.fridgewise.activities.MainActivity;
import com.example.fridgewise.models.WasteItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ExpiryAlarmReceiver extends BroadcastReceiver {

    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    public void onReceive(Context context, Intent intent) {
        String itemId = intent.getStringExtra("itemId");
        String itemName = intent.getStringExtra("itemName");
        String qty = intent.getStringExtra("qty");
        boolean isExpired = intent.getBooleanExtra("isExpired", false);

        if (itemName == null) return;

        // 1. Notification Show Karein (App band ho tab bhi aayega)
        showNotification(context, itemName, isExpired);

        // 2. Agar item expire ho gaya hai toh WasteHistory mein move karein
        if (isExpired && itemId != null) {
            String uid = FirebaseAuth.getInstance().getUid();
            if (uid != null) {
                DatabaseReference userRef = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid);
                String wasteId = userRef.child("WasteHistory").push().getKey();
                if (wasteId != null) {
                    WasteItem waste = new WasteItem(wasteId, itemName, qty != null ? qty : "", DateUtils.getTodayFormatted());
                    userRef.child("WasteHistory").child(wasteId).setValue(waste);
                }
                userRef.child("FridgeItems").child(itemId).removeValue();
            }
        }
    }

    private void showNotification(Context context, String itemName, boolean isExpired) {
        String channelId = "expiry_alerts_v2";
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        long[] vibratePattern = new long[]{0, 400, 200, 400};
        android.net.Uri soundUri = android.media.RingtoneManager.getDefaultUri(
                android.media.RingtoneManager.TYPE_NOTIFICATION);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "Food Expiry Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.enableVibration(true);
            channel.setVibrationPattern(vibratePattern);
            android.media.AudioAttributes attrs = new android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                    .build();
            channel.setSound(soundUri, attrs);
            manager.createNotificationChannel(channel);
        }

        Intent openAppIntent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, itemName.hashCode(), openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String title = isExpired ? "Item Expired! 🗑" : "Expiring Soon! ⚠️";
        String msg = isExpired
                ? itemName + " has expired and was moved to Waste History."
                : itemName + " is expiring soon — use it before it goes bad!";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(msg)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setSound(soundUri)
                .setVibrate(vibratePattern)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        manager.notify((itemName + isExpired).hashCode(), builder.build());
    }
}