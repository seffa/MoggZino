package org.example.game.core;

/** посетитель игр: возвращает результат вместо записи в массив */
public interface GameVisitor<R> {
    R visitQuick(QuickGame game);
    R visitInteractive(InteractiveGame game);
}