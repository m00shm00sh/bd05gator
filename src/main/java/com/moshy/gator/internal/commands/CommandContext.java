package com.moshy.gator.internal.commands;

import com.moshy.gator.internal.Config;
import com.moshy.gator.internal.db.*;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.jetbrains.annotations.NotNull;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.impl.DataSourceConnectionProvider;
import org.jooq.impl.DefaultConfiguration;

import java.util.UUID;
import java.util.concurrent.Executors;

public class CommandContext {
    public final @NotNull Config config;
    public UUID currentUserID;
    public final @NotNull UserQueries dbUsers;
    public final @NotNull FeedQueries dbFeeds;
    public final @NotNull FeedFollowQueries dbFeedFollows;
    public final @NotNull PostQueries dbPostQueries;

    public CommandContext(@NotNull Config config) {
        this.config = config;

        final var hCfg = new HikariConfig();
        hCfg.setJdbcUrl(config.getDatabaseUrl());
        if (config.getDatabaseUrl().startsWith("jdbc:sqlite:")) {
            hCfg.addDataSourceProperty("journal_mode", "wal");
            hCfg.addDataSourceProperty("foreign_keys", "on");
        }
        @NotNull DSLContext db = DSL.using(
            new DefaultConfiguration()
                .set(inferDialect(config.getDatabaseUrl()))
                .set(new DataSourceConnectionProvider(new HikariDataSource(hCfg)))
                .set(Executors.newVirtualThreadPerTaskExecutor())
        );
        this.dbUsers = new UserQueries(db);
        this.dbFeeds = new FeedQueries(db);
        this.dbFeedFollows = new FeedFollowQueries(db);
        this.dbPostQueries = new PostQueries(db);

        postInit();
    }

    private void postInit() {
        this.currentUserID = this.dbUsers.findUserByName(this.config.loggedInUser);
    }

    private static SQLDialect inferDialect(@NotNull String jdbcUrl) {
        if (jdbcUrl.startsWith("jdbc:sqlite:"))
            return SQLDialect.SQLITE;
        if (jdbcUrl.startsWith("jdbc:postgres:"))
            return SQLDialect.POSTGRES;
        return SQLDialect.DEFAULT;
    }
}

