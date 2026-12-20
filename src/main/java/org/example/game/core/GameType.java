package org.example.game.core;

import org.example.Phrases;
import org.example.game.common.Color;
import org.example.game.single.*;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/** единый источник правды про одиночные игры: id, подпись, правила, опции и создание */
public enum GameType {

    BONES("bones", "🎲 Кости", List.of(), () -> new Phrases().GetRulesBones(),
            (random, option, balance) -> new Bones(random)),

    SLOTS("slots", "🎰 Слоты", List.of(), () -> new Phrases().GetSlots(),
            (random, option, balance) -> new Slots(random)),

    ROULETTE("roulette", "🎡 Рулетка", List.of("красное", "черное", "зеро"),
            () -> new Phrases().GetRoulette(),
            (random, option, balance) -> {
                Color color = Color.fromText(option);
                return color == null ? null : new Roulette(random, color);
            }),

    RUSSIAN_ROULETTE("russian_roulette", "🔫 Русская рулетка", List.of(),
            () -> new Phrases().GetRussianRoulette(),
            (random, option, balance) -> new RussianRoulette(random)),

    UPGRADER("upgrader", "⬆️ Апгрейдер", List.of("Цель x2", "Цель x5", "Цель x10"),
            () -> new Phrases().GetUpgrader(),
            (random, option, balance) -> {
                if (option == null) return null;
                int target = switch (option) {
                    case "Цель x5" -> balance * 5;
                    case "Цель x10" -> balance * 10;
                    default -> balance * 2;
                };
                return new Upgrader(random, balance, target);
            }),

    BLACKJACK("blackjack", "🃏 Блэкджек", List.of(), () -> new Phrases().GetBlackjack(),
            (random, option, balance) -> new Blackjack(random));

    /** создание игры с учётом опции и баланса */
    public interface Creator {
        Game create(Random random, String option, int balance);
    }

    private final String id;
    private final String title;
    private final List<String> options;
    private final Supplier<String> rules;
    private final Creator creator;

    GameType(String id, String title, List<String> options, Supplier<String> rules, Creator creator) {
        this.id = id;
        this.title = title;
        this.options = options;
        this.rules = rules;
        this.creator = creator;
    }

    public String id() { return id; }
    public String title() { return title; }
    public List<String> options() { return options; }

    /** правила без создания игры */
    public String rules() { return rules.get(); }

    public Game create(Random random, String option, int balance) {
        return creator.create(random, option, balance);
    }

    /** поиск по id; null — такой игры нет */
    public static GameType of(String id) {
        for (GameType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return null;
    }
}