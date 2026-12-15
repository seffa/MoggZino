package org.example.game.common;

public record Roll(int first, int second) {

    /** сумма двух кубиков, исход в костях */
    public int sum() { return first + second; }
}