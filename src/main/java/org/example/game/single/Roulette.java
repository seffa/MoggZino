package org.example.game.single;

import org.example.game.common.Color;
import org.example.game.core.QuickGame;

import java.util.Random;

public class Roulette implements QuickGame{
    private final int number;
    private final Color betOn;
    private boolean played = false;

    /** фиксирует цвет ставки и крутит колесо 1 ра- */
    public Roulette(Random random, Color betOn) {
        this.betOn = betOn;
        number = random.nextInt(37);
    }

    /** крутка колеса: равновероятный номер 0-36 */
    public static int spinWheel(Random random) {
        return random.nextInt(37);
    }

    /** ставки на цвет: совпало -> плюс  (зеро - ×35!), не совпало -> минус */
    public static int payout(int number, Color betOn, int bet) {
        if (Color.of(number) != betOn) return -bet;
        return betOn == Color.ZERO ? bet * 35 : bet;
    }

    /** текст выпавшего номера с меткой цвета */
    public static String resultText(int number) {
        Color color = Color.of(number);
        return color.mark() + " выпало " + number + " (" + color.text() + ")";
    }

    @Override
    public int play(int bet) {
        int delta = payout(number, betOn, bet);
        played = true;
        return delta;
    }

    @Override
    public String result() {
        if (!played) {
            throw new IllegalStateException("Игра ещё не начата");
        }
        return resultText(number);
    }

    public int number() { return number; }
}