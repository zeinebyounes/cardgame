package com.example.memorycard.data;

public class Score {
    public final long id;
    public final String username;
    public final int level;
    public final int moves;
    public final int seconds;
    public final long playedAt;

    public Score(long id, String username, int level, int moves, int seconds, long playedAt) {
        this.id = id;
        this.username = username;
        this.level = level;
        this.moves = moves;
        this.seconds = seconds;
        this.playedAt = playedAt;
    }
}
