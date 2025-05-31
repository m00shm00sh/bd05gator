package com.moshy.gator.internal.commands;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.PrintStream;
import java.util.List;

@FunctionalInterface public interface CommandConsumer {
    void accept(
            @NotNull CommandContext context,
            @NotNull List<String> args,
            @NotNull PrintStream output
    ) throws IOException;
}
