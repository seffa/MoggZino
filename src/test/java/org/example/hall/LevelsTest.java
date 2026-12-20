package org.example.hall;

import org.example.game.core.GameFactory;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class LevelsTest {

    @Test
    void createsFirstHall() {
        Level level = Levels.create(1, new GameFactory(new Random(1)));
        assertNotNull(level);
        assertEquals(1, level.number());
        assertEquals(0, level.threshold());
        assertEquals(List.of("bones", "slots"), level.ids());
    }

    @Test
    void createsSecondHall() {
        Level level = Levels.create(2, new GameFactory(new Random(1)));
        assertNotNull(level);
        assertEquals(2, level.number());
        assertEquals(2000, level.threshold());
        assertEquals(List.of("roulette", "russian_roulette"), level.ids());
    }

    @Test
    void createsThirdHall() {
        Level level = Levels.create(3, new GameFactory(new Random(1)));
        assertNotNull(level);
        assertEquals(3, level.number());
        assertEquals(5000, level.threshold());
        assertEquals(List.of("upgrader", "blackjack"), level.ids());
    }

    @Test
    void unknownNumberIsNull() {
        assertNull(Levels.create(9, new GameFactory(new Random(1))));
    }
}