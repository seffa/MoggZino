package org.example.hall;

import org.example.game.core.GameFactory;
import org.example.game.core.GameType;

import java.util.List;
import java.util.Map;

public class Levels {

    private record Config(int threshold, List<GameType> games) {}

    private static final Map<Integer, Config> CONFIGS = Map.of(
            1, new Config(0,    List.of(GameType.BONES, GameType.SLOTS)),
            2, new Config(2000, List.of(GameType.ROULETTE, GameType.RUSSIAN_ROULETTE)),
            3, new Config(5000, List.of(GameType.UPGRADER, GameType.BLACKJACK))
    );

    /** собирает зал из метаданных GameType; null — зала с таким номером нет */
    public static Level create(int number, GameFactory factory) {
        Config cfg = CONFIGS.get(number);
        if (cfg == null) return null;
        List<String> ids = cfg.games().stream().map(GameType::id).toList();
        return new Level(number, cfg.threshold(), ids, factory);
    }

    /** игры зала в порядке кнопок; пустой список — зала с таким номером нет */
    public static List<GameType> games(int number) {
        Config cfg = CONFIGS.get(number);
        return cfg == null ? List.of() : cfg.games();
    }

    /** номера залов по возрастанию */
    public static List<Integer> numbers() {
        return CONFIGS.keySet().stream().sorted().toList();
    }

    /** Возвращает порог входа для зала, или null если зала нет */
    public static Integer threshold(int number) {
        Config cfg = CONFIGS.get(number);
        return cfg == null ? null : cfg.threshold();
    }
}