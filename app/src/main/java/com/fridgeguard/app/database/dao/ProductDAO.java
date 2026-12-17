
package com.fridgeguard.app.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.fridgeguard.app.database.FridgeDBHelper;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final String TABLE =
            FridgeDBHelper.TABLE_PRODUCTS;

    private final FridgeDBHelper dbHelper;

    public ProductDAO(Context context) {
        dbHelper = FridgeDBHelper.getInstance(context);
    }

    // Them mot lo thuc pham moi
    public long insert(Product product) {
        return insert(
                dbHelper.getWritableDatabase(), product
        );
    }

    // Ho tro them trong transaction
    public long insert(SQLiteDatabase db, Product product) {

        if (!isValidProduct(product)) {
            return -1;
        }

        ContentValues values = toValues(product);

        values.put("user_id", product.getUserId());
        values.put("status", Product.ACTIVE);
        values.putNull("ended_at");

        return db.insert(TABLE, null, values);
    }

    // Lay thuc pham theo ID va tai khoan
    public Product getById(long userId, long productId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE,
                null,
                "user_id = ? AND id = ?",
                new String[]{
                        String.valueOf(userId),
                        String.valueOf(productId)
                },
                null, null, null)) {

            if (cursor.moveToFirst()) {
                return cursorToProduct(cursor);
            }
        }

        return null;
    }

    // Lay tat ca thuc pham dang su dung
    public List<Product> getActiveProducts(long userId) {

        return queryProducts(
                "user_id = ? AND status = ?",
                new String[]{
                        String.valueOf(userId),
                        Product.ACTIVE
                },
                "expire_date ASC, id ASC"
        );
    }

    // Lay thuc pham theo khu vuc bao quan
    public List<Product> getByCategory(
            long userId, String category) {

        return queryProducts(
                "user_id = ? AND status = ? AND category = ?",
                new String[]{
                        String.valueOf(userId),
                        Product.ACTIVE,
                        category
                },
                "expire_date ASC, id ASC"
        );
    }

    // Tim kiem theo ten
    public List<Product> search(
            long userId, String keyword) {

        if (keyword == null) {
            keyword = "";
        }

        return queryProducts(
                "user_id = ? AND status = ? " +
                        "AND instr(lower(name), lower(?)) > 0",
                new String[]{
                        String.valueOf(userId),
                        Product.ACTIVE,
                        keyword.trim()
                },
                "expire_date ASC, id ASC"
        );
    }

    // Lay danh sach da het han
    public List<Product> getExpiredProducts(long userId) {

        return queryProducts(
                "user_id = ? AND status = ? " +
                        "AND expire_date < ?",
                new String[]{
                        String.valueOf(userId),
                        Product.ACTIVE,
                        DateUtils.today()
                },
                "expire_date ASC, id ASC"
        );
    }

    // Lay danh sach sap het han trong 0-3 ngay
    public List<Product> getExpiringSoonProducts(long userId) {

        String today = DateUtils.today();

        String endDate = DateUtils.addDays(today, 3);

        return queryProducts(
                "user_id = ? AND status = ? " +
                        "AND expire_date BETWEEN ? AND ?",
                new String[]{
                        String.valueOf(userId),
                        Product.ACTIVE,
                        today,
                        endDate
                },
                "expire_date ASC, id ASC"
        );
    }

    // Lay nguyen lieu con han de goi y mon an
    public List<Product> getAvailableIngredients(long userId) {

        return queryProducts(
                "user_id = ? AND status = ? " +
                        "AND category != ? " +
                        "AND expire_date >= ? " +
                        "AND quantity > 0",
                new String[]{
                        String.valueOf(userId),
                        Product.ACTIVE,
                        Product.MEDICINE,
                        DateUtils.today()
                },
                "expire_date ASC, id ASC"
        );
    }

    // Cap nhat thong tin thuc pham
    public boolean update(Product product) {

        if (!isValidProduct(product)
                || product.getId() <= 0) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int rows = db.update(
                TABLE,
                toValues(product),
                "id = ? AND user_id = ? AND status = ?",
                new String[]{
                        String.valueOf(product.getId()),
                        String.valueOf(product.getUserId()),
                        Product.ACTIVE
                }
        );

        return rows > 0;
    }

    // Chuyen khu vuc bao quan
    public boolean moveCategory(
            long userId,
            long productId,
            String newCategory) {

        if (!isValidCategory(newCategory)) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("category", newCategory);

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        return db.update(
                TABLE,
                values,
                "id = ? AND user_id = ? AND status = ?",
                new String[]{
                        String.valueOf(productId),
                        String.valueOf(userId),
                        Product.ACTIVE
                }
        ) > 0;
    }

    // Cap nhat so luong con lai
    public boolean updateQuantity(
            long userId,
            long productId,
            double quantity) {

        if (!Double.isFinite(quantity) || quantity < 0) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("quantity", quantity);

        if (quantity == 0) {
            values.put("status", Product.CONSUMED);
            values.put("ended_at", DateUtils.now());
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        return db.update(
                TABLE,
                values,
                "id = ? AND user_id = ? AND status = ?",
                new String[]{
                        String.valueOf(productId),
                        String.valueOf(userId),
                        Product.ACTIVE
                }
        ) > 0;
    }

    // Danh dau da su dung het
    public boolean markConsumed(
            long userId, long productId) {

        return updateQuantity(userId, productId, 0);
    }

    // Danh dau da bo di
    public boolean markDiscarded(
            long userId, long productId) {

        ContentValues values = new ContentValues();

        values.put("status", Product.DISCARDED);
        values.put("ended_at", DateUtils.now());

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        return db.update(
                TABLE,
                values,
                "id = ? AND user_id = ? AND status = ?",
                new String[]{
                        String.valueOf(productId),
                        String.valueOf(userId),
                        Product.ACTIVE
                }
        ) > 0;
    }

    // Lay lich su thuc pham
    public List<Product> getHistory(long userId) {

        return queryProducts(
                "user_id = ? AND status IN (?, ?)",
                new String[]{
                        String.valueOf(userId),
                        Product.CONSUMED,
                        Product.DISCARDED
                },
                "ended_at DESC, id DESC"
        );
    }

    // Dem so lo theo trang thai
    public int countByStatus(long userId, String status) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE +
                        " WHERE user_id = ? AND status = ?",
                new String[]{
                        String.valueOf(userId),
                        status
                })) {

            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }

        return 0;
    }

    // Xoa vinh vien
    public boolean deletePermanently(
            long userId, long productId) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        return db.delete(
                TABLE,
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(productId),
                        String.valueOf(userId)
                }
        ) > 0;
    }

    // Ham truy van dung chung
    private List<Product> queryProducts(
            String selection,
            String[] args,
            String orderBy) {

        List<Product> products = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE,
                null,
                selection,
                args,
                null,
                null,
                orderBy)) {

            while (cursor.moveToNext()) {
                products.add(cursorToProduct(cursor));
            }
        }

        return products;
    }

    // Kiem tra du lieu
    private boolean isValidProduct(Product product) {

        return product != null
                && product.getUserId() > 0
                && product.getName() != null
                && !product.getName().trim().isEmpty()
                && isValidCategory(product.getCategory())
                && Double.isFinite(product.getQuantity())
                && product.getQuantity() > 0
                && product.getUnit() != null
                && !product.getUnit().trim().isEmpty()
                && DateUtils.isValidDateRange(
                product.getBuyDate(),
                product.getExpireDate()
        );
    }

    private boolean isValidCategory(String category) {

        return Product.COOL.equals(category)
                || Product.FREEZER.equals(category)
                || Product.MEDICINE.equals(category)
                || Product.DRY.equals(category);
    }

    private ContentValues toValues(Product product) {

        ContentValues values = new ContentValues();

        values.put("ingredient_id", product.getIngredientId());
        values.put("name", product.getName().trim());
        values.put("category", product.getCategory());
        values.put("quantity", product.getQuantity());
        values.put("unit", product.getUnit().trim());
        values.put("buy_date", product.getBuyDate());
        values.put("expire_date", product.getExpireDate());
        values.put("image_path", product.getImagePath());
        values.put("note", product.getNote());

        return values;
    }

    private Product cursorToProduct(Cursor cursor) {

        Product product = new Product();

        product.setId(cursor.getLong(
                cursor.getColumnIndexOrThrow("id")));

        product.setUserId(cursor.getLong(
                cursor.getColumnIndexOrThrow("user_id")));

        product.setIngredientId(cursor.getString(
                cursor.getColumnIndexOrThrow("ingredient_id")));

        product.setName(cursor.getString(
                cursor.getColumnIndexOrThrow("name")));

        product.setCategory(cursor.getString(
                cursor.getColumnIndexOrThrow("category")));

        product.setQuantity(cursor.getDouble(
                cursor.getColumnIndexOrThrow("quantity")));

        product.setUnit(cursor.getString(
                cursor.getColumnIndexOrThrow("unit")));

        product.setBuyDate(cursor.getString(
                cursor.getColumnIndexOrThrow("buy_date")));

        product.setExpireDate(cursor.getString(
                cursor.getColumnIndexOrThrow("expire_date")));

        product.setImagePath(cursor.getString(
                cursor.getColumnIndexOrThrow("image_path")));

        product.setNote(cursor.getString(
                cursor.getColumnIndexOrThrow("note")));

        product.setStatus(cursor.getString(
                cursor.getColumnIndexOrThrow("status")));

        product.setEndedAt(cursor.getString(
                cursor.getColumnIndexOrThrow("ended_at")));

        return product;
    }
}
