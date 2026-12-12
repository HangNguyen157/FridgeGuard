
package com.example.fridgeguard.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemeUtils {

    private ThemeUtils() {
    }

    private static SharedPreferences getPreferences(
            Context context) {

        return context.getSharedPreferences(
                Constants.PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    public static String getSavedTheme(Context context) {
        return getPreferences(context).getString(
                Constants.PREF_THEME,
                Constants.THEME_SYSTEM
        );
    }

    public static void saveTheme(
            Context context, String theme) {

        if (!Constants.THEME_LIGHT.equals(theme)
                && !Constants.THEME_DARK.equals(theme)
                && !Constants.THEME_SYSTEM.equals(theme)) {
            theme = Constants.THEME_SYSTEM;
        }

        getPreferences(context)
                .edit()
                .putString(Constants.PREF_THEME, theme)
                .apply();

        applyTheme(theme);
    }

    public static void applySavedTheme(Context context) {
        applyTheme(getSavedTheme(context));
    }

    public static void applyTheme(String theme) {

        if (Constants.THEME_LIGHT.equals(theme)) {

            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO);

        } else if (Constants.THEME_DARK.equals(theme)) {

            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES);

        } else {

            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }
}
