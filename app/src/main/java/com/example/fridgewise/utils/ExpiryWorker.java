package com.example.fridgewise.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.fridgewise.R;
import com.example.fridgewise.models.FoodItem;
import com.example.fridgewise.models.WasteItem;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ExpiryWorker extends Worker {

    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    public ExpiryWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return Result.success();

        try {
            DatabaseReference userRef = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid);
            DataSnapshot snapshot = Tasks.await(userRef.child("FridgeItems").get());

            for (DataSnapshot ds : snapshot.getChildren()) {
                FoodItem item = ds.getValue(FoodItem.class);
                if (item != null) {
                    long days = DateUtils.getRemainingDays(item.getExpiryTimestamp());
                    if (days < 0) {
                        sendNotification(item.getName(), days);
                        String wasteId = userRef.child("WasteHistory").push().getKey();
                        if (wasteId != null) {
                            WasteItem waste = new WasteItem(wasteId, item.getName(), item.getQuantity(), DateUtils.getTodayFormatted());
                            Tasks.await(userRef.child("WasteHistory").child(wasteId).setValue(waste));
                        }
                        if (item.getItemId() != null) {
                            Tasks.await(userRef.child("FridgeItems").child(item.getItemId()).removeValue());
                        }
                    } else if (days <= 2) {
                        sendNotification(item.getName(), days);
                    }
                }
            }
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }

    private void sendNotification(String itemName, long daysLeft) {
        String channelId = "expiry_alerts";
        NotificationManager manager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Expiry Alerts", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        String title;
        String msg;
        if (daysLeft < 0) {
            title = "Item Expired! 🗑";
            msg = itemName + " has expired and was moved to Waste History.";
        } else if (daysLeft == 0) {
            title = "Expires Today! ⚠️";
            msg = itemName + " expires today — use it soon!";
        } else {
            title = "FridgeWise Expiry Alert ⏰";
            msg = itemName + " is expiring in " + daysLeft + " day(s)!";
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(msg)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        manager.notify((itemName + daysLeft).hashCode(), builder.build());
    }
}