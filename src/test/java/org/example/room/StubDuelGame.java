package org.example.room;

import org.example.game.core.GameAction;
import org.example.game.core.MultiplayerGame;

import java.util.List;
import java.util.Map;

class StubDuelGame implements MultiplayerGame {

    private final Map<Long, Integer> deltas;
    private final boolean instant;
    private boolean finished;
    private long firstId, secondId;

    StubDuelGame(Map<Long, Integer> deltas) {
        this(deltas, false);
    }

    StubDuelGame(Map<Long, Integer> deltas, boolean instant) {
        this.deltas = deltas;
        this.instant = instant;
    }

    @Override
    public String eventText(String action) {
        return "сделал ход";
    }

    @Override
    public void start(List<Long> playerIds, Map<Long, Integer> bets) {
        firstId = playerIds.get(0);
        secondId = playerIds.get(1);
        finished = instant;
    }

    @Override
    public List<GameAction> actionsFor(long playerId) {
        if (finished) return List.of();
        if (playerId != getCurrentPlayerId()) return List.of();
        return List.of(new GameAction("go", "Сделать ход"));
    }

    @Override
    public boolean makeMove(long playerId, String action) {
        if (finished || !action.equals("go")) return false;
        finished = true;
        return true;
    }

    @Override
    public long getCurrentPlayerId() {
        return finished ? -1 : firstId;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public Map<Long, Integer> calculateResults() {
        if (!finished) throw new IllegalStateException("партия не закончена");
        return deltas;
    }

    @Override
    public String getStateFor(long playerId) {
        return "стаб: " + playerId;
    }
}