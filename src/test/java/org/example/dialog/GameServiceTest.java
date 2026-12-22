package org.example.dialog;

import org.example.Phrases;
import org.example.game.core.GameFactory;
import org.example.game.single.Blackjack;
import org.example.player.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {

    private final org.example.dialog.GameService service = new GameService();

    private Player player() { return new Player(1L, new GameFactory(new Random(7))); }

    private Blackjack rigged() {
        Blackjack game = new Blackjack(new Random(1), new ArrayList<>(), new ArrayList<>(),
                List.of(10, 10, 8, 7, 2, 9));
        game.start(10);
        return game;
    }

    @Test
    void hallKeyboardContainsGameButtons() {
        BotResponse response = service.handleCallback(player(), "menu_status");
        assertEquals("menu_bones", response.keyboard().get(0).get(0).data());
        assertEquals("menu_slots", response.keyboard().get(0).get(1).data());
    }

    @Test
    void brokeKeyboardHasOnlyResetAndHelp() {
        Player player = player();
        player.apply(-100);
        BotResponse response = service.handleCallback(player, "menu_status");
        assertEquals("menu_reset", response.keyboard().get(0).get(0).data());
        assertEquals("menu_help", response.keyboard().get(1).get(0).data());
    }

    @Test
    void apologyAcceptedOnlyWhenBroke() {
        Player player = player();
        assertEquals(Phrases.APOLOGY_NOT_NEEDED, service.handleApology(player).text());
        player.apply(-100);
        assertEquals(Phrases.APOLOGY_ACCEPTED, service.handleApology(player).text());
        assertTrue(player.canReset());
    }

    @Test
    void startIsNotHandledByGameService() {
        // /start теперь обрабатывает DuelService, GameService должен игнорировать
        BotResponse response = service.handleText(player(), "/start");
        assertEquals("Пользуйся кнопками", response.text());
    }

    @Test
    void textWithoutChoiceAsksToUseButtons() {
        assertEquals("Пользуйся кнопками", service.handleText(player(), "привет").text());
    }

    @Test
    void gameButtonAsksForBet() {
        Player player = player();
        BotResponse response = service.handleCallback(player, "menu_bones");
        assertTrue(response.text().contains("Введи ставку"));
        assertEquals("bones", player.waiting());
    }

    @Test
    void betPlaysGameAndChangesDeposit() {
        Player player = player();
        service.handleCallback(player, "menu_bones");
        BotResponse response = service.handleText(player, "10");
        assertTrue(response.text().contains("твой депозит"));
        assertNull(player.waiting());
        assertTrue(player.deposit() >= 90 && player.deposit() <= 130);
    }

    @Test
    void nonNumericBetKeepsWaiting() {
        Player player = player();
        service.handleCallback(player, "menu_slots");
        assertEquals(Phrases.ERROR, service.handleText(player, "десять").text());
        assertEquals("slots", player.waiting());
    }

    @Test
    void betAboveDepositRejected() {
        Player player = player();
        service.handleCallback(player, "menu_bones");
        assertEquals(Phrases.ERROR, service.handleText(player, "101").text());
        assertEquals(100, player.deposit());
    }

    @Test
    void statusShowsDepositAndHall() {
        BotResponse response = service.handleCallback(player(), "menu_status");
        assertTrue(response.text().contains("100"));
        assertTrue(response.text().contains("зал"));
    }

    @Test
    void helpListsHallsFromMetadata() {
        String text = service.handleCallback(player(), "menu_help").text();
        assertTrue(text.contains("Зал 3 — вход от 5000 фишек. Игры: ⬆️ Апгрейдер, 🃏 Блэкджек."));
        assertFalse(text.contains("{halls}"));
    }

    @Test
    void helpMentionsDuels() {
        String text = service.handleCallback(player(), "menu_help").text();
        assertTrue(text.contains("ПРАВИЛА ИГРЫ"));
        assertTrue(text.contains("ДУЭЛИ"));
        assertTrue(text.contains("минимум 10"));
    }

    @Test
    void resetLockedWhileHasChips() {
        Player player = player();
        assertEquals(Phrases.RESET_LOCKED, service.handleCallback(player, "menu_reset").text());
        assertEquals(100, player.deposit());
    }

    @Test
    void resetRequiresApology() {
        Player player = player();
        player.apply(-100);
        assertEquals(Phrases.APOLOGY_REQUEST, service.handleCallback(player, "menu_reset").text());
        assertEquals(0, player.deposit());
    }

    @Test
    void resetWorksAfterApology() {
        Player player = player();
        player.apply(-100);
        player.apologize();
        assertTrue(service.handleCallback(player, "menu_reset").text().contains("100"));
        assertEquals(100, player.deposit());
        assertEquals(1, player.level());
    }

    @Test
    void brokePlayerCannotStartGame() {
        Player player = player();
        player.apply(-100);
        assertEquals(Phrases.DEFEAT, service.handleCallback(player, "menu_bones").text());
        assertNull(player.waiting());
    }

    @Test
    void hallTwoAsksForColor() {
        Player player = player();
        player.apply(1900);
        assertEquals("На что ставишь?", service.handleCallback(player, "menu_roulette").text());
    }

    @Test
    void colorChoiceThenBet() {
        Player player = player();
        player.apply(1900);
        service.handleCallback(player, "menu_roulette");
        assertTrue(service.handleCallback(player, "opt_красное").text().contains("Введи ставку"));
        assertEquals("красное", player.option());
        assertTrue(service.handleText(player, "100").text().contains("твой депозит"));
    }

    @Test
    void blackjackStandFinishesAndPays() {
        Player player = player();
        player.setActiveGame(rigged());
        assertTrue(service.handleCallback(player, "bj_stand").text().contains("твой депозит"));
        assertEquals(110, player.deposit());
        assertNull(player.getActiveGame());
    }

    @Test
    void blackjackHitKeepsGameOpen() {
        Player player = player();
        player.setActiveGame(rigged());
        service.handleCallback(player, "bj_hit");
        assertNotNull(player.getActiveGame());
        assertEquals(100, player.deposit());
    }

    @Test
    void activeGameBlocksOtherButtons() {
        Player player = player();
        player.setActiveGame(rigged());
        assertTrue(service.handleCallback(player, "menu_bones").text().contains("Неверное действие"));
    }

    @Test
    void blackjackActionAfterFinishSaysGameOver() {
        Player player = player();
        Blackjack game = rigged();
        game.stand();
        player.setActiveGame(game);
        assertTrue(service.handleCallback(player, "bj_hit").text().contains("окончена"));
    }

    @Test
    void upgraderWithoutTargetAsksForTargetAgain() {
        Player player = player();
        player.apply(4900);

        service.handleCallback(player, "menu_upgrader");

        BotResponse response = service.handleText(player, "10");

        assertEquals("На что ставишь?", response.text());
        assertEquals("upgrader", player.waiting());
        assertNull(player.option());

        assertEquals(
                List.of("opt_Цель x2", "opt_Цель x5", "opt_Цель x10"),
                response.keyboard().get(0).stream().map(Button::data).toList()
        );

        assertEquals(5000, player.deposit());
        assertNull(player.getActiveGame());
    }
}