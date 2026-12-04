package com.example.voiceassistant.command;

import android.content.res.Resources;

import com.example.voiceassistant.R;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Loads command keywords from localized string-array resources. */
public final class KeywordLoader {

    private static final Logger log = LoggerFactory.getLogger(KeywordLoader.class);

    private KeywordLoader() {
    }

    public static Map<CommandType, List<String>> load(Resources res) {
        Map<CommandType, List<String>> map = new EnumMap<>(CommandType.class);
        put(map, res, CommandType.GREETING, R.array.keywords_greeting);
        put(map, res, CommandType.TIME, R.array.keywords_time);
        put(map, res, CommandType.DATE, R.array.keywords_date);
        put(map, res, CommandType.BATTERY, R.array.keywords_battery);
        put(map, res, CommandType.FLASHLIGHT_ON, R.array.keywords_flashlight_on);
        put(map, res, CommandType.FLASHLIGHT_OFF, R.array.keywords_flashlight_off);
        put(map, res, CommandType.HELP, R.array.keywords_help);
        put(map, res, CommandType.SEARCH, R.array.keywords_search);
        put(map, res, CommandType.DIAL, R.array.keywords_dial);
        log.debug("Loaded keywords for {} command types, locale {}",
                map.size(), res.getConfiguration().getLocales().get(0));
        return map;
    }

    private static void put(Map<CommandType, List<String>> map, Resources res,
                            CommandType type, int arrayId) {
        map.put(type, Arrays.asList(res.getStringArray(arrayId)));
    }
}