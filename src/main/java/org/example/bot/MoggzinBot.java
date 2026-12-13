package org.example.bot;

import org.example.dialog.BotResponse;
import org.example.dialog.GameService;
import org.example.player.Player;
import org.example.player.Players;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;

public class MoggzinBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(MoggzinBot.class);
    private final String uname;
    private final long adminId;
    private final BotSender sender;
    private final Players players = new Players();
    private final GameService service = new GameService();

    public MoggzinBot(String token, String uname, DefaultBotOptions opt, long adminId) {
        super(opt, token);
        this.uname = uname;
        this.adminId = adminId;
        sender = new BotSender(this);
    }

    @Override
    public String getBotUsername() { return uname; }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasCallbackQuery()) {
                handleCallback(update.getCallbackQuery());
                return;
            }
            if (!update.hasMessage()) return;

            Message msg = update.getMessage();
            if (msg.hasVideoNote() || msg.hasVideo()) {
                handleApology(msg);
                return;
            }
            if (!msg.hasText()) return;
            handleText(msg);
        } catch (Exception e) {
            log.error("Ошибка при обработке апдейта", e);
        }
    }

    private void handleCallback(CallbackQuery cq) {
        sender.answerCallback(cq.getId());

        String data = cq.getData();
        if (data == null || cq.getFrom() == null) {
            log.warn("Получен callback без data или from: {}", cq);
            return;
        }
        if (!(cq.getMessage() instanceof Message msg) || !msg.isUserMessage()) return;

        Player player = players.get(cq.getFrom().getId());
        sendResponse(msg.getChatId(), service.handleCallback(player, data));
    }

    private void handleText(Message msg) {
        if (!msg.isUserMessage() || msg.getFrom() == null) return;

        Player player = players.get(msg.getFrom().getId());
        sendResponse(msg.getChatId(), service.handleText(player, msg.getText().trim()));
    }

    private void handleApology(Message msg) {
        if (!msg.isUserMessage() || msg.getFrom() == null) return;

        Player player = players.get(msg.getFrom().getId());
        boolean fresh = player.broke() && !player.apologySent();

        BotResponse response = service.handleApology(player);
        if (fresh) deliver(msg, player);
        sendResponse(msg.getChatId(), response);
    }

    private void sendResponse(long cid, BotResponse response) {
        if (response.text() == null || response.text().isEmpty()) {
            log.warn("Получен пустой ответ для чата {}", cid);
            return;
        }

        if (response.keyboard() == null) {
            sender.sendText(cid, response.text());
        } else {
            sender.sendCustomMenu(cid, response.text(), BotKeyboards.markup(response.keyboard()));
        }
    }

    private void deliver(Message msg, Player player) {
        if (adminId == 0) return;

        String who = msg.getFrom().getUserName() == null ? "без username" : "@" + msg.getFrom().getUserName();
        sender.sendText(adminId, "Извинения за проигрыш\n" + who + "\nid: " + player.userId());

        if (!sender.forward(adminId, msg.getChatId(), msg.getMessageId())) {
            String fileId = msg.hasVideoNote() ? msg.getVideoNote().getFileId() : msg.getVideo().getFileId();
            if (fileId == null) {
                log.error("Не удалось получить fileId видео от игрока {}", player.userId());
                return;
            }
            sender.sendVideoNote(adminId, fileId);
        }
    }
}