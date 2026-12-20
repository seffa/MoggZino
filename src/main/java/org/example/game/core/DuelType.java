package org.example.game.core;

import org.example.Phrases;
import org.example.game.multi.MultiplayerBlackjack;
import org.example.game.multi.MultiplayerRoulette;
import org.example.game.multi.MultiplayerRussianRoulette;

import java.util.Random;
import java.util.function.Function;

/** единый источник правды про дуэльные игры */
public enum DuelType {

    ROULETTE("mp_roulette", "🎡 Рулетка", Phrases::GetRoulette, MultiplayerRoulette::new),
    RUSSIAN("mp_russian_roulette", "🔫 Револьвер", Phrases::GetRussianRoulette, MultiplayerRussianRoulette::new),
    BLACKJACK("mp_blackjack", "🃏 Блэкджек", Phrases::GetBlackjack, MultiplayerBlackjack::new);

    private static final Phrases PHRASES = new Phrases();

    private final String id;
    private final String title;
    private final Function<Phrases, String> rules;
    private final Function<Random, MultiplayerGame> creator;

    DuelType(String id, String title, Function<Phrases, String> rules,
             Function<Random, MultiplayerGame> creator) {
        this.id = id;
        this.title = title;
        this.rules = rules;
        this.creator = creator;
    }

    public String id() { return id; }
    public String title() { return title; }

    /** правила без создания игры и без нового Phrases на каждый вызов */
    public String rules() { return rules.apply(PHRASES); }

    public MultiplayerGame create(Random random) { return creator.apply(random); }

    /** поиск по id; null — такой игры нет */
    public static DuelType of(String id) {
        for (DuelType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return null;
    }
}