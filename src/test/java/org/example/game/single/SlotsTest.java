package org.example.game.single;

import org.example.game.common.Symbol;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import static org.example.game.common.Symbol.*;
import static org.junit.jupiter.api.Assertions.*;

class SlotsTest {

    private Symbol[] spin(Symbol a, Symbol b, Symbol c) { return new Symbol[]{a, b, c}; }

    @Test
    void cherriesPayDouble() { assertEquals(20, Slots.payout(spin(CHERRY, CHERRY, CHERRY), 10)); }

    @Test
    void lemonsPayTriple() { assertEquals(30, Slots.payout(spin(LEMON, LEMON, LEMON), 10)); }

    @Test
    void barsPayFive() { assertEquals(50, Slots.payout(spin(BAR, BAR, BAR), 10)); }

    @Test
    void sevensPayTen() { assertEquals(100, Slots.payout(spin(SEVEN, SEVEN, SEVEN), 10)); }

    @Test
    void twoSameReturnBet() { assertEquals(0, Slots.payout(spin(CHERRY, CHERRY, LEMON), 10)); }

    @Test
    void twoSameInAnyPosition() { assertEquals(0, Slots.payout(spin(BAR, CHERRY, BAR), 10)); }

    @Test
    void allDifferentLose() { assertEquals(-10, Slots.payout(spin(CHERRY, LEMON, BAR), 10)); }

    @Test
    void weightsSumToHundred() {
        int sum = 0;
        for (Symbol symbol : Symbol.values()) sum += symbol.weight();
        assertEquals(100, sum);
    }

    @Test
    void frequenciesMatchWeights() {
        Random random = new Random(1);
        Map<Symbol, Integer> hits = new EnumMap<>(Symbol.class);
        int rounds = 100000;
        for (int i = 0; i < rounds; i++) {
            Symbol symbol = Symbol.pick(random);
            hits.merge(symbol, 1, Integer::sum);
        }
        for (Symbol symbol : Symbol.values()) {
            double share = 100.0 * hits.getOrDefault(symbol, 0) / rounds;
            assertTrue(Math.abs(share - symbol.weight()) < 1.5, symbol + " выпадает " + share + "%");
        }
    }

    @Test
    void textHasSeparators() { assertEquals("🍒 | 🍋 | BAR", Slots.text(spin(CHERRY, LEMON, BAR))); }

    @Test
    void pickCoversEveryRollByWeight() {
        int[] hits = new int[Symbol.values().length];
        for (int roll = 0; roll < 100; roll++) {
            int fixed = roll;
            Symbol symbol = Symbol.pick(new Random() {
                @Override public int nextInt(int bound) { return fixed; }
            });
            hits[symbol.ordinal()]++;
        }
        for (Symbol symbol : Symbol.values()) {
            assertEquals(symbol.weight(), hits[symbol.ordinal()], symbol.name());
        }
    }

    @Test
    void houseEdgeMatchesMathematicalExpectation() {
        double expectedDelta = 0.0;
        Symbol[] symbols = Symbol.values();
        for (Symbol s1 : symbols) {
            for (Symbol s2 : symbols) {
                for (Symbol s3 : symbols) {
                    double probability = (s1.weight() / 100.0)
                            * (s2.weight() / 100.0)
                            * (s3.weight() / 100.0);
                    int payout = Slots.payout(new Symbol[]{s1, s2, s3}, 1);
                    expectedDelta += probability * payout;
                }
            }
        }
        double rtp = 1 + expectedDelta;
        assertEquals(0.959, rtp, 0.0001);
    }

    @Test
    void resultBeforePlayThrowsException() {
        Slots game = new Slots(new Random(1));

        assertThrows(
                IllegalStateException.class,
                game::result
        );
    }

    @Test
    void resultAfterPlayIsAvailable() {
        Slots game = new Slots(new Random(1));

        game.play(10);

        assertNotNull(game.result());
        assertFalse(game.result().isBlank());
    }
}