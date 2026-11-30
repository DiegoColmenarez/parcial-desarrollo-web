package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import com.jcaa.usersmanagement.infrastructure.config.Env;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;

public final class DataSourceFactory {

    private static final String DEFAULT_SSL_MODE = "REQUIRED";

    private DataSourceFactory() {
    }

    public static DataSource fromEnv() {
        final DatabaseConfig config =
                new DatabaseConfig(
                        Env.required("DB_HOST"),
                        Integer.parseInt(Env.required("DB_PORT")),
                        Env.required("DB_NAME"),
                        Env.required("DB_USERNAME"),
                        Env.required("DB_PASSWORD"),
                        Env.optional("DB_SSL_MODE", DEFAULT_SSL_MODE));

        final HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(config.buildJdbcUrl());
        hikariConfig.setUsername(config.username());
        hikariConfig.setPassword(config.password());
        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setMinimumIdle(2);
        hikariConfig.setConnectionTimeout(30_000);
        return new HikariDataSource(hikariConfig);
    }
}