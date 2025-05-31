package com.moshy.gator.internal.commands;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.UUID;

@FunctionalInterface public interface LoggedInCommandConsumer {
    void accept(
            @NotNull CommandContext context,
            @NotNull List<String> args,
            @NotNull PrintStream output,
            @NotNull UUID user
    ) throws IOException;
}
