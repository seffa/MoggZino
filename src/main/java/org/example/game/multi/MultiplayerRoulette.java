package org.example.game.multi;

import org.example.game.common.Color;
import org.example.game.core.GameAction;
import org.example.game.core.MultiplayerGame;
import org.example.game.single.Roulette;

import java.util.*;

public class MultiplayerRoulette implements MultiplayerGame {

    private long player1Id, player2Id;
    private int bet1, bet2;
    private Color color1, color2;
    private int winningNumber;
    private boolean finished;
    private final Random random;

    public MultiplayerRoulette() { this(new Random()); }

    public MultiplayerRoulette(Random random) {
        this.random = random;
    }

    /** фиксирует игроков и ставки, сбрасывает выбранные цвета */
    @Override
    public void start(List<Long> playerIds, Map<Long, Integer> bets) {
        if (playerIds.size() != 2) throw new IllegalArgumentException("нужно ровно два игрока");
        this.player1Id = playerIds.get(0);
        this.player2Id = playerIds.get(1);
        this.bet1 = bets.get(player1Id);
        this.bet2 = bets.get(player2Id);

        this.color1 = null;
        this.color2 = null;
        this.finished = false;
    }

    /** цвета, которые этот игрок ещё может взять */
    @Override
    public List<GameAction> actionsFor(long playerId) {
        if (finished) return List.of();
        if (playerId != player1Id && playerId != player2Id) return List.of();

        List<GameAction> actions = new ArrayList<>();

        if (color1 == null && playerId == player1Id) {
            actions.add(new GameAction("color:красное", "🔴 Красное"));
            actions.add(new GameAction("color:черное", "⚫ Чёрное"));
            actions.add(new GameAction("color:зеро", "🟢 Зеро"));
        } else if (color2 == null && playerId == player2Id && color1 != null) {
            if (!color1.equals(Color.RED)) {
                actions.add(new GameAction("color:красное", "🔴 Красное"));
            }
            if (!color1.equals(Color.BLACK)) {
                actions.add(new GameAction("color:черное", "⚫ Чёрное"));
            }
            if (!color1.equals(Color.ZERO)) {
                actions.add(new GameAction("color:зеро", "🟢 Зеро"));
            }
        }

        return actions;
    }

    @Override
    public String eventText(String action) {
        if (action.startsWith("color:")) return "выбрал " + action.substring(6);
        return "сделал ход";
    }

    /** запоминает цвет; когда выбрали оба - крутит колесо, закрывает партию */
    @Override
    public boolean makeMove(long playerId, String action) {
        if (finished) return false;

        if (!action.startsWith("color:")) return false;

        String colorText = action.substring(6);
        Color color = Color.fromText(colorText);
        if (color == null) return false;

        if (playerId == player1Id) {
            if (color1 != null) return false;
            this.color1 = color;
        } else if (playerId == player2Id) {
            if (color2 != null) return false;
            if (color1 != null && color1.equals(color)) return false;
            this.color2 = color;
        } else {
            return false;
        }

        if (color1 != null && color2 != null) {
            this.winningNumber = Roulette.spinWheel(this.random);
            this.finished = true;
        }

        return true;
    }

    /** всегда -1: ходов по очереди нет, оба выбирают независимо */
    @Override
    public long getCurrentPlayerId() {
        return -1;
    }

    @Override
    public boolean isFinished() { return finished; }

    /** дельты без рейка: угадал один - ставка его, не угадал никто - все казику */
    @Override
    public Map<Long, Integer> calculateResults() {
        if (!finished) {
            throw new IllegalStateException("Игра ещё не закончена");
        }

        Map<Long, Integer> results = new HashMap<>();

        Color winningColor = Color.of(winningNumber);

        boolean p1Wins = color1.equals(winningColor);
        boolean p2Wins = color2.equals(winningColor);

        int result1, result2;

        if (p1Wins && !p2Wins) {
            // Первый угадал, второй нет
            result1 = bet2;
            result2 = -bet2;
        } else if (p2Wins && !p1Wins) {
            // Второй угадал, первый нет
            result1 = -bet1;
            result2 = bet1;
        } else if (p1Wins && p2Wins) {
            // Оба угадали
            result1 = 0;
            result2 = 0;
        } else {
            // Оба не угадали
            result1 = -bet1;
            result2 = -bet2;
        }

        results.put(player1Id, result1);
        results.put(player2Id, result2);
        return results;
    }

    /** кастомный вид: свой цвет, цвет соперника и выпавший номер после спина */
    @Override
    public String getStateFor(long playerId) {
        if (playerId != player1Id && playerId != player2Id) return "Ты не в этой партии.";
        if (!finished) {
            Color myColor = (playerId == player1Id) ? color1 : color2;
            Color opponentColor = (playerId == player1Id) ? color2 : color1;

            if (myColor == null) {
                return "Выбери цвет: красное, черное или зеро. Жми кнопку.";
            } else if (opponentColor == null) {
                return "Ты выбрал " + myColor.text() + ". Ждём выбора соперника...";
            } else {
                return "Оба выбрали. Крутим колесо...";
            }
        }

        String wheelResult = Roulette.resultText(winningNumber);
        Color myColor = (playerId == player1Id) ? color1 : color2;
        Color opponentColor = (playerId == player1Id) ? color2 : color1;
        int myResult = (playerId == player1Id) ?
                calculateResults().get(player1Id) :
                calculateResults().get(player2Id);

        return wheelResult + "\n\n" +
                "Ты ставил на " + myColor.text() + ", соперник на " + opponentColor.text() + "\n" +
                "Твой результат: " + (myResult > 0 ? "+" : "") + myResult;
    }
}