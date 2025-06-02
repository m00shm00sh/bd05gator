package com.moshy.gator.internal.commands;

import com.moshy.gator.internal.Rss;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.PrintStream;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class FeedCommands {
    public static final @NotNull Map<@NotNull String, @NotNull CommandConsumer> commands;
    private static final ScheduledExecutorService scheduler;
    private static final Executor vThreadExecutor;
    static {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        vThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();
        commands = new HashMap<>();
        commands.put("agg", (context, args, output) -> {
            final var durStr = args.getFirst();
            final var duration = Duration.parse(toIso8601(durStr));
            output.println("Collecting feeds every " + durStr);
            scheduler.scheduleAtFixedRate(() -> vThreadExecutor.execute(() -> {
                try {
                    scrapeFeeds(context, output);
                } catch (IOException e) {
                    /* ignored */
                }
            }), 0, durationToMsec(duration), TimeUnit.MILLISECONDS);
            try {
                Thread.sleep(Long.MAX_VALUE);
            } catch (InterruptedException e) {
                /* ignored */
            }
        });
        commands.put("addfeed", LoggedInMiddleware.withLogin(
                (context, args, output, uid) -> {
            final var name = args.get(0);
            final var url = args.get(1);
            final var fid = context.dbFeeds.addFeed(name, url, uid);
            context.dbFeedFollows.addFeedFollow(uid, fid);
        }));
        commands.put("feeds", (context, args, output) -> {
            final var entries = context.dbFeeds.getFeeds();
            for (var e: entries) {
                output.println(e);
            }
        });
        commands.put("browse", LoggedInMiddleware.withLogin(
            (context, args, output, user) -> {
                final var limit = !args.isEmpty() ? Integer.parseInt(args.getFirst()) : 2;
                final var entries = context.dbPostQueries.getPostsForUser(user, limit);
                for (var e: entries) {
                    output.println(e);
                }
        }));
    }

    private static String toIso8601(String s) {
        return "PT" + s;
    }

    private static void scrapeFeeds(@NotNull CommandContext context, PrintStream out) throws IOException {
        final var next = context.dbFeeds.getNextFeedToFetch();
        context.dbFeeds.markFeedFetched(next.id());
        out.println("fetch: " + next.url());
        final var rss = Rss.fromUrl(next.url());
        rss.channel().forEach((ch) -> {
            ch.item().forEach((item) -> {
                context.dbPostQueries.createPost(item, next.id());
            });
        });
    }

    private static long durationToMsec(Duration d) {
        final var secs = d.getSeconds();
        final var nsecs = d.getNano();
        return (secs * 1000) + (nsecs / 1_000_000);
    }
}
