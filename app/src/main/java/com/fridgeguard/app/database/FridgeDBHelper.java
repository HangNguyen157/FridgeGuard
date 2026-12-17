package com.fridgeguard.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FridgeDBHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "fridgeguard.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_SHOPPING = "shopping_items";

    private static FridgeDBHelper instance;

    public static synchronized FridgeDBHelper getInstance(Context context) {
        if (instance == null) {
            instance = new FridgeDBHelper(
                    context.getApplicationContext()
            );
        }
        return instance;
    }

    private FridgeDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. Bang tai khoan
        db.execSQL(
                "CREATE TABLE users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "full_name TEXT NOT NULL, " +
                        "username TEXT NOT NULL UNIQUE, " +
                        "password TEXT NOT NULL" +
                        ")"
        );

        // 2. Bang thuc pham
        db.execSQL(
                "CREATE TABLE products (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "ingredient_id TEXT, " +
                        "name TEXT NOT NULL, " +
                        "category TEXT NOT NULL " +
                        "CHECK(category IN ('COOL','FREEZER','MEDICINE','DRY')), " +
                        "quantity REAL NOT NULL CHECK(quantity >= 0), " +
                        "unit TEXT NOT NULL, " +
                        "buy_date TEXT NOT NULL, " +
                        "expire_date TEXT NOT NULL, " +
                        "image_path TEXT, " +
                        "note TEXT, " +
                        "status TEXT NOT NULL DEFAULT 'ACTIVE' " +
                        "CHECK(status IN ('ACTIVE','CONSUMED','DISCARDED')), " +
                        "ended_at TEXT, " +
                        "CHECK(expire_date >= buy_date), " +
                        "CHECK((status = 'ACTIVE' AND quantity > 0 AND ended_at IS NULL) " +
                        "OR (status = 'CONSUMED' AND quantity = 0 AND ended_at IS NOT NULL) " +
                        "OR (status = 'DISCARDED' AND ended_at IS NOT NULL)), " +
                        "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE" +
                        ")"
        );

        // 3. Bang danh sach mua sam
        db.execSQL(
                "CREATE TABLE shopping_items (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "ingredient_id TEXT, " +
                        "name TEXT NOT NULL, " +
                        "category TEXT NOT NULL " +
                        "CHECK(category IN ('COOL','FREEZER','MEDICINE','DRY')), " +
                        "quantity REAL NOT NULL CHECK(quantity > 0), " +
                        "unit TEXT NOT NULL, " +
                        "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE" +
                        ")"
        );

        // Index ho tro truy van thuc pham
        db.execSQL(
                "CREATE INDEX idx_products_user_status " +
                        "ON products(user_id, status)"
        );

        // Index ho tro FEFO
        db.execSQL(
                "CREATE INDEX idx_products_fefo " +
                        "ON products(user_id, ingredient_id, status, expire_date)"
        );

        // Index ho tro danh sach mua sam
        db.execSQL(
                "CREATE INDEX idx_shopping_user " +
                        "ON shopping_items(user_id)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {
        throw new IllegalStateException(
                "Missing database migration: "
                        + oldVersion + " -> " + newVersion
        );
    }
}
