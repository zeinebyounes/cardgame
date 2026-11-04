package com.example.memorycard.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/** Sauvegarde des scores, top 10, historique personnel. */
public class ScoreDao {
    private static final String SELECT = "SELECT s.id, u.username, s.level, s.moves, s.seconds, s.played_at FROM "
            + DatabaseHelper.T_SCORES + " s JOIN " + DatabaseHelper.T_USERS + " u ON u.id = s.user_id ";

    private final DatabaseHelper helper;

    public ScoreDao(Context context) {
        helper = new DatabaseHelper(context);
    }

    public void saveScore(long userId, int level, int moves, int seconds) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("level", level);
        v.put("moves", moves);
        v.put("seconds", seconds);
        v.put("played_at", System.currentTimeMillis());
        helper.getWritableDatabase().insert(DatabaseHelper.T_SCORES, null, v);
    }

    /** Top 10 d'un niveau : moins de coups d'abord, puis temps le plus court. */
    public List<Score> getTop10(int level) {
        return query(SELECT + "WHERE s.level = ? ORDER BY s.moves ASC, s.seconds ASC LIMIT 10",
                new String[]{String.valueOf(level)});
    }

    /** Historique d'un joueur, du plus récent au plus ancien. */
    public List<Score> getHistory(long userId) {
        return query(SELECT + "WHERE s.user_id = ? ORDER BY s.played_at DESC",
                new String[]{String.valueOf(userId)});
    }

    private List<Score> query(String sql, String[] args) {
        List<Score> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery(sql, args)) {
            while (c.moveToNext()) {
                list.add(new Score(c.getLong(0), c.getString(1), c.getInt(2),
                        c.getInt(3), c.getInt(4), c.getLong(5)));
            }
        }
        return list;
    }
}
