# Smart Assistant

An Android app written in Java that responds to voice and text commands and performs simple tasks.
It supports Ukrainian and English.

## Features

- Voice input (`RecognizerIntent`) with text input as a fallback.
- Spoken replies (`TextToSpeech`) in the app's language.
- In-app language switching (system / English / Ukrainian).
- Logging to Logcat and to a file with daily rotation.

## Commands

| Task | Ukrainian | English |
|---|---|---|
| Greeting | привіт | hello |
| Time | котра година | what time is it |
| Date | яка сьогодні дата | what is the date |
| Battery level | який заряд батареї | battery |
| Flashlight | увімкни / вимкни ліхтарик | turn on / off the flashlight |
| Web search | знайди рецепт борщу | search for funny cats |
| Dial a number | набери +380501234567 | call +380501234567 |
| Help | допомога | help |

A number is only opened in the Phone app; the call is not placed automatically.

## Tech stack

- Java 17, Android Gradle Plugin 8.5.2, Gradle 8.7 (Groovy DSL)
- `minSdk 26`, `targetSdk 34`
- AndroidX AppCompat, Material 3
- SLF4J 2.0.7 + logback-android 3.0.0
- JUnit 4 for unit tests

## Build and run

1. Install Android Studio (or IntelliJ IDEA with the Android plugin) and JDK 17.
2. Install Android SDK Platform 34 via the SDK Manager.
3. Open the project folder (*File → Open*) and wait for the Gradle sync to finish.
4. Connect a phone or create an emulator with Google Play, then run the **app** configuration.

Building from the terminal (after `gradle wrapper --gradle-version 8.7`):

```
./gradlew assembleDebug
./gradlew test
```

## Logging

The configuration is in `app/src/main/assets/logback.xml`:

- **Logcat:** the tag is derived from the class name; app code logs from DEBUG level, libraries from INFO.
- **File:** `files/logs/assistant.log` in the app's storage, rotated daily, kept for 7 days.
- A global handler in `AssistantApp` records uncaught exceptions.
- The text of user commands is logged only at DEBUG level.

To read the log file from a device:

```
adb shell run-as com.example.voiceassistant cat files/logs/assistant.log
```

## Internationalization

- UI strings: `res/values/strings.xml` (English, default) and `res/values-uk/strings.xml`.
- Command keywords are localized too: `res/values/arrays.xml` and `res/values-uk/arrays.xml`.
- App language: `AppCompatDelegate.setApplicationLocales` + `res/xml/locales_config.xml`.

To add a new language (for example, Polish):

1. Create `res/values-pl/strings.xml` and `res/values-pl/arrays.xml` using the same resource names.
2. Add `<locale android:name="pl" />` to `locales_config.xml`.
3. Add the language to `LANGUAGE_TAGS` and `showLanguageDialog()` in `MainActivity`.

## Project structure

```
app/src/main/
├── java/com/example/voiceassistant/
│   ├── AssistantApp.java          # app startup, crash logging
│   ├── MainActivity.java          # chat screen, voice input, language menu
│   ├── command/
│   │   ├── CommandType.java       # command types
│   │   ├── Command.java           # a parsed command
│   │   ├── CommandParser.java     # phrase parsing (no Android dependencies)
│   │   ├── KeywordLoader.java     # keywords from resources
│   │   └── CommandExecutor.java   # command execution
│   └── voice/Speaker.java         # spoken replies
├── assets/logback.xml             # logger configuration
└── res/                           # layouts, menu, strings (en, uk)
app/src/test/.../CommandParserTest.java
```

## Limitations and tips

- Voice input requires a speech recognition service on the device (usually the Google app). If it is missing, use the text field.
- Spoken replies in Ukrainian require the Ukrainian voice data in the device's text-to-speech settings. Without it, replies are shown as text only.
- The flashlight works only on devices with a camera flash.
