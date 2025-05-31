package com.moshy.gator.internal.db;

import org.jetbrains.annotations.NotNull;
import org.jooq.DSLContext;
import org.jooq.exception.IntegrityConstraintViolationException;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static com.moshy.gator.generated.tables.Feeds.FEEDS;
import static com.moshy.gator.generated.tables.FeedFollows.FEED_FOLLOWS;
import static org.jooq.Records.mapping;

public class FeedFollowQueries {
    private final @NotNull DSLContext db;

    public FeedFollowQueries(@NotNull DSLContext db) {
        this.db = db;
    }

    public UUID addFeedFollow(@NotNull UUID userId, @NotNull UUID feedId) {
        final var uuid = UUID.randomUUID();
        try {
            db.insertInto(FEED_FOLLOWS, FEED_FOLLOWS.ID, FEED_FOLLOWS.USER_ID, FEED_FOLLOWS.FEED_ID)
                    .values(uuid, userId, feedId)
                    .execute();
            final var row =
            db.select(FEED_FOLLOWS.ID).from(FEED_FOLLOWS)
                    .where(FEED_FOLLOWS.USER_ID.eq(userId).and(FEED_FOLLOWS.FEED_ID.eq(feedId)))
                    .fetchOne();
            Objects.requireNonNull(row);
            return row.component1();
        } catch (IntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("invalid userid or feedid", e);
        }
    }


    public List<String> getFeedFollowsForUser(@NotNull UUID userId) {
        final var rows = db.select(FEEDS.NAME)
                .from(FEED_FOLLOWS)
                .innerJoin(FEEDS).on(FEEDS.ID.eq(FEED_FOLLOWS.FEED_ID))
                .where(FEED_FOLLOWS.USER_ID.eq(userId))
                .fetch(0);
        return (List<String>)rows;
    }
}
