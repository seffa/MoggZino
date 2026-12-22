package org.example.game.single;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import org.example.game.core.RoundResult;

class UpgraderTest {

    @Test
    void multiplierCalculationIsCorrect() {
        assertEquals(11.0, Upgrader.calculateMultiplier(1000, 2000, 100));
    }

    @Test
    void chanceCalculationIsCorrect() {
        assertEquals(0.08636, Upgrader.calculateChance(11.0), 0.0001);
    }

    @Test
    void winReturnsTargetDifference() {
        assertEquals(1000, new Upgrader(1000, 2000, 0).play(100).delta());
    }

    @Test
    void loseReturnsNegativeBet() {
        assertEquals(-100, new Upgrader(1000, 2000, 9999).play(100).delta());
    }

    @Test
    void boundaryWinLossCheck() {
        assertTrue(Upgrader.isWin(863, 0.08636));
        assertFalse(Upgrader.isWin(864, 0.08636));
    }

    @Test
    void houseEdgeAlwaysHolds() {
        Random random = new Random(42);
        int currentBalance = 1000;
        int target = 2000;
        int bet = 100;
        int rounds = 100_000;

        int totalDelta = 0;
        for (int i = 0; i < rounds; i++) {
            Upgrader game = new Upgrader(random, currentBalance, target);
            totalDelta += game.play(bet).delta();
        }

        double expectedLoss = rounds * bet * -0.05;
        assertTrue(Math.abs(totalDelta - expectedLoss) < (rounds * bet * 0.05),
                "RTP апгрейдера не сходится: " + totalDelta);
    }

    @Test
    void textShowsDetails() {
        RoundResult round = new Upgrader(1000, 2000, 0).play(100);
        assertTrue(round.text().contains("Цель: 2000"));
        assertTrue(round.text().contains("Ставка: 100"));
        assertTrue(round.text().contains("x11.00"));
        assertTrue(round.text().contains("8.6%"));
        assertTrue(round.text().contains("УСПЕХ"));
    }

    @Test
    void playIsRepeatableAndOrderIndependent() {
        Upgrader game = new Upgrader(1000, 2000, 0);
        assertEquals(game.play(100), game.play(100));
    }
}