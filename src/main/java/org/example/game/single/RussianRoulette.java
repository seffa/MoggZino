package org.example.game.single;

import org.example.game.core.QuickGame;
import org.example.game.core.RoundResult;

import java.util.Random;

public class RussianRoulette implements QuickGame {
    private final int bullets;
    private final int firedChamber;

    public RussianRoulette(Random random) {
        this(random.nextInt(5) + 1, random.nextInt(6));
    }

    /** конструктор для тестов: патроны и камора заданы явно */
    public RussianRoulette(int bullets, int firedChamber) {
        this.bullets = bullets;
        this.firedChamber = firedChamber;
    }

    /** стрелок жив? */
    public static boolean isSurvived(int bullets, int firedChamber) {
        return firedChamber >= bullets;
    }

    /** расчет выплаты */
    public static int payout(int bet, boolean survived) {
        return survived ? bet / 2 : -bet;
    }

    /** текст исхода выстрела */
    public static String resultText(int bullets, boolean survived, int bet) {
        String res = "В барабане было патронов: " + bullets + "\n";
        if (survived) {
            res += "Курок щелкнул вхолостую. Повезло повезло!\n";
            res += "Выигрыш: +" + bet / 2;
        } else {
            res += "💥 Выстрел! Ты застрелился...\n";
            res += "Потеряно: -" + bet;
        }
        return res;
    }

    /** играет раунд: дельта и текст считаются вместе */
    @Override
    public RoundResult play(int bet) {
        boolean survived = isSurvived(bullets, firedChamber);
        return new RoundResult(payout(bet, survived), resultText(bullets, survived, bet));
    }
}