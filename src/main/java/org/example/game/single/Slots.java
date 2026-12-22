package org.example.game.single;

import org.example.game.common.Symbol;
import org.example.game.core.QuickGame;

import java.util.Random;

public class Slots implements QuickGame{
    private static final int REELS = 3;
    private final Symbol[] spin = new Symbol[REELS];
    private boolean played = false;


    /** крутит три барабана по весам символов */
    public Slots(Random random) {
        for (int i = 0; i < REELS; i++) spin[i] = Symbol.pick(random);
    }

    /** три одинаковых — ставка на множитель символа, два-ноль, все разные-минус ставка. */
    public static int payout(Symbol[] spin, int bet) {
        int best = 1;
        for (Symbol symbol : spin) {
            int count = 0;
            for (Symbol other : spin) {
                if (other == symbol) count++;
            }
            best = Math.max(best, count);
        }
        if (best == spin.length) return bet * spin[0].multiplier();
        if (best >= 2) return 0;
        return -bet;
    }

    /** расклад стр чз | */
    public static String text(Symbol[] spin) {
        StringBuilder line = new StringBuilder();
        for (Symbol symbol : spin) {
            if (line.length() > 0) line.append(" | ");
            line.append(symbol.label());
        }
        return line.toString();
    }

    @Override
    public int play(int bet) {
        int delta = payout(spin, bet);
        played = true;
        return delta;
    }

    @Override
    public String result() {
        if (!played) {
            throw new IllegalStateException("Игра ещё не начата");
        }
        return text(spin);
    }

    public Symbol[] spin() { return spin.clone(); }
}