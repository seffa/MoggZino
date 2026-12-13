package org.example.game.multi;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class MultiplayerRussianRouletteTest {

    @Test
    void testStartSetsInitialState() {
        MultiplayerRussianRoulette game = new MultiplayerRussianRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 200));

        assertEquals(1L, game.getCurrentPlayerId());
        assertFalse(game.isFinished());
    }

    @Test
    void testWrongPlayerCannotMove() {
        MultiplayerRussianRoulette game = new MultiplayerRussianRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        boolean result = game.makeMove(2L, "pull");
        assertFalse(result);
        assertEquals(1L, game.getCurrentPlayerId());
    }

    @Test
    void testInvalidAction() {
        MultiplayerRussianRoulette game = new MultiplayerRussianRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        boolean result = game.makeMove(1L, "fly");
        assertFalse(result);
    }

    @Test
    void testGameFinishesWhenSomeoneShoots() {
        boolean someoneDied = false;
        for (int i = 0; i < 100; i++) {
            MultiplayerRussianRoulette game = new MultiplayerRussianRoulette();
            game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

            game.makeMove(1L, "pull");
            if (game.isFinished()) {
                someoneDied = true;
                break;
            }
        }
        assertTrue(someoneDied, "Хотя бы один раз должен был произойти выстрел за 100 попыток");
    }

    @Test
    void testCannotMoveAfterGameFinished() {
        MultiplayerRussianRoulette game = null;
        for (int i = 0; i < 100; i++) {
            game = new MultiplayerRussianRoulette();
            game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));
            game.makeMove(1L, "pull");
            if (game.isFinished()) break;
        }

        if (game != null && game.isFinished()) {
            boolean result = game.makeMove(1L, "pull");
            assertFalse(result);
        }
    }

    @Test
    void testCalculateResults() {
        MultiplayerRussianRoulette game = null;
        for (int i = 0; i < 100; i++) {
            game = new MultiplayerRussianRoulette();
            game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 200));
            game.makeMove(1L, "pull");
            if (game.isFinished()) break;
        }

        if (game != null && game.isFinished()) {
            Map<Long, Integer> results = game.calculateResults();
            assertNotNull(results);
            assertEquals(2, results.size());
            assertTrue(results.containsKey(1L));
            assertTrue(results.containsKey(2L));

            int sum = results.get(1L) + results.get(2L);
            assertTrue(sum > 0);
        }
    }

    @Test
    void testGetStateFor() {
        MultiplayerRussianRoulette game = new MultiplayerRussianRoulette();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        String state1 = game.getStateFor(1L);
        String state2 = game.getStateFor(2L);

        assertNotNull(state1);
        assertNotNull(state2);
        assertTrue(state1.contains("Револьвер"));
        assertTrue(state2.contains("Соперник"));
    }

    @Test
    void testId() {
        MultiplayerRussianRoulette game = new MultiplayerRussianRoulette();
        assertEquals("mp_russian_roulette", game.id());
    }
}