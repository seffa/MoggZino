package org.example.hall;

import org.example.game.core.GameFactory;

public class Levels {
    public static Level create(int number, GameFactory factory) {
        /** тут мы залы выбираем ну свичом куда попадаешь */
        return switch (number) {
            case 1 -> new Level1(factory);
            case 2 -> new Level2(factory);
            case 3 -> new Level3(factory);
            default -> null;
        };
    }
}