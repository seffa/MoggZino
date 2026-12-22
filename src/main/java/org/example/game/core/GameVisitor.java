package org.example.game.core;

/**
 * Посетитель игрового раунда. GameService не знает конкретных подтипов —
 * игра сама диспетчеризует вызов через accept().
 */
public interface GameVisitor {
    void visitQuick(QuickGame game);
    void visitInteractive(InteractiveGame game);
}