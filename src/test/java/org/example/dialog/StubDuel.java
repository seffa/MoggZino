package org.example.dialog;

import org.example.game.core.MultiplayerGame;

import java.util.List;
import java.util.Map;

class StubDuel implements MultiplayerGame {

    private final Map<Long, Integer> deltas;
    private boolean finished;

    StubDuel(Map<Long, Integer> deltas) { this.deltas = deltas; }

    @Override public String id() { return "stub"; }
    @Override public String rules() { return "правила стаба"; }

    @Override public void start(List<Long> playerIds, Map<Long, Integer> bets) { }

    @Override public String eventText(String action) { return "сделал ход"; }

    @Override
    public List<String> actionsFor(long playerId) { return finished ? List.of() : List.of("go"); }

    @Override
    public boolean makeMove(long playerId, String action) {
        if (finished || !action.equals("go")) return false;
        finished = true;
        return true;
    }

    @Override public long getCurrentPlayerId() { return finished ? -1 : 1L; }
    @Override public boolean isFinished() { return finished; }

    @Override
    public Map<Long, Integer> calculateResults() {
        if (!finished) throw new IllegalStateException("партия не закончена");
        return deltas;
    }

    @Override public String getStateFor(long playerId) { return "стол игрока " + playerId; }
}