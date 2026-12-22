package org.example.game.core;

public interface QuickGame extends Game {
    /** играет один раунд и возвращает изменение депа: минус, ноль, плюс */
    int play(int bet);

    /**
     * Возвращает текст результата уже сыгранного раунда.
     *
     * Вызывать только после play(int).
     *
     * @throws IllegalStateException если игра ещё не была сыграна.
     */
    String result();

    @Override
    default <R> R accept(GameVisitor<R> visitor) { return visitor.visitQuick(this); }
}