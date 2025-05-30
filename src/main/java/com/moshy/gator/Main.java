package com.moshy.gator;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.*;

import static com.moshy.gator.IO.io;

public class Main {
    private final static @NotNull Map<@NotNull String, @NotNull CommandConsumer> registeredCommands;
    static {
        registeredCommands = new HashMap<>();
        registeredCommands.put("login", (context, args, output) -> {
            if (args.size() != 1)
                throw new IllegalArgumentException("expected username");
            context.setLoggedInUser(args.getFirst());
        });

    }

    private static void run(@NotNull List<String> args) throws IOException, IllegalArgumentException {
        final var cmdToken = args.getFirst();
        var handler = registeredCommands.get(cmdToken);
        if (handler == null) {
            throw new IllegalArgumentException("unrecognized command " + cmdToken);
        }
        final var config = io("load", Config::load);
        final var context = CommandContext.fromConfig(config);
        io("command", () -> handler.accept(context, args.subList(1, args.size()), System.out));
        io("save", () -> context.updateConfig(config).save());
    }


    public static void main(String[] args) {
        try {
            run(Arrays.asList(args));
        } catch (IllegalArgumentException | NoSuchElementException e) {
            e.printStackTrace(System.err);
            System.exit(1);
        } catch (IOException e) {
            e.printStackTrace(System.err);
            System.exit(2);
        }
    }
}
