package org.example.game.single;

import org.example.Phrases;
import org.example.game.common.BlackjackUtils;
import org.example.game.core.InteractiveGame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Blackjack implements InteractiveGame {
    private final List<Integer> deck = new ArrayList<>();
    private final List<Integer> playerHand = new ArrayList<>();
    private final List<Integer> dealerHand = new ArrayList<>();
    private int bet;
    private int delta;
    private boolean finished;
    private String message;

    /** тасует колоду перед раздачей */
    public Blackjack(Random random) {
        this.deck.addAll(BlackjackUtils.createDeck());
        Collections.shuffle(this.deck, random);
    }

    /** готовые руки и порядок колоды, без случайности */
    public Blackjack(Random random, List<Integer> playerHand, List<Integer> dealerHand, List<Integer> deck) {
        this.playerHand.addAll(playerHand);
        this.dealerHand.addAll(dealerHand);
        this.deck.addAll(deck);
    }

    /** раздаёт по две карты и закрывает раунд, если у кого то 21 */
    @Override
    public void start(int bet) {
        this.bet = bet;
        playerHand.add(deck.remove(0));
        dealerHand.add(deck.remove(0));
        playerHand.add(deck.remove(0));
        dealerHand.add(deck.remove(0));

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

    /** добирает карту игроку  перебор мнгновенное поражение */
    public void hit() {
        if (finished) return;
        playerHand.add(deck.remove(0));
        if (BlackjackUtils.score(playerHand) > 21) {
            message = "Перебор! Ты проиграл.";
            delta = -bet;
            finished = true;
        }
    }

    /** дилер добирает до 17 и сравнивает очки */

    public void stand() {
        if (finished) return;
        while (BlackjackUtils.score(dealerHand) < 17) {
            dealerHand.add(deck.remove(0));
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


    /** true, когда исход определён */
    @Override public boolean isFinished() { return finished; }

    /** дельта: блэкджек 3:2, победа/поражение - ставка, ничья - ноль */
    @Override public int getDelta() { return delta; }

    @Override public String id() { return "blackjack"; }
    @Override public String rules() { return new Phrases().GetBlackjack(); }

    /** стол: свои карты всегда, карты дилера целиком - только после раунда */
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

        if (data.equals("bj_hit")) {
            this.hit();
            return true;
        } else if (data.equals("bj_stand")) {
            this.stand();
            return true;
        }
        return false;
    }

    @Override
    public List<String> actions() {
        return List.of("bj_hit", "bj_stand");
    }

}