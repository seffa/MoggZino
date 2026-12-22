package org.example.bot;

import org.example.dialog.Button;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

public class BotKeyboards {

    /** превращает наши кнопки в тележные, тут как раз лоигка встречается с телеграммом*/
    public static InlineKeyboardMarkup markup(List<List<Button>> rows) {
        if (rows == null) return null;

        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();
        for (List<Button> row : rows) {
            List<InlineKeyboardButton> buttons = new ArrayList<>();
            for (Button button : row) {
                InlineKeyboardButton b = new InlineKeyboardButton();
                b.setText(button.text());
                b.setCallbackData(button.data());
                buttons.add(b);
            }
            keyboard.add(buttons);
        }

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(keyboard);
        return markup;
    }
}