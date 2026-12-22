package org.example.game.single;

import org.example.Phrases;
import org.example.game.core.QuickGame;

import java.util.Random;

public class RussianRoulette implements QuickGame {
    private final int bullets;
    private final int firedChamber;
    private int bet;
    private boolean win;
    private boolean played = false;

    public RussianRoulette(Random random) {
        this.bullets = random.nextInt(5) + 1;
        this.firedChamber = random.nextInt(6);
    }

    public RussianRoulette(Random random, int bullets, int firedChamber) {
        this.bullets = bullets;
        this.firedChamber = firedChamber;
    }

    @Override public String id() { return "russian_roulette"; }
    @Override public String rules() { return Phrases.RUSSIAN_ROULETTE_RULES; }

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
            res += "💥 Выстрел! Ты застрелился...\n";
            res += "Потеряно: -" + bet;
        }
        return res;
    }

    @Override
    public int play(int bet) {
        this.bet = bet;
        this.win = isSurvived(bullets, firedChamber);
        this.played = true;
        return payout(bet, win);
    }

    @Override
    public String result() {
        if (!played) {
            return "Игра ещё не начата";
        }
        return resultText(bullets, win, bet);
    }
}