package com.moshy.gator.internal.commands;

import com.moshy.gator.internal.Rss;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class FeedCommands {
    public static final @NotNull Map<@NotNull String, @NotNull CommandConsumer> commands;
    static {
        commands = new HashMap<>();
        commands.put("agg", (context, args, output) -> {
            final var url = "https://www.wagslane.dev/index.xml";
            final var rss = Rss.fromUrl(url);
            output.println(rss);
        });
        commands.put("addfeed", (context, args, output) -> {
            final var name = args.get(0);
            final var url = args.get(1);
            final var uid = context.currentUserID;
            if (uid == null)
                throw new IllegalArgumentException("no active user");
            final var fid = context.dbFeeds.addFeed(name, url, uid);
            context.dbFeedFollows.addFeedFollow(uid, fid);
        });
        commands.put("feeds", (context, args, output) -> {
            final var entries = context.dbFeeds.getFeeds();
            for (var e: entries) {
                output.println(e);
            }
        });
    }
}
