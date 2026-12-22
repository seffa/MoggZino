package org.example;

import org.example.game.common.Symbol;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PhrasesTest {


    @Test
    void allTextsAreFilled() {
        List<String> texts = List.of(
                Phrases.HELP, Phrases.GREETING, Phrases.LEVEL_UP_2, Phrases.LEVEL_UP_3,
                Phrases.BONES_RULES, Phrases.SLOTS_RULES, Phrases.ROULETTE_RULES, Phrases.RUSSIAN_ROULETTE_RULES);
        for (String text : texts) {
            assertNotNull(text);
            assertFalse(text.isBlank());
        }
    }

    @Test
    void greetingHasDepositPlaceholder() { assertTrue(Phrases.GREETING.contains("{deposit}")); }

    @Test
    void defeatMentionsZeroDeposit() { assertTrue(Phrases.DEFEAT.contains("ДЕПОЗИТ = 0")); }

    @Test
    void helpMentionsButtons() { assertTrue(Phrases.HELP.toLowerCase().contains("кнопк")); }

    @Test
    void slotsRulesListEverySymbol() {
        for (Symbol symbol : Symbol.values()) {
            assertTrue(Phrases.SLOTS_RULES.contains(symbol.label()), "в правилах нет символа " + symbol);
        }
    }
}