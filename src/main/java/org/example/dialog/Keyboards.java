package org.example.dialog;

import org.example.hall.Level;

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
        rows.add(List.of(new Button("Сброс", "menu_reset")));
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
}