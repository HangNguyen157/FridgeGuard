
package com.fridgeguard.app.service;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.utils.DateUtils;

public class SampleDataSeeder {

    private final ProductDAO productDAO;

    public SampleDataSeeder(Context context) {
        productDAO = new ProductDAO(context);
    }

    public void seed(SQLiteDatabase db, long userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        String today = DateUtils.today();

        // Ngan mat
        addProduct(db, userId, "egg",
                "Trứng gà", Product.COOL,
                6, "quả", today, 7);

        addProduct(db, userId, "milk",
                "Sữa tươi", Product.COOL,
                500, "ml", today, 2);

        addProduct(db, userId, "tomato",
                "Cà chua", Product.COOL,
                300, "g", today, 3);

        addProduct(db, userId, "carrot",
                "Cà rốt", Product.COOL,
                200, "g", today, 5);

        // Ngan dong
        addProduct(db, userId, "chicken",
                "Thịt gà", Product.FREEZER,
                500, "g", today, 30);

        addProduct(db, userId, "pork",
                "Thịt lợn", Product.FREEZER,
                400, "g", today, 20);

        // Do kho
        addProduct(db, userId, "rice",
                "Gạo", Product.DRY,
                2000, "g", today, 90);

        addProduct(db, userId, "noodle",
                "Mì khô", Product.DRY,
                500, "g", today, 60);
    }

    private void addProduct(
            SQLiteDatabase db,
            long userId,
            String ingredientId,
            String name,
            String category,
            double quantity,
            String unit,
            String buyDate,
            long expiryDays) {

        Product product = new Product();

        product.setUserId(userId);
        product.setIngredientId(ingredientId);
        product.setName(name);
        product.setCategory(category);
        product.setQuantity(quantity);
        product.setUnit(unit);
        product.setBuyDate(buyDate);

        product.setExpireDate(
                DateUtils.addDays(buyDate, expiryDays)
        );

        product.setStatus(Product.ACTIVE);
        product.setNote("Dữ liệu mẫu");
        product.setImagePath(null);
        product.setEndedAt(null);

        long result = productDAO.insert(db, product);

        if (result == -1) {
            throw new IllegalStateException(
                    "Không thể tạo dữ liệu mẫu: " + name
            );
        }
    }
}
