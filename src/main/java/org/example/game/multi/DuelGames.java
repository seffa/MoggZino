package org.example.game.multi;

import org.example.game.core.MultiplayerGame;

import java.util.Random;

public class DuelGames {

    /** единственная точка стыка комнат с играми: по id создаёт партию */
    public static MultiplayerGame create(String id, Random random) {
        return switch (id) {
            case "mp_roulette" -> new MultiplayerRoulette(random);
            case "mp_russian_roulette" -> new MultiplayerRussianRoulette(random);
            case "mp_blackjack" -> new MultiplayerBlackjack(random);
            default -> null;
        };
    }
}