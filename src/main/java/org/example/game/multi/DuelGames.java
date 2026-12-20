package org.example.game.multi;

import org.example.game.core.DuelType;
import org.example.game.core.MultiplayerGame;

import java.util.Random;

public class DuelGames {

    /** создаёт дуэльную игру по id через метаданные DuelType */
    public static MultiplayerGame create(String id, Random random) {
        DuelType type = DuelType.of(id);
        return type == null ? null : type.create(random);
    }
}