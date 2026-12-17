
package com.fridgeguard.app.session;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME =
            "fridgeguard_session";

    private static final String KEY_USER_ID =
            "current_user_id";

    public static final long NO_USER = -1L;

    private final SharedPreferences preferences;

    public SessionManager(Context context) {

        preferences = context.getApplicationContext()
                .getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );
    }

    // Luu phien dang nhap
    public void createSession(long userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID"
            );
        }

        preferences.edit()
                .putLong(KEY_USER_ID, userId)
                .apply();
    }

    // Lay ID nguoi dung dang dang nhap
    public long getCurrentUserId() {

        return preferences.getLong(
                KEY_USER_ID,
                NO_USER
        );
    }

    // Kiem tra trang thai dang nhap
    public boolean isLoggedIn() {

        return getCurrentUserId() > 0;
    }

    // Dang xuat
    public void logout() {

        preferences.edit()
                .remove(KEY_USER_ID)
                .apply();
    }
}
