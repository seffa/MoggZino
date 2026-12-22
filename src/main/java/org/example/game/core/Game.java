package org.example.game.core;

public interface Game {

    /** диспетчеризация раунда без instanceof в сервисе */
    <R> R accept(GameVisitor<R> visitor);

}