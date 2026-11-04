package com.example.memorycard.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Données des cartes (emoji) pour les 3 niveaux. */
public class CardData {
    public static final int LEVEL_EASY = 1;    // 6 paires
    public static final int LEVEL_MEDIUM = 2;  // 8 paires
    public static final int LEVEL_HARD = 3;    // 12 paires

    private static final List<String> EMOJIS = Arrays.asList(
            "🐶", "🐱", "🍎", "🚗", "🐼", "🍕", "⚽", "🌸", "🎈", "🍓", "🚀", "🎵");

    public static int getPairs(int level) {
        switch (level) {
            case LEVEL_MEDIUM: return 8;
            case LEVEL_HARD: return 12;
            default: return 6;
        }
    }

    public static int getColumns(int level) {
        return level == LEVEL_EASY ? 3 : 4;
    }

    public static String getLevelName(int level) {
        switch (level) {
            case LEVEL_MEDIUM: return "Moyen";
            case LEVEL_HARD: return "Difficile";
            default: return "Facile";
        }
    }

    /** Liste mélangée contenant chaque emoji deux fois. */
    public static List<String> getShuffledCards(int level) {
        List<String> pool = new ArrayList<>(EMOJIS);
        Collections.shuffle(pool);
        List<String> cards = new ArrayList<>();
        for (String e : pool.subList(0, getPairs(level))) {
            cards.add(e);
            cards.add(e);
        }
        Collections.shuffle(cards);
        return cards;
    }
}
