package org.example.game.multi;

import org.example.game.core.I_MultiplayerGame;
import org.example.game.single.RussianRoulette;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class MultiplayerRussianRoulette implements I_MultiplayerGame {

    private long player1Id, player2Id;
    private int bet1, bet2;
    private int currentTurn;
    private int bullets;
    private boolean finished;

    @Override
    public String id() { return "mp_russian_roulette"; }

    @Override
    public void start(List<Long> playerIds, Map<Long, Integer> bets) {
        this.player1Id = playerIds.get(0);
        this.player2Id = playerIds.get(1);
        this.bet1 = bets.get(player1Id);
        this.bet2 = bets.get(player2Id);

        this.bullets = RussianRoulette.generateBullets(ThreadLocalRandom.current());
        this.currentTurn = 0;
        this.finished = false;
    }

    @Override
    public boolean makeMove(long playerId, String action) {
        if (finished || !action.equals("pull")) return false;
        if (playerId != getCurrentPlayerId()) return false;

        int firedChamber = RussianRoulette.generateFiredChamber(ThreadLocalRandom.current());

        if (!RussianRoulette.isSurvived(bullets, firedChamber)) {
            finished = true;
        } else {
            currentTurn = (currentTurn == 0) ? 1 : 0;
        }

        return true;
    }

    @Override
    public long getCurrentPlayerId() {
        return (currentTurn == 0) ? player1Id : player2Id;
    }

    @Override
    public boolean isFinished() { return finished; }

    @Override
    public Map<Long, Integer> calculateResults() {
        Map<Long, Integer> results = new HashMap<>();

        long loserId = getCurrentPlayerId();
        long winnerId = (loserId == player1Id) ? player2Id : player1Id;

        int loserBet = (loserId == player1Id) ? bet1 : bet2;
        int winnerBet = (winnerId == player1Id) ? bet1 : bet2;

        results.put(loserId, RussianRoulette.payout(loserBet, false));
        results.put(winnerId, winnerBet);

        return results;
    }

    @Override
    public String getStateFor(long playerId) {
        if (finished) {
            return RussianRoulette.resultText(bullets, false, 0);
        }
        if (getCurrentPlayerId() == playerId) {
            return "Револьвер у твоей головы. В барабане " + bullets + " патронов. Жми 'Выстрелить'.";
        } else {
            return "Соперник приставляет револьвер к своей голове.";
        }
    }
}