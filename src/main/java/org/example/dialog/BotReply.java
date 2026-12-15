package org.example.dialog;

import java.util.List;

public record BotReply(long userId, String text, List<List<Button>> keyboard) {
    public BotReply(long userId, String text) {
        this(userId, text, null);
    }
}