package org.example.dialog;

import java.util.List;

/** тo же чтo BotResponse, нo с aдресaтом. нужен в дуэлях: одно событие улетает сразу двум, и надо знать кому */
public record BotReply(long userId, String text, List<List<Button>> keyboard) {
    /** ответ aдресaту без кнопок */
    public BotReply(long userId, String text) {
        this(userId, text, null);
    }
}