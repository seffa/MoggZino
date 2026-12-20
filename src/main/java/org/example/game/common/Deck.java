package org.example.game.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * логика колоды: создание, перемешивание и раздачу карт.
 * Использует указатель на текущую карту вместо удаления элементов из начала списка,
 * что обеспечивает сложность O(1) для операции взятия карты.
 */
public class Deck {
    private final List<Integer> cards = new ArrayList<>();
    private int currentIndex = 0;

    /** Создаёт и перемешивает стандартную колоду */
    public Deck(Random random) {
        this.cards.addAll(BlackjackUtils.createDeck());
        Collections.shuffle(this.cards, random);
    }

    /**
     * Конструктор для тестов: позволяет подменить колоду предсказуемой последовательностью карт.
     */
    public Deck(List<Integer> predefinedCards) {
        this.cards.addAll(predefinedCards);
    }

    /**
     * Возвращает следующую карту из колоды и сдвигает указатель.
     * @throws IllegalStateException если колода исчерпана
     */
    public int drawCard() {
        if (currentIndex >= cards.size()) {
            throw new IllegalStateException("Попытка взять карту из пустой колоды");
        }
        return cards.get(currentIndex++);
    }

}