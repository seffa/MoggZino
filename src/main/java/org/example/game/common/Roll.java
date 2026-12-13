package org.example.game.common;

public record Roll(int first, int second) {
    public int sum() { return first + second; }
}