package org.example.hall;

import org.example.game.core.GameFactory;
import org.example.game.single.Bones;
import org.example.game.single.Slots;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class Level1Test {

    Level hall = Levels.create(1, new GameFactory(new Random()));

    @Test
    void numberIsOne() { assertEquals(1, hall.number()); }

    @Test
    void hasBonesAndSlots() {
        assertTrue(hall.has("bones"));
        assertTrue(hall.has("slots"));
        assertFalse(hall.has("roulette"));
    }

    @Test
    void thresholdIsZero() { assertEquals(0, hall.threshold()); }

    @Test
    void createsBones() { assertInstanceOf(Bones.class, hall.create("bones", null, 0)); }

    @Test
    void createsSlots() { assertInstanceOf(Slots.class, hall.create("slots", null, 0)); }

    @Test
    void unknownGameIsNull() { assertNull(hall.create("poker", null, 0)); }

    @Test
    void createsFreshInstances() { assertNotSame(hall.create("bones", null, 0), hall.create("bones", null, 0)); }
}