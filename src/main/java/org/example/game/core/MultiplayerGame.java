package org.example.game.core;

import java.util.List;
import java.util.Map;

public interface MultiplayerGame {
    String id();
    String rules();
    void start(List<Long> playerIds, Map<Long, Integer> bets);
    List<String> actionsFor(long playerId);
    boolean makeMove(long playerId, String action);
    long getCurrentPlayerId();
    boolean isFinished();
    Map<Long, Integer> calculateResults();
    String getStateFor(long playerId);
}