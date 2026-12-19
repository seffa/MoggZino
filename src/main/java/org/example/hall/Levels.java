package org.example.hall;

import org.example.game.core.GameFactory;

import java.util.List;
import java.util.Map;

public class Levels {

    private record Config(int threshold, List<String> ids) {}

    private static final Map<Integer, Config> CONFIGS = Map.of(
            1, new Config(0,    List.of("bones", "slots")),
            2, new Config(2000, List.of("roulette", "russian_roulette")),
            3, new Config(5000, List.of("upgrader", "blackjack"))
    );

    public static Level create(int number, GameFactory factory) {
        Config cfg = CONFIGS.get(number);
        if (cfg == null) return null;
        return new Level(number, cfg.threshold(), cfg.ids(), factory);
    }
}