package org.example.room;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    private Room room() { return new Room("abc123", 1L, 100, "stub", 0); }

    private Room playing() {
        Room room = room();
        room.join(2L, 0);
        room.start(new StubDuelGame(Map.of(1L, 100, 2L, -100)), 0);
        return room;
    }

    @Test
    void startsOpen() {
        Room room = room();
        assertEquals(Room.Phase.OPEN, room.phase());
        assertTrue(room.has(1L));
        assertFalse(room.has(2L));
    }

    @Test
    void tinyAnteRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Room("x", 1L, 5, "stub", 0));
    }

    @Test
    void selfJoinRejected() {
        Room room = room();
        assertThrows(IllegalArgumentException.class, () -> room.join(1L, 0));
    }

    @Test
    void secondJoinRejected() {
        Room room = room();
        room.join(2L, 0);
        assertThrows(IllegalStateException.class, () -> room.join(3L, 0));
    }

    @Test
    void startMovesToPlaying() {
        Room room = playing();
        assertEquals(Room.Phase.PLAYING, room.phase());
        assertEquals(Room.TURN_TTL, room.deadline());
    }

    @Test
    void startWithoutGuestRejected() {
        Room room = room();
        assertThrows(IllegalStateException.class,
                () -> room.start(new StubDuelGame(Map.of()), 0));
    }

    @Test
    void actExtendsDeadline() {
        Room room = room();
        room.join(2L, 0);
        room.start(new StubDuelGame(Map.of(1L, 90, 2L, -100)) {
            @Override public boolean makeMove(long playerId, String action) { return true; }
            @Override public boolean isFinished() { return false; }
        }, 0);

        assertTrue(room.act(1L, "go", 30_000));
        assertEquals(30_000 + Room.TURN_TTL, room.deadline());
    }

    @Test
    void finishTakesPayoutsFromGame() {
        Room room = playing();
        room.act(1L, "go", 1000);
        assertEquals(Room.Phase.DONE, room.phase());
        assertEquals(90, room.payouts().get(1L));
        assertEquals(-100, room.payouts().get(2L));
    }

    @Test
    void instantGameFinishesOnStart() {
        Room room = room();
        room.join(2L, 0);
        room.start(new StubDuelGame(Map.of(1L, 100, 2L, -100), true), 0);
        assertEquals(Room.Phase.DONE, room.phase());
    }

    @Test
    void forfeitTakesRake() {
        Room room = playing();
        room.forfeit(2L);
        assertEquals(-100, room.payouts().get(2L));
        assertEquals(90, room.payouts().get(1L));
        assertEquals(Room.Phase.DONE, room.phase());
    }

    @Test
    void timeoutPunishesLazyPlayer() {
        Room room = playing();
        room.timeout(Room.TURN_TTL);
        assertEquals(-100, room.payouts().get(1L));
        assertEquals(90, room.payouts().get(2L));
    }

    @Test
    void timeoutBeforeDeadlineDoesNothing() {
        Room room = playing();
        room.timeout(Room.TURN_TTL - 1);
        assertEquals(Room.Phase.PLAYING, room.phase());
    }

    @Test
    void openRoomExpiresToCancel() {
        Room room = room();
        room.timeout(Room.OPEN_TTL);
        assertEquals(Room.Phase.DONE, room.phase());
        assertEquals(0, room.payouts().get(1L));
    }

    @Test
    void cancelReturnsZero() {
        Room room = playing();
        room.cancel();
        assertEquals(0, room.payouts().get(1L));
        assertEquals(0, room.payouts().get(2L));
    }

    @Test
    void outsiderGetsNoActions() {
        Room room = playing();
        assertTrue(room.actionsFor(3L).isEmpty());
        assertFalse(room.act(3L, "go", 0));
    }

    @Test
    void opponentLookup() {
        Room room = playing();
        assertEquals(2L, room.opponentOf(1L));
        assertEquals(1L, room.opponentOf(2L));
    }

    @Test
    void voluntaryExitHasItsOwnText() {
        Room room = playing();
        room.forfeit(2L, true);
        assertTrue(room.stateFor(2L).contains("вышел"));
        assertTrue(room.stateFor(1L).contains("победил"));
    }

    @Test
    void timeoutTextSaysNotInTime() {
        Room room = playing();
        room.timeout(Room.TURN_TTL);
        assertTrue(room.stateFor(1L).contains("не сделал ход вовремя"));
        assertTrue(room.stateFor(2L).contains("победил"));
    }

    @Test
    void eventTextKnowsWhoMoved() {
        Room room = playing();
        room.act(1L, "go", 1000);
        assertTrue(room.eventText(1L).startsWith("Ты"));
        assertTrue(room.eventText(2L).startsWith("Соперник"));
    }

}