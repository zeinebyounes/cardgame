package com.example.memorycard.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Base SQLite : tables users et scores. */
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "memorycard.db";
    private static final int DB_VERSION = 1;

    public static final String T_USERS = "users";
    public static final String T_SCORES = "scores";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_USERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT NOT NULL UNIQUE,"
                + "password_hash TEXT NOT NULL,"
                + "salt TEXT NOT NULL,"
                + "created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE " + T_SCORES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL,"
                + "level INTEGER NOT NULL,"
                + "moves INTEGER NOT NULL,"
                + "seconds INTEGER NOT NULL,"
                + "played_at INTEGER NOT NULL,"
                + "FOREIGN KEY(user_id) REFERENCES " + T_USERS + "(id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + T_SCORES);
        db.execSQL("DROP TABLE IF EXISTS " + T_USERS);
        onCreate(db);
    }
}
