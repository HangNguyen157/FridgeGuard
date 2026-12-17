
package com.fridgeguard.app.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.fridgeguard.app.database.FridgeDBHelper;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.model.ShoppingItem;

import java.util.ArrayList;
import java.util.List;

public class ShoppingDAO {

    private static final String TABLE =
            FridgeDBHelper.TABLE_SHOPPING;

    private final FridgeDBHelper dbHelper;

    public ShoppingDAO(Context context) {
        dbHelper = FridgeDBHelper.getInstance(context);
    }

    // Them mat hang can mua
    public long insert(ShoppingItem item) {

        if (!isValidItem(item)) {
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = toValues(item);
        values.put("user_id", item.getUserId());

        return db.insert(TABLE, null, values);
    }

    // Lay danh sach mua sam
    public List<ShoppingItem> getAll(long userId) {

        List<ShoppingItem> items = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE,
                null,
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "id DESC")) {

            while (cursor.moveToNext()) {
                items.add(cursorToItem(cursor));
            }
        }

        return items;
    }

    // Lay mat hang theo ID
    public ShoppingItem getById(long userId, long itemId) {

        return getById(
                dbHelper.getReadableDatabase(),
                userId,
                itemId
        );
    }

    // Ho tro truy van trong transaction
    public ShoppingItem getById(
            SQLiteDatabase db,
            long userId,
            long itemId) {

        try (Cursor cursor = db.query(
                TABLE,
                null,
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(itemId),
                        String.valueOf(userId)
                },
                null, null, null)) {

            if (cursor.moveToFirst()) {
                return cursorToItem(cursor);
            }
        }

        return null;
    }

    // Cap nhat mat hang
    public boolean update(ShoppingItem item) {

        if (!isValidItem(item) || item.getId() <= 0) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        return db.update(
                TABLE,
                toValues(item),
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(item.getId()),
                        String.valueOf(item.getUserId())
                }
        ) > 0;
    }

    // Cap nhat so luong can mua
    public boolean updateQuantity(
            long userId,
            long itemId,
            double quantity) {

        if (!Double.isFinite(quantity) || quantity <= 0) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("quantity", quantity);

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        return db.update(
                TABLE,
                values,
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(itemId),
                        String.valueOf(userId)
                }
        ) > 0;
    }

    // Tim mat hang theo ma nguyen lieu
    public List<ShoppingItem> findByIngredientId(
            long userId, String ingredientId) {

        List<ShoppingItem> items = new ArrayList<>();

        if (ingredientId == null
                || ingredientId.trim().isEmpty()) {
            return items;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE,
                null,
                "user_id = ? AND ingredient_id = ?",
                new String[]{
                        String.valueOf(userId),
                        ingredientId
                },
                null, null, "id ASC")) {

            while (cursor.moveToNext()) {
                items.add(cursorToItem(cursor));
            }
        }

        return items;
    }

    // Xoa mat hang
    public boolean delete(long userId, long itemId) {

        return delete(
                dbHelper.getWritableDatabase(),
                userId,
                itemId
        );
    }

    // Ho tro xoa trong transaction
    public boolean delete(
            SQLiteDatabase db,
            long userId,
            long itemId) {

        return db.delete(
                TABLE,
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(itemId),
                        String.valueOf(userId)
                }
        ) > 0;
    }

    // Dem so mat hang can mua
    public int count(long userId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE +
                        " WHERE user_id = ?",
                new String[]{String.valueOf(userId)})) {

            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }

        return 0;
    }

    // Kiem tra du lieu
    private boolean isValidItem(ShoppingItem item) {

        if (item == null) {
            return false;
        }

        String category = item.getCategory();

        boolean validCategory =
                Product.COOL.equals(category)
                        || Product.FREEZER.equals(category)
                        || Product.MEDICINE.equals(category)
                        || Product.DRY.equals(category);

        return item.getUserId() > 0
                && item.getName() != null
                && !item.getName().trim().isEmpty()
                && validCategory
                && Double.isFinite(item.getQuantity())
                && item.getQuantity() > 0
                && item.getUnit() != null
                && !item.getUnit().trim().isEmpty();
    }

    private ContentValues toValues(ShoppingItem item) {

        ContentValues values = new ContentValues();

        values.put("ingredient_id", item.getIngredientId());
        values.put("name", item.getName().trim());
        values.put("category", item.getCategory());
        values.put("quantity", item.getQuantity());
        values.put("unit", item.getUnit().trim());

        return values;
    }

    private ShoppingItem cursorToItem(Cursor cursor) {

        ShoppingItem item = new ShoppingItem();

        item.setId(cursor.getLong(
                cursor.getColumnIndexOrThrow("id")));

        item.setUserId(cursor.getLong(
                cursor.getColumnIndexOrThrow("user_id")));

        item.setIngredientId(cursor.getString(
                cursor.getColumnIndexOrThrow("ingredient_id")));

        item.setName(cursor.getString(
                cursor.getColumnIndexOrThrow("name")));

        item.setCategory(cursor.getString(
                cursor.getColumnIndexOrThrow("category")));

        item.setQuantity(cursor.getDouble(
                cursor.getColumnIndexOrThrow("quantity")));

        item.setUnit(cursor.getString(
                cursor.getColumnIndexOrThrow("unit")));

        return item;
    }
}
