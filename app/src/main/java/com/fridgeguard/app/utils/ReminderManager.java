package com.fridgeguard.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public final class ReminderManager {

    private static final String PREF_NAME =
            "fridgeguard_settings";

    private static final String KEY_REMINDER =
            "reminder_enabled";

    private static final String KEY_HOUR =
            "reminder_hour";

    private static final String KEY_MINUTE =
            "reminder_minute";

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

    public static void setEnabled(
            Context context,
            boolean enabled) {

        getPreferences(context)
                .edit()
                .putBoolean(KEY_REMINDER, enabled)
                .apply();
    }

    public static int getHour(Context context) {

        return getPreferences(context)
                .getInt(KEY_HOUR, 8);
    }

    public static int getMinute(Context context) {

        return getPreferences(context)
                .getInt(KEY_MINUTE, 0);
    }

    public static void saveSettings(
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
    }
}