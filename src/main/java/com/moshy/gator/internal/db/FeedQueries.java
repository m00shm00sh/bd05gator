package com.moshy.gator.internal.db;

import com.moshy.gator.generated.tables.Feeds;
import com.moshy.gator.generated.tables.Users;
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

    public void addFeed(@NotNull String name, @NotNull String url, @NotNull UUID userId) {
        try {
            db.insertInto(Feeds.FEEDS, Feeds.FEEDS. NAME, Feeds.FEEDS.URL, Feeds.FEEDS.USER_ID)
                .values(name, url, userId)
                .execute();
        } catch (IntegrityConstraintViolationException unused) {
            throw new IllegalArgumentException("URL in use");
        }
    }

    public record Entry(
        @NotNull String name,
        @NotNull String url,
        @NotNull String userName
    ) {
    }
    public @NotNull List<Entry> getFeeds() {
        return db.select(Feeds.FEEDS.NAME, Feeds.FEEDS.URL, Users.USERS.NAME)
            .from(Feeds.FEEDS)
            .innerJoin(Users.USERS).on(Feeds.FEEDS.USER_ID.eq(Users.USERS.ID))
            .fetch(mapping(Entry::new));
    }
}
