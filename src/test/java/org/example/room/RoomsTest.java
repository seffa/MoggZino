package org.example.room;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class RoomsTest {

    private Rooms rooms(AtomicLong clock) { return new Rooms(clock::get, new Random(1)); }

    @Test
    void createAndFind() {
        Rooms rooms = rooms(new AtomicLong());
        Room room = rooms.create(1L, 100, "stub");
        assertSame(room, rooms.of(1L));
        assertSame(room, rooms.byId(room.id()));
        assertEquals(6, room.id().length());
    }

    @Test
    void onePlayerOneRoom() {
        Rooms rooms = rooms(new AtomicLong());
        rooms.create(1L, 100, "stub");
        assertThrows(IllegalStateException.class, () -> rooms.create(1L, 100, "stub"));
    }

    @Test
    void tinyAnteRejected() {
        Rooms rooms = rooms(new AtomicLong());
        assertThrows(IllegalArgumentException.class, () -> rooms.create(1L, 5, "stub"));
    }

    @Test
    void joinRegistersPlayer() {
        Rooms rooms = rooms(new AtomicLong());
        Room room = rooms.create(1L, 100, "stub");
        assertTrue(rooms.join(room, 2L));
        assertSame(room, rooms.of(2L));
        assertFalse(rooms.join(room, 2L));
    }

    @Test
    void busyPlayerCannotJoin() {
        Rooms rooms = rooms(new AtomicLong());
        Room first = rooms.create(1L, 100, "stub");
        Room second = rooms.create(2L, 100, "stub");
        assertTrue(rooms.join(first, 3L));
        assertFalse(rooms.join(second, 3L));
    }

    @Test
    void openListsOnlyWaitingRooms() {
        Rooms rooms = rooms(new AtomicLong());
        Room waiting = rooms.create(1L, 100, "stub");
        Room busy = rooms.create(2L, 100, "stub");
        rooms.join(busy, 3L);
        assertEquals(List.of(waiting), rooms.open());
    }

    @Test
    void removeClearsIndexes() {
        Rooms rooms = rooms(new AtomicLong());
        Room room = rooms.create(1L, 100, "stub");
        rooms.join(room, 2L);
        rooms.remove(room);
        assertNull(rooms.of(1L));
        assertNull(rooms.of(2L));
        assertEquals(0, rooms.count());
    }

    @Test
    void sweepClosesExpired() {
        AtomicLong clock = new AtomicLong();
        Rooms rooms = rooms(clock);
        Room room = rooms.create(1L, 100, "stub");
        clock.set(Room.OPEN_TTL);
        assertEquals(1, rooms.sweep().size());
        assertEquals(Room.Phase.DONE, room.phase());
        assertTrue(rooms.open().isEmpty());
    }

    @Test
    void concurrentJoinLetsOnlyOneIn() throws Exception {
        Rooms rooms = rooms(new AtomicLong());
        Room room = rooms.create(1L, 100, "stub");

        int threads = 16;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        Set<Long> accepted = ConcurrentHashMap.newKeySet();
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            long userId = 100L + i;
            futures.add(pool.submit(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                if (rooms.join(room, userId)) accepted.add(userId);
            }));
        }
        start.countDown();
        for (Future<?> future : futures) future.get(5, TimeUnit.SECONDS);
        pool.shutdownNow();

        assertEquals(1, accepted.size());
    }
}