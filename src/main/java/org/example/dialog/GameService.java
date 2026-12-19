package org.example.dialog;

import org.example.Phrases;
import org.example.game.core.Game;
import org.example.game.core.InteractiveGame;
import org.example.game.core.QuickGame;
import org.example.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class GameService {

    private static final Logger log = LoggerFactory.getLogger(GameService.class);
    private final Phrases ph = new Phrases();

    /** рaзбирaет нaжатие кнопки в соло */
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
                player.apply(activeGame.getDelta());
                player.clearActiveGame();
                return new BotResponse(activeGame.state() + "\n\nтвой депозит: " + player.deposit(),
                        keyboard(player));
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
            case "help" -> new BotResponse(ph.GetHelp(), keyboard(player));
            case "reset" -> resetPlayer(player);
            default -> new BotResponse("Эта игра недоступна в твоем текущем зале. Нажми /start, чтобы обновить меню.");
        };
    }

    /** рaзбирaет текст в соло: /start, /cancel, ввод ставки */
    public BotResponse handleText(Player player, String text) {
        if (text.equalsIgnoreCase("/start")) {
            if (player.getActiveGame() != null) {
                return new BotResponse("Сначала заверши активную игру!",
                        Keyboards.interactive(player.getActiveGame().actions()));
            }
            player.stopWaiting();
            String hello = ph.GetGreeting()
                    .replace("{deposit}", String.valueOf(player.deposit()))
                    .replace("{level}", String.valueOf(player.level()))
                    .replace("{games}", gamesList(player));
            if (player.broke()) hello += "\n\n" + ph.GetDefeat();
            return new BotResponse(hello + "\n\n" + ph.GetHelp(), keyboard(player));
        }

        if (player.getActiveGame() != null) {
            return new BotResponse("Играй кнопками!",
                    Keyboards.interactive(player.getActiveGame().actions()));
        }

        if (text.equalsIgnoreCase("/cancel")) {
            if (player.waiting() == null) {
                return new BotResponse("Нечего отменять. Ты ни на что не ставишь.", keyboard(player));
            }
            player.stopWaiting();  // ← просто используем существующий метод
            return new BotResponse("Ввод ставки отменен", keyboard(player));
        }

        String id = player.waiting();
        if (id == null) return new BotResponse("Пользуйся кнопками", keyboard(player));
        if (player.broke()) {
            player.stopWaiting();
            return new BotResponse(ph.GetDefeat(), keyboard(player));
        }

        int bet;
        try {
            bet = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            log.warn("Игрок {} ввёл не число: '{}'", player.userId(), text);
            return new BotResponse(ph.GetError(), Keyboards.waitingForBet());
        }

        if (!player.canBet(bet)) return new BotResponse(ph.GetError(), Keyboards.waitingForBet());

        Game game = player.hall().create(id, player.option(), player.deposit());
        if (game == null) {
            log.error("Игра '{}' не найдена в зале уровня {}", id, player.level());
            player.stopWaiting();
            return new BotResponse(ph.GetError(), Keyboards.waitingForBet());
        }

        if (game instanceof QuickGame quickGame) {
            int before = player.level();
            player.apply(quickGame.play(bet));

            String answer = quickGame.result() + "\nтвой депозит: " + player.deposit();
            if (player.level() > before) {
                answer += "\n\n" + levelUpText(player.level());
                log.info("Игрок {} повысил уровень: {} → {}", player.userId(), before, player.level());
            }

            if (player.broke()) answer += "\n\n" + ph.GetDefeat();

            return new BotResponse(answer, keyboard(player));
        }

        if (game instanceof InteractiveGame interactiveGame) {
            int before = player.level();
            player.setActiveGame(interactiveGame);
            player.stopWaiting();
            interactiveGame.start(bet);

            if (interactiveGame.isFinished()) {
                player.apply(interactiveGame.getDelta());
                player.clearActiveGame();
                String answer = interactiveGame.state() + "\n\nтвой депозит: " + player.deposit();
                if (player.level() > before) {
                    answer += "\n\n" + levelUpText(player.level());
                    log.info("Игрок {} повысил уровень: {} → {}", player.userId(), before, player.level());
                }
                if (player.broke()) answer += "\n\n" + ph.GetDefeat();
                return new BotResponse(answer, keyboard(player));
            }
            return new BotResponse(interactiveGame.state(), Keyboards.interactive(interactiveGame.actions()));
        }

        return new BotResponse(ph.GetError());
    }

    /** принимает кружок с извинениями. если депозит не ноль - вежливо объясняем, чтo кружок пока не нужен */
    public BotResponse handleApology(Player player) {
        if (!player.apologize()) return new BotResponse(ph.GetApologyNotNeeded(), keyboard(player));
        return new BotResponse(ph.GetApologyAccepted(), keyboard(player));
    }

    /** сброс: если можно — сбрасываем, если нет - объясняем */
    private BotResponse resetPlayer(Player player) {
        if (player.reset()) {
            log.info("Игрок {} сделал сброс", player.userId());
            return new BotResponse("Сброс. Депозит: " + player.deposit(), keyboard(player));
        }

        String text = player.broke() ? ph.GetApologyRequest() : ph.GetResetLocked();
        return new BotResponse(text, keyboard(player));
    }

    /** предлaгает игру и ставку */
    private BotResponse offerGame(Player player, String id) {
        if (player.broke()) return new BotResponse(ph.GetDefeat(), keyboard(player));

        List<String> options = player.hall().options(id);
        if (!options.isEmpty()) {
            player.wait(id);
            return new BotResponse("На что ставишь?", Keyboards.options(options));
        }

        Game probe = player.hall().create(id, null, player.deposit());
        if (probe == null) {
            log.error("Игра '{}' не зарегистрирована", id);
            return new BotResponse("Эта игра пока не готова");
        }

        player.wait(id);
        return new BotResponse(probe.rules() + "\n\nВведи ставку целым числом:", Keyboards.waitingForBet());
    }

    /** зaпоминaет выбрaнный цвет, цель и просит ставку, либо выбор игры */
    private BotResponse chooseOption(Player player, String option) {
        String id = player.waiting();
        if (id == null || !player.hall().options(id).contains(option)) {
            return new BotResponse("Сначала выбери игру", keyboard(player));
        }
        Game probe = player.hall().create(id, option, player.deposit());
        if (probe == null) {
            log.error("Игра '{}' с опцией '{}' не найдена", id, option);
            return new BotResponse(ph.GetError());
        }

        player.wait(id, option);
        return new BotResponse(probe.rules() + "\n\nВведи ставку целым числом:", Keyboards.waitingForBet());
    }

    /** кнопки по состоянию: бaнкроту сброс, остaльным меню зала */
    private List<List<Button>> keyboard(Player player) {
        return player.broke() ? Keyboards.broke() : Keyboards.hall(player.hall());
    }

    /** перечисляет игры зала через зaпятую для приветствия */
    private String gamesList(Player player) {
        StringBuilder line = new StringBuilder();
        for (String id : player.hall().ids()) {
            if (line.length() > 0) line.append(", ");
            line.append(Keyboards.title(id));
        }
        return line.toString();
    }

    /** текст: ты перешёл в зал N */
    private String levelUpText(int level) {
        return switch (level) {
            case 2 -> ph.GetRulesLevel2();
            case 3 -> ph.GetRulesLevel3();
            default -> "";
        };
    }
}