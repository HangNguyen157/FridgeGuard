package com.fridgeguard.app.utils;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.worker.ReminderWorker;

import java.util.concurrent.TimeUnit;

public final class ReminderManager {

    private static final String PREF_NAME =
            "fridgeguard_settings";

    private static final String KEY_REMINDER =
            "reminder_enabled";

    private static final String KEY_HOUR =
            "reminder_hour";

    private static final String KEY_MINUTE =
            "reminder_minute";

    private static final String WORK_NAME =
            "fridgeguard_expiry_reminder";

    public static final int EXPIRY_THRESHOLD = 3;

    private ReminderManager() {
    }

    private static SharedPreferences getPreferences(
            Context context) {

        return context.getApplicationContext()
                .getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );
    }

    public static boolean isEnabled(Context context) {

        return getPreferences(context)
                .getBoolean(KEY_REMINDER, true);
    }

    public static synchronized void setEnabled(
            Context context,
            boolean enabled) {

        getPreferences(context)
                .edit()
                .putBoolean(KEY_REMINDER, enabled)
                .apply();

        schedule(context);
    }

    public static int getHour(Context context) {

        return getPreferences(context)
                .getInt(KEY_HOUR, 8);
    }

    public static int getMinute(Context context) {

        return getPreferences(context)
                .getInt(KEY_MINUTE, 0);
    }

    public static synchronized void saveSettings(
            Context context,
            boolean enabled,
            int hour,
            int minute) {

        if (hour < 0 || hour > 23
                || minute < 0 || minute > 59) {

            throw new IllegalArgumentException(
                    "Invalid reminder time"
            );
        }

        getPreferences(context)
                .edit()
                .putBoolean(KEY_REMINDER, enabled)
                .putInt(KEY_HOUR, hour)
                .putInt(KEY_MINUTE, minute)
                .apply();

        schedule(context);
    }

    public static synchronized void schedule(
            Context context) {

        Context appContext =
                context.getApplicationContext();

        SessionManager session =
                new SessionManager(appContext);

        if (!isEnabled(appContext)
                || !session.isLoggedIn()) {

            cancel(appContext);
            return;
        }

        ReminderWorker.createNotificationChannel(
                appContext
        );

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        ReminderWorker.class,
                        15,
                        TimeUnit.MINUTES
                ).build();

        WorkManager.getInstance(appContext)
                .enqueueUniquePeriodicWork(
                        WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        request
                );
    }

    public static synchronized void cancel(
            Context context) {

        WorkManager.getInstance(
                context.getApplicationContext()
        ).cancelUniqueWork(WORK_NAME);

        NotificationManager manager =
                context.getSystemService(
                        NotificationManager.class
                );

        manager.cancel(
                ReminderWorker.NOTIFICATION_ID
        );
    }
}