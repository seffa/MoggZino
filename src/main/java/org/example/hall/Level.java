package org.example.hall;

import org.example.game.core.Game;
import org.example.game.core.GameFactory;
import java.util.List;

public abstract class Level {
    protected final GameFactory factory; // <-- Фабрика вместо Random

    /** держит фабрику игр. залы больше не создают игры сами - только говорят, какие у них есть */
    protected Level(GameFactory factory) {
        this.factory = factory;
    }

    /** зал 1, 2, 3 */
    public abstract int number();

    /** порог входа в зал в фишках; при достижении игрок переходит сюда автоматом */
    public abstract int threshold();

    /** игры зала в порядке показа кнопок */
    public abstract List<String> ids();

    /** варианты ставки для игры (тип цвет рулетки или апргейдер) */
    public List<String> options(String id) {
        return factory.options(id);
    }

    /** сущесвует ли гейм*/
    public boolean has(String id) {
        return ids().contains(id);
    }

    /** создаёт игру зала с параметром ставки и текущим баликом */
    public Game create(String id, String option, int balance) {
        if (!ids().contains(id)) return null; // Уровень не знает эту игру
        return factory.create(id, option, balance);
    }
}