package com.example.voiceassistant;

import android.app.Application;
import android.os.Build;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Application entry point: initializes logging and sets up a global crash handler. */
public class AssistantApp extends Application {

    private static final Logger log = LoggerFactory.getLogger(AssistantApp.class);

    @Override
    public void onCreate() {
        super.onCreate();
        log.info("Assistant started: version {} ({}), Android {} (API {}), device {} {}",
                BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE,
                Build.VERSION.RELEASE, Build.VERSION.SDK_INT,
                Build.MANUFACTURER, Build.MODEL);

        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            log.error("Uncaught exception in thread {}", thread.getName(), throwable);
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }
}