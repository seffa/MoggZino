package org.example.dialog;

import org.example.hall.Level;
import org.example.room.Room;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Keyboards {

    private static final Map<String, String> TITLES = Map.of(
            "bones", "🎲 Кости",
            "slots", "🎰 Слоты",
            "roulette", "🎡 Рулетка",
            "russian_roulette", "🔫 Русская рулетка",
            "blackjack", "🃏 Блэкджек",
            "upgrader", "⬆️ Апгрейдер");

    public static String title(String id) { return TITLES.getOrDefault(id, id); }

    public static List<List<Button>> hall(Level hall) {
        List<Button> games = new ArrayList<>();
        for (String id : hall.ids()) {
            games.add(new Button(title(id), "menu_" + id));
        }
        List<List<Button>> rows = new ArrayList<>();
        rows.add(games);
        rows.add(List.of(new Button("Депозит", "menu_status"), new Button("Помощь", "menu_help")));
        rows.add(List.of(new Button("Сброс", "menu_reset"), new Button("⚔️ Дуэли", "menu_duel")));
        return rows;
    }

    public static List<List<Button>> broke() {
        return List.of(
                List.of(new Button("Сброс", "menu_reset")),
                List.of(new Button("Помощь", "menu_help")));
    }

    public static List<List<Button>> options(List<String> options) {
        List<Button> row = new ArrayList<>();
        for (String option : options) {
            row.add(new Button(option, "opt_" + option));
        }
        return List.of(row);
    }

    public static List<List<Button>> blackjack() {
        return List.of(List.of(new Button("Взять карту", "bj_hit"), new Button("Хватит", "bj_stand")));
    }
    public static List<List<Button>> waitingForBet() {
        return List.of(
                List.of(new Button("❌ Отмена", "cancel_bet"))
        );
    }

    private static final List<String> DUEL_IDS = List.of("mp_roulette", "mp_russian_roulette", "mp_blackjack");

    private static final Map<String, String> DUEL_TITLES = Map.of(
            "mp_roulette", "🎡 Рулетка",
            "mp_russian_roulette", "🔫 Револьвер",
            "mp_blackjack", "🃏 Блэкджек");

    private static final Map<String, String> ACTION_TITLES = Map.of(
            "pull", "Тянуть",
            "hit", "Ещё карту",
            "stand", "Хватит",
            "fold", "Сдаться",
            "color:красное", "🔴 Красное",
            "color:черное", "⚫ Чёрное",
            "color:зеро", "🟢 Зеро");

    public static String duelTitle(String id) { return DUEL_TITLES.getOrDefault(id, id); }

    public static List<List<Button>> startMenu() {
        return List.of(List.of(new Button("🎰 Соло", "menu_solo"), new Button("⚔️ Дуэли", "menu_duel")));
    }

    public static List<List<Button>> duelMenu() {
        return List.of(
                List.of(new Button("Создать дуэль", "duel_new"), new Button("Открытые дуэли", "duel_lobby")),
                List.of(new Button("Назад", "duel_back")));
    }

    public static List<List<Button>> duelGames() {
        List<Button> row = new ArrayList<>();
        for (String id : DUEL_IDS) row.add(new Button(DUEL_TITLES.get(id), "duel_pick_" + id));
        return List.of(row, List.of(new Button("Назад", "duel_back")));
    }

    public static List<List<Button>> duelWaiting() {
        return List.of(List.of(new Button("Отменить дуэль", "duel_leave")));
    }

    public static String actionEvent(String action) {
        if (action == null || action.isEmpty()) return "";
        if (action.startsWith("color:")) return "выбрал " + action.substring(6);
        return switch (action) {
            case "pull" -> "тянул курок — щелчок, выжил";
            case "hit" -> "взял карту";
            case "stand" -> "остановился";
            default -> "сделал ход";
        };
    }

    public static List<List<Button>> duel(List<String> actions) {
        List<List<Button>> rows = new ArrayList<>();
        List<Button> row = new ArrayList<>();
        for (String action : actions) {
            row.add(new Button(ACTION_TITLES.getOrDefault(action, action), "duel_act_" + action));
        }
        if (!row.isEmpty()) rows.add(row);
        rows.add(List.of(new Button("Выйти из дуэли", "duel_leave")));
        return rows;
    }

    public static List<List<Button>> lobby(List<Room> open) {
        List<List<Button>> rows = new ArrayList<>();
        int limit = Math.min(open.size(), 8);
        for (int i = 0; i < limit; i++) {
            Room room = open.get(i);
            rows.add(List.of(new Button(duelTitle(room.gameId()) + " • " + room.ante(), "duel_join_" + room.id())));
        }
        rows.add(List.of(new Button("Назад", "duel_back")));
        return rows;
    }
}