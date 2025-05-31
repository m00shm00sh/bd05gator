package com.moshy.gator.internal.commands;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class UserCommands {
    public static final @NotNull Map<@NotNull String, @NotNull CommandConsumer> commands;
    static {
        commands = new HashMap<>();
        commands.put("login", (context, args, output) -> {
            if (args.size() != 1)
                throw new IllegalArgumentException("expected username");
            final var user = args.getFirst();
            final var uid = context.dbUsers.findUserByName(user);
            if (uid != null) {
                context.config.loggedInUser = args.getFirst();
                context.currentUserID = uid;
            } else
                throw new IllegalArgumentException("nonexistent user");
        });
        commands.put("register", (context, args, output) -> {
            if (args.size() != 1)
                throw new IllegalArgumentException("expected username");
            final var uid = context.dbUsers.createUser(args.getFirst());
            context.config.loggedInUser = args.getFirst();
            context.currentUserID = uid;
        });
        commands.put("reset", (context, args, output) ->
                context.dbUsers.deleteAllUsers()
        );
        commands.put("users", (context, args, output) -> {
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
    }
}
