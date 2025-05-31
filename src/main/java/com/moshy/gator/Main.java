package com.moshy.gator;

import com.moshy.gator.internal.Config;
import com.moshy.gator.internal.commands.*;

import java.io.IOException;
import java.util.*;
import org.jetbrains.annotations.NotNull;

import static com.moshy.gator.internal.io.IO.io;

public class Main {
    private final static @NotNull Map<@NotNull String, @NotNull CommandConsumer> registeredCommands;
    static {
        registeredCommands = new HashMap<>();
        registeredCommands.putAll(UserCommands.commands);
        registeredCommands.putAll(FeedCommands.commands);
        registeredCommands.putAll(FeedFollowCommands.commands);
    }

    private static void run(@NotNull List<String> args) throws IOException, IllegalArgumentException {
        final var cmdToken = args.getFirst();
        var handler = registeredCommands.get(cmdToken);
        if (handler == null) {
            throw new IllegalArgumentException("unrecognized command " + cmdToken);
        }
        final var config = io("load", Config::load);
        final var context = new CommandContext(config);
        io("command", () -> handler.accept(context, args.subList(1, args.size()), System.out));
        io("save", context.config::save);
    }


    public static void main(String[] args) {
        try {
            run(Arrays.asList(args));
        } catch (IllegalArgumentException | NoSuchElementException | IndexOutOfBoundsException e) {
            e.printStackTrace(System.err);
            System.exit(1);
        } catch (IOException e) {
            e.printStackTrace(System.err);
            System.exit(2);
        }
    }
}
