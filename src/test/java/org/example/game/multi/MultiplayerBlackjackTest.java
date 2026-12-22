package org.example.game.multi;

import org.example.game.core.DuelType;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class MultiplayerBlackjackTest {

    @Test
    void testStartSetsInitialState() {
        MultiplayerBlackjack game = new MultiplayerBlackjack();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 200));

        assertEquals(1L, game.getCurrentPlayerId());
        assertFalse(game.isFinished());
    }

    @Test
    void testTurnOrder() {
        MultiplayerBlackjack game = new MultiplayerBlackjack();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        assertEquals(1L, game.getCurrentPlayerId());
        game.makeMove(1L, "stand");

        assertEquals(2L, game.getCurrentPlayerId());
        game.makeMove(2L, "stand");

        assertTrue(game.isFinished());
    }

    @Test
    void testWrongPlayerCannotMove() {
        MultiplayerBlackjack game = new MultiplayerBlackjack();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        boolean result = game.makeMove(2L, "hit");
        assertFalse(result);
        assertEquals(1L, game.getCurrentPlayerId());
    }

    @Test
    void testStandAction() {
        MultiplayerBlackjack game = new MultiplayerBlackjack();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        boolean result = game.makeMove(1L, "stand");
        assertTrue(result);
        assertEquals(2L, game.getCurrentPlayerId());
    }

    @Test
    void testInvalidAction() {
        MultiplayerBlackjack game = new MultiplayerBlackjack();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        boolean result = game.makeMove(1L, "fly");
        assertFalse(result);
    }

    @Test
    void testCannotMoveAfterGameFinished() {
        MultiplayerBlackjack game = new MultiplayerBlackjack();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        game.makeMove(1L, "stand");
        game.makeMove(2L, "stand");
        assertTrue(game.isFinished());

        boolean result = game.makeMove(1L, "hit");
        assertFalse(result);
    }

    @Test
    void testCalculateResults() {
        MultiplayerBlackjack game = new MultiplayerBlackjack();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 200));

        game.makeMove(1L, "stand");
        game.makeMove(2L, "stand");
        assertTrue(game.isFinished());

        Map<Long, Integer> results = game.calculateResults();
        assertNotNull(results);
        assertEquals(2, results.size());
        assertTrue(results.containsKey(1L));
        assertTrue(results.containsKey(2L));
    }

    @Test
    void testGetStateFor() {
        MultiplayerBlackjack game = new MultiplayerBlackjack();
        game.start(List.of(1L, 2L), Map.of(1L, 100, 2L, 100));

        String state1 = game.getStateFor(1L);
        String state2 = game.getStateFor(2L);

        assertNotNull(state1);
        assertNotNull(state2);
        assertTrue(state1.contains("Твои карты"));
        assertTrue(state2.contains("Твои карты"));
    }

    @Test
    void testId() {
        MultiplayerBlackjack game = new MultiplayerBlackjack();
        assertEquals("mp_blackjack", DuelType.BLACKJACK.id());
    }
}