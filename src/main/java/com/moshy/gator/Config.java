package com.moshy.gator;

import java.io.*;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jetbrains.annotations.NotNull;

class Config {
    @JsonProperty("current_user_name")
    private @NotNull String loggedInUser;
    @JsonProperty("db_url")
    private final @NotNull String databaseUrl;


    @JsonCreator
    Config(
            @JsonProperty("db_url")
            @NotNull String databaseUrl,
            @JsonProperty("current_user_name")
            @NotNull String loggedInUser
    ) {
        this.databaseUrl = databaseUrl;
        this.loggedInUser = loggedInUser;
    }

    public static Config load() throws IOException {
        final var file = getConfigFile();
        return new ObjectMapper().readValue(file, Config.class);
    }
    public void save() {
        final var file = getConfigFile();
        try {
            new ObjectMapper().writeValue(file, this);
        } catch (IOException e) {
            throw new RuntimeException("can't save config", e);
        }
    }

    private static File getConfigFile() {
        final var homeDir = System.getProperty("user.home");
        return new File(homeDir + "/.config/bootdev/gator.json");
    }

    public @NotNull String getLoggedInUser() {
        return loggedInUser;
    }

    public void setLoggedInUser(@NotNull String loggedInUser) {
        this.loggedInUser = loggedInUser;
    }

    public @NotNull String getDatabaseUrl() {
        return databaseUrl;
    }
};
