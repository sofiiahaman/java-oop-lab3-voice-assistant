package com.example.voiceassistant;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.voiceassistant.command.Command;
import com.example.voiceassistant.command.CommandExecutor;
import com.example.voiceassistant.command.CommandParser;
import com.example.voiceassistant.command.KeywordLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final Logger log = LoggerFactory.getLogger(MainActivity.class);

    private final ArrayList<String> messages = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private ListView listView;
    private EditText editCommand;

    private CommandParser parser;
    private CommandExecutor executor;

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

        addMessage(getString(R.string.msg_assistant, getString(R.string.welcome)));

        findViewById(R.id.btnSend).setOnClickListener(v -> submitTyped());
        editCommand.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                submitTyped();
                return true;
            }
            return false;
        });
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
    }

    private void addMessage(String text) {
        adapter.add(text);
        listView.setSelection(adapter.getCount() - 1);
    }
}