package org.example.game.core;

import java.util.List;

public interface InteractiveGame extends Game {
    /**
     * даёт стартовые карты и фиксирует ставку
     */
    void start(int bet);

    /**
     * список действий, доступных игроку сейчас
     */
    List<String> actions();

    /**
     * true, когда раунд закрыт и результат можно забирать
     */
    boolean isFinished();

    /**
     * итоговый деп, считается только после isFinished()
     */
    int getDelta();


    /**
     * персональный стол: свои карты всегда, карты дилера только после конца
     */
    String state();

    boolean processAction(String data);

    @Override
    default <R> R accept(GameVisitor<R> visitor) { return visitor.visitInteractive(this); }
}
