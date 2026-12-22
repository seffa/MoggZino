package org.example.room;

import java.util.ArrayList;
import java.util.Comparator;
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

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(Rooms.class);

    /** хранилище с системными часами и обычным генератором */
    public Rooms() { this(System::currentTimeMillis, new Random()); }

    /** хранилище с заданными часами и генератором для тестов */
    public Rooms(LongSupplier clock, Random random) {
        this.clock = clock;
        this.random = random;
    }

    /** текущее время хранилища - чтоб сервис не заводил вторые часы */
    public long now() { return clock.getAsLong(); }

    /** создаёт комнату; индекс игрока занимается атомарно, иначе двойной клик плодит комнаты */
    public Room create(long hostId, int ante, String gameId) {
        if (ante < Room.MIN_ANTE) throw new IllegalArgumentException("ставка меньше " + Room.MIN_ANTE);
        Room room = new Room(newId(), hostId, ante, gameId, clock.getAsLong());
        if (byPlayer.putIfAbsent(hostId, room.id()) != null) {
            throw new IllegalStateException("ты уже в дуэли");
        }
        rooms.put(room.id(), room);
        log.info("Комната {} создана: игра {}, ставка {}, хост {}", room.id(), gameId, ante, hostId);
        return room;
    }

    /** комната по коду */
    public Room byId(String id) { return rooms.get(id); }

    /** комната игрока */
    public Room of(long userId) {
        String id = byPlayer.get(userId);
        return id == null ? null : rooms.get(id);
    }

    /** вход соперника: индекс и фаза проверяются вместе, в две дуэли сразу не влезешь */
    public boolean join(Room room, long userId) {
        synchronized (room) {
            if (byPlayer.putIfAbsent(userId, room.id()) != null) return false;

            if (room.phase() != Room.Phase.OPEN || room.has(userId) || room.guestId() != 0) {
                byPlayer.remove(userId, room.id());
                return false;
            }
            room.join(userId, clock.getAsLong());
            return true;
        }
    }

    /** открытые комнаты для лобби, в порядке создания */
    public List<Room> open() {
        List<Room> list = new ArrayList<>();
        for (Room room : rooms.values()) {
            if (room.waiting()) list.add(room);
        }
        list.sort(Comparator.comparingLong(Room::deadline));
        return list;
    }

    /** удаляет комнату и снимает привязку, только если она указывает именно на эту комнату */
    public void remove(Room room) {
        rooms.remove(room.id());
        for (long userId : room.playerIds()) {
            byPlayer.remove(userId, room.id());
        }
    }

    /** закрывает протухшие комнаты под локом каждой; вызывается планировщиком раз в 5 секунд */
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

    /** сколько комнат в памяти */
    public int count() { return rooms.size(); }

    /** короткий код без похожих символов */
    private String newId() {
        while (true) {
            StringBuilder id = new StringBuilder();
            for (int i = 0; i < 6; i++) id.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            if (!rooms.containsKey(id.toString())) return id.toString();
        }
    }
}