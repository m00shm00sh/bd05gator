package com.moshy.gator;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.PrintStream;
import java.util.List;

class CommandContext {
    private @NotNull String loggedInUser;

    CommandContext(@NotNull String initialUser) {
        loggedInUser = initialUser;
    }

    static CommandContext fromConfig(Config c) {
        return new CommandContext(c.getLoggedInUser());
    }
    Config updateConfig(Config old) {
        return new Config(old.getDatabaseUrl(), getLoggedInUser());
    }

    public @NotNull String getLoggedInUser() {
        return loggedInUser;
    }

    public void setLoggedInUser(@NotNull String loggedInUser) {
        this.loggedInUser = loggedInUser;
    }
};

@FunctionalInterface interface CommandConsumer {
    void accept(
            @NotNull CommandContext context,
            @NotNull List<String> args,
            @NotNull PrintStream output
    ) throws IOException;
}