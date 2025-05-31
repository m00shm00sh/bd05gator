package com.moshy.gator.internal.commands;

import org.jetbrains.annotations.NotNull;

public class LoggedInMiddleware {
    static @NotNull CommandConsumer withLogin(@NotNull LoggedInCommandConsumer licc) {
        return (context, args, output) -> {
            final var uid = context.currentUserID;
            if (uid == null)
                throw new IllegalArgumentException("no active user");
            licc.accept(context, args, output, uid);
        };
    }

}
