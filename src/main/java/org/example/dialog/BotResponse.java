package org.example.dialog;

import java.util.List;

public record BotResponse(String text, List<List<Button>> keyboard) {
    public BotResponse(String text) {
        this(text, null);
    }
}