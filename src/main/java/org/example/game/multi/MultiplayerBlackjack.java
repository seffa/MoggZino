package org.example.game.multi;

import org.example.game.common.BlackjackUtils;
import org.example.game.core.I_MultiplayerGame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MultiplayerBlackjack implements I_MultiplayerGame {

    private List<Integer> deck;
    private List<Integer> hand1, hand2, dealerHand;
    private long player1Id, player2Id;
    private int bet1, bet2;
    private int turn;
    private boolean finished;

    @Override
    public String id() { return "mp_blackjack"; }

    @Override
    public void start(List<Long> playerIds, Map<Long, Integer> bets) {
        this.player1Id = playerIds.get(0);
        this.player2Id = playerIds.get(1);
        this.bet1 = bets.get(player1Id);
        this.bet2 = bets.get(player2Id);

        this.deck = BlackjackUtils.createDeck();
        Collections.shuffle(deck);

        this.hand1 = new ArrayList<>();
        this.hand2 = new ArrayList<>();
        this.dealerHand = new ArrayList<>();

        hand1.add(deck.remove(0)); dealerHand.add(deck.remove(0));
        hand2.add(deck.remove(0)); dealerHand.add(deck.remove(0));
        hand1.add(deck.remove(0)); dealerHand.add(deck.remove(0));
        hand2.add(deck.remove(0)); dealerHand.add(deck.remove(0));

        this.turn = 0;
        this.finished = false;
    }

    @Override
    public boolean makeMove(long playerId, String action) {
        if (finished) return false;
        if (playerId != getCurrentPlayerId()) return false;

        if (turn == 0 || turn == 1) {
            List<Integer> currentHand = (turn == 0) ? hand1 : hand2;
            if (action.equals("hit")) {
                currentHand.add(deck.remove(0));
                if (BlackjackUtils.score(currentHand) > 21) nextTurn();
                return true;
            } else if (action.equals("stand")) {
                nextTurn();
                return true;
            }
        }
        return false;
    }

    private void nextTurn() {
        if (turn == 0) turn = 1;
        else if (turn == 1) {
            while (BlackjackUtils.score(dealerHand) < 17) {
                dealerHand.add(deck.remove(0));
            }
            finished = true;
            turn = 3;
        }
    }

    @Override
    public long getCurrentPlayerId() {
        if (turn == 0) return player1Id;
        if (turn == 1) return player2Id;
        return -1;
    }

    @Override
    public boolean isFinished() { return finished; }

    @Override
    public Map<Long, Integer> calculateResults() {
        Map<Long, Integer> results = new HashMap<>();
        int dScore = BlackjackUtils.score(dealerHand);
        boolean dealerBust = dScore > 21;

        results.put(player1Id, calculatePlayerResult(hand1, bet1, dealerBust, dScore));
        results.put(player2Id, calculatePlayerResult(hand2, bet2, dealerBust, dScore));
        return results;
    }

    private int calculatePlayerResult(List<Integer> hand, int bet, boolean dealerBust, int dScore) {
        int pScore = BlackjackUtils.score(hand);
        if (pScore > 21) return -bet;
        if (dealerBust || pScore > dScore) return bet;
        if (pScore < dScore) return -bet;
        return 0;
    }

    @Override
    public String getStateFor(long playerId) {
        StringBuilder sb = new StringBuilder();
        List<Integer> myHand = (playerId == player1Id) ? hand1 : hand2;

        sb.append("Твои карты: ").append(BlackjackUtils.formatHand(myHand))
                .append(" (Очки: ").append(BlackjackUtils.score(myHand)).append(")\n");

        if (finished) {
            sb.append("Карты дилера: ").append(BlackjackUtils.formatHand(dealerHand))
                    .append(" (Очки: ").append(BlackjackUtils.score(dealerHand)).append(")\n\n");
            sb.append("Игра окончена. Ждем результатов...");
        } else {
            sb.append("Карта дилера: ").append(BlackjackUtils.cardName(dealerHand.get(0))).append(" [?]\n\n");
            if (getCurrentPlayerId() == playerId) {
                sb.append("Твой ход! Жми Взять или Хватит.");
            } else {
                sb.append("Сейчас ходит твой соперник...");
            }
        }
        return sb.toString();
    }
}