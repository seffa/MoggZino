package org.example.game.core;

import java.util.Random;

public abstract class Game {
    /**генератор случайных чисел*/
    protected final Random random;

    protected Game(Random random) {
        this.random = random;
    }

    /** идентификатор игры: по нему зал создаёт гейм */
    public abstract String id();

    /**  текст правил для показа игроку */
    public abstract String rules();

}