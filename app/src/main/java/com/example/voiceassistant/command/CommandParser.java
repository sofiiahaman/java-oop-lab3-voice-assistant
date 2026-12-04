package com.example.voiceassistant.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Converts a user phrase into a {@link Command}.
 * The class is independent of Android: keywords are supplied externally (from localized resources),
 * making it easy to test with standard JUnit tests.
 */
public final class CommandParser {

    /** Order matters: more specific commands are checked before broader ones. */
    private static final CommandType[] MATCH_ORDER = {
            CommandType.FLASHLIGHT_OFF, CommandType.FLASHLIGHT_ON,
            CommandType.TIME, CommandType.DATE, CommandType.BATTERY, CommandType.HELP,
            CommandType.SEARCH, CommandType.DIAL, CommandType.GREETING
    };

    private final Map<CommandType, List<String>> keywords = new EnumMap<>(CommandType.class);

    public CommandParser(Map<CommandType, List<String>> source) {
        for (Map.Entry<CommandType, List<String>> entry : source.entrySet()) {
            List<String> list = new ArrayList<>();
            for (String keyword : entry.getValue()) {
                String normalized = normalize(keyword);
                if (!normalized.isEmpty()) {
                    list.add(normalized);
                }
            }
            // Longer phrases first: "search for" should beat "search"
            Collections.sort(list, (a, b) -> b.length() - a.length());
            keywords.put(entry.getKey(), list);
        }
    }

    public Command parse(String raw) {
        String text = normalize(raw);
        if (text.isEmpty()) {
            return new Command(CommandType.UNKNOWN, "");
        }
        String padded = " " + text + " ";
        for (CommandType type : MATCH_ORDER) {
            List<String> list = keywords.get(type);
            if (list == null) {
                continue;
            }
            boolean prefixCommand = type == CommandType.SEARCH || type == CommandType.DIAL;
            for (String keyword : list) {
                if (prefixCommand) {
                    if (text.equals(keyword) || text.startsWith(keyword + " ")) {
                        String rest = text.substring(keyword.length()).trim();
                        return new Command(type, extractArgument(type, rest));
                    }
                } else if (padded.contains(" " + keyword + " ")) {
                    return new Command(type, "");
                }
            }
        }
        return new Command(CommandType.UNKNOWN, text);
    }

    private static String extractArgument(CommandType type, String rest) {
        if (type == CommandType.DIAL) {
            return rest.replaceAll("[^0-9+]", "");
        }
        return rest;
    }

    /** Lowercase, letters/digits/plus only, single spaces. */
    static String normalize(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length());
        boolean lastSpace = true;
        for (int i = 0; i < s.length(); i++) {
            char c = Character.toLowerCase(s.charAt(i));
            if (Character.isLetterOrDigit(c) || c == '+') {
                sb.append(c);
                lastSpace = false;
            } else if (!lastSpace) {
                sb.append(' ');
                lastSpace = true;
            }
        }
        return sb.toString().trim();
    }
}