package com.example.voiceassistant.command;

import android.app.SearchManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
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
            case FLASHLIGHT_ON:
                return setFlashlight(true);
            case FLASHLIGHT_OFF:
                return setFlashlight(false);
            case SEARCH:
                return search(command.getArgument());
            case DIAL:
                return dial(command.getArgument());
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

    private String setFlashlight(boolean on) {
        CameraManager cm = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        try {
            String cameraId = findFlashCamera(cm);
            if (cameraId == null) {
                log.warn("Device has no flashlight");
                return context.getString(R.string.reply_flash_unavailable);
            }
            cm.setTorchMode(cameraId, on);
            log.info("Torch switched {}", on ? "on" : "off");
            return context.getString(on ? R.string.reply_flash_on : R.string.reply_flash_off);
        } catch (CameraAccessException | IllegalArgumentException e) {
            log.error("Cannot switch the torch", e);
            return context.getString(R.string.reply_flash_error);
        }
    }

    private String findFlashCamera(CameraManager cm) throws CameraAccessException {
        for (String id : cm.getCameraIdList()) {
            Boolean hasFlash = cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
            if (Boolean.TRUE.equals(hasFlash)) {
                return id;
            }
        }
        return null;
    }

    private String search(String query) {
        if (query.isEmpty()) {
            return context.getString(R.string.reply_search_empty);
        }
        Intent webSearch = new Intent(Intent.ACTION_WEB_SEARCH);
        webSearch.putExtra(SearchManager.QUERY, query);
        try {
            context.startActivity(webSearch);
        } catch (ActivityNotFoundException e) {
            log.warn("No ACTION_WEB_SEARCH handler, falling back to browser");
            Intent view = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)));
            try {
                context.startActivity(view);
            } catch (ActivityNotFoundException e2) {
                log.error("No app can open the web search", e2);
                return context.getString(R.string.reply_no_app);
            }
        }
        return context.getString(R.string.reply_search, query);
    }

    private String dial(String number) {
        if (number.isEmpty()) {
            return context.getString(R.string.reply_dial_empty);
        }
        try {
            context.startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number))));
        } catch (ActivityNotFoundException e) {
            log.error("No dialer app found", e);
            return context.getString(R.string.reply_no_app);
        }
        return context.getString(R.string.reply_dial, number);
    }
}