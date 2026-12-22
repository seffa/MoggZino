package org.example.dialog;

import org.example.player.Player;
import org.example.player.Players;
import org.example.room.Room;
import org.example.room.Rooms;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class DuelServiceTest {

    private final AtomicLong clock = new AtomicLong();
    private final Players players = new Players();
    private final Rooms rooms = new Rooms(clock::get, new Random(1));
    private final DuelService duels = new DuelService(players, rooms, "moggzino_bot",
            (id, random) -> new StubDuel(Map.of(1L, 100, 2L, -100)), new Random(1));

    private Player host() { return players.get(1L); }
    private Player guest() { return players.get(2L); }

    private Room created() {
        duels.handleCallback(host(), "duel_pick_mp_roulette");
        duels.handleAnte(host(), "100");
        return rooms.of(1L);
    }

    private Room playing() {
        Room room = created();
        duels.handleText(guest(), "/start duel_" + room.id());
        return room;
    }

    private String button(BotReply reply, int row, int index) {
        return reply.keyboard().get(row).get(index).data();
    }

    @Test
    void startMenuOffersBothModes() {
        BotReply reply = duels.startMenu(host()).get(0);
        assertEquals("menu_solo", button(reply, 0, 0));
        assertEquals("menu_duel", button(reply, 0, 1));
    }

    @Test
    void soloMenuShowsHallGames() {
        assertEquals("menu_bones", button(duels.soloMenu(host()).get(0), 0, 0));
    }

    @Test
    void pickRemembersGameAndAsksAnte() {
        duels.handleCallback(host(), "duel_pick_mp_roulette");
        assertTrue(duels.pending(1L));
    }

    @Test
    void createMakesOpenRoomWithInvite() {
        Room room = created();
        assertEquals(Room.Phase.OPEN, room.phase());
        assertTrue(duels.busy(1L));
        assertFalse(duels.pending(1L));
    }

    @Test
    void tinyAnteRejectedAndGameKept() {
        duels.handleCallback(host(), "duel_pick_mp_roulette");
        assertTrue(duels.handleAnte(host(), "5").get(0).text().contains("от 10"));
        assertFalse(duels.busy(1L));
        assertTrue(duels.pending(1L));
    }

    @Test
    void anteAboveDepositRejected() {
        duels.handleCallback(host(), "duel_pick_mp_roulette");
        duels.handleAnte(host(), "500");
        assertFalse(duels.busy(1L));
    }

    @Test
    void nonNumericAnteKeepsGame() {
        duels.handleCallback(host(), "duel_pick_mp_roulette");
        duels.handleAnte(host(), "сто");
        assertTrue(duels.pending(1L));
        assertFalse(duels.busy(1L));
    }

    @Test
    void hostCannotJoinOwnRoom() {
        Room room = created();
        assertTrue(duels.handleText(host(), "/start duel_" + room.id()).get(0).text().contains("уже в этой дуэли"));
    }

    @Test
    void joinStartsGameAndNotifiesBoth() {
        Room room = created();
        List<BotReply> replies = duels.handleText(guest(), "/start duel_" + room.id());
        assertEquals(2, replies.size());
        assertEquals(Room.Phase.PLAYING, room.phase());
        assertTrue(duels.busy(2L));
    }

    @Test
    void brokePlayerCannotJoin() {
        Room room = created();
        guest().apply(-100);
        duels.handleText(guest(), "/start duel_" + room.id());
        assertFalse(duels.busy(2L));
    }

    @Test
    void poorPlayerCannotJoin() {
        Room room = created();
        guest().apply(-50);
        assertTrue(duels.handleText(guest(), "/start duel_" + room.id()).get(0).text().contains("Нужно 100"));
    }

    @Test
    void finishAppliesRakeOnceAndClosesRoom() {
        playing();
        duels.handleCallback(host(), "duel_act_go");
        assertEquals(190, host().deposit());
        assertEquals(0, guest().deposit());
        assertNull(rooms.of(1L));
        assertNull(rooms.of(2L));

        duels.handleCallback(host(), "duel_act_go");
        assertEquals(190, host().deposit());
    }

    @Test
    void leaveOpenRoomKeepsMoney() {
        created();
        duels.handleCallback(host(), "duel_leave");
        assertEquals(100, host().deposit());
        assertFalse(duels.busy(1L));
    }

    @Test
    void leavePlayingRoomIsForfeit() {
        playing();
        duels.handleCallback(guest(), "duel_leave");
        assertEquals(190, host().deposit());
        assertEquals(0, guest().deposit());
        assertFalse(duels.busy(2L));
    }

    @Test
    void sweepAfterTurnTimeoutPunishesLazy() {
        playing();
        clock.set(Room.TURN_TTL);
        assertEquals(2, duels.sweep().size());
        assertEquals(0, host().deposit());
        assertEquals(0, guest().deposit());
    }

    @Test
    void sweepAfterOpenTimeoutKeepsMoney() {
        created();
        clock.set(Room.OPEN_TTL);
        duels.sweep();
        assertEquals(100, host().deposit());
        assertFalse(duels.busy(1L));
    }

    @Test
    void sweepIsIdempotent() {
        playing();
        clock.set(Room.TURN_TTL);
        duels.sweep();
        int after = host().deposit();
        duels.sweep();
        assertEquals(after, host().deposit());
    }

    @Test
    void lobbyListsOpenRoom() {
        Room room = created();
        BotReply reply = duels.handleCallback(guest(), "duel_lobby").get(0);
        assertEquals("duel_join_" + room.id(), button(reply, 0, 0));
    }

    @Test
    void busyPlayerGetsTableInsteadOfSolo() {
        playing();
        assertTrue(duels.blocked(host()).get(0).text().contains("стол игрока"));
    }

    @Test
    void unavailableGameReleasesRoom() {
        DuelService broken = new DuelService(players, rooms, "bot", (id, random) -> null, new Random(1));
        Room room = created();
        assertTrue(broken.handleText(guest(), "/start duel_" + room.id()).get(0).text().contains("недоступна"));
        assertFalse(duels.busy(1L));
        assertFalse(duels.busy(2L));
    }

    @Test
    void unknownCallbackDoesNotBreakRoom() {
        playing();
        duels.handleCallback(host(), "duel_чушь");
        assertTrue(duels.busy(1L));
    }

    @Test
    void pickShowsDuelRulesWithConfiguredRake() {
        for (String gameId : List.of(
                "mp_roulette",
                "mp_russian_roulette",
                "mp_blackjack"
        )) {
            String text = duels.handleCallback(host(), "duel_pick_" + gameId).get(0).text();

            assertTrue(text.contains(Room.RAKE_PERCENT + "%"), gameId);
            assertFalse(text.contains("{rakePercent}"), gameId);
        }
    }
}