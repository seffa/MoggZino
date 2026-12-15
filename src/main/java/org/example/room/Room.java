package org.example.room;

import org.example.game.core.MultiplayerGame;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Room {

    public static final int MIN_ANTE = 10;
    public static final int RAKE_PERCENT = 5;
    public static final long OPEN_TTL = 24L * 60 * 60 * 1000;
    public static final long TURN_TTL = 120L * 1000;

    public enum Phase { OPEN, PLAYING, DONE }

    private final String id;
    private final long hostId;
    private final int ante;
    private final String gameId;

    private long lastActorId;
    private String lastAction = "";
    private long forfeitLoserId;

    public long lastActorId() { return lastActorId; }
    public String lastAction() { return lastAction; }

    private long guestId;
    private MultiplayerGame game;
    private Phase phase = Phase.OPEN;
    private long deadline;
    private Map<Long, Integer> payouts = Map.of();
    private String summary = "";



    public Room(String id, long hostId, int ante, String gameId, long now) {
        if (ante < MIN_ANTE) throw new IllegalArgumentException("ставка меньше " + MIN_ANTE);
        this.id = id;
        this.hostId = hostId;
        this.ante = ante;
        this.gameId = gameId;
        this.deadline = now + OPEN_TTL;
    }

    public String id() { return id; }
    public long hostId() { return hostId; }
    public long guestId() { return guestId; }
    public int ante() { return ante; }
    public String gameId() { return gameId; }
    public Phase phase() { return phase; }
    public long deadline() { return deadline; }
    public Map<Long, Integer> payouts() { return payouts; }

    public boolean has(long userId) { return userId == hostId || (guestId != 0 && userId == guestId); }

    public long opponentOf(long userId) { return userId == hostId ? guestId : hostId; }

    public List<Long> playerIds() {
        List<Long> ids = new ArrayList<>();
        ids.add(hostId);
        if (guestId != 0) ids.add(guestId);
        return ids;
    }

    public boolean waiting() { return phase == Phase.OPEN && guestId == 0; }

    public void join(long userId, long now) {
        if (phase != Phase.OPEN) throw new IllegalStateException("комната уже занята");
        if (userId == hostId) throw new IllegalArgumentException("нельзя играть с самим собой");
        if (guestId != 0) throw new IllegalStateException("комната уже занята");
        guestId = userId;
        deadline = now + TURN_TTL;
    }

    public void start(MultiplayerGame duel, long now) {
        if (guestId == 0) throw new IllegalStateException("нет соперника");
        game = duel;
        game.start(List.of(hostId, guestId), Map.of(hostId, ante, guestId, ante));
        phase = Phase.PLAYING;
        deadline = now + TURN_TTL;
        if (game.isFinished()) finish();
    }

    public boolean act(long userId, String action, long now) {
        if (phase != Phase.PLAYING || !has(userId)) return false;
        if (!game.makeMove(userId, action)) return false;

        lastActorId = userId;
        lastAction = action;

        if (game.isFinished()) finish();
        else deadline = now + TURN_TTL;
        return true;
    }

    public void finish() {
        payouts = withRake(game.calculateResults());
        phase = Phase.DONE;
    }

    private Map<Long, Integer> withRake(Map<Long, Integer> raw) {
        int rake = ante * 2 * RAKE_PERCENT / 100;
        Map<Long, Integer> result = new HashMap<>();
        for (Map.Entry<Long, Integer> entry : raw.entrySet()) {
            int value = entry.getValue();
            result.put(entry.getKey(), value > 0 ? Math.max(0, value - rake) : value);
        }
        return result;
    }

    public void forfeit(long loserId) {
        long winnerId = opponentOf(loserId);
        int rake = ante * 2 * RAKE_PERCENT / 100;
        Map<Long, Integer> result = new HashMap<>();
        result.put(loserId, -ante);
        result.put(winnerId, ante - rake);
        payouts = result;
        forfeitLoserId = loserId;
        phase = Phase.DONE;
        summary = "Ход не сделан вовремя или игрок вышел.";
    }

    public void cancel() {
        Map<Long, Integer> result = new HashMap<>();
        for (long userId : playerIds()) result.put(userId, 0);
        payouts = result;
        phase = Phase.DONE;
        summary = "Дуэль отменена.";
    }

    public boolean expired(long now) { return phase != Phase.DONE && now >= deadline; }

    public void timeout(long now) {
        if (!expired(now)) return;

        if (phase == Phase.OPEN) {
            cancel();
            return;
        }

        List<Long> lazy = new ArrayList<>();
        for (long userId : playerIds()) {
            if (!game.actionsFor(userId).isEmpty()) lazy.add(userId);
        }

        if (lazy.size() == 1) {
            forfeit(lazy.get(0));
        } else if (game.isFinished()) {
            finish();
        } else {
            Map<Long, Integer> result = new HashMap<>();
            for (long userId : playerIds()) result.put(userId, -ante);
            payouts = result;
            phase = Phase.DONE;
            summary = "Никто не сделал ход, банк ушёл казино.";
        }
    }

    public List<String> actionsFor(long userId) {
        if (phase != Phase.PLAYING || !has(userId)) return List.of();
        return game.actionsFor(userId);
    }

    public String stateFor(long userId) {
        if (phase == Phase.OPEN) return "Ждём соперника. Ставка " + ante + ".";

        if (phase == Phase.DONE) {
            if (forfeitLoserId != 0) {
                return userId == forfeitLoserId
                        ? "Ты не сделал ход вовремя — технический проигрыш."
                        : "Соперник не сделал ход вовремя — ты победил.";
            }
            if (!summary.isEmpty() && (game == null || !game.isFinished())) return summary;
        }

        if (game != null) return game.getStateFor(userId);
        return summary;
    }
}