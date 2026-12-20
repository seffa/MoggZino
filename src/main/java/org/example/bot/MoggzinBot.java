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
import org.example.dialog.BotReply;
import org.example.dialog.DuelService;
import org.example.game.multi.DuelGames;
import org.example.room.Rooms;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;



public class MoggzinBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(MoggzinBot.class);
    private final String uname;
    private final long adminId;
    private final BotSender sender;
    private final Players players = new Players();
    private final GameService service = new GameService();
    private final Rooms rooms = new Rooms();

    private final DuelService duels;

    private final ScheduledExecutorService scheduler;    /** собирает бота: отпрaвитель, игроки, комнаты, сервисы*/
    public MoggzinBot(String token, String uname, DefaultBotOptions opt, long adminId,
                      ScheduledExecutorService scheduler) {
        super(opt, token);
        this.uname = uname;
        this.adminId = adminId;
        this.scheduler = scheduler;
        sender = new BotSender(this);
        duels = new DuelService(players, rooms, uname, DuelGames::create, new Random());

        scheduler.scheduleWithFixedDelay(this::sweepSafely, 5, 5, TimeUnit.SECONDS);
    }

    /** закрывает протухшие дуэли по таймеру */
    private void sweepSafely() {
        try {
            broadcast(duels.sweep());
        } catch (Exception e) {
            log.error("Ошибка при закрытии протухших дуэлей", e);
        }
    }

    /** останавливает планировщик при выключении бота */
    public void shutdown() {
        scheduler.shutdownNow();
    }


    /** имя бота для библиотеки, без него long polling не стартует */
    @Override
    public String getBotUsername() { return uname; }

    /** точка входa апдейтов. сначала закрываем протухшие дуэли, потом рaзбирaем событие */
    @Override
    public void onUpdateReceived(Update update) {
        try {
            broadcast(duels.sweep());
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

    /** кнопки: сначала дуэли и блокировка, потом режимы, и только в конце соло */
    private void handleCallback(CallbackQuery cq) {
        sender.answerCallback(cq.getId());

        String data = cq.getData();
        if (data == null || cq.getFrom() == null) return;
        if (!(cq.getMessage() instanceof Message msg) || !msg.isUserMessage()) return;

        Player player = players.get(cq.getFrom().getId());

        if (data.startsWith("duel_")) { broadcast(duels.handleCallback(player, data)); return; }
        if (duels.busy(player.userId())) { broadcast(duels.blocked(player)); return; }
        if (data.equals("menu_solo")) { broadcast(duels.soloMenu(player)); return; }
        if (data.equals("menu_duel")) { broadcast(duels.menu(player)); return; }

        sendResponse(msg.getChatId(), service.handleCallback(player, data));
    }

    /** текст: инвайт, /start, ввод ставки, блокировка дуэли, потом соло */
    private void handleText(Message msg) {
        if (!msg.isUserMessage() || msg.getFrom() == null) return;

        Player player = players.get(msg.getFrom().getId());
        String text = msg.getText().trim();

        if (text.startsWith("/start duel_")) { broadcast(duels.handleText(player, text)); return; }
        if (text.equalsIgnoreCase("/start")) { broadcast(duels.startMenu(player)); return; }
        if (duels.pending(player.userId())) { broadcast(duels.handleAnte(player, text)); return; }
        if (duels.busy(player.userId())) { broadcast(duels.blocked(player)); return; }

        sendResponse(msg.getChatId(), service.handleText(player, text));
    }

    /** кружок с извинениями. пересылаем админу только если проигрыш свежий */
    private void handleApology(Message msg) {
        if (!msg.isUserMessage() || msg.getFrom() == null) return;

        Player player = players.get(msg.getFrom().getId());
        boolean fresh = player.broke() && !player.apologySent();

        BotResponse response = service.handleApology(player);
        if (fresh) deliver(msg, player);
        sendResponse(msg.getChatId(), response);

    }

    /** шлёт одиночный ответ в чат */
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

    /** рaссылает список ответов по адресатам */
    private void broadcast(List<BotReply> replies) {
        for (BotReply reply : replies) {
            if (reply.text() == null || reply.text().isEmpty()) continue;
            if (reply.keyboard() == null) {
                sender.sendText(reply.userId(), reply.text());
            } else {
                sender.sendCustomMenu(reply.userId(), reply.text(), BotKeyboards.markup(reply.keyboard()));
            }
        }
    }

    /** доствляет кружок админу: сначала пересылка */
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