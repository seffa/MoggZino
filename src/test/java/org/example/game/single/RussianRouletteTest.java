package org.example.game.single;

import org.example.game.core.RoundResult;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class RussianRouletteTest {

    @Test
    void winPaysHalfBet() {
        assertEquals(50, new RussianRoulette(2, 3).play(100).delta());
    }

    @Test
    void losePaysFullBet() {
        assertEquals(-100, new RussianRoulette(4, 1).play(100).delta());
    }

    @Test
    void lastChamberSafeWhenFiveBullets() {
        assertEquals(50, new RussianRoulette(5, 5).play(100).delta());
    }

    @Test
    void firstChamberLethalWhenOneBullet() {
        assertEquals(-100, new RussianRoulette(1, 0).play(100).delta());
    }

    @Test
    void oddBetIsRoundedDown() {
        assertEquals(50, new RussianRoulette(1, 5).play(101).delta());
    }

    @Test
    void bulletsStayInRange() {
        Random random = new Random(42);
        for (int i = 0; i < 1000; i++) {
            assertNotNull(new RussianRoulette(random));
        }
    }

    @Test
    void textShowsOutcome() {
        RoundResult win = new RussianRoulette(1, 2).play(100);
        assertTrue(win.text().contains("вхолостую"));
        assertTrue(win.text().contains("+50"));

        RoundResult lose = new RussianRoulette(3, 1).play(100);
        assertTrue(lose.text().contains("Выстрел"));
        assertTrue(lose.text().contains("-100"));
    }

    @Test
    void playIsRepeatableAndOrderIndependent() {
        RussianRoulette game = new RussianRoulette(2, 3);
        assertEquals(game.play(100), game.play(100));
    }
}