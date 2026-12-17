package com.fridgeguard.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public final class ReminderManager {

    private static final String PREF_NAME =
            "fridgeguard_settings";

    private static final String KEY_REMINDER =
            "reminder_enabled";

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
}