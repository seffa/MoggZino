package org.example.hall;

import org.example.game.core.Game;
import org.example.game.core.GameFactory;

import java.util.List;

public class Level {
    private final int number;
    private final int threshold;
    private final List<String> ids;
    private final GameFactory factory;

    public Level(int number, int threshold, List<String> ids, GameFactory factory) {
        this.number = number;
        this.threshold = threshold;
        this.ids = ids;
        this.factory = factory;
    }

    public int number() { return number; }
    public int threshold() { return threshold; }
    public List<String> ids() { return ids; }

    public List<String> options(String id) {
        return factory.options(id);
    }

    public boolean has(String id) {
        return ids.contains(id);
    }

    public Game create(String id, String option, int balance) {
        if (!ids.contains(id)) return null;
        return factory.create(id, option, balance);
    }
}