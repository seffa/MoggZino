package org.example.room;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

public class Rooms {

    private static final String ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789";

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<Long, String> byPlayer = new ConcurrentHashMap<>();
    private final LongSupplier clock;
    private final Random random;

    public long now() { return clock.getAsLong(); }

    public Rooms() { this(System::currentTimeMillis, new Random()); }

    public Rooms(LongSupplier clock, Random random) {
        this.clock = clock;
        this.random = random;
    }

    public Room create(long hostId, int ante, String gameId) {
        if (byPlayer.containsKey(hostId)) throw new IllegalStateException("ты уже в дуэли");
        if (ante < Room.MIN_ANTE) throw new IllegalArgumentException("ставка меньше " + Room.MIN_ANTE);

        Room room = new Room(newId(), hostId, ante, gameId, clock.getAsLong());
        rooms.put(room.id(), room);
        byPlayer.put(hostId, room.id());
        return room;
    }

    public Room byId(String id) { return rooms.get(id); }

    public Room of(long userId) {
        String id = byPlayer.get(userId);
        return id == null ? null : rooms.get(id);
    }

    public boolean join(Room room, long userId) {
        if (byPlayer.containsKey(userId)) return false;
        synchronized (room) {
            if (room.phase() != Room.Phase.OPEN || room.has(userId) || room.guestId() != 0) return false;
            room.join(userId, clock.getAsLong());
            byPlayer.put(userId, room.id());
            return true;
        }
    }

    public List<Room> open() {
        List<Room> list = new ArrayList<>();
        for (Room room : rooms.values()) {
            if (room.waiting()) list.add(room);
        }
        return list;
    }

    public void remove(Room room) {
        rooms.remove(room.id());
        for (long userId : room.playerIds()) byPlayer.remove(userId);
    }

    public List<Room> sweep() {
        long now = clock.getAsLong();
        List<Room> closed = new ArrayList<>();
        for (Room room : rooms.values()) {
            synchronized (room) {
                if (room.expired(now)) {
                    room.timeout(now);
                    closed.add(room);
                }
            }
        }
        return closed;
    }

    public int count() { return rooms.size(); }

    private String newId() {
        while (true) {
            StringBuilder id = new StringBuilder();
            for (int i = 0; i < 6; i++) id.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            if (!rooms.containsKey(id.toString())) return id.toString();
        }
    }
}