package org.example.game.single;

import org.example.Phrases;
import org.example.game.common.Roll;
import org.example.game.core.QuickGame;

import java.util.Random;

public class Bones extends QuickGame {
    private final Roll roll;

    /** бросает два кубика один раз, сразу фиксит результат */
    public Bones(Random random) {
        super(random);
        roll = new Roll(random.nextInt(6) + 1, random.nextInt(6) + 1);
    }

    @Override public String id() { return "bones"; }
    @Override public String rules() { return new Phrases().GetRulesBones(); }


    /** подсчет: 7/11 — плюс утроенная ставка, 2/12 — минус ставка, либо ноль*/
    public static int payout(Roll roll, int bet) {
        int sum = roll.sum();
        if (sum == 7 || sum == 11) return bet * 3;
        if (sum == 2 || sum == 12) return -bet;
        return 0;
    }

    /** Строка для показа броска */
    public static String text(Roll roll) {
        return "🎲 " + roll.first() + " + " + roll.second() + " = " + roll.sum();
    }

    /** итог этого раунда при ставке. */
    @Override public int play(int bet) { return payout(roll, bet); }

    /** показ уже выпавших кубиков. */
    @Override public String result() { return text(roll); }

    /** выпавший бросок ток для тестов */
    public Roll roll() { return roll; }
}