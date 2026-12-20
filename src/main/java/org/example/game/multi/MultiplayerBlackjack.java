package org.example.game.multi;

import org.example.Phrases;
import org.example.game.common.BlackjackUtils;
import org.example.game.common.Deck;
import org.example.game.core.MultiplayerGame;

import java.util.*;

public class MultiplayerBlackjack implements MultiplayerGame {

    private Deck deck;
    private List<Integer> hand1, hand2, dealerHand;
    private long player1Id, player2Id;
    private int bet1, bet2;
    private int turn;
    private boolean finished;
    private final Random random;

    public MultiplayerBlackjack() { this(new Random()); }

    public MultiplayerBlackjack(Random random) {
        this.random = random;
    }

    @Override public String id() { return "mp_blackjack"; }
    @Override public String rules() { return new Phrases().GetBlackjack(); }

    /** Перемешивает колоду и раздаёт по две карты обоим игрокам и дилеру */
    @Override
    public void start(List<Long> playerIds, Map<Long, Integer> bets) {
        if (playerIds.size() != 2) throw new IllegalArgumentException("нужно ровно два игрока");
        this.player1Id = playerIds.get(0);
        this.player2Id = playerIds.get(1);
        this.bet1 = bets.get(player1Id);
        this.bet2 = bets.get(player2Id);

        this.deck = new Deck(this.random);

        this.hand1 = new ArrayList<>();
        this.hand2 = new ArrayList<>();
        this.dealerHand = new ArrayList<>();

        hand1.add(deck.drawCard());
        hand2.add(deck.drawCard());
        dealerHand.add(deck.drawCard());
        hand1.add(deck.drawCard());
        hand2.add(deck.drawCard());
        dealerHand.add(deck.drawCard());

        this.turn = 0;
        this.finished = false;
    }

    /** Возвращает доступные действия для текущего игрока: hit или stand */
    @Override
    public List<String> actionsFor(long playerId) {
        if (finished || playerId != getCurrentPlayerId()) return List.of();
        return List.of("hit", "stand");
    }

    @Override
    public String eventText(String action) {
        return switch (action) {
            case "hit" -> "взял карту";
            case "stand" -> "остановился";
            default -> "сделал ход";
        };
    }

    /** Обрабатывает ход игрока: добавляет карту или передаёт ход; после второго игрока дилер добирает до 17 */
    @Override
    public boolean makeMove(long playerId, String action) {
        if (finished || playerId != getCurrentPlayerId()) return false;

        if (turn == 0 || turn == 1) {
            List<Integer> currentHand = (turn == 0) ? hand1 : hand2;
            if (action.equals("hit")) {
                currentHand.add(deck.drawCard());
                if (BlackjackUtils.score(currentHand) > 21) nextTurn();
                return true;
            } else if (action.equals("stand")) {
                nextTurn();
                return true;
            }
        }
        return false;
    }

    /** Передаёт ход следующему игроку; после обоих игроков дилер добирает карты */
    private void nextTurn() {
        if (turn == 0) turn = 1;
        else if (turn == 1) {
            while (BlackjackUtils.score(dealerHand) < 17) {
                dealerHand.add(deck.drawCard());
            }
            finished = true;
            turn = 3;
        }
    }

    /** Возвращает ID игрока, чей ход сейчас: первый (turn=0) или второй (turn=1) */
    @Override
    public long getCurrentPlayerId() {
        if (turn == 0) return player1Id;
        if (turn == 1) return player2Id;
        return -1;
    }

    @Override
    public boolean isFinished() { return finished; }

    /**
     * Рассчитывает результаты: сначала сравнение с дилером, затем между игроками.
     * Если оба проиграли дилеру — банк уходит казино.
     */
    @Override
    public Map<Long, Integer> calculateResults() {
        if (!finished) {
            throw new IllegalStateException("Игра ещё не закончена");
        }

        Map<Long, Integer> results = new HashMap<>();
        int p1Score = BlackjackUtils.score(hand1);
        int p2Score = BlackjackUtils.score(hand2);
        int dScore = BlackjackUtils.score(dealerHand);

        boolean p1Bust = p1Score > 21;
        boolean p2Bust = p2Score > 21;
        boolean dealerBust = dScore > 21;

        boolean p1WinsVsDealer = !p1Bust && (dealerBust || p1Score > dScore);
        boolean p2WinsVsDealer = !p2Bust && (dealerBust || p2Score > dScore);

        int result1, result2;

        if (p1WinsVsDealer && p2WinsVsDealer) {
            if (p1Score > p2Score) {
                result1 = bet2; result2 = -bet2;
            } else if (p2Score > p1Score) {
                result1 = -bet1; result2 = bet1;
            } else {
                result1 = 0; result2 = 0;
            }
        } else if (p1WinsVsDealer) {
            result1 = bet2; result2 = -bet2;
        } else if (p2WinsVsDealer) {
            result1 = -bet1; result2 = bet1;
        } else {
            result1 = -bet1; result2 = -bet2;
        }

        results.put(player1Id, result1);
        results.put(player2Id, result2);
        return results;
    }

    /** Формирует персональное состояние стола:
     *  свои карты всегда, карты дилера и соперника — только после завершения партии */
    @Override
    public String getStateFor(long playerId) {
        if (playerId != player1Id && playerId != player2Id) return "Ты не в этой партии.";
        StringBuilder sb = new StringBuilder();
        List<Integer> myHand = (playerId == player1Id) ? hand1 : hand2;

        sb.append("Твои карты: ").append(BlackjackUtils.formatHand(myHand))
                .append(" (Очки: ").append(BlackjackUtils.score(myHand)).append(")\n");

        if (finished) {
            sb.append("Карты дилера: ").append(BlackjackUtils.formatHand(dealerHand))
                    .append(" (Очки: ").append(BlackjackUtils.score(dealerHand)).append(")\n\n");

            List<Integer> opponentHand = (playerId == player1Id) ? hand2 : hand1;
            sb.append("Карты соперника: ").append(BlackjackUtils.formatHand(opponentHand))
                    .append(" (Очки: ").append(BlackjackUtils.score(opponentHand)).append(")\n\n");
            sb.append("Игра окончена.");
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