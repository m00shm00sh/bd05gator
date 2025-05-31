package com.moshy.gator.internal.commands;

import com.moshy.gator.internal.Rss;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class FeedFollowCommands {
    public static final @NotNull Map<@NotNull String, @NotNull CommandConsumer> commands;
    static {
        commands = new HashMap<>();
        commands.put("follow", (context, args, output) -> {
            final var url = args.getFirst();
            final var uid = context.currentUserID;
            if (uid == null)
                throw new IllegalArgumentException("no active user");
            final var fid = context.dbFeeds.getFeedForUrl(url);
            if (fid == null)
                throw new IllegalArgumentException("no feed for url");
            context.dbFeedFollows.addFeedFollow(uid, fid);
        });
        commands.put("following", (context, args, output) -> {
            final var uid = context.currentUserID;
            if (uid == null)
                throw new IllegalArgumentException("no active user");
            final var following = context.dbFeedFollows.getFeedFollowsForUser(uid);
            for (var e: following) {
                output.println(e);
            }
        });
    }
}
