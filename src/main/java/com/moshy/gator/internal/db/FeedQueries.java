package com.moshy.gator.internal.db;

import static com.moshy.gator.generated.tables.Feeds.FEEDS;
import static com.moshy.gator.generated.tables.Users.USERS;
import org.jetbrains.annotations.NotNull;
import org.jooq.DSLContext;
import org.jooq.exception.IntegrityConstraintViolationException;

import java.util.List;
import java.util.UUID;

import static org.jooq.Records.mapping;

public class FeedQueries {
    private final @NotNull DSLContext db;

    public FeedQueries(@NotNull DSLContext db) {
        this.db = db;
    }

    public UUID addFeed(@NotNull String name, @NotNull String url, @NotNull UUID userId) {
        final var uuid = UUID.randomUUID();
        try {
            db.insertInto(FEEDS, FEEDS.ID, FEEDS.NAME, FEEDS.URL, FEEDS.USER_ID)
                .values(uuid, name, url, userId)
                .execute();
            return uuid;
        } catch (IntegrityConstraintViolationException unused) {
            throw new IllegalArgumentException("URL in use");
        }
    }

    public UUID getFeedForUrl(@NotNull String url) {
        final var result = db.select(FEEDS.ID).from(FEEDS).where(FEEDS.URL.eq(url)).fetchOne();
        if (result == null)
            return null;
        return result.component1();
    }

    public record Entry(
        @NotNull String name,
        @NotNull String url,
        @NotNull String userName
    ) {
    }

    public @NotNull List<Entry> getFeeds() {
        return db.select(FEEDS.NAME, FEEDS.URL, USERS.NAME)
            .from(FEEDS)
            .innerJoin(USERS).on(FEEDS.USER_ID.eq(USERS.ID))
            .fetch(mapping(Entry::new));
    }
}
