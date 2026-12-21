package org.example.hall;

import org.example.game.core.GameFactory;
import org.example.game.core.GameType;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Levels {

    private record Config(int threshold, List<GameType> games) {}

    private static final Map<Integer, Config> CONFIGS = Map.of(
            1, new Config(0,    List.of(GameType.BONES, GameType.SLOTS)),
            2, new Config(2000, List.of(GameType.ROULETTE, GameType.RUSSIAN_ROULETTE)),
            3, new Config(5000, List.of(GameType.UPGRADER, GameType.BLACKJACK))
    );

    /**
     * Кэш уровней. Гарантирует, что объект Level для конкретного номера
     * будет создан ровно один раз за всё время жизни приложения.
     */
    private static final Map<Integer, Level> CACHE = new ConcurrentHashMap<>();

    /**
     * Возвращает уровень из кэша или создаёт его, если его там ещё нет.
     * Потокобезопасно благодаря computeIfAbsent.
     */
    public static Level create(int number, GameFactory factory) {
        return CACHE.computeIfAbsent(number, n -> {
            Config cfg = CONFIGS.get(n);
            if (cfg == null) return null;
            List<String> ids = cfg.games().stream().map(GameType::id).toList();
            return new Level(n, cfg.threshold(), ids, factory);
        });
    }

    /** Возвращает порог входа для зала, или null если зала нет */
    public static Integer threshold(int number) {
        Config cfg = CONFIGS.get(number);
        return cfg == null ? null : cfg.threshold();
    }
}