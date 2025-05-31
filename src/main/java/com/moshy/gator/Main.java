package com.moshy.gator;

import com.moshy.gator.internal.Config;
import com.moshy.gator.internal.Rss;
import com.moshy.gator.internal.commands.*;

import java.io.IOException;
import java.util.*;
import org.jetbrains.annotations.NotNull;

import static com.moshy.gator.internal.io.IO.io;

public class Main {
    private final static @NotNull Map<@NotNull String, @NotNull CommandConsumer> registeredCommands;
    static {
        registeredCommands = new HashMap<>();
        registeredCommands.put("login", (context, args, output) -> {
            if (args.size() != 1)
                throw new IllegalArgumentException("expected username");
            final var user = args.getFirst();
            if (context.dbUsers.findUserByName(user) != null)
                context.config.loggedInUser = args.getFirst();
            else
                throw new IllegalArgumentException("nonexistent user");
        });
        registeredCommands.put("register", (context, args, output) -> {
            if (args.size() != 1)
                throw new IllegalArgumentException("expected username");
            context.dbUsers.createUser(args.getFirst());
            context.config.loggedInUser = args.getFirst();
        });
        registeredCommands.put("reset", (context, args, output) ->
           context.dbUsers.deleteAllUsers()
        );
        registeredCommands.put("users", (context, args, output) -> {
            final var users = context.dbUsers.getAllUsers();
            final var builder = new StringBuilder();
            users.forEach(u -> {
                builder.append("- ");
                builder.append(u);
                if (u.equals(context.config.loggedInUser)) {
                    builder.append(" (current)");
                }
                builder.append('\n');
            });
            output.print(builder);
        });
        registeredCommands.put("agg", (context, args, output) -> {
            final var url = "https://www.wagslane.dev/index.xml";
            final var rss = Rss.fromUrl(url);
            output.println(rss);
        });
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
        } catch (IllegalArgumentException | NoSuchElementException e) {
            e.printStackTrace(System.err);
            System.exit(1);
        } catch (IOException e) {
            e.printStackTrace(System.err);
            System.exit(2);
        }
    }
}
