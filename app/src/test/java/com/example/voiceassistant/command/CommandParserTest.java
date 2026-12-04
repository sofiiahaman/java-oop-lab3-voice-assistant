package com.example.voiceassistant.command;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class CommandParserTest {

    private static void put(Map<CommandType, List<String>> m, CommandType t, String... words) {
        m.put(t, Arrays.asList(words));
    }

    private static CommandParser english() {
        Map<CommandType, List<String>> m = new EnumMap<>(CommandType.class);
        put(m, CommandType.GREETING, "hello", "hi", "hey");
        put(m, CommandType.TIME, "what time", "time is it");
        put(m, CommandType.FLASHLIGHT_ON, "turn on the flashlight", "flashlight on");
        put(m, CommandType.FLASHLIGHT_OFF, "turn off the flashlight", "flashlight off");
        put(m, CommandType.SEARCH, "search", "search for", "find");
        put(m, CommandType.DIAL, "call", "dial");
        return new CommandParser(m);
    }

    private static CommandParser ukrainian() {
        Map<CommandType, List<String>> m = new EnumMap<>(CommandType.class);
        put(m, CommandType.TIME, "котра година", "котра зараз година");
        put(m, CommandType.FLASHLIGHT_OFF, "вимкни ліхтарик");
        put(m, CommandType.FLASHLIGHT_ON, "увімкни ліхтарик");
        put(m, CommandType.SEARCH, "знайди");
        return new CommandParser(m);
    }

    @Test
    public void greeting_ignoresPunctuationAndCase() {
        assertEquals(CommandType.GREETING, english().parse("Hello!").getType());
    }

    @Test
    public void shortKeywordMatchesWholeWordsOnly() {
        assertEquals(CommandType.UNKNOWN, english().parse("this is nice").getType());
    }

    @Test
    public void time_question() {
        assertEquals(CommandType.TIME, english().parse("What time is it?").getType());
    }

    @Test
    public void flashlight_offIsNotConfusedWithOn() {
        assertEquals(CommandType.FLASHLIGHT_OFF, english().parse("Turn off the flashlight").getType());
        assertEquals(CommandType.FLASHLIGHT_ON, english().parse("Turn on the flashlight").getType());
    }

    @Test
    public void search_prefersLongestKeywordAndExtractsQuery() {
        Command c = english().parse("Search for funny cats");
        assertEquals(CommandType.SEARCH, c.getType());
        assertEquals("funny cats", c.getArgument());
    }

    @Test
    public void dial_extractsDigitsAndPlus() {
        Command c = english().parse("Call +380 50 123 45 67");
        assertEquals(CommandType.DIAL, c.getType());
        assertEquals("+380501234567", c.getArgument());
    }

    @Test
    public void ukrainian_time() {
        assertEquals(CommandType.TIME, ukrainian().parse("Котра зараз година?").getType());
    }

    @Test
    public void ukrainian_flashlightOff() {
        assertEquals(CommandType.FLASHLIGHT_OFF, ukrainian().parse("Вимкни ліхтарик").getType());
    }

    @Test
    public void ukrainian_search() {
        Command c = ukrainian().parse("Знайди рецепт борщу");
        assertEquals(CommandType.SEARCH, c.getType());
        assertEquals("рецепт борщу", c.getArgument());
    }

    @Test
    public void emptyAndNullAreUnknown() {
        assertEquals(CommandType.UNKNOWN, english().parse("").getType());
        assertEquals(CommandType.UNKNOWN, english().parse(null).getType());
    }
}
