package org.example.game.single;

import org.example.Phrases;
import org.example.game.common.BlackjackUtils;
import org.example.game.common.Deck;
import org.example.game.core.InteractiveGame;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Blackjack implements InteractiveGame {
    private final Deck deck;
    private final List<Integer> playerHand = new ArrayList<>();
    private final List<Integer> dealerHand = new ArrayList<>();
    private int bet;
    private int delta;
    private boolean finished;
    private String message;

    /** Создаёт новую игру с перемешанной колодой */
    public Blackjack(Random random) {
        this.deck = new Deck(random);
    }

    /** Конструктор для тестов: позволяет задать готовую последовательность карт */
    public Blackjack(Random random, List<Integer> playerHand, List<Integer> dealerHand, List<Integer> deckCards) {
        this.deck = new Deck(deckCards);
        this.playerHand.addAll(playerHand);
        this.dealerHand.addAll(dealerHand);
    }

    /** Раздаёт по две карты игроку и дилеру, проверяет наличие блэкджека */
    @Override
    public void start(int bet) {
        this.bet = bet;
        playerHand.add(deck.drawCard());
        dealerHand.add(deck.drawCard());
        playerHand.add(deck.drawCard());
        dealerHand.add(deck.drawCard());

        int pScore = BlackjackUtils.score(playerHand);
        int dScore = BlackjackUtils.score(dealerHand);

        if (pScore == 21 && dScore == 21) {
            message = "У обоих Блэкджек! Ничья.";
            delta = 0;
            finished = true;
        } else if (pScore == 21) {
            message = "У тебя Блэкджек! Выплата 3:2.";
            delta = (int)(bet * 1.5);
            finished = true;
        } else if (dScore == 21) {
            message = "У дилера Блэкджек. Ты проиграл.";
            delta = -bet;
            finished = true;
        } else {
            message = "Твой ход. Взять карту или Хватит?";
            finished = false;
        }
    }

    /** Добавляет карту игроку; при переборе раунд завершается поражением */
    public void hit() {
        if (finished) return;
        playerHand.add(deck.drawCard());
        if (BlackjackUtils.score(playerHand) > 21) {
            message = "Перебор! Ты проиграл.";
            delta = -bet;
            finished = true;
        }
    }

    /** Дилер добирает карты до 17 очков, затем сравниваются результаты */
    public void stand() {
        if (finished) return;
        while (BlackjackUtils.score(dealerHand) < 17) {
            dealerHand.add(deck.drawCard());
        }
        int p = BlackjackUtils.score(playerHand);
        int d = BlackjackUtils.score(dealerHand);

        if (d > 21) {
            message = "У дилера перебор (" + d + "). Ты выиграл!";
            delta = bet;
        } else if (p > d) {
            message = "У тебя больше очков. Ты выиграл!";
            delta = bet;
        } else if (p < d) {
            message = "У дилера больше очков. Ты проиграл.";
            delta = -bet;
        } else {
            message = "Ничья. Ставка возвращается.";
            delta = 0;
        }
        finished = true;
    }

    /** @return true, если раунд завершён и результат можно получить */
    @Override public boolean isFinished() { return finished; }

    /** @return изменение депозита: блэкджек 3:2, победа/поражение ±ставка, ничья 0 */
    @Override public int getDelta() { return delta; }

    @Override public String id() { return "blackjack"; }
    @Override public String rules() { return new Phrases().GetBlackjack(); }

    /** Формирует текстовое представление стола: свои карты всегда, карты дилера полностью — только после завершения раунда */
    @Override
    public String state() {
        StringBuilder sb = new StringBuilder();
        sb.append("Твои карты: ").append(BlackjackUtils.formatHand(playerHand))
                .append(" (Очки: ").append(BlackjackUtils.score(playerHand)).append(")\n");

        if (finished) {
            sb.append("Карты дилера: ").append(BlackjackUtils.formatHand(dealerHand))
                    .append(" (Очки: ").append(BlackjackUtils.score(dealerHand)).append(")\n\n");
            sb.append(message);
        } else {
            sb.append("Карта дилера: ").append(BlackjackUtils.cardName(dealerHand.get(0)))
                    .append(" [?]\n\n").append(message);
        }
        return sb.toString();
    }

    @Override
    public boolean processAction(String data) {
        if (isFinished()) return false;
        if (data.equals("bj_hit")) { this.hit(); return true; }
        if (data.equals("bj_stand")) { this.stand(); return true; }
        return false;
    }

    @Override
    public List<String> actions() {
        return List.of("bj_hit", "bj_stand");
    }
}