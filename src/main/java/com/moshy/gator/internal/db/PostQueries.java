package com.moshy.gator.internal.db;

import com.moshy.gator.internal.Rss;
import com.moshy.gator.internal.net.HtmlString;
import org.jetbrains.annotations.NotNull;
import org.jooq.DSLContext;
import org.jooq.exception.IntegrityConstraintViolationException;

import java.time.DateTimeException;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.moshy.gator.generated.tables.Posts.POSTS;
import static com.moshy.gator.generated.tables.FeedFollows.FEED_FOLLOWS;

public class PostQueries {
    private final @NotNull DSLContext db;

    public PostQueries(@NotNull DSLContext db) {
        this.db = db;
    }

    public void createPost(@NotNull Rss.Item post, @NotNull UUID feedId) {
        final var uuid = UUID.randomUUID();
        try {
            final var pubDate = ZonedDateTime
                    .parse(post.pubDate(), DateTimeFormatter.RFC_1123_DATE_TIME)
                    .toLocalDateTime();
            db.insertInto(POSTS, POSTS.ID, POSTS.TITLE, POSTS.URL, POSTS.DESCRIPTION, POSTS.PUBLISHED_AT, POSTS.FEED_ID)
                .values(uuid, post.title().value, post.link(), post.description().value, pubDate, feedId)
                .execute();
        } catch (IntegrityConstraintViolationException e) {
            /* ignore */
        } catch (DateTimeException e) {
            throw new RuntimeException("timefmt", e);
        }
    }

    public @NotNull List<Rss.Item> getPostsForUser(@NotNull UUID userId, int limit) {
        final List<Rss.Item> result = new ArrayList<>();
        db.select(POSTS.TITLE, POSTS.URL, POSTS.DESCRIPTION, POSTS.PUBLISHED_AT)
            .from(POSTS)
            .innerJoin(FEED_FOLLOWS)
            .on(POSTS.FEED_ID.eq(FEED_FOLLOWS.FEED_ID).and(FEED_FOLLOWS.USER_ID.eq(userId))
            )
            .orderBy(POSTS.PUBLISHED_AT.desc())
            .limit(limit)
            .forEach((row) -> {
                result.add(new Rss.Item(
                        HtmlString.fromUnescaped(row.component1()),
                        row.component2(),
                        HtmlString.fromUnescaped(row.component3()),
                        row.component4().atOffset(ZoneOffset.UTC).format(DateTimeFormatter.RFC_1123_DATE_TIME)
                ));
            });
        return result;
    }

}
