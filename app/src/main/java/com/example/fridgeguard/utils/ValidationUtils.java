
package com.example.fridgeguard.utils;

import android.util.Patterns;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    // Kiem tra chuoi rong
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Kiem tra email
    public static boolean isValidEmail(String email) {
        return !isEmpty(email)
                && Patterns.EMAIL_ADDRESS
                .matcher(email.trim()).matches();
    }

    // Mat khau toi thieu 6 ky tu
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    // Kiem tra xac nhan mat khau
    public static boolean isPasswordMatched(
            String password, String confirmPassword) {
        return password != null
                && password.equals(confirmPassword);
    }

    // Kiem tra ten
    public static boolean isValidName(String name) {
        return !isEmpty(name);
    }

    // Kiem tra so luong
    public static boolean isValidQuantity(double quantity) {
        return !Double.isNaN(quantity)
                && !Double.isInfinite(quantity)
                && quantity > 0;
    }

    // Kiem tra ngay mua va han su dung
    public static boolean isValidExpiryDate(
            long purchaseDate, long expiryDate) {
        return purchaseDate > 0
                && expiryDate >= purchaseDate;
    }

    // Kiem tra dinh dang ma moi
    public static boolean isValidInviteCode(String code) {
        return !isEmpty(code)
                && code.trim().matches("[A-Za-z0-9]{8}");
    }

    // Kiem tra khu vuc luu tru
    public static boolean isValidStorageType(String type) {
        return Constants.STORAGE_COOL.equals(type)
                || Constants.STORAGE_FREEZER.equals(type)
                || Constants.STORAGE_MEDICINE.equals(type)
                || Constants.STORAGE_DRY.equals(type);
    }
}
