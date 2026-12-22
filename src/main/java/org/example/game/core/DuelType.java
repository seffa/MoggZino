package org.example.game.core;

import org.example.Phrases;
import org.example.game.multi.MultiplayerBlackjack;
import org.example.game.multi.MultiplayerRoulette;
import org.example.game.multi.MultiplayerRussianRoulette;

import java.util.Random;
import java.util.function.Function;
import java.util.function.Supplier;

/** единый источник правды про дуэльные игры */
public enum DuelType {

    ROULETTE("mp_roulette", "🎡 Рулетка", () -> Phrases.DUEL_ROULETTE_RULES, MultiplayerRoulette::new),
    RUSSIAN("mp_russian_roulette", "🔫 Револьвер",() -> Phrases.DUEL_RUSSIAN_ROULETTE_RULES, MultiplayerRussianRoulette::new),
    BLACKJACK("mp_blackjack", "🃏 Блэкджек", () -> Phrases.DUEL_BLACKJACK_RULES, MultiplayerBlackjack::new);

    private final String id;
    private final String title;
    private final Supplier<String> rules;
    private final Function<Random, MultiplayerGame> creator;

    /** создаёт игру по id; null — такой игры нет. единственная точка стыка комнат с играми */
    public static MultiplayerGame createById(String id, Random random) {
        DuelType type = of(id);
        return type == null ? null : type.create(random);
    }

    DuelType(String id, String title, Supplier<String> rules,
             Function<Random, MultiplayerGame> creator) {
        this.id = id;
        this.title = title;
        this.rules = rules;
        this.creator = creator;
    }

    public String id() { return id; }
    public String title() { return title; }

    /** правила без создания игры и без нового Phrases на каждый вызов */
    public String rules() { return rules.get(); }

    public MultiplayerGame create(Random random) { return creator.apply(random); }

    /** поиск по id; null — такой игры нет */
    public static DuelType of(String id) {
        for (DuelType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return null;
    }
}