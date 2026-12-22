package org.example;

import org.example.game.common.Symbol;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PhrasesTest {


    @Test
    void allTextsAreFilled() {
        List<String> texts = List.of(
                Phrases.GetHelp(), Phrases.GetGreeting(), Phrases.GetRulesLevel2(), Phrases.GetRulesLevel3(),
                Phrases.GetRulesBones(), Phrases.GetSlots(), Phrases.GetRoulette(), Phrases.GetRussianRoulette(),
                Phrases.GetBlackjack(), Phrases.GetUpgrader(), Phrases.GetError(), Phrases.GetDefeat(), Phrases.GetWin());
        for (String text : texts) {
            assertNotNull(text);
            assertFalse(text.isBlank());
        }
    }

    @Test
    void greetingHasDepositPlaceholder() { assertTrue(Phrases.GetGreeting().contains("{deposit}")); }

    @Test
    void winHasDepositPlaceholder() { assertTrue(Phrases.GetWin().contains("{deposit}")); }

    @Test
    void defeatMentionsZeroDeposit() { assertTrue(Phrases.GetDefeat().contains("ДЕПОЗИТ = 0")); }

    @Test
    void helpMentionsButtons() { assertTrue(Phrases.GetHelp().toLowerCase().contains("кнопк")); }

    @Test
    void slotsRulesListEverySymbol() {
        for (Symbol symbol : Symbol.values()) {
            assertTrue(Phrases.GetSlots().contains(symbol.label()), "в правилах нет символа " + symbol);
        }
    }
}