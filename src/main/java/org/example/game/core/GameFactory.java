package org.example.game.core;

import java.util.List;
import java.util.Random;

public class GameFactory {
    private final Random random;

    /** держит генератор, один на все игры */
    public GameFactory(Random random) { this.random = random; }

    /** создаёт игру через метаданные */
    public Game create(String id, String option, int balance) {
        GameType type = GameType.of(id);
        return type == null ? null : type.create(random, option, balance);
    }

    /** опции ставки берутся из GameType */
    public List<String> options(String id) {
        GameType type = GameType.of(id);
        return type == null ? List.of() : type.options();
    }
}