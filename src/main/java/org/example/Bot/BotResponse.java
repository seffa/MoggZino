package org.example.Bot;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

public record BotResponse(String text, InlineKeyboardMarkup keyboard) {
    public BotResponse(String text) {
        this(text, null);
    }
}