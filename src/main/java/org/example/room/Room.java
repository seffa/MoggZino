package org.example.room;

import org.example.game.core.MultiplayerGame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Room {

    private static final Logger log = LoggerFactory.getLogger(Room.class);

    public static final int MIN_ANTE = 10;
    public static final int RAKE_PERCENT = 5;
    public static final long OPEN_TTL = 24L * 60 * 60 * 1000;
    public static final long TURN_TTL = 120L * 1000;

    public enum Phase { OPEN, PLAYING, DONE }

    private final String id;
    private final long hostId;
    private final int ante;
    private final String gameId;
    private boolean voluntaryExit;

    private long lastActorId;
    private String lastAction = "";
    private long forfeitLoserId;

    /** кто сделал последний ход */
    public synchronized long lastActorId() { return lastActorId; }

    /** код последнего действа - по нему строится текст события */
    public synchronized String lastAction() { return lastAction; }

    private long guestId;
    private MultiplayerGame game;
    private Phase phase = Phase.OPEN;
    private long deadline;
    private Map<Long, Integer> payouts = Map.of();
    private String summary = "";



    /** создаёт открытую комнату с дедлайном ожидания соперника; ставка не ниже минимальной */
    public Room(String id, long hostId, int ante, String gameId, long now) {
        if (ante < MIN_ANTE) throw new IllegalArgumentException("ставка меньше " + MIN_ANTE);
        this.id = id;
        this.hostId = hostId;
        this.ante = ante;
        this.gameId = gameId;
        this.deadline = now + OPEN_TTL;
        log.info("Комната {} создана: игра {}, ставка {}, хост {}", id, gameId, ante, hostId);
    }

    /** короткий код комнаты для инвайта */
    public String id() { return id; }

    /** кто создал комнату он же первый игрок в партии */
    public long hostId() { return hostId; }

    /** второй участник */
    public synchronized long guestId() { return guestId; }

    /** ставка каждого участника, в дуэлях равные */
    public int ante() { return ante; }

    /** че за игра в комнате  */
    public String gameId() { return gameId; }

    /** OPEN - ждём, PLAYING - идёт партия, DONE - выплаты посчитаны */
    public synchronized Phase phase() { return phase; }

    /** момент в миллисекундах, после которого прокает таймаут */
    public synchronized long deadline() { return deadline; }

    /** итог дельты по игрокам; заполняются после закрытия комнаты */
    public synchronized Map<Long, Integer> payouts() { return payouts; }

    /** участвует ли этот челикс в комнате */
    public synchronized boolean has(long userId) { return userId == hostId || (guestId != 0 && userId == guestId); }

    /** Id соперника внутри румы */
    public synchronized long opponentOf(long userId) { return userId == hostId ? guestId : hostId; }

    /** участники: один в открытой комнате, два после входа соперника */
    public synchronized List<Long> playerIds() {
        List<Long> ids = new ArrayList<>();
        ids.add(hostId);
        if (guestId != 0) ids.add(guestId);
        return ids;
    }

    /** ждем второго */
    public synchronized boolean waiting() { return phase == Phase.OPEN && guestId == 0; }

    /** пускает второго: только в открытую комнату и не себя. */
    public synchronized void join(long userId, long now) {
        if (phase != Phase.OPEN) throw new IllegalStateException("комната уже занята");
        if (userId == hostId) throw new IllegalArgumentException("нельзя играть с самим собой");
        if (guestId != 0) throw new IllegalStateException("комната уже занята");
        guestId = userId;
        deadline = now + TURN_TTL;
    }

    /** запускает партию с равными ставками */
    public synchronized void start(MultiplayerGame duel, long now) {
        if (guestId == 0) throw new IllegalStateException("нет соперника");
        game = duel;
        game.start(List.of(hostId, guestId), Map.of(hostId, ante, guestId, ante));
        phase = Phase.PLAYING;
        deadline = now + TURN_TTL;
        if (game.isFinished()) finish();
    }


    /** ход игрока: успех запоминает действие и продлевает дедлайн либо закрывает комнату. */
    public synchronized boolean act(long userId, String action, long now) {
        if (phase != Phase.PLAYING || !has(userId)) return false;
        if (!game.makeMove(userId, action)) return false;

        lastActorId = userId;
        lastAction = action;

        if (game.isFinished()) finish();
        else deadline = now + TURN_TTL;
        return true;
    }

    /** забирает выплаты из игры и снимает рейк с положительных дельт */
    public synchronized void finish() {
        payouts = withRake(game.calculateResults());
        phase = Phase.DONE;
    }

    /** снимает комиссию только с выигрыша: при лузе обоих банк у казино */
    private Map<Long, Integer> withRake(Map<Long, Integer> raw) {
        int rake = ante * 2 * RAKE_PERCENT / 100;
        Map<Long, Integer> result = new HashMap<>();
        for (Map.Entry<Long, Integer> entry : raw.entrySet()) {
            int value = entry.getValue();
            result.put(entry.getKey(), value > 0 ? Math.max(0, value - rake) : value);
        }
        return result;
    }

    /** тех луз, вышедший теряет ставку, соперник получает её минус рейк */
    public synchronized void forfeit(long loserId, boolean voluntary) {
        long winnerId = opponentOf(loserId);
        int rake = ante * 2 * RAKE_PERCENT / 100;
        Map<Long, Integer> result = new HashMap<>();
        result.put(loserId, -ante);
        result.put(winnerId, ante - rake);
        payouts = result;
        forfeitLoserId = loserId;
        voluntaryExit = voluntary;
        phase = Phase.DONE;
        log.warn("Комната {}: техническое поражение игрока {}, победитель {}", id, loserId, winnerId);
        summary = voluntary ? "Игрок вышел из дуэли." : "Ход не сделан вовремя.";
    }

    public void forfeit(long loserId) { forfeit(loserId, false); }

    /** отмена до начала партии */
    public synchronized void cancel() {
        Map<Long, Integer> result = new HashMap<>();
        for (long userId : playerIds()) result.put(userId, 0);
        payouts = result;
        phase = Phase.DONE;
        summary = "Дуэль отменена.";
    }

    /** протухла ли комната относительно переданного времени */
    public synchronized boolean expired(long now) { return phase != Phase.DONE && now >= deadline; }

    /** таймаут: открытая отменяется, в партии виноват тот, у кого ещё есть доступные ходы */
    public synchronized void timeout(long now) {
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
            forfeit(lazy.get(0), false);
        } else if (game.isFinished()) {
            finish();
        } else {
            Map<Long, Integer> result = new HashMap<>();
            for (long userId : playerIds()) result.put(userId, -ante);
            payouts = result;
            phase = Phase.DONE;
            summary = "Никто не сделал ход, банк ушёл казино.";
            log.warn("Комната {}: таймаут, банк {} ушёл казино", id, ante * 2);
        }
    }

    /** кнопки для игрока: только в идущей партии и только участнику */
    public synchronized List<String> actionsFor(long userId) {
        if (phase != Phase.PLAYING || !has(userId)) return List.of();
        return game.actionsFor(userId);
    }

    /** текст для игрока: ожидание, стол или персональный итог тех луза */
    public synchronized String stateFor(long userId) {
        if (phase == Phase.OPEN) return "Ждём соперника. Ставка " + ante + ".";

        if (phase == Phase.DONE && forfeitLoserId != 0) {
            boolean loser = userId == forfeitLoserId;
            if (voluntaryExit) {
                return loser
                        ? "Ты вышел из дуэли — ставка ушла сопернику."
                        : "Соперник вышел из дуэли — ты победил.";
            }
            return loser
                    ? "Ты не сделал ход вовремя — технический проигрыш."
                    : "Соперник не сделал ход вовремя — ты победил.";
        }

        if (phase == Phase.DONE && !summary.isEmpty() && (game == null || !game.isFinished())) {
            return summary;
        }

        if (game != null) return game.getStateFor(userId);
        return summary;
    }

    /** строка о последнем ходе для этого игрока; пустая, если ходов ещё не было */
    public synchronized String eventText(long userId) {
        if (game == null || lastAction.isEmpty()) return "";
        String who = lastActorId == userId ? "Ты" : "Соперник";
        return who + " " + game.eventText(lastAction);
    }
}