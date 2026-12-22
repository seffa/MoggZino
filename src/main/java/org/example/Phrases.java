package org.example;

import java.util.Map;

public class Phrases {

    // Все поля static final — инициализируются сразу при объявлении
    public static final String Help = "ПРАВИЛА ИГРЫ\n\n" +
            "Управление через кнопки под сообщениями.\n\n" +
            "КАК ИГРАТЬ:\n" +
            "1. Нажми кнопку с названием игры.\n" +
            "2. Если игра просит — выбери, на что ставишь.\n" +
            "3. Напиши в чат сумму ставки (только целое число).\n\n" +
            "КНОПКИ:\n" +
            "• Кнопки игр — выбрать игру\n" +
            "• Депозит — баланс и текущий зал\n" +
            "• Помощь — это сообщение\n" +
            "• Сброс — начать заново (депозит 100)\n" +
            "• Дуэли — игры против другого игрока\n\n" +
            "ЗАЛЫ:\n{halls}\n" +
            "Зал не понижается, даже если депозит упал ниже порога.\n" +
            "Депозит 0 — игра окончена, нужен сброс.\n\n" +
            "ДУЭЛИ:\n" +
            "• В главном меню нажми Дуэли.\n" +
            "• Создай дуэль: выбери игру и ставку — получишь ссылку для соперника.\n" +
            "• Или зайди в открытую дуэль из лобби.\n" +
            "• Ставки равные, минимум 10 фишек, на ход 120 секунд.\n" +
            "• Победитель забирает ставку соперника, казино берёт 5% от банка.\n" +
            "• Не успел походить или вышел — техническое поражение.\n" +
            "• Открытая дуэль ждёт соперника 24 часа, потом отменяется без списаний.\n";

    public static final String RulesLevel2 = "🎉 ВЫ ПЕРЕШЛИ В ЗАЛ 2\n\n" +
            "Порог входа: 2000 фишек\n" +
            "Доступные игры: {games}\n";

    public static final String RulesLevel3 = "🏆 ВЫ ПЕРЕШЛИ В ЗАЛ 3\n\n" +
            "Порог входа: 5000 фишек\n" +
            "Доступные игры: {games}\n" +
            "Это финальный зал.\n";

    public static final String Greeting = "ДОБРО ПОЖАЛОВАТЬ!\n\n" +
            "Твой депозит: {deposit}\n" +
            "Текущий зал: {level}\n" +
            "Доступные игры: {games}";

    public static final String Bones = "🎲 КОСТИ\n\n" +
            "Бросаешь два кубика.\n\n" +
            "Правила:\n" +
            "• Сумма 7 или 11 → выигрыш ×3\n" +
            "• Сумма 2 или 12 → проигрыш (ставка уходит в кассу)\n" +
            "• Остальное → возврат ставки\n\n" +
            "Пример:\n" +
            "🎲 3 + 4 = 7 → ставка ×3\n" +
            "🎲 1 + 1 = 2 → проигрыш\n" +
            "🎲 2 + 3 = 5 → возврат ставки\n";

    public static final String Slots = "СЛОТЫ\n" +
            "\n" +
            "Три барабана. Три символа.\n" +
            "Выигрыш — когда все три символа совпали.\n" +
            "Возврат ставки — когда совпали два символа.\n" +
            "Проигрыш — когда все три символа разные.\n" +
            "\n" +
            "Символы (от частого к редкому):\n" +
            "\uD83C\uDF52  →  ×2\n" +
            "\uD83C\uDF4B  →  ×3\n" +
            "BAR →  ×5\n" +
            "7 →  ×10\n" +
            "\n" +
            "Примеры:\n" +
            "\uD83C\uDF52 | \uD83C\uDF52 | \uD83C\uDF52  → выигрыш ×2\n" +
            "7 | 7 | 7  → выигрыш ×10\n" +
            "\uD83C\uDF52 | \uD83C\uDF52 | \uD83C\uDF4B  → возврат ставки\n" +
            "BAR | 7 | \uD83C\uDF52  → проигрыш";

    public static final String Roulette = "\uD83C\uDFB0 РУЛЕТКА\n" +
            "\n" +
            "Колесо выдаёт число от 0 до 36.\n" +
            "\n" +
            "Правила:\n" +
            "• Ставка Красное или Чёрное → выигрыш ×2 (возврат ставки + выигрыш 1:1)\n" +
            "• Ставка Зеро → выигрыш ×36 (возврат ставки + выигрыш 35:1)\n" +
            "• Если выпало Зеро, ставки на красное и чёрное проигрывают\n" +
            "• За раунд можно сделать только одну ставку\n" +
            "\n" +
            "Пример:\n" +
            "\uD83D\uDD34 Красное, выпало 17 → ставка ×2\n" +
            "⚫ Чёрное, выпало 0 → проигрыш\n" +
            "\uD83D\uDFE2 Зеро, выпало 0 → ставка ×36\n" +
            "\n";

    public static final String RussianRoulette = "🔫 РУССКАЯ РУЛЕТКА\n" +
            "\n" +
            "Барабан на 6 гнезд. Внутри случайно заряжено от 1 до 5 патронов.\n" +
            "\n" +
            "Правила:\n" +
            "• Ты делаешь один выстрел.\n" +
            "• Если патрон не выпал — выживаешь и получаешь выигрыш ×1.5.\n" +
            "• Если патрон выпал — проигрываешь ставку.\n" +
            "\n" +
            "Чем больше патронов в барабане, тем выше риск!\n";

    public static final String Blackjack = "🃏 БЛЭКДЖЕК\n\n" +
            "Цель игры — набрать очки, максимально близкие к 21, но не больше.\n\n" +
            "Правила:\n" +
            "• Карты 2-10 считаются по номиналу.\n" +
            "• Валет, Дама, Король — по 10 очков.\n" +
            "• Туз — 11 очков (или 1, если иначе будет перебор).\n" +
            "• Если у тебя сразу 21 (Блэкджек) — выплата 3:2.\n" +
            "• При ничьей ставка возвращается.\n\n" +
            "Ты получаешь карты, дилер добирает до 17 очков. Побеждает тот, у кого больше очков.";

    public static final String Upgrader = "⬆️ АПГРЕЙДЕР\n\n" +
            "Выбери множитель цели (x2, x5, x10).\n" +
            "Затем введи сумму ставки.\n\n" +
            "Если повезет — твой депозит мгновенно вырастет до цели.\n" +
            "Если нет — ставка сгорит.";

    public static final String Error = "ошибка! некорректный ввод";

    public static final String Defeat = "ДЕПОЗИТ = 0\n\n" +
            "Ты проиграл.\n\n" +
            "Чтобы начать заново:\n" +
            "1. Пришли кружок с извинениями за проигрыш.\n" +
            "2. Нажми кнопку Сброс.\n\n";

    public static final String ApologyRequest = "Сброс пока закрыт.\n\n" +
            "Пришли кружок с извинениями за проигрыш, потом нажми Сброс";

    public static final String ApologyAccepted = "Извинения приняты ✅\n\n" +
            "Теперь нажми Сброс: депозит вернётся к 100, зал — к первому.";

    public static final String ApologyNotNeeded = "Кружок нужен только после проигрыша.\n" +
            "Сейчас у тебя есть фишки — играй.";

    public static final String ResetLocked = "Сброс доступен только при нулевом депозите.\n" +
            "Пока есть фишки — играй.";

    // Мапа инициализируется ПОСЛЕ всех полей, когда RulesLevel2 и RulesLevel3 уже заполнены
    private static final Map<Integer, String> LEVEL_UP_MESSAGES = Map.of(
            2, RulesLevel2,
            3, RulesLevel3
    );

    /** справкa по кнопкaм и залам */
    public static String GetHelp() { return Help; }

    /** приветствие с плейсхолдерaми: депозит, зал, игры. подставляем в сервисе */
    public static String GetGreeting() { return Greeting; }

    /** текст перехода во второй зал */
    public static String GetRulesLevel2() { return RulesLevel2; }

    /** текст перехода в третий зал */
    public static String GetRulesLevel3() { return RulesLevel3; }

    /** правила костей */
    public static String GetRulesBones() { return Bones; }

    /** правила слотов */
    public static String GetSlots() { return Slots; }

    /** правила рулетки */
    public static String GetRoulette() { return Roulette; }

    /** правила русской рулетки */
    public static String GetRussianRoulette() { return RussianRoulette; }

    /** правила блэкджека */
    public static String GetBlackjack() { return Blackjack; }

    /** правила апгрейдера */
    public static String GetUpgrader() { return Upgrader; }

    /** общий текст на кривой ввод */
    public static String GetError() { return Error; }

    /** текст проигрыша: депозит ноль, нужен кружок и сброс */
    public static String GetDefeat() { return Defeat; }

    /** просьбa прислать кружок, покa сброс закрыт */
    public static String GetApologyRequest() { return ApologyRequest; }

    /** извинения приняты, жми сброс */
    public static String GetApologyAccepted() { return ApologyAccepted; }

    /** кружок нужен только после проигрыша, сейчас играй */
    public static String GetApologyNotNeeded() { return ApologyNotNeeded; }

    /** сброс только при нуле, пока есть фишки играй */
    public static String GetResetLocked() { return ResetLocked; }

    /** Возвращает сообщение о переходе на уровень, или пустую строку */
    public static String getLevelUpMessage(int level) {
        return LEVEL_UP_MESSAGES.getOrDefault(level, "");
    }
}