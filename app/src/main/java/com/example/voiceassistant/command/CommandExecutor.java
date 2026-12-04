package com.example.voiceassistant.command;

import android.content.Context;
import android.os.BatteryManager;

import com.example.voiceassistant.R;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

/** Executes commands and returns a localized text response from the assistant. */
public final class CommandExecutor {

    private static final Logger log = LoggerFactory.getLogger(CommandExecutor.class);

    private final Context context;

    public CommandExecutor(Context context) {
        this.context = context;
    }

    public String execute(Command command) {
        log.info("Executing command type {}", command.getType());
        switch (command.getType()) {
            case GREETING:
                return context.getString(R.string.reply_greeting);
            case TIME:
                return context.getString(R.string.reply_time,
                        DateFormat.getTimeInstance(DateFormat.SHORT, locale()).format(new Date()));
            case DATE:
                return context.getString(R.string.reply_date,
                        DateFormat.getDateInstance(DateFormat.FULL, locale()).format(new Date()));
            case BATTERY:
                return battery();
            case HELP:
                return context.getString(R.string.reply_help);
            case UNKNOWN:
            default:
                log.warn("Command not recognized");
                return context.getString(R.string.reply_unknown, command.getArgument());
        }
    }

    private Locale locale() {
        return context.getResources().getConfiguration().getLocales().get(0);
    }

    private String battery() {
        BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        log.debug("Battery level: {}", level);
        return context.getString(R.string.reply_battery, level);
    }
}