package org.example.game.core;

import java.util.List;
import java.util.Map;

public interface I_MultiplayerGame {
    String id();
    void start(List<Long> playerIds, Map<Long, Integer> bets);
    boolean makeMove(long playerId, String action);
    long getCurrentPlayerId();
    boolean isFinished();
    Map<Long, Integer> calculateResults();
    String getStateFor(long playerId);
}