package org.example.game.single;

import org.example.Phrases;
import org.example.game.common.Color;
import org.example.game.core.QuickGame;

import java.util.Random;

public class Roulette extends QuickGame {
    private final int number;
    private final Color betOn;

    public Roulette(Random random, Color betOn) {
        super(random);
        this.betOn = betOn;
        number = random.nextInt(37);
    }

    @Override public String id() { return "roulette"; }
    @Override public String rules() { return new Phrases().GetRoulette(); }

    public static int spinWheel(Random random) {
        return random.nextInt(37);
    }

    public static int payout(int number, Color betOn, int bet) {
        if (Color.of(number) != betOn) return -bet;
        return betOn == Color.ZERO ? bet * 35 : bet;
    }

    public static String resultText(int number) {
        Color color = Color.of(number);
        return color.mark() + " выпало " + number + " (" + color.text() + ")";
    }


    @Override
    public int play(int bet) { return payout(number, betOn, bet); }

    @Override
    public String result() {
        return resultText(number);
    }

    public int number() { return number; }
}