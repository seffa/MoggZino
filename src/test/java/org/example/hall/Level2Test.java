package org.example.hall;

import org.example.game.core.GameFactory;
import org.example.game.single.RussianRoulette;
import org.example.game.single.Roulette;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class Level2Test {

    Level hall = Levels.create(2, new GameFactory(new Random()));

    @Test
    void numberIsTwo() { assertEquals(2, hall.number()); }

    @Test
    void hasRouletteAndRussianRoulette() {
        assertTrue(hall.has("roulette"));
        assertTrue(hall.has("russian_roulette"));
        assertFalse(hall.has("bones"));
    }

    @Test
    void createsRoulette() { assertInstanceOf(Roulette.class, hall.create("roulette", "красное", 100)); }

    @Test
    void unknownColorIsNull() { assertNull(hall.create("roulette", "фиолетовое", 100)); }

    @Test
    void thresholdIsTwoThousand() { assertEquals(2000, hall.threshold()); }

    @Test
    void rouletteHasThreeOptions() {
        assertEquals(List.of("красное", "черное", "зеро"), hall.options("roulette"));
    }

    @Test
    void otherGamesHaveNoOptions() { assertTrue(hall.options("russian_roulette").isEmpty()); }

    @Test
    void missingOptionIsNull() { assertNull(hall.create("roulette", null, 100)); }

    @Test
    void createsRussianRoulette() {
        assertInstanceOf(RussianRoulette.class, hall.create("russian_roulette", null, 100));
    }

    @Test
    void unknownGameIsNull() { assertNull(hall.create("poker", "красное", 100)); }
}