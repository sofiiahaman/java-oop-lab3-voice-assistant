package com.example.voiceassistant;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.voiceassistant.command.Command;
import com.example.voiceassistant.command.CommandExecutor;
import com.example.voiceassistant.command.CommandParser;
import com.example.voiceassistant.command.KeywordLoader;
import com.example.voiceassistant.voice.Speaker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final Logger log = LoggerFactory.getLogger(MainActivity.class);
    private static final String STATE_MESSAGES = "messages";
    private static final String[] LANGUAGE_TAGS = {"", "en", "uk"};

    private final ArrayList<String> messages = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private ListView listView;
    private EditText editCommand;

    private CommandParser parser;
    private CommandExecutor executor;
    private Speaker speaker;

    private final ActivityResultLauncher<Intent> speechLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), this::onSpeechResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        log.debug("onCreate");

        listView = findViewById(R.id.listMessages);
        editCommand = findViewById(R.id.editCommand);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, messages);
        listView.setAdapter(adapter);

        parser = new CommandParser(KeywordLoader.load(getResources()));
        executor = new CommandExecutor(this);
        speaker = new Speaker(this, currentLocale());

        if (savedInstanceState != null) {
            ArrayList<String> saved = savedInstanceState.getStringArrayList(STATE_MESSAGES);
            if (saved != null) {
                messages.addAll(saved);
                adapter.notifyDataSetChanged();
            }
        } else {
            addMessage(getString(R.string.msg_assistant, getString(R.string.welcome)));
        }

        findViewById(R.id.fabMic).setOnClickListener(v -> startListening());
        findViewById(R.id.btnSend).setOnClickListener(v -> submitTyped());
        editCommand.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                submitTyped();
                return true;
            }
            return false;
        });
    }

    private void startListening() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLocale().toLanguageTag());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.prompt_speak));
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        try {
            log.info("Starting speech recognition, language {}", currentLocale().toLanguageTag());
            speechLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            log.error("Speech recognizer is not available on this device", e);
            Toast.makeText(this, R.string.err_no_recognizer, Toast.LENGTH_LONG).show();
        }
    }

    private void onSpeechResult(ActivityResult result) {
        if (result.getResultCode() != RESULT_OK || result.getData() == null) {
            return;
        }
        ArrayList<String> results = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results == null || results.isEmpty()) {
            log.warn("Speech recognition returned no results");
            return;
        }
        handleInput(results.get(0));
    }

    private void submitTyped() {
        String text = editCommand.getText().toString().trim();
        if (text.isEmpty()) {
            return;
        }
        editCommand.setText("");
        handleInput(text);
    }

    private void handleInput(String text) {
        log.debug("User input: {}", text);
        addMessage(getString(R.string.msg_user, text));

        Command command = parser.parse(text);
        String reply = executor.execute(command);
        addMessage(getString(R.string.msg_assistant, reply));
        speaker.speak(reply);
    }

    private void addMessage(String text) {
        adapter.add(text);
        listView.setSelection(adapter.getCount() - 1);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_language) {
            showLanguageDialog();
            return true;
        } else if (item.getItemId() == R.id.action_help) {
            addMessage(getString(R.string.msg_assistant, getString(R.string.reply_help)));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLanguageDialog() {
        String[] names = {
                getString(R.string.lang_system), getString(R.string.lang_en), getString(R.string.lang_uk)
        };
        int checked = 0;
        LocaleListCompat current = AppCompatDelegate.getApplicationLocales();
        if (!current.isEmpty() && current.get(0) != null) {
            String language = current.get(0).getLanguage();
            for (int i = 1; i < LANGUAGE_TAGS.length; i++) {
                if (LANGUAGE_TAGS[i].equals(language)) {
                    checked = i;
                }
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_language_title)
                .setSingleChoiceItems(names, checked, (dialog, which) -> {
                    dialog.dismiss();
                    applyLanguage(LANGUAGE_TAGS[which]);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void applyLanguage(String tag) {
        log.info("Application language changed to '{}'", tag.isEmpty() ? "system" : tag);
        AppCompatDelegate.setApplicationLocales(tag.isEmpty()
                ? LocaleListCompat.getEmptyLocaleList()
                : LocaleListCompat.forLanguageTags(tag));
    }

    private Locale currentLocale() {
        return getResources().getConfiguration().getLocales().get(0);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(STATE_MESSAGES, messages);
    }

    @Override
    protected void onDestroy() {
        speaker.shutdown();
        super.onDestroy();
    }
}