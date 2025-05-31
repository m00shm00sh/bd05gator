package com.moshy.gator.internal.db;

import static com.moshy.gator.generated.tables.Users.USERS;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jooq.DSLContext;
import org.jooq.exception.IntegrityConstraintViolationException;

import java.util.List;
import java.util.UUID;

public class UserQueries {
    private final @NotNull DSLContext db;

    public UserQueries(@NotNull DSLContext db) {
        this.db = db;
    }

    public UUID createUser(@NotNull String userName) {
        try {
            final var uuid = UUID.randomUUID();
            db.insertInto(USERS, USERS.ID, USERS.NAME)
                    .values(uuid, userName)
                    .execute();
            return uuid;
        } catch (IntegrityConstraintViolationException unused) {
            throw new IllegalArgumentException("username in use");
        }
    }
    public @Nullable UUID findUserByName(@NotNull String userName) {
        final var query = db.select(USERS.ID).from(USERS).where(USERS.NAME.eq(userName));
        final var result = query.fetchOne();
        return result != null ? result.component1() : null;
    }
    public @NotNull List<String> getAllUsers() {
        final var query = db.select(Users.USERS.NAME).from(Users.USERS);
        return (List<String>)query.fetch(0);
    }
    public void deleteAllUsers() {
        db.deleteFrom(USERS).execute();
    }
}
