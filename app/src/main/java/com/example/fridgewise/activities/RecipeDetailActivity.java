package com.example.fridgewise.activities;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.fridgewise.R;
import com.example.fridgewise.utils.CookingTimerReceiver;
import java.util.Locale;

public class RecipeDetailActivity extends AppCompatActivity {

    private CountDownTimer countDownTimer;
    private boolean isTimerRunning = false;
    private long initialTimeInMillis = 15 * 60 * 1000L;
    private long timeLeftInMillis = initialTimeInMillis;
    private long endTimeMillis = 0;
    private String recipeTitle = "Your Dish";

    private TextView tvTimer, tvTimerStatus;
    private Button btnStartPause;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        TextView tvTitle = findViewById(R.id.tvDetailRecipeTitle);
        TextView tvTime = findViewById(R.id.tvDetailPrepTime);
        TextView tvIngredients = findViewById(R.id.tvDetailIngredients);
        TextView tvSteps = findViewById(R.id.tvDetailSteps);
        tvTimer = findViewById(R.id.tvCookingTimer);
        tvTimerStatus = findViewById(R.id.tvTimerStatus);
        btnStartPause = findViewById(R.id.btnStartPauseTimer);
        Button btnReset = findViewById(R.id.btnResetTimer);

        String title = getIntent().getStringExtra("title");
        String time = getIntent().getStringExtra("time");
        String ingredients = getIntent().getStringExtra("ingredients");
        String steps = getIntent().getStringExtra("steps");

        if (title != null && !title.trim().isEmpty()) {
            recipeTitle = title;
        }

        tvTitle.setText(recipeTitle);
        tvTime.setText("⏱ " + (time != null ? time : "15 Mins"));
        tvIngredients.setText(ingredients != null ? ingredients : "");
        tvSteps.setText(steps != null ? steps : "");

        int mins = extractMinutes(time);
        initialTimeInMillis = mins * 60 * 1000L;
        timeLeftInMillis = initialTimeInMillis;
        updateTimerText();

        btnStartPause.setOnClickListener(v -> {
            if (isTimerRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnReset.setOnClickListener(v -> resetTimer());

        findViewById(R.id.btnBackRecipe).setOnClickListener(v -> finish());
        findViewById(R.id.btnDoneCooking).setOnClickListener(v -> {
            cancelBackgroundAlarm();
            finish();
        });
    }

    private int extractMinutes(String timeStr) {
        if (timeStr == null) return 15;
        String digits = timeStr.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 15;
        return Integer.parseInt(digits);
    }

    private void startTimer() {
        endTimeMillis = System.currentTimeMillis() + timeLeftInMillis;
        scheduleBackgroundAlarm(endTimeMillis);
        runUiCountdown(timeLeftInMillis);

        isTimerRunning = true;
        btnStartPause.setText("⏸ PAUSE");
        tvTimerStatus.setText("🔥 Cooking in Progress...");
    }

    private void runUiCountdown(long durationMillis) {
        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(durationMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                onTimerCompletedUI();
            }
        }.start();
    }

    private void onTimerCompletedUI() {
        isTimerRunning = false;
        timeLeftInMillis = 0;
        updateTimerText();
        btnStartPause.setText("▶ START COOKING");
        tvTimerStatus.setText("✅ Cooking Time Complete!");
        Toast.makeText(RecipeDetailActivity.this, "⏰ " + recipeTitle + " is ready!", Toast.LENGTH_LONG).show();
    }

    private void pauseTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        cancelBackgroundAlarm();
        isTimerRunning = false;
        btnStartPause.setText("▶ RESUME");
        tvTimerStatus.setText("⏸ Timer Paused");
    }

    private void resetTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        cancelBackgroundAlarm();
        isTimerRunning = false;
        timeLeftInMillis = initialTimeInMillis;
        updateTimerText();
        btnStartPause.setText("▶ START COOKING");
        tvTimerStatus.setText("⏲ Smart Cooking Timer");
    }

    private void scheduleBackgroundAlarm(long triggerAtMillis) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(this, CookingTimerReceiver.class);
        intent.putExtra("recipeTitle", recipeTitle);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 7777, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    private void cancelBackgroundAlarm() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(this, CookingTimerReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 7777, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pendingIntent);
    }

    private void updateTimerText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isTimerRunning) {
            long remaining = endTimeMillis - System.currentTimeMillis();
            if (remaining <= 0) {
                onTimerCompletedUI();
            } else {
                timeLeftInMillis = remaining;
                runUiCountdown(remaining);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}