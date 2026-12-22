package org.example.game.core;

public interface QuickGame extends Game {
    /** играет раунд и сразу отдаёт дельту и текст; отдельного result() нет, порядок вызовов не важен */
    RoundResult play(int bet);

    @Override
    default <R> R accept(GameVisitor<R> visitor) { return visitor.visitQuick(this); }
}