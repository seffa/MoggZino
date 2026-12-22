package org.example.game.core;

public interface Game {
    /** идентификатор игры: по нему зал создаёт гейм */
    String id();

    /**  текст правил для показа игроку */
    String rules();

    /** диспетчеризация раунда без instanceof в сервисе */
    <R> R accept(GameVisitor<R> visitor);

}