package com.example.voiceassistant.voice;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

/** Wrapper around TextToSpeech: speaks assistant replies in the current app language. */
public final class Speaker implements TextToSpeech.OnInitListener {

    private static final Logger log = LoggerFactory.getLogger(Speaker.class);

    private final TextToSpeech tts;
    private final Locale locale;
    private boolean ready;
    private String pending;

    public Speaker(Context context, Locale locale) {
        this.locale = locale;
        this.tts = new TextToSpeech(context.getApplicationContext(), this);
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS) {
            log.error("TextToSpeech initialization failed, status={}", status);
            return;
        }
        int result = tts.setLanguage(locale);
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            log.warn("TTS language {} is not available (result={}), speech disabled", locale, result);
            return;
        }
        ready = true;
        log.info("TextToSpeech ready for locale {}", locale);
        if (pending != null) {
            speak(pending);
            pending = null;
        }
    }

    public void speak(String text) {
        if (!ready) {
            pending = text;
            log.debug("TTS not ready yet, message postponed");
            return;
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "assistant-" + System.nanoTime());
    }

    public void shutdown() {
        tts.stop();
        tts.shutdown();
        log.debug("TextToSpeech shut down");
    }
}