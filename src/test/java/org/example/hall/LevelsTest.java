package org.example.hall;

import org.example.game.core.Game;
import org.example.game.core.GameFactory;
import org.example.game.single.Bones;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class LevelsTest {

    private GameFactory factory() { return new GameFactory(new Random(1)); }

    @Test
    void createsFirstHall() {
        Level level = Levels.create(1, factory());
        assertNotNull(level);
        assertEquals(1, level.number());
        assertEquals(0, level.threshold());
        assertEquals(List.of("bones", "slots"), level.ids());
    }

    @Test
    void createsSecondHall() {
        Level level = Levels.create(2, factory());
        assertEquals(2, level.number());
        assertEquals(2000, level.threshold());
        assertEquals(List.of("roulette", "russian_roulette"), level.ids());
    }

    @Test
    void createsThirdHall() {
        Level level = Levels.create(3, factory());
        assertEquals(3, level.number());
        assertEquals(5000, level.threshold());
        assertEquals(List.of("upgrader", "blackjack"), level.ids());
    }

    @Test
    void unknownNumberIsNull() { assertNull(Levels.create(9, factory())); }

    @Test
    void hallKnowsOnlyItsGames() {
        Level level = Levels.create(1, factory());
        assertTrue(level.has("bones"));
        assertFalse(level.has("blackjack"));
    }

    @Test
    void foreignGameIsNotCreated() {
        Level level = Levels.create(1, factory());
        assertNull(level.create("blackjack", null, 100));
    }

    @Test
    void ownGameIsCreated() {
        Level level = Levels.create(1, factory());
        Game game = level.create("bones", null, 100);
        assertNotNull(game);
        assertInstanceOf(Bones.class, game);
    }

    @Test
    void optionsComeFromMetadata() {
        Level level = Levels.create(2, factory());
        assertEquals(List.of("красное", "черное", "зеро"), level.options("roulette"));
        assertTrue(level.options("russian_roulette").isEmpty());
    }
}