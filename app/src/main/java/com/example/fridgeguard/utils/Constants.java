
package com.example.fridgeguard.utils;

public final class Constants {

    private Constants() {
    }

    // Firestore collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_FAMILIES = "families";
    public static final String COLLECTION_MEMBERS = "members";
    public static final String COLLECTION_FOODS = "foods";
    public static final String COLLECTION_SHOPPING = "shopping_items";
    public static final String COLLECTION_HISTORY = "history";
    public static final String COLLECTION_INVITE_CODES = "invite_codes";

    // Storage types
    public static final String STORAGE_COOL = "COOL";
    public static final String STORAGE_FREEZER = "FREEZER";
    public static final String STORAGE_MEDICINE = "MEDICINE";
    public static final String STORAGE_DRY = "DRY";

    // Expiration status
    public static final String STATUS_EXPIRED = "EXPIRED";
    public static final String STATUS_EXPIRING = "EXPIRING";
    public static final String STATUS_FRESH = "FRESH";

    public static final int EXPIRING_SOON_DAYS = 3;

    // History actions
    public static final String ACTION_CONSUMED = "CONSUMED";
    public static final String ACTION_DISCARDED = "DISCARDED";

    // Family invitation
    public static final int INVITE_CODE_LENGTH = 8;
    public static final long INVITE_CODE_DURATION =
            24L * 60 * 60 * 1000;

    // SharedPreferences
    public static final String PREF_NAME = "fridgeguard_prefs";
    public static final String PREF_THEME = "app_theme";

    // Theme modes
    public static final String THEME_LIGHT = "LIGHT";
    public static final String THEME_DARK = "DARK";
    public static final String THEME_SYSTEM = "SYSTEM";
}
