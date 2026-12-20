package org.example.hall;

import org.example.game.core.GameFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Levels {

    private record Config(int threshold, List<String> ids) {}

    private static final Map<Integer, Config> CONFIGS = Map.of(
            1, new Config(0,    List.of("bones", "slots")),
            2, new Config(2000, List.of("roulette", "russian_roulette")),
            3, new Config(5000, List.of("upgrader", "blackjack"))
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
    public static Level get(int number, GameFactory factory) {
        return CACHE.computeIfAbsent(number, n -> {
            Config cfg = CONFIGS.get(n);
            if (cfg == null) return null;
            return new Level(n, cfg.threshold(), cfg.ids(), factory);
        });
    }

    /**
     * Оставляем как alias для обратной совместимости,
     * чтобы не переписывать Player.java и другие места.
     */
    public static Level create(int number, GameFactory factory) {
        return get(number, factory);
    }
}