package org.example.game.multi;

import org.example.Phrases;
import org.example.game.core.MultiplayerGame;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MultiplayerRussianRoulette implements MultiplayerGame {

    private static final int CHAMBERS = 6;

    private final Random random;
    private final Integer fixedBullet;

    private long player1Id, player2Id;
    private int bet1, bet2;
    private int bullet;
    private int chamber;
    private boolean firstTurn;
    private boolean finished;
    private long loserId;

    public MultiplayerRussianRoulette() { this(new Random()); }

    public MultiplayerRussianRoulette(Random random) { this(random, null); }

    public MultiplayerRussianRoulette(Random random, Integer bullet) {
        this.random = random;
        this.fixedBullet = bullet;
    }

    @Override public String id() { return "mp_russian_roulette"; }

    @Override public String rules() { return new Phrases().GetRussianRoulette(); }

    @Override
    public void start(List<Long> playerIds, Map<Long, Integer> bets) {
        if (playerIds.size() != 2) throw new IllegalArgumentException("нужно ровно два игрока");
        player1Id = playerIds.get(0);
        player2Id = playerIds.get(1);
        bet1 = bets.get(player1Id);
        bet2 = bets.get(player2Id);

        bullet = fixedBullet != null ? fixedBullet : random.nextInt(CHAMBERS) + 1;
        chamber = 1;
        firstTurn = true;
        finished = false;
    }

    @Override
    public List<String> actionsFor(long playerId) {
        if (finished || playerId != getCurrentPlayerId()) return List.of();
        return List.of("pull", "fold");
    }

    @Override
    public boolean makeMove(long playerId, String action) {
        if (finished || playerId != getCurrentPlayerId()) return false;

        if (action.equals("fold")) {
            loserId = playerId;
            finished = true;
            return true;
        }
        if (!action.equals("pull")) return false;

        if (chamber == bullet) {
            loserId = playerId;
            finished = true;
        } else {
            chamber++;
            firstTurn = !firstTurn;
        }
        return true;
    }

    @Override
    public long getCurrentPlayerId() {
        if (finished) return -1;
        return firstTurn ? player1Id : player2Id;
    }

    @Override public boolean isFinished() { return finished; }

    @Override
    public Map<Long, Integer> calculateResults() {
        if (!finished) throw new IllegalStateException("партия не закончена");
        long winnerId = loserId == player1Id ? player2Id : player1Id;
        int loserBet = loserId == player1Id ? bet1 : bet2;

        Map<Long, Integer> results = new HashMap<>();
        results.put(loserId, -loserBet);
        results.put(winnerId, loserBet);
        return results;
    }

    @Override
    public String getStateFor(long playerId) {
        if (playerId != player1Id && playerId != player2Id) return "Ты не в этой партии.";

        if (finished) {
            int loserBet = loserId == player1Id ? bet1 : bet2;
            return playerId == loserId
                    ? "💥 Ты подстрелился. Соперник забрал " + loserBet + " фишек."
                    : "💥 Соперник подстрелился! Ты забрал " + loserBet + " фишек.";
        }

        String head = "Камора " + chamber + " из " + CHAMBERS + ". Барабан крутили один раз, патрон один.";
        if (chamber > 1) head += "\nПредыдущие " + (chamber - 1) + " — щелчок.";

        return playerId == getCurrentPlayerId()
                ? head + "\n\nРевольвер у твоей головы. Стрелять или сдаться?"
                : head + "\n\nСоперник приставляет револьвер к своей голове.";
    }
}