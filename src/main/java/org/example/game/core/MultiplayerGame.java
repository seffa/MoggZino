package org.example.game.core;

import java.util.List;
import java.util.Map;

public interface MultiplayerGame {

    /** идентификатор партии для передачи кнопок */
    String id();

    /** текст правил */
    String rules();

    /** текст действия для журнала стола, без «Ты/Соперник» */
    String eventText(String action);

    /** стартует партию: фиксирует порядок игроков и их ставки */
    void start(List<Long> playerIds, Map<Long, Integer> bets);

    /** действия челикса прямо сейчас */
    List<String> actionsFor(long playerId);

    /** Применяет действие, false если не его действо */
    boolean makeMove(long playerId, String action);

    /** Чей ход? */
    long getCurrentPlayerId();

    /** true, когда партия закрыта и можно считать выплаты */
    boolean isFinished();

    /** депы без рейка: рейк снимает комната */
    Map<Long, Integer> calculateResults();

    /** вид стола для конкретного игрока; чужие скрытые данные не показывает */
    String getStateFor(long playerId);
}