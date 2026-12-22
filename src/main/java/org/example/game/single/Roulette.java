package org.example.game.single;

import org.example.game.common.Color;
import org.example.game.core.QuickGame;
import org.example.game.core.RoundResult;

import java.util.Random;

public class Roulette implements QuickGame {
    private final int number;
    private final Color betOn;

    /** фиксирует цвет ставки и крутит колесо один раз */
    public Roulette(Random random, Color betOn) {
        this.betOn = betOn;
        number = random.nextInt(37);
    }

    /** крутка колеса: равновероятный номер 0-36 */
    public static int spinWheel(Random random) {
        return random.nextInt(37);
    }

    /** ставки на цвет: совпало — плюс (зеро ×35), не совпало — минус */
    public static int payout(int number, Color betOn, int bet) {
        if (Color.of(number) != betOn) return -bet;
        return betOn == Color.ZERO ? bet * 35 : bet;
    }

    /** текст выпавшего номера с меткой цвета */
    public static String resultText(int number) {
        Color color = Color.of(number);
        return color.mark() + " выпало " + number + " (" + color.text() + ")";
    }

    /** играет раунд: дельта и текст считаются вместе */
    @Override
    public RoundResult play(int bet) {
        return new RoundResult(payout(number, betOn, bet), resultText(number));
    }

    public int number() { return number; }
}