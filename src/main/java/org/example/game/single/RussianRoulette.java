package org.example.game.single;

import org.example.Phrases;
import org.example.game.core.QuickGame;

import java.util.Random;

public class RussianRoulette extends QuickGame {
    private final int bullets;
    private final int firedChamber;
    private int bet;
    private boolean win;

    public RussianRoulette(Random random) {
        super(random);
        this.bullets = random.nextInt(5) + 1;
        this.firedChamber = random.nextInt(6);
    }

    public RussianRoulette(Random random, int bullets, int firedChamber) {
        super(random);
        this.bullets = bullets;
        this.firedChamber = firedChamber;
    }

    @Override public String id() { return "russian_roulette"; }
    @Override public String rules() { return new Phrases().GetRussianRoulette(); }

    /** случайное число патронов в обойма */
    public static int generateBullets(Random random) {
        return random.nextInt(5) + 1;
    }

    /** рандом патронник в который бьёт курок */
    public static int generateFiredChamber(Random random) {
        return random.nextInt(6);
    }

    /** стреллк жив? */
    public static boolean isSurvived(int bullets, int firedChamber) {
        return firedChamber >= bullets;
    }

    /** расчет вывода */
    public static int payout(int bet, boolean survived) {
        if (survived) {
            return bet / 2;
        } else {
            return -bet;
        }
    }

    /** как стрельнул итог */
    public static String resultText(int bullets, boolean survived, int bet) {
        String res = "В барабане было патронов: " + bullets + "\n";
        if (survived) {
            res += "Курок щелкнул вхолостую. Повезло повезло!\n";
            res += "Выигрыш: +" + bet/2;
        } else {
            res += "💥 Выстрел! Ты лох застрелился...\n";
            res += "Потеряно: -" + bet;
        }
        return res;
    }

    @Override
    public int play(int bet) {
        this.bet = bet;
        this.win = isSurvived(bullets, firedChamber);
        return payout(bet, win);
    }

    @Override
    public String result() {
        return resultText(bullets, win, bet);
    }
}