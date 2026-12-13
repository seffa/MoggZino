package org.example.game.multi;

import org.example.game.common.Color;
import org.example.game.core.I_MultiplayerGame;
import org.example.game.single.Roulette;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class MultiplayerRoulette implements I_MultiplayerGame {

    private long player1Id, player2Id;
    private int bet1, bet2;
    private Color color1, color2;
    private int winningNumber;
    private boolean finished;

    @Override
    public String id() { return "mp_roulette"; }

    @Override
    public void start(List<Long> playerIds, Map<Long, Integer> bets) {
        this.player1Id = playerIds.get(0);
        this.player2Id = playerIds.get(1);
        this.bet1 = bets.get(player1Id);
        this.bet2 = bets.get(player2Id);

        this.color1 = null;
        this.color2 = null;

        this.finished = false;
    }

    @Override
    public boolean makeMove(long playerId, String action) {
        if (finished) return false;

        if (!action.startsWith("color:")) return false;

        String colorText = action.substring(6);
        Color color = Color.fromText(colorText);
        if (color == null) return false;

        if (playerId == player1Id) {
            this.color1 = color;
        } else if (playerId == player2Id) {
            this.color2 = color;
        } else {
            return false;
        }

        if (color1 != null && color2 != null) {
            this.winningNumber = Roulette.spinWheel(ThreadLocalRandom.current());
            this.finished = true;
        }

        return true;
    }

    @Override
    public long getCurrentPlayerId() {
        return -1;
    }

    @Override
    public boolean isFinished() { return finished; }

    @Override
    public Map<Long, Integer> calculateResults() {
        Map<Long, Integer> results = new HashMap<>();
        results.put(player1Id, Roulette.payout(winningNumber, color1, bet1));
        results.put(player2Id, Roulette.payout(winningNumber, color2, bet2));
        return results;
    }

    @Override
    public String getStateFor(long playerId) {
        if (!finished) {
            return "Выбери цвет: красное, черное или зеро. Жми кнопку.";
        }

        String wheelResult = Roulette.resultText(winningNumber);
        Color myColor = (playerId == player1Id) ? color1 : color2;
        int myBet = (playerId == player1Id) ? bet1 : bet2;
        int myResult = Roulette.payout(winningNumber, myColor, myBet);

        return wheelResult + "\n\nТы поставил на " + myColor.text() + ". Результат: " + myResult;
    }
}