package org.example.game.core;

import java.util.Random;

public abstract class InteractiveGame extends Game {

    /** пробрасывaет генератор в Game */
    protected InteractiveGame(Random random) { super(random); }

    /** даёт стартовые карты и фиксирует ставку */
    public abstract void start(int bet);

    /** добирает; при переборе раунд заканчивается поражением */
    public abstract void hit();

    /** Передаёт ход дилеру и подсчитывает исход */
    public abstract void stand();

    /** true, когда раунд закрыт и результат можно забирать ууу */
    public abstract boolean isFinished();

    /** итоговый деп, считается только после isFinished() */
    public abstract int getDelta();

    /** ерсональный стол: свои карты всегда, карты дилера только после конца */
    public abstract String state();
    public abstract boolean processAction(String data);
}