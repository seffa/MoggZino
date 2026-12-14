package org.example.hall;

import org.example.game.core.GameFactory;
import java.util.List;

public class Level2 extends Level {
    public static final int THRESHOLD = 2000;

    public Level2(GameFactory factory) {
        super(factory);
    }

    @Override public int number() { return 2; }
    @Override public int threshold() { return THRESHOLD; }
    @Override public List<String> ids() { return List.of("roulette", "russian_roulette"); }
}