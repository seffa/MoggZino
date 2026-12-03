package org.example.Bot;

import org.example.Phrases;
import org.example.player.Player;
import org.example.player.Players;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;

public class MoggzinBot extends TelegramLongPollingBot {

    private final String uname;
    private final long adminId;
    private final Phrases ph = new Phrases();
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
    }

    private void handleCallback(CallbackQuery cq) {
        sender.answerCallback(cq.getId());

        String data = cq.getData();
        if (data == null || cq.getFrom() == null) return;
        if (!(cq.getMessage() instanceof Message msg) || !msg.isUserMessage()) return;

        long cid = msg.getChatId();
        Player player = players.get(cq.getFrom().getId());

        BotResponse response = service.handleCallback(player, data);
        sendResponse(cid, response);
    }

    private void handleText(Message msg) {
        if (!msg.isUserMessage() || msg.getFrom() == null) return;

        long cid = msg.getChatId();
        Player player = players.get(msg.getFrom().getId());

        BotResponse response = service.handleText(player, msg.getText().trim());
        sendResponse(cid, response);
    }

    private void sendResponse(long cid, BotResponse response) {
        if (response.text() == null || response.text().isEmpty()) return;

        if (response.keyboard() == null) {
            sender.sendText(cid, response.text());
        } else {
            sender.sendCustomMenu(cid, response.text(), response.keyboard());
        }
    }

    private void handleApology(Message msg) {
        if (!msg.isUserMessage() || msg.getFrom() == null) return;

        long cid = msg.getChatId();
        Player player = players.get(msg.getFrom().getId());

        if (!player.apologize()) {
            sender.sendCustomMenu(cid, ph.GetApologyNotNeeded(), BotKeyboards.hall(player.hall()));
            return;
        }
        if (player.apologySent()) {
            deliver(msg, player);
            sender.sendCustomMenu(cid, ph.GetApologyAccepted(), BotKeyboards.hall(player.hall()));
        }
    }

    private void deliver(Message msg, Player player) {
        if (adminId == 0) return;

        String who = msg.getFrom().getUserName() == null ? "без username" : "@" + msg.getFrom().getUserName();
        sender.sendText(adminId, "Извинения за проигрыш\n" + who + "\nid: " + player.userId());

        if (!sender.forward(adminId, msg.getChatId(), msg.getMessageId())) {
            String fileId = msg.hasVideoNote() ? msg.getVideoNote().getFileId() : msg.getVideo().getFileId();
            sender.sendVideoNote(adminId, fileId);
        }
    }
}