package org.example.game.core;

import org.example.game.single.*;
import org.example.game.common.Color;
import java.util.List;
import java.util.Random;

public class GameFactory {
    private final Random random;

    /** хрaнит генератор. один на все игры, чтобы в тестах можно было подставить зерно */
    public GameFactory(Random random) {
        this.random = random;
    }

    /** создаёт игру по id. рулетке нужен цвет, апгрейдеру цель  */
    public Game create(String id, String option, int balance) {
        return switch (id) {
            case "bones" -> new Bones(random);
            case "slots" -> new Slots(random);
            case "blackjack" -> new Blackjack(random);
            case "russian_roulette" -> new RussianRoulette(random);
            case "roulette" -> {
                if (option == null) yield null;
                Color color = Color.fromText(option);
                yield color == null ? null : new Roulette(random, color);
            }
            case "upgrader" -> {
                if (option == null) yield null;
                int target = switch (option) {
                    case "Цель x2" -> balance * 2;
                    case "Цель x5" -> balance * 5;
                    case "Цель x10" -> balance * 10;
                    default -> balance * 2;
                };
                yield new Upgrader(random, balance, target);
            }
            default -> null;
        };
    }

    /** варианты ставки для игры: цвета рулетки, цели апгрейда */
    public List<String> options(String id) {
        return switch (id) {
            case "roulette" -> List.of("красное", "черное", "зеро");
            case "upgrader" -> List.of("Цель x2", "Цель x5", "Цель x10");
            default -> List.of();
        };
    }
}