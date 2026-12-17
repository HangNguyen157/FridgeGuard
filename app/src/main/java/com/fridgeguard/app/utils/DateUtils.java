package com.fridgeguard.app.utils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public final class DateUtils {

    private static final ZoneId VIETNAM_ZONE =
            ZoneId.of("Asia/Ho_Chi_Minh");

    private static final DateTimeFormatter DB_FORMAT =
            DateTimeFormatter.ISO_LOCAL_DATE;

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd/MM/yyyy", new Locale("vi", "VN")
            );

    public static final String EXPIRED = "EXPIRED";
    public static final String EXPIRING_SOON = "EXPIRING_SOON";
    public static final String FRESH = "FRESH";

    private DateUtils() {
    }

    // Lay ngay hien tai theo gio Viet Nam
    public static String today() {
        return LocalDate.now(VIETNAM_ZONE)
                .format(DB_FORMAT);
    }

    // Lay thoi diem hien tai
    public static String now() {
        return ZonedDateTime.now(VIETNAM_ZONE)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    // Tinh so ngay con lai
    public static long daysLeft(String expireDate) {

        LocalDate today = LocalDate.now(VIETNAM_ZONE);

        LocalDate expiry = LocalDate.parse(
                expireDate, DB_FORMAT
        );

        return ChronoUnit.DAYS.between(today, expiry);
    }

    // Xac dinh tinh trang han su dung
    public static String getExpiryStatus(String expireDate) {

        long days = daysLeft(expireDate);

        if (days < 0) {
            return EXPIRED;
        }

        if (days <= 3) {
            return EXPIRING_SOON;
        }

        return FRESH;
    }

    // Kiem tra ngay hop le
    public static boolean isValidDate(String date) {

        if (date == null ||
                !date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }

        try {
            LocalDate.parse(date, DB_FORMAT);
            return true;

        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // Kiem tra ngay mua va ngay het han
    public static boolean isValidDateRange(
            String buyDate, String expireDate) {

        if (!isValidDate(buyDate) ||
                !isValidDate(expireDate)) {
            return false;
        }

        LocalDate buy = LocalDate.parse(
                buyDate, DB_FORMAT
        );

        LocalDate expiry = LocalDate.parse(
                expireDate, DB_FORMAT
        );

        return !expiry.isBefore(buy);
    }

    // Chuyen ngay database sang ngay hien thi
    public static String formatForDisplay(String date) {

        if (!isValidDate(date)) {
            return "";
        }

        return LocalDate.parse(date, DB_FORMAT)
                .format(DISPLAY_FORMAT);
    }

    // Cong them so ngay
    public static String addDays(String date, long days) {

        return LocalDate.parse(date, DB_FORMAT)
                .plusDays(days)
                .format(DB_FORMAT);
    }
}
