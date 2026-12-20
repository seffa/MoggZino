package org.example.game.common;

import java.util.Random;

/** эмодзи слотов */
public enum Symbol {
    CHERRY("🍒", 40, 2),
    LEMON("🍋", 30, 3),
    BAR("BAR", 20, 5),
    SEVEN("7", 10, 10);

    private final String label;
    private final int weight;
    private final int multiplier;
    private static final int TOTAL_WEIGHT;

    Symbol(String label, int weight, int multiplier) {
        this.label = label;
        this.weight = weight;
        this.multiplier = multiplier;
    }

    /** подпись символа для показа барабанов. */
    public String label() { return label; }

    static {
        int sum = 0;
        for (Symbol symbol : values()) sum += symbol.weight;
        TOTAL_WEIGHT = sum;
    }

    /** выбирает символ по весам: диапазон берётся из суммы весов, а не из цифры в коде */
    public static Symbol pick(Random random) {
        int roll = random.nextInt(TOTAL_WEIGHT);
        int border = 0;
        for (Symbol symbol : values()) {
            border += symbol.weight;
            if (roll < border) return symbol;
        }
        throw new IllegalStateException("веса символов не покрывают диапазон: " + TOTAL_WEIGHT);
    }

    /** вес символа в процентах; сумма всех символов равна 100 */
    public int weight() { return weight; }

    /** сколько платить при победе */
    public int multiplier() { return multiplier; }
}