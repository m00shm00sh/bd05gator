package com.moshy.gator.internal.commands;

import com.moshy.gator.internal.Rss;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class FeedFollowCommands {
    public static final @NotNull Map<@NotNull String, @NotNull CommandConsumer> commands;
    static {
        commands = new HashMap<>();
        commands.put("follow", LoggedInMiddleware.withLogin(
                (context, args, output, uid) -> {
            final var url = args.getFirst();
            final var fid = context.dbFeeds.getFeedForUrl(url);
            if (fid == null)
                throw new IllegalArgumentException("no feed for url");
            context.dbFeedFollows.addFeedFollow(uid, fid);
        }));
        commands.put("following", LoggedInMiddleware.withLogin(
                (context, args, output, uid) -> {
            final var following = context.dbFeedFollows.getFeedFollowsForUser(uid);
            for (var e: following) {
                output.println(e);
            }
        }));
        commands.put("unfollow", LoggedInMiddleware.withLogin(
                (context, args, output, uid) -> {
            final var url = args.getFirst();
            context.dbFeedFollows.deleteFeedFollow(uid, url);
        }));
    }
}
