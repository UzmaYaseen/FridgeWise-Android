package com.example.fridgewise.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DateUtils {

    public static long getRemainingDays(long expiryTimestamp) {
        long currentTime = System.currentTimeMillis();
        long diff = expiryTimestamp - currentTime;
        return TimeUnit.MILLISECONDS.toDays(diff);
    }

    public static String formatDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    public static String getTodayFormatted() {
        return formatDate(System.currentTimeMillis());
    }
}