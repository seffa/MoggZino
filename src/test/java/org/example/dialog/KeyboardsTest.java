package org.example.dialog;

import org.example.game.multi.MultiplayerBlackjack;
import org.example.game.multi.MultiplayerRoulette;
import org.example.game.multi.MultiplayerRussianRoulette;
import org.example.game.single.Blackjack;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KeyboardsTest {

    private Map<Long, Integer> bets() {
        return Map.of(1L, 100, 2L, 100);
    }

    @Test
    void blackjackButtonsHaveCorrectTitles() {
        Blackjack game = new Blackjack(new Random(1));

        List<Button> buttons = Keyboards.interactive(game.actions()).get(0);

        assertEquals(List.of(
                new Button("Взять карту", "bj_hit"),
                new Button("Хватит", "bj_stand")
        ), buttons);
    }

    @Test
    void multiplayerBlackjackButtonsHaveCorrectTitles() {
        MultiplayerBlackjack game = new MultiplayerBlackjack(new Random(1));
        game.start(List.of(1L, 2L), bets());

        List<Button> buttons = Keyboards.duel(game.actionsFor(1L)).get(0);

        assertEquals(List.of(
                new Button("Взять карту", "duel_act_hit"),
                new Button("Хватит", "duel_act_stand")
        ), buttons);
    }

    @Test
    void russianRouletteButtonsHaveCorrectTitles() {
        MultiplayerRussianRoulette game =
                new MultiplayerRussianRoulette(new Random(1), 6);
        game.start(List.of(1L, 2L), bets());

        List<Button> buttons = Keyboards.duel(game.actionsFor(1L)).get(0);

        assertEquals(List.of(
                new Button("Стрелять", "duel_act_pull"),
                new Button("Сдаться", "duel_act_fold")
        ), buttons);
    }

    @Test
    void rouletteButtonsHaveCorrectTitles() {
        MultiplayerRoulette game = new MultiplayerRoulette(new Random(1));
        game.start(List.of(1L, 2L), bets());

        List<Button> buttons = Keyboards.duel(game.actionsFor(1L)).get(0);

        assertEquals(List.of(
                new Button("🔴 Красное", "duel_act_color:красное"),
                new Button("⚫ Чёрное", "duel_act_color:черное"),
                new Button("🟢 Зеро", "duel_act_color:зеро")
        ), buttons);
    }
}