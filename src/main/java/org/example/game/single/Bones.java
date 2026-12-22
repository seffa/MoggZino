package org.example.game.single;

import org.example.game.common.Roll;
import org.example.game.core.QuickGame;
import org.example.game.core.RoundResult;

import java.util.Random;

public class Bones implements QuickGame {
    private final Roll roll;

    /** бросает два кубика один раз, сразу фиксит результат */
    public Bones(Random random) {
        roll = new Roll(random.nextInt(6) + 1, random.nextInt(6) + 1);
    }

    /** подсчет: 7/11 — плюс утроенная ставка, 2/12 — минус ставка, либо ноль */
    public static int payout(Roll roll, int bet) {
        int sum = roll.sum();
        if (sum == 7 || sum == 11) return bet * 3;
        if (sum == 2 || sum == 12) return -bet;
        return 0;
    }

    /** строка для показа броска */
    public static String text(Roll roll) {
        return "🎲 " + roll.first() + " + " + roll.second() + " = " + roll.sum();
    }

    /** играет раунд: дельта и текст считаются вместе */
    @Override
    public RoundResult play(int bet) {
        return new RoundResult(payout(roll, bet), text(roll));
    }

    /** выпавший бросок только для тестов */
    public Roll roll() { return roll; }
}