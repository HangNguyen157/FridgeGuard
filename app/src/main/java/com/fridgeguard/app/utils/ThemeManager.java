package com.fridgeguard.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeManager {

    private static final String PREF_NAME =
            "fridgeguard_settings";

    private static final String KEY_THEME =
            "theme_mode";

    public static final String LIGHT = "LIGHT";
    public static final String DARK = "DARK";
    public static final String SYSTEM = "SYSTEM";

    private ThemeManager() {
    }

    private static SharedPreferences getPreferences(
            Context context) {

        return context.getApplicationContext()
                .getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );
    }

    public static String getTheme(Context context) {

        String mode = getPreferences(context)
                .getString(KEY_THEME, SYSTEM);

        if (LIGHT.equals(mode) || DARK.equals(mode)) {
            return mode;
        }

        return SYSTEM;
    }

    public static void setTheme(
            Context context,
            String mode) {

        if (!LIGHT.equals(mode)
                && !DARK.equals(mode)
                && !SYSTEM.equals(mode)) {

            throw new IllegalArgumentException(
                    "Invalid theme mode"
            );
        }

        getPreferences(context)
                .edit()
                .putString(KEY_THEME, mode)
                .apply();

        applyTheme(context);
    }

    public static void applyTheme(Context context) {

        String mode = getTheme(context);

        switch (mode) {

            case LIGHT:

                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_NO
                );

                break;

            case DARK:

                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES
                );

                break;

            default:

                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                );

                break;
        }
    }
}