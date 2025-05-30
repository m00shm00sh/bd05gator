package com.moshy.gator;

import com.moshy.gator.db.UserQueries;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.jetbrains.annotations.NotNull;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.jooq.impl.DataSourceConnectionProvider;
import org.jooq.impl.DefaultConfiguration;

import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.concurrent.Executors;

class CommandContext {
    final @NotNull Config config;
    final @NotNull UserQueries dbUsers;

    CommandContext(@NotNull Config config) {
        this.config = config;

        final var hCfg = new HikariConfig();
        hCfg.setJdbcUrl(config.getDatabaseUrl());
        if (config.getDatabaseUrl().startsWith("jdbc:sqlite:")) {
            hCfg.addDataSourceProperty("journal_mode", "wal");
            hCfg.addDataSourceProperty("foreign_keys", "on");
        }
        @NotNull DSLContext db = DSL.using(
                new DefaultConfiguration()
                        .set(new DataSourceConnectionProvider(new HikariDataSource(hCfg)))
                        .set(Executors.newVirtualThreadPerTaskExecutor())
        );
        this.dbUsers = new UserQueries(db);

    }
}

@FunctionalInterface interface CommandConsumer {
    void accept(
            @NotNull CommandContext context,
            @NotNull List<String> args,
            @NotNull PrintStream output
    ) throws IOException;
}