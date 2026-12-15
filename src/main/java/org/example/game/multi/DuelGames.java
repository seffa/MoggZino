package org.example.game.multi;

import org.example.game.core.MultiplayerGame;

import java.util.Random;

public class DuelGames {

    public static MultiplayerGame create(String id, Random random) {
        return switch (id) {
            case "mp_roulette" -> new MultiplayerRoulette();
            case "mp_russian_roulette" -> new MultiplayerRussianRoulette();
            case "mp_blackjack" -> new MultiplayerBlackjack();
            default -> null;
        };
    }
}