package com.example.memorycard.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

/** Inscription / connexion. */
public class UserDao {
    private final DatabaseHelper helper;

    public UserDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public boolean usernameExists(String username) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT 1 FROM " + DatabaseHelper.T_USERS
                + " WHERE username = ? COLLATE NOCASE", new String[]{username})) {
            return c.moveToFirst();
        }
    }

    /** @return id du nouvel utilisateur, ou -1 si le username existe déjà. */
    public long register(String username, String password) {
        if (usernameExists(username)) return -1;
        String salt = PasswordUtils.generateSalt();
        ContentValues v = new ContentValues();
        v.put("username", username);
        v.put("salt", salt);
        v.put("password_hash", PasswordUtils.hash(password, salt));
        v.put("created_at", System.currentTimeMillis());
        return helper.getWritableDatabase().insert(DatabaseHelper.T_USERS, null, v);
    }

    /** @return id de l'utilisateur, ou -1 si identifiants incorrects. */
    public long login(String username, String password) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, salt, password_hash FROM " + DatabaseHelper.T_USERS
                + " WHERE username = ? COLLATE NOCASE", new String[]{username})) {
            if (c.moveToFirst() && PasswordUtils.verify(password, c.getString(1), c.getString(2))) {
                return c.getLong(0);
            }
        }
        return -1;
    }
}
