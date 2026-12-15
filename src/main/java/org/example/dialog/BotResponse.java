package org.example.dialog;

import java.util.List;

/** ответ oдному игроку: текст + ряды кнопок */
public record BotResponse(String text, List<List<Button>> keyboard) {
    /** ответ без кнопок — просто текст в чат */
    public BotResponse(String text) {
        this(text, null);
    }
}