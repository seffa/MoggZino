package org.example.dialog;

import org.example.Phrases;
import org.example.game.core.GameAction;
import org.example.game.core.MultiplayerGame;
import org.example.player.Player;
import org.example.player.Players;
import org.example.room.Room;
import org.example.room.Rooms;
import org.example.game.core.DuelType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public class DuelService {

    private static final Logger log = LoggerFactory.getLogger(DuelService.class);

    private final Players players;
    private final Rooms rooms;
    private final String botUsername;
    private final BiFunction<String, Random, MultiplayerGame> factory;
    private final Random random;
    private final Map<Long, String> pending = new ConcurrentHashMap<>();

    /** собирает сервис. фабрика игр приходит снаружи — в тестах подсовываем стаб */
    public DuelService(Players players, Rooms rooms, String botUsername,
                       BiFunction<String, Random, MultiplayerGame> factory, Random random) {
        this.players = players;
        this.rooms = rooms;
        this.botUsername = botUsername;
        this.factory = factory;
        this.random = random;
    }

    /** в дуэли ли чел */
    public boolean busy(long userId) { return rooms.of(userId) != null; }

    /** ждём ли от него сумму ставки текстом */
    public boolean pending(long userId) { return pending.containsKey(userId); }

    /** главное меню с приветствием. сбрасывает ожидание ставки, чтобы /start всегда вытаскивал */
    public List<BotReply> startMenu(Player player) {
        player.stopWaiting();
        String text = Phrases.GREETING
                .replace("{deposit}", String.valueOf(player.deposit()))
                .replace("{level}", String.valueOf(player.level()))
                .replace("{games}", gamesList(player));
        if (player.broke()) text += "\n\n" + Phrases.DEFEAT;
        return List.of(new BotReply(player.userId(), text, keyboard(player)));
    }

    /** меню соло-зала. банкроту вместо игр показываем сброс */
    public List<BotReply> soloMenu(Player player) {
        if (player.broke()) return List.of(new BotReply(player.userId(), Phrases.DEFEAT, Keyboards.broke()));
        return List.of(new BotReply(player.userId(),
                "Зал " + player.level() + ". Выбирай игру:", Keyboards.hall(player.hall())));
    }

    /** меню дуэлей */
    public List<BotReply> menu(Player player) {
        return List.of(new BotReply(player.userId(),
                "Дуэли: создай свою или зайди в открытую.", Keyboards.duelMenu()));
    }

    /** ответ тому, кто в дуэли, но тыкнул соло кнопку: показываем стол вместо слотов */
    public List<BotReply> blocked(Player player) {
        Room room = rooms.of(player.userId());
        if (room == null) return startMenu(player);
        return List.of(new BotReply(player.userId(), room.stateFor(player.userId()),
                Keyboards.duel(room.actionsFor(player.userId()))));
    }

    /** разбирает кнопки дуэлей: создать, выбрать игру и тд */
    public List<BotReply> handleCallback(Player player, String data) {
        long id = player.userId();

        if (data.equals("duel_new")) return List.of(new BotReply(id, "Выбери игру:", Keyboards.duelGames()));
        if (data.equals("duel_lobby")) return lobby(player);
        if (data.equals("duel_leave")) return leave(player);
        if (data.equals("duel_back")) {
            pending.remove(id);
            return startMenu(player);
        }
        if (data.startsWith("duel_pick_")) {
            String gameId = data.substring(10);
            pending.put(id, gameId);
            DuelType type = DuelType.of(gameId);
            String rules = type == null ? "" : type.rules()
                    .replace("{rakePercent}", String.valueOf(Room.RAKE_PERCENT))
                    + "\n\n";
            return List.of(new BotReply(id, rules + "Введи ставку от " + Room.MIN_ANTE
                    + " до " + player.deposit() + ":"));
        }
        if (data.startsWith("duel_join_")) return join(player, data.substring(10));
        if (data.startsWith("duel_act_")) return act(player, data.substring(9));

        return List.of(new BotReply(id, "Неизвестная команда дуэли.", Keyboards.duelMenu()));
    }

    /** ловит ссылку /start duel */
    public List<BotReply> handleText(Player player, String text) {
        if (text.startsWith("/start duel_")) return join(player, text.substring(12));
        return startMenu(player);
    }

    /** проверяет ставку и создаёт комнату; выбранная игра сохраняется при кривом вводе */
    public List<BotReply> handleAnte(Player player, String text) {
        long id = player.userId();
        String gameId = pending.get(id);
        if (gameId == null) return List.of(new BotReply(id, "Сначала выбери игру.", Keyboards.duelMenu()));

        if (player.broke()) {
            pending.remove(id);
            return List.of(new BotReply(id, Phrases.DEFEAT, Keyboards.broke()));
        }

        int ante;
        try {
            ante = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return List.of(new BotReply(id, Phrases.ERROR));
        }

        if (ante < Room.MIN_ANTE || ante > player.deposit()) {
            return List.of(new BotReply(id, "Ставка от " + Room.MIN_ANTE + " до " + player.deposit() + "."));
        }

        pending.remove(id);
        try {
            rooms.create(id, ante, gameId);
        } catch (RuntimeException e) {
            log.warn("Игрок {} не смог создать дуэль: {}", id, e.getMessage());
            return List.of(new BotReply(id, e.getMessage()));
        }

        Room room = rooms.of(id);
        String invite = "Дуэль создана: " + Keyboards.duelTitle(room.gameId()) + ", ставка " + room.ante()
                + "\n\nПозови соперника ссылкой:\nhttps://t.me/" + botUsername + "?start=duel_" + room.id()
                + "\n\nИли жди, пока кто-то зайдёт из лобби.";
        return List.of(new BotReply(id, invite, Keyboards.duelWaiting()));
    }

    /** лобби или сообщение, что открытых дуэлей нет */
    private List<BotReply> lobby(Player player) {
        List<Room> open = rooms.open();
        if (open.isEmpty()) {
            return List.of(new BotReply(player.userId(), "Открытых дуэлей нет. Создай свою.", Keyboards.duelMenu()));
        }
        return List.of(new BotReply(player.userId(), "Открытые дуэли:", Keyboards.lobby(open)));
    }

    /** вход в комнату. цепочка отказов: нет комнаты, уже в ней, в другой дуэли и тд */
    private List<BotReply> join(Player player, String roomId) {
        long id = player.userId();
        Room room = rooms.byId(roomId);

        if (room == null) return List.of(new BotReply(id, "Дуэль не найдена или уже закрыта.", Keyboards.duelMenu()));
        if (room.has(id)) return List.of(new BotReply(id, "Ты уже в этой дуэли.", Keyboards.duelWaiting()));
        if (busy(id)) return List.of(new BotReply(id, "Сначала закончи свою дуэль."));
        if (player.broke()) return List.of(new BotReply(id, Phrases.DEFEAT, Keyboards.broke()));
        if (player.deposit() < room.ante()) {
            return List.of(new BotReply(id, "Нужно " + room.ante() + " фишек, у тебя " + player.deposit() + "."));
        }

        synchronized (room) {
            if (!rooms.join(room, id)) {
                return List.of(new BotReply(id, "Комната уже занята.", Keyboards.duelMenu()));
            }
            MultiplayerGame game = factory.apply(room.gameId(), random);
            if (game == null) {
                rooms.remove(room);
                return List.of(new BotReply(id, "Эта игра пока недоступна.", Keyboards.duelMenu()));
            }
            room.start(game, rooms.now());
            return room.phase() == Room.Phase.DONE ? settle(room) : broadcast(room);
        }
    }

    /** ход в партии. если игра закончилась - сразу считаем, иначе обновляем стол */
    private List<BotReply> act(Player player, String action) {
        Room room = rooms.of(player.userId());
        if (room == null) return List.of(new BotReply(player.userId(), "Ты не в дуэли.", Keyboards.duelMenu()));

        synchronized (room) {
            if (!room.act(player.userId(), action, rooms.now())) {
                return List.of(new BotReply(player.userId(), "Сейчас не твой ход или ход невозможен."));
            }
            return room.phase() == Room.Phase.DONE ? settle(room) : broadcast(room);
        }
    }

    private List<BotReply> leave(Player player) {
        long id = player.userId();
        Room room = rooms.of(id);
        if (room == null) return List.of(new BotReply(id, "Ты не в дуэли.", Keyboards.duelMenu()));

        synchronized (room) {
            if (room.phase() == Room.Phase.OPEN) {
                room.cancel();
                rooms.remove(room);
                return List.of(new BotReply(id, "Дуэль отменена.", keyboard(player)));
            }
            room.forfeit(id, true);
            return settle(room);
        }
    }

    public List<BotReply> sweep() {
        List<BotReply> replies = new ArrayList<>();
        for (Room room : rooms.sweep()) {
            synchronized (room) {
                if (room.phase() == Room.Phase.DONE) replies.addAll(settle(room));
            }
        }
        return replies;
    }

    /** рассылает обоим их вид стола: чей ход, что было, сколько времени */
    private List<BotReply> broadcast(Room room) {
        List<BotReply> replies = new ArrayList<>();
        for (long userId : room.playerIds()) {
            List<GameAction> actions = room.actionsFor(userId);

            StringBuilder text = new StringBuilder();
            text.append(actions.isEmpty() ? "⏳ Ход соперника\n" : "🎯 Твой ход\n");

            String event = room.eventText(userId);
            if (!event.isEmpty()) text.append(event).append("\n");

            text.append("На ход: ").append(Room.TURN_TTL / 1000).append(" сек\n\n");
            text.append(room.stateFor(userId));

            replies.add(new BotReply(userId, text.toString(), Keyboards.duel(actions)));
        }
        return replies;
    }

    /** применяет дельты к депозитам, шлёт итоги и убирает комнату */
    private List<BotReply> settle(Room room) {
        if (rooms.byId(room.id()) != room) return List.of();
        log.info("Дуэль {} завершена. Выплаты: {}", room.id(), room.payouts());
        List<BotReply> replies = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : room.payouts().entrySet()) {
            Player player = players.get(entry.getKey());
            player.apply(entry.getValue());

            String text = room.stateFor(entry.getKey())
                    + "\n\nИтог: " + entry.getValue()
                    + "\nТвой депозит: " + player.deposit();
            if (player.broke()) text += "\n\n" + Phrases.DEFEAT;

            replies.add(new BotReply(entry.getKey(), text, keyboard(player)));
        }
        rooms.remove(room);
        return replies;
    }

    /** кнопки после дуэли: банкроту сброс, остальным главное меню */
    private List<List<Button>> keyboard(Player player) {
        return player.broke() ? Keyboards.broke() : Keyboards.startMenu();
    }

    /** игры зала через запятую для приветствия */
    private String gamesList(Player player) {
        StringBuilder line = new StringBuilder();
        for (String id : player.hall().ids()) {
            if (line.length() > 0) line.append(", ");
            line.append(Keyboards.title(id));
        }
        return line.toString();
    }
}