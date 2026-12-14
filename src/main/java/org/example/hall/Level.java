package org.example.hall;

import org.example.game.core.Game;
import org.example.game.core.GameFactory;
import java.util.List;

public abstract class Level {
    protected final GameFactory factory; // <-- Фабрика вместо Random

    protected Level(GameFactory factory) {
        this.factory = factory;
    }

    public abstract int number();
    public abstract int threshold();
    public abstract List<String> ids();

    public List<String> options(String id) {
        return factory.options(id);
    }

    public boolean has(String id) {
        return ids().contains(id);
    }

    public Game create(String id, String option, int balance) {
        if (!ids().contains(id)) return null; // Уровень не знает эту игру
        return factory.create(id, option, balance);
    }
}