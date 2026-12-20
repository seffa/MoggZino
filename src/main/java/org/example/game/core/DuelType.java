package org.example.game.core;

import org.example.Phrases;
import org.example.game.multi.MultiplayerBlackjack;
import org.example.game.multi.MultiplayerRoulette;
import org.example.game.multi.MultiplayerRussianRoulette;

import java.util.function.Supplier;

/** единый источник правды про дуэльные игры */
public enum DuelType {

    ROULETTE("mp_roulette", "🎡 Рулетка", () -> new Phrases().GetRoulette(), MultiplayerRoulette::new),
    RUSSIAN("mp_russian_roulette", "🔫 Револьвер", () -> new Phrases().GetRussianRoulette(), MultiplayerRussianRoulette::new),
    BLACKJACK("mp_blackjack", "🃏 Блэкджек", () -> new Phrases().GetBlackjack(), MultiplayerBlackjack::new);

    private final String id;
    private final String title;
    private final Supplier<String> rules;
    private final Supplier<MultiplayerGame> creator;

    DuelType(String id, String title, Supplier<String> rules, Supplier<MultiplayerGame> creator) {
        this.id = id;
        this.title = title;
        this.rules = rules;
        this.creator = creator;
    }

    public String id() { return id; }
    public String title() { return title; }
    public String rules() { return rules.get(); }
    public MultiplayerGame create() { return creator.get(); }

    public static DuelType of(String id) {
        for (DuelType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return null;
    }
}