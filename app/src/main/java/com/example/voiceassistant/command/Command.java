package com.example.voiceassistant.command;

/** Recognized command: type and optional argument (search query, phone number). */
public final class Command {

    private final CommandType type;
    private final String argument;

    public Command(CommandType type, String argument) {
        this.type = type;
        this.argument = argument == null ? "" : argument;
    }

    public CommandType getType() {
        return type;
    }

    public String getArgument() {
        return argument;
    }

    @Override
    public String toString() {
        return "Command{type=" + type + ", argument='" + argument + "'}";
    }
}