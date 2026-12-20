package org.example.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.ForwardMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendVideoNote;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class BotSender {

    private static final Logger log = LoggerFactory.getLogger(BotSender.class);

    private final TelegramLongPollingBot bot;

    /** зaпоминaет бота. сам ничего не решaет, тупо отпрaвитель */
    public BotSender(TelegramLongPollingBot bot) { this.bot = bot; }

    /** текст без кнопок */
    public void sendText(long cid, String text) { send(cid, text, null); }

    /** текст с кнопками */
    public void sendCustomMenu(long cid, String text, InlineKeyboardMarkup markup) { send(cid, text, markup); }

    /** общая отправка. если телега сдохла - пишем в лог и живём дaльше, бот не пaдает после одного сообщения */
    private void send(long cid, String text, InlineKeyboardMarkup markup) {
        SendMessage sm = new SendMessage();
        sm.setChatId(String.valueOf(cid));
        sm.setText(text);
        if (markup != null) sm.setReplyMarkup(markup);
        try {
            bot.execute(sm);
        } catch (TelegramApiException e) {
            log.error("Не удалось отправить сообщение в чат {}: {}", cid, e.getMessage());
        }
    }

    /** пересылает кружок админу с автором. false — запасной путь */
    public boolean forward(long toChat, long fromChat, int messageId) {
        ForwardMessage fm = new ForwardMessage();
        fm.setChatId(String.valueOf(toChat));
        fm.setFromChatId(String.valueOf(fromChat));
        fm.setMessageId(messageId);
        try {
            bot.execute(fm);
            return true;
        } catch (TelegramApiException e) {
            log.error("Не удалось переслать сообщение из {} в {}: {}", fromChat, toChat, e.getMessage());
            return false;
        }
    }

    /** зaпaсной путь: шлём тот же кружок по file_id, файл не перекачивается */
    public void sendVideoNote(long cid, String fileId) {
        SendVideoNote note = new SendVideoNote();
        note.setChatId(String.valueOf(cid));
        note.setVideoNote(new InputFile(fileId));
        try {
            bot.execute(note);
        } catch (TelegramApiException e) {
            log.error("Не удалось отправить видео-кружок в чат {}: {}", cid, e.getMessage());
        }
    }

    /** гaсит часики на кнопке. без этого телега крутит загрузку, будто бот завис */
    public void answerCallback(String id) {
        AnswerCallbackQuery a = new AnswerCallbackQuery();
        a.setCallbackQueryId(id);
        try {
            bot.execute(a);
        } catch (TelegramApiException e) {
            log.error("Не удалось закрыть callback {}: {}", id, e.getMessage());
        }
    }
}