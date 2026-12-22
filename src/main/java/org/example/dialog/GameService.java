package org.example.dialog;

import org.example.Phrases;
import org.example.game.core.*;
import org.example.player.Player;
import org.example.room.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.hall.Levels;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class GameService {

    private static final Logger log = LoggerFactory.getLogger(GameService.class);

    /** справка: залы собираются из Levels, чтобы текст не расходился с кодом */
    private String helpText() {
        StringBuilder halls = new StringBuilder();
        for (int number : Levels.numbers()) {
            int threshold = Levels.threshold(number);
            halls.append("Зал ").append(number).append(" — ")
                    .append(threshold == 0 ? "старт" : "вход от " + threshold + " фишек")
                    .append(". Игры: ").append(gamesText(number)).append(".\n");
        }

        return Phrases.HELP
                .replace("{halls}", halls.toString().trim())
                .replace("{duelMinAnte}", String.valueOf(Room.MIN_ANTE))
                .replace("{duelTurnSeconds}", String.valueOf(
                        TimeUnit.MILLISECONDS.toSeconds(Room.TURN_TTL)))
                .replace("{rakePercent}", String.valueOf(Room.RAKE_PERCENT))
                .replace("{duelOpenHours}", String.valueOf(
                        TimeUnit.MILLISECONDS.toHours(Room.OPEN_TTL)));
    }

    /** подписи игр зала через запятую */
    private String gamesText(int number) {
        StringBuilder line = new StringBuilder();
        for (GameType type : Levels.games(number)) {
            if (line.length() > 0) line.append(", ");
            line.append(type.title());
        }
        return line.toString();
    }

    /** разбирает нажатие кнопки в соло */
    public BotResponse handleCallback(Player player, String data) {

        InteractiveGame activeGame = player.getActiveGame();
        if (activeGame != null) {
            if (activeGame.isFinished()) {
                player.clearActiveGame();
                return new BotResponse("Игра уже окончена.", keyboard(player));
            }
            boolean handled = activeGame.processAction(data);
            if (!handled) {
                return new BotResponse("Неверное действие. Используй кнопки.",
                        Keyboards.interactive(activeGame.actions()));
            }

            if (activeGame.isFinished()) {
                int before = player.level();

                return finishRound(
                        player,
                        before,
                        activeGame.state(),
                        activeGame.getDelta()
                );
            }
            return new BotResponse(activeGame.state(), Keyboards.interactive(activeGame.actions()));
        }

        if (data.equals("cancel_bet")) {
            if (player.waiting() == null) {
                return new BotResponse("Нечего отменять.", keyboard(player));
            }
            player.stopWaiting();
            return new BotResponse("Ввод ставки отменен", keyboard(player));
        }

        if (data.startsWith("opt_")) return chooseOption(player, data.substring(4));
        if (!data.startsWith("menu_")) return new BotResponse("");

        String id = data.substring(5);
        if (player.hall().has(id)) return offerGame(player, id);

        return switch (id) {
            case "status" -> new BotResponse("Твой депозит: " + player.deposit() + "\nТекущий зал: " + player.level(), keyboard(player));
            case "help" -> new BotResponse(helpText(), keyboard(player));
            case "reset" -> resetPlayer(player);
            default -> new BotResponse("Эта игра недоступна в твоем текущем зале. Нажми /start, чтобы обновить меню.");
        };
    }

    /** разбирает текст в соло: /start, /cancel, ввод ставки */
    public BotResponse handleText(Player player, String text) {
        if (player.getActiveGame() != null) {
            return new BotResponse("Играй кнопками!",
                    Keyboards.interactive(player.getActiveGame().actions()));
        }

        if (text.equalsIgnoreCase("/cancel")) {
            if (player.waiting() == null) {
                return new BotResponse("Нечего отменять. Ты ни на что не ставишь.", keyboard(player));
            }
            player.stopWaiting();
            return new BotResponse("Ввод ставки отменен", keyboard(player));
        }

        String id = player.waiting();
        if (id == null) return new BotResponse("Пользуйся кнопками", keyboard(player));
        if (player.broke()) {
            player.stopWaiting();
            return new BotResponse(Phrases.DEFEAT, keyboard(player));
        }

        List<String> options = player.hall().options(id);
        String option = player.option();

        if (!options.isEmpty() && (option == null || !options.contains(option))) {
            return new BotResponse("На что ставишь?", Keyboards.options(options));
        }

        int bet;
        try {
            bet = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            log.warn("Игрок {} ввёл не число: '{}'", player.userId(), text);
            return new BotResponse(Phrases.ERROR, Keyboards.waitingForBet());
        }

        if (!player.canBet(bet)) return new BotResponse(Phrases.ERROR, Keyboards.waitingForBet());

        Game game = player.hall().create(id, player.option(), player.deposit());
        if (game == null) {
            log.error("Не удалось создать игру '{}' в зале уровня {} с опцией '{}'",
                    id, player.level(), player.option());
            player.stopWaiting();
            return new BotResponse(Phrases.ERROR, keyboard(player));
        }

        final int before = player.level();
        player.stopWaiting();

        return game.accept(new GameVisitor<BotResponse>() {
            @Override public BotResponse visitQuick(QuickGame q) {
                RoundResult round = q.play(bet);
                return finishRound(player, before, round.text(), round.delta());
            }

            @Override public BotResponse visitInteractive(InteractiveGame i) {
                i.start(bet);
                if (i.isFinished()) {
                    return finishRound(player, before, i.state(), i.getDelta());
                }
                player.setActiveGame(i);
                return new BotResponse(i.state(), Keyboards.interactive(i.actions()));
            }
        });
    }

    /** принимает кружок с извинениями. если депозит не ноль - вежливо объясняем, что кружок пока не нужен */
    public BotResponse handleApology(Player player) {
        if (!player.apologize()) return new BotResponse(Phrases.APOLOGY_NOT_NEEDED, keyboard(player));
        return new BotResponse(Phrases.APOLOGY_ACCEPTED, keyboard(player));
    }

    /** сброс: если можно — сбрасываем, если нет - объясняем */
    private BotResponse resetPlayer(Player player) {
        if (player.reset()) {
            log.info("Игрок {} сделал сброс", player.userId());
            return new BotResponse("Сброс. Депозит: " + player.deposit(), keyboard(player));
        }

        String text = player.broke() ? Phrases.APOLOGY_REQUEST : Phrases.RESET_LOCKED;
        return new BotResponse(text, keyboard(player));
    }

    /** предлагает игру и ставку */
    private BotResponse offerGame(Player player, String id) {
        if (player.broke()) return new BotResponse(Phrases.DEFEAT, keyboard(player));

        GameType type = GameType.of(id);
        if (type == null) {
            log.error("Игра '{}' не зарегистрирована", id);
            return new BotResponse("Эта игра пока не готова");
        }

        if (!type.options().isEmpty()) {
            player.wait(id);
            return new BotResponse("На что ставишь?", Keyboards.options(type.options()));
        }

        player.wait(id);
        return new BotResponse(type.rules() + "\n\nВведи ставку целым числом:", Keyboards.waitingForBet());
    }

    /** запоминает выбранный цвет, цель и просит ставку */
    private BotResponse chooseOption(Player player, String option) {
        String id = player.waiting();
        if (id == null) return new BotResponse("Сначала выбери игру", keyboard(player));

        GameType type = GameType.of(id);
        if (type == null || !type.options().contains(option)) {
            return new BotResponse("Сначала выбери игру", keyboard(player));
        }

        player.wait(id, option);
        return new BotResponse(type.rules() + "\n\nВведи ставку целым числом:", Keyboards.waitingForBet());
    }

    /** кнопки по состоянию: банкроту сброс, остальным меню зала */
    private List<List<Button>> keyboard(Player player) {
        return player.broke() ? Keyboards.broke() : Keyboards.hall(player.hall());
    }

    /** текст перехода в зал: игры подставляем из метаданных */
    private String levelUpText(int level) {
        return Phrases.getLevelUpMessage(level)
                .replace("{threshold}", String.valueOf(Levels.threshold(level)))
                .replace("{games}", gamesText(level));
    }

    /** единая пост-обработка раунда: дельта + депозит + лвл-ап + дефит */
    private BotResponse finishRound(Player player, int before, String resultText, int delta) {
        player.apply(delta);
        player.clearActiveGame();

        String answer = resultText + "\n\nтвой депозит: " + player.deposit();
        if (player.level() > before) {
            answer += "\n\n" + levelUpText(player.level());
            log.info("Игрок {} повысил уровень: {} → {}", player.userId(), before, player.level());
        }
        if (player.broke()) answer += "\n\n" + Phrases.DEFEAT;

        return new BotResponse(answer, keyboard(player));
    }
}