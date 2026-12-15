package org.example.game.core;

import java.util.Random;

public abstract class QuickGame extends Game {
    protected QuickGame(Random random) {
        super(random);
    }

    /** играет один раунд и возвращает изменение депа: минус, ноль, плюс */
    public abstract int play(int bet);

    /** текст результата уже сыгранного раунда (кубики, символы, номер колеса и тд) */
    public abstract String result();
}