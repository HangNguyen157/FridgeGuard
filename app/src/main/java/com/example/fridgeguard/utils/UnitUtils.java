
package com.example.fridgeguard.utils;

import java.util.Locale;

public final class UnitUtils {

    private UnitUtils() {
    }

    public static final String GRAM = "g";
    public static final String KILOGRAM = "kg";
    public static final String MILLILITER = "ml";
    public static final String LITER = "l";

    public static final String PIECE = "quả";
    public static final String BOX = "hộp";
    public static final String BAG = "gói";
    public static final String BOTTLE = "chai";
    public static final String ITEM = "cái";
    public static final String TABLET = "viên";

    public static String normalizeUnit(String unit) {
        if (unit == null) {
            return "";
        }

        return unit.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isWeightUnit(String unit) {
        unit = normalizeUnit(unit);
        return GRAM.equals(unit) || KILOGRAM.equals(unit);
    }

    public static boolean isVolumeUnit(String unit) {
        unit = normalizeUnit(unit);
        return MILLILITER.equals(unit) || LITER.equals(unit);
    }

    public static boolean canConvert(String from, String to) {
        from = normalizeUnit(from);
        to = normalizeUnit(to);

        if (from.isEmpty() || to.isEmpty()) {
            return false;
        }

        return from.equals(to)
                || (isWeightUnit(from) && isWeightUnit(to))
                || (isVolumeUnit(from) && isVolumeUnit(to));
    }

    public static double convert(
            double quantity, String from, String to) {

        if (Double.isNaN(quantity)
                || Double.isInfinite(quantity)
                || quantity < 0) {
            throw new IllegalArgumentException(
                    "Invalid quantity");
        }

        from = normalizeUnit(from);
        to = normalizeUnit(to);

        if (!canConvert(from, to)) {
            throw new IllegalArgumentException(
                    "Incompatible units: " + from + " and " + to);
        }

        if (from.equals(to)) {
            return quantity;
        }

        if (KILOGRAM.equals(from) && GRAM.equals(to)) {
            return quantity * 1000;
        }

        if (GRAM.equals(from) && KILOGRAM.equals(to)) {
            return quantity / 1000;
        }

        if (LITER.equals(from) && MILLILITER.equals(to)) {
            return quantity * 1000;
        }

        if (MILLILITER.equals(from) && LITER.equals(to)) {
            return quantity / 1000;
        }

        throw new IllegalArgumentException(
                "Unsupported conversion");
    }

    public static String[] getSupportedUnits() {
        return new String[]{
                GRAM, KILOGRAM,
                MILLILITER, LITER,
                PIECE, BOX, BAG,
                BOTTLE, ITEM, TABLET
        };
    }
}
