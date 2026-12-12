
package com.example.fridgeguard.utils;

import java.util.Calendar;
import java.util.TimeZone;

public final class DateUtils {

    private DateUtils() {
    }

    private static long toCalendarDay(long timestamp) {
        Calendar local = Calendar.getInstance();
        local.setTimeInMillis(timestamp);

        Calendar utc = Calendar.getInstance(
                TimeZone.getTimeZone("UTC"));

        utc.clear();
        utc.set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH)
        );

        return utc.getTimeInMillis() / 86400000L;
    }

    public static long getDaysLeft(long expiryDate) {
        return toCalendarDay(expiryDate)
                - toCalendarDay(System.currentTimeMillis());
    }

    public static boolean isExpired(long expiryDate) {
        return getDaysLeft(expiryDate) < 0;
    }

    public static boolean isExpiringSoon(long expiryDate) {
        long days = getDaysLeft(expiryDate);

        return days >= 0
                && days <= Constants.EXPIRING_SOON_DAYS;
    }

    public static String getExpiryStatus(long expiryDate) {
        long days = getDaysLeft(expiryDate);

        if (days < 0) {
            return Constants.STATUS_EXPIRED;
        }

        if (days <= Constants.EXPIRING_SOON_DAYS) {
            return Constants.STATUS_EXPIRING;
        }

        return Constants.STATUS_FRESH;
    }
}
