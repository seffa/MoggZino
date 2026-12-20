package org.example.hall;

import org.example.game.core.Game;
import org.example.game.core.GameFactory;

import java.util.List;

public class Level {
    private final int number;
    private final int threshold;
    private final List<String> ids;
    private final GameFactory factory;

    /** зал — это данные: номер, порог входа и список игр; поведение общее для всех залов */
    public Level(int number, int threshold, List<String> ids, GameFactory factory) {
        this.number = number;
        this.threshold = threshold;
        this.ids = ids;
        this.factory = factory;
    }

    /** номер зала */
    public int number() { return number; }

    /** порог входа в фишках */
    public int threshold() { return threshold; }

    /** игры зала в порядке кнопок */
    public List<String> ids() { return ids; }

    /** варианты ставки для игры; берём из метаданных через фабрику */
    public List<String> options(String id) { return factory.options(id); }

    /** есть ли такая игра в этом зале */
    public boolean has(String id) { return ids.contains(id); }

    /** создаёт игру, только если она есть в этом зале; иначе null */
    public Game create(String id, String option, int balance) {
        if (!ids.contains(id)) return null;
        return factory.create(id, option, balance);
    }
}