package com.fridgeguard.app.session;

import android.content.Context;
import android.content.SharedPreferences;

import com.fridgeguard.app.utils.ReminderManager;

public class SessionManager {

    private static final String PREF_NAME =
            "fridgeguard_session";

    private static final String KEY_USER_ID =
            "current_user_id";

    public static final long NO_USER = -1L;

    private final SharedPreferences preferences;

    private final Context context;

    public SessionManager(Context context) {

        this.context = context.getApplicationContext();

        preferences = this.context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    public void createSession(long userId) {

        if (userId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid user ID"
            );
        }

        synchronized (ReminderManager.class) {

            ReminderManager.cancel(context);

            preferences.edit()
                    .putLong(KEY_USER_ID, userId)
                    .apply();

            ReminderManager.schedule(context);
        }
    }

    public long getCurrentUserId() {

        return preferences.getLong(
                KEY_USER_ID,
                NO_USER
        );
    }

    public boolean isLoggedIn() {

        return getCurrentUserId() > 0;
    }

    public void logout() {

        synchronized (ReminderManager.class) {

            preferences.edit()
                    .remove(KEY_USER_ID)
                    .apply();

            ReminderManager.cancel(context);
        }
    }
}