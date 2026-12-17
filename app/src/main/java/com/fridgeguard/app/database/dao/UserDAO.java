
package com.fridgeguard.app.database.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.fridgeguard.app.database.FridgeDBHelper;
import com.fridgeguard.app.model.User;
import com.fridgeguard.app.utils.PasswordUtils;

public class UserDAO {

    private final FridgeDBHelper dbHelper;

    public UserDAO(Context context) {
        dbHelper = FridgeDBHelper.getInstance(context);
    }

    // Kiem tra ten dang nhap da ton tai
    public boolean isUsernameExists(String username) {

        if (username == null) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                FridgeDBHelper.TABLE_USERS,
                new String[]{"id"},
                "username = ?",
                new String[]{username.trim()},
                null, null, null)) {

            return cursor.moveToFirst();
        }
    }

    // Dang ky tai khoan
    public long register(String fullName,
                         String username,
                         String password) {

        if (fullName == null || fullName.trim().isEmpty()
                || username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return -1;
        }

        username = username.trim();

        if (isUsernameExists(username)) {
            return -1;
        }

        String hashedPassword =
                PasswordUtils.hashPassword(password);

        ContentValues values = new ContentValues();

        values.put("full_name", fullName.trim());
        values.put("username", username);
        values.put("password", hashedPassword);

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        return db.insertWithOnConflict(
                FridgeDBHelper.TABLE_USERS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );
    }

    // Dang nhap
    public User login(String username, String password) {

        if (username == null || password == null) {
            return null;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                FridgeDBHelper.TABLE_USERS,
                null,
                "username = ?",
                new String[]{username.trim()},
                null, null, null)) {

            if (cursor.moveToFirst()) {

                String storedPassword = cursor.getString(
                        cursor.getColumnIndexOrThrow("password")
                );

                if (PasswordUtils.verifyPassword(
                        password, storedPassword)) {

                    return cursorToUser(cursor);
                }
            }
        }

        return null;
    }

    // Lay thong tin nguoi dung theo ID
    public User getUserById(long userId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                FridgeDBHelper.TABLE_USERS,
                new String[]{"id", "full_name", "username"},
                "id = ?",
                new String[]{String.valueOf(userId)},
                null, null, null)) {

            if (cursor.moveToFirst()) {
                return cursorToUser(cursor);
            }
        }

        return null;
    }

    // Cap nhat ho ten
    public boolean updateFullName(long userId,
                                  String fullName) {

        if (userId <= 0 || fullName == null
                || fullName.trim().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("full_name", fullName.trim());

        int rows = db.update(
                FridgeDBHelper.TABLE_USERS,
                values,
                "id = ?",
                new String[]{String.valueOf(userId)}
        );

        return rows > 0;
    }

    // Doi mat khau
    public boolean changePassword(long userId,
                                  String oldPassword,
                                  String newPassword) {

        if (userId <= 0 || oldPassword == null
                || newPassword == null
                || newPassword.isEmpty()) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        String storedPassword;

        try (Cursor cursor = db.query(
                FridgeDBHelper.TABLE_USERS,
                new String[]{"password"},
                "id = ?",
                new String[]{String.valueOf(userId)},
                null, null, null)) {

            if (!cursor.moveToFirst()) {
                return false;
            }

            storedPassword = cursor.getString(
                    cursor.getColumnIndexOrThrow("password")
            );
        }

        if (!PasswordUtils.verifyPassword(
                oldPassword, storedPassword)) {
            return false;
        }

        ContentValues values = new ContentValues();

        values.put(
                "password",
                PasswordUtils.hashPassword(newPassword)
        );

        int rows = db.update(
                FridgeDBHelper.TABLE_USERS,
                values,
                "id = ? AND password = ?",
                new String[]{
                        String.valueOf(userId),
                        storedPassword
                }
        );

        return rows > 0;
    }

    // Chuyen du lieu SQLite thanh doi tuong User
    private User cursorToUser(Cursor cursor) {

        long id = cursor.getLong(
                cursor.getColumnIndexOrThrow("id")
        );

        String fullName = cursor.getString(
                cursor.getColumnIndexOrThrow("full_name")
        );

        String username = cursor.getString(
                cursor.getColumnIndexOrThrow("username")
        );

        return new User(id, fullName, username);
    }
}
