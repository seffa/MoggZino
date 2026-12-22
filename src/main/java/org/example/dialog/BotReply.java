package org.example.dialog;

import java.util.List;

/** тот же BotResp, но с адресатом. нужен в дуэлях: одно событие улетает сразу двум, и надо знать кому */
public record BotReply(long userId, String text, List<List<Button>> keyboard) {
    /** ответ адресату без кнопок */
    public BotReply(long userId, String text) {
        this(userId, text, null);
    }
}