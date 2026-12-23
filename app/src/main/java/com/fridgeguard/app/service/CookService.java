
package com.fridgeguard.app.service;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.fridgeguard.app.database.FridgeDBHelper;
import com.fridgeguard.app.model.Ingredient;
import com.fridgeguard.app.model.Recipe;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.utils.DateUtils;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CookService {

    private static final double EPSILON = 0.000001;

    private final FridgeDBHelper dbHelper;
    private final SessionManager sessionManager;

    public CookService(Context context) {

        dbHelper = FridgeDBHelper.getInstance(context);

        sessionManager = new SessionManager(context);
    }

    public void confirmCook(
            Recipe recipe,
            List<Double> actualQuantities) {

        long userId = sessionManager.getCurrentUserId();

        if (userId <= 0) {

            throw new IllegalStateException(
                    "Phiên đăng nhập không hợp lệ"
            );
        }

        if (recipe == null
                || actualQuantities == null
                || actualQuantities.size()
                != recipe.getIngredients().size()) {

            throw new IllegalArgumentException(
                    "Dữ liệu món ăn không hợp lệ"
            );
        }

        for (Double quantity : actualQuantities) {

            if (quantity == null
                    || !Double.isFinite(quantity)
                    || quantity <= EPSILON) {

                throw new IllegalArgumentException(
                        "Số lượng sử dụng phải lớn hơn 0"
                );
            }
        }

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        db.beginTransaction();

        try {

            List<Ingredient> ingredients =
                    recipe.getIngredients();

            for (int i = 0; i < ingredients.size(); i++) {

                consumeIngredient(
                        db,
                        userId,
                        ingredients.get(i),
                        actualQuantities.get(i)
                );
            }

            db.setTransactionSuccessful();

        } finally {

            db.endTransaction();
        }
    }

    private void consumeIngredient(
            SQLiteDatabase db,
            long userId,
            Ingredient ingredient,
            double requiredQuantity) {

        List<Lot> lots = getAvailableLots(
                db,
                userId,
                ingredient
        );

        double totalAvailable = 0;

        for (Lot lot : lots) {

            totalAvailable +=
                    lot.quantity * lot.conversionFactor;
        }

        if (totalAvailable + EPSILON
                < requiredQuantity) {

            throw new IllegalStateException(
                    "Không đủ nguyên liệu: "
                            + ingredient.getName()
            );
        }

        double remaining = requiredQuantity;

        for (Lot lot : lots) {

            if (remaining <= EPSILON) {
                break;
            }

            double available =
                    lot.quantity * lot.conversionFactor;

            double used =
                    Math.min(remaining, available);

            double usedInLotUnit =
                    used / lot.conversionFactor;

            double newQuantity =
                    Math.max(
                            0,
                            lot.quantity - usedInLotUnit
                    );

            ContentValues values = new ContentValues();

            if (newQuantity * lot.conversionFactor
                    <= EPSILON) {

                values.put("quantity", 0.0);

                values.put("status", "CONSUMED");

                values.put(
                        "ended_at",
                        DateUtils.today()
                );

            } else {

                values.put("quantity", newQuantity);
            }

            int updated = db.update(
                    "products",
                    values,
                    "id = ? AND user_id = ? AND status = ?",
                    new String[]{
                            String.valueOf(lot.id),
                            String.valueOf(userId),
                            "ACTIVE"
                    }
            );

            if (updated != 1) {

                throw new IllegalStateException(
                        "Không thể cập nhật nguyên liệu: "
                                + ingredient.getName()
                );
            }

            remaining -= used;
        }

        if (remaining > EPSILON) {

            throw new IllegalStateException(
                    "Không đủ nguyên liệu: "
                            + ingredient.getName()
            );
        }
    }

    private List<Lot> getAvailableLots(
            SQLiteDatabase db,
            long userId,
            Ingredient ingredient) {

        List<Lot> lots = new ArrayList<>();

        String[] columns = {
                "id",
                "ingredient_id",
                "name",
                "quantity",
                "unit",
                "expire_date"
        };

        String selection =
                "user_id = ? AND status = ? "
                        + "AND category <> ? "
                        + "AND quantity > 0";

        String[] args = {
                String.valueOf(userId),
                "ACTIVE",
                "MEDICINE"
        };

        try (Cursor cursor = db.query(
                "products",
                columns,
                selection,
                args,
                null,
                null,
                "expire_date ASC, id ASC"
        )) {

            while (cursor.moveToNext()) {

                long id = cursor.getLong(0);

                String ingredientId =
                        cursor.getString(1);

                String name =
                        cursor.getString(2);

                double quantity =
                        cursor.getDouble(3);

                String unit =
                        cursor.getString(4);

                String expireDate =
                        cursor.getString(5);

                if (!Double.isFinite(quantity)
                        || quantity <= 0) {

                    continue;
                }

                if (!matchesIngredient(
                        ingredient,
                        ingredientId,
                        name)) {

                    continue;
                }

                if (expireDate == null
                        || expireDate.trim().isEmpty()) {

                    continue;
                }

                try {

                    if (DateUtils.daysLeft(expireDate) < 0) {
                        continue;
                    }

                } catch (Exception e) {

                    continue;
                }

                double factor = getConversionFactor(
                        unit,
                        ingredient.getUnit()
                );

                if (factor <= 0) {
                    continue;
                }

                lots.add(
                        new Lot(id, quantity, factor)
                );
            }
        }

        return lots;
    }

    private boolean matchesIngredient(
            Ingredient ingredient,
            String ingredientId,
            String name) {

        if (ingredientId != null
                && !ingredientId.trim().isEmpty()) {

            return ingredientId.trim()
                    .equalsIgnoreCase(
                            ingredient.getIngredientId()
                    );
        }

        return normalize(name).equals(
                normalize(ingredient.getName())
        );
    }

    private double getConversionFactor(
            String from,
            String to) {

        from = normalize(from);
        to = normalize(to);

        if (from.isEmpty() || to.isEmpty()) {
            return -1;
        }

        if (from.equals(to)) {
            return 1;
        }

        if (from.equals("kg") && to.equals("g")) {
            return 1000;
        }

        if (from.equals("g") && to.equals("kg")) {
            return 0.001;
        }

        if (from.equals("l") && to.equals("ml")) {
            return 1000;
        }

        if (from.equals("ml") && to.equals("l")) {
            return 0.001;
        }

        return -1;
    }

    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        return Normalizer.normalize(
                        value,
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replace('đ', 'd')
                .trim()
                .replaceAll("\\s+", " ");
    }

    private static class Lot {

        private final long id;

        private final double quantity;

        private final double conversionFactor;

        private Lot(
                long id,
                double quantity,
                double conversionFactor) {

            this.id = id;

            this.quantity = quantity;

            this.conversionFactor = conversionFactor;
        }
    }
}
