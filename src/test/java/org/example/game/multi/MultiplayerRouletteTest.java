package org.example.game.multi;

import org.example.game.core.DuelType;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class MultiplayerRouletteTest {

    @Test
    void testStartSetsInitialState() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 200));

        assertFalse(game.isFinished());
    }

    @Test
    void testBothPlayersCanPlaceBets() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 200));

        boolean result1 = game.makeMove(1L, "color:красное");
        assertTrue(result1);
        assertFalse(game.isFinished());

        boolean result2 = game.makeMove(2L, "color:черное");
        assertTrue(result2);
        assertTrue(game.isFinished());
    }

    @Test
    void testInvalidAction() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        boolean result = game.makeMove(1L, "fly");
        assertFalse(result);
    }

    @Test
    void testInvalidColor() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        boolean result = game.makeMove(1L, "color:синее");
        assertFalse(result);
    }

    @Test
    void testCannotMoveAfterGameFinished() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        game.makeMove(1L, "color:красное");
        game.makeMove(2L, "color:черное");
        assertTrue(game.isFinished());

        boolean result = game.makeMove(1L, "color:красное");
        assertFalse(result);
    }

    @Test
    void testCalculateResults() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 200));

        game.makeMove(1L, "color:красное");
        game.makeMove(2L, "color:черное");
        assertTrue(game.isFinished());

        Map<Long, Integer> results = game.calculateResults();
        assertNotNull(results);
        assertEquals(2, results.size());
        assertTrue(results.containsKey(1L));
        assertTrue(results.containsKey(2L));
    }

    @Test
    void testGetStateFor() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        String state = game.getStateFor(1L);
        assertNotNull(state);
        assertTrue(state.contains("Выбери цвет"));
    }

    @Test
    void testGetStateForAfterFinish() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        game.makeMove(1L, "color:красное");
        game.makeMove(2L, "color:черное");

        String state = game.getStateFor(1L);
        assertNotNull(state);
        assertTrue(state.contains("выпало"));
    }

    @Test
    void testGetCurrentPlayerId() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        assertEquals(-1, game.getCurrentPlayerId());
    }

    @Test
    void testId() {
        MultiplayerRoulette game = new MultiplayerRoulette();
        assertEquals("mp_roulette", DuelType.ROULETTE.id());
    }
}