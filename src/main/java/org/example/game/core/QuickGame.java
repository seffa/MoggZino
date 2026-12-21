package org.example.game.core;

public interface QuickGame extends Game {
    /** играет один раунд и возвращает изменение депа: минус, ноль, плюс */
    int play(int bet);

    /** текст результата уже сыгранного раунда (кубики, символы, номер колеса и тд) */
    String result();

    @Override
    default void accept(GameVisitor visitor) { visitor.visitQuick(this); }
}