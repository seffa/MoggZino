package org.example.player;

import org.example.game.core.GameFactory;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class Players {
    private final Map<Long, Player> map = new ConcurrentHashMap<>();
    private final GameFactory factory;

    /** хранилище с общим генератором на всех игроков */
    public Players() {
        this.factory = new GameFactory(new Random());
    }

    /** отдаёт игрока */
    public Player get(long userId) {
        return map.computeIfAbsent(userId, id -> new Player(id, factory));
    }

    /** сколько игроков в памяти */
    public int count() { return map.size(); }
}