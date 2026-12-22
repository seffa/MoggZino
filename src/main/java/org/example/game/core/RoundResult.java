package org.example.game.core;

/** результат раунда: изменение депозита и текст для игрока; отдаётся сразу из play() */
public record RoundResult(int delta, String text) {
}
