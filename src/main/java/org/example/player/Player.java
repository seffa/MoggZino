package org.example.player;

import org.example.game.core.InteractiveGame;
import org.example.game.core.GameFactory;
import org.example.hall.Level;
import org.example.hall.Levels;
import java.util.function.IntFunction;

public class Player {
    public static final int START_DEPOSIT = 100;

    private final long userId;
    private final GameFactory factory;
    private int deposit = START_DEPOSIT;
    private Level hall;
    private String waiting;
    private String option;
    private boolean apology;
    private InteractiveGame activeGame;


    /** создаёт игрока со стартовым депозитом и первым залом */
    public Player(long userId, GameFactory factory) {
        this.userId = userId;
        this.factory = factory;
        hall = Levels.create(1, factory);
    }

    /** telegram-id игрока то же самое ключ в хранилище и адресат ответов */
    public long userId() { return userId; }

    /** текущий балик */
    public int deposit() { return deposit; }

    /** номер зала, отдельного поля нет */
    public int level() { return hall.number(); }

    /** текущий зал со списком игр и порогом */
    public Level hall() { return hall; }

    /** Игра, по которой ждём ставку текстом */
    public String waiting() { return waiting; }

    /** параметр ставки (цвет, цель), кнопки */
    public String option() { return option; }

    /** прислал ли игрок кружок с извинениями после проигрыша */
    public boolean apologySent() { return apology; }

    /** true при нулевом депозите: игры недоступны, нужен сброс */
    public boolean broke() { return deposit == 0; }

    /** можно ли ставить: не банкрот, ставка положительная и не больше депозита */
    public boolean canBet(int bet) { return !broke() && bet > 0 && bet <= deposit; }

    /** сброс разрешён только при нуле и после кружка с извинениями */
    public boolean canReset() { return broke() && apology; }

    /** активная пошаговая игра пока она есть, другие блокируются. */
    public InteractiveGame getActiveGame() { return activeGame; }

    /** запоминает начатую партию */
    public void setActiveGame(InteractiveGame game) { this.activeGame = game; }

    /** убирает партию после её конца */
    public void clearActiveGame() { this.activeGame = null; }

    /** ждём ставку по игре без параметра */
    public void wait(String gameId) { wait(gameId, null); }

    /** ждём ставку по игре с выбранным параметром */
    public void wait(String gameId, String gameOption) {
        waiting = gameId;
        option = gameOption;
    }

    /** сбрасывает ожидание ставки и параметр */
    public void stopWaiting() {
        waiting = null;
        option = null;
    }

    /** применяет дельту к депозиту, закрывает ожидание и повышает зал полсе порога */
    public void apply(int delta) {
        deposit = Math.max(0, deposit + delta);
        stopWaiting();
        if (broke()) apology = false;
        promote();
    }


    /** берет извинения только при нулевом депозите */
    public boolean apologize() {
        if (!broke()) return false;
        apology = true;
        return true;
    }

    /** сбрасывает игрока к стартовому депозиту и первому залу*/
    public boolean reset() {
        if (!canReset()) return false;
        deposit = START_DEPOSIT;
        hall = Levels.create(1, factory);
        stopWaiting();
        apology = false;
        activeGame = null;
        return true;
    }

    /** повышает зал, пока депозит дотягивает до порога следующего */
    private void promote() {
        Level next = Levels.create(hall.number() + 1, factory);
        while (next != null && deposit >= next.threshold()) {
            hall = next;
            next = Levels.create(hall.number() + 1, factory);
        }
    }

    public synchronized int processGame(int bet, IntFunction<Integer> gameLogic) {
        if (!canBet(bet)) {
            return 0; // ставка не прошла
        }
        int delta = gameLogic.apply(bet);
        deposit = Math.max(0, deposit + delta);
        stopWaiting();
        if (broke()) apology = false;
        promote();
        return delta;
    }
}