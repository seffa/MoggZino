package org.example.game.common;

import java.util.ArrayList;
import java.util.List;

public class BlackjackUtils {


    /** собирает колоду 52 карты: 13 рангов × 4 масти */
    public static List<Integer> createDeck() {
        List<Integer> deck = new ArrayList<>();
        for (int i = 1; i <= 13; i++) {
            for (int j = 0; j < 4; j++) {
                deck.add(i);
            }
        }
        return deck;
    }

    /** считает очки руки: туз 11, картинки 10; тузы понижаются до 1, пока сумма выше 21. */
    public static int score(List<Integer> hand) {
        int sum = 0, aces = 0;
        for (int card : hand) {
            if (card == 1) { aces++; sum += 11; }
            else if (card > 10) sum += 10;
            else sum += card;
        }
        while (sum > 21 && aces > 0) {
            sum -= 10;
            aces--;
        }
        return sum;
    }

    /** рука для удобного показа строкой */
    public static String formatHand(List<Integer> hand) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hand.size(); i++) {
            sb.append(cardName(hand.get(i)));
            if (i < hand.size() - 1) sb.append(", ");
        }
        return sb.toString();
    }

    /** имя карты, либо номинал */
    public static String cardName(int card) {
        return switch (card) {
            case 1 -> "A";
            case 11 -> "J";
            case 12 -> "Q";
            case 13 -> "K";
            default -> String.valueOf(card);
        };
    }
}