package org.example.game.core;

import java.util.List;
import java.util.Map;

public interface MultiplayerGame {

    /** текст действия для журнала стола, без «Ты/Соперник» */
    String eventText(String action);

    /** стартует партию: фиксирует порядок игроков и их ставки */
    void start(List<Long> playerIds, Map<Long, Integer> bets);

    /** действия игрока прямо сейчас */
    List<GameAction> actionsFor(long playerId);

    /** Применяет действие, false если не его действие */
    boolean makeMove(long playerId, String action);

    /** Чей ход? */
    long getCurrentPlayerId();

    /** true, когда партия закрыта и можно считать выплаты */
    boolean isFinished();

    /** депозиты без рейка: рейк снимает комната */
    Map<Long, Integer> calculateResults();

    /** вид стола для конкретного игрока; чужие скрытые данные не показывает */
    String getStateFor(long playerId);
}