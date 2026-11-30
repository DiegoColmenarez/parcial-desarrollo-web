package com.jcaa.usersmanagement.infrastructure.config;

public final class Env {

    private Env() {}

    public static String required(final String name) {
        final String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta la variable de entorno obligatoria: " + name);
        }
        return value;
    }

    public static String optional(final String name, final String defaultValue) {
        final String value = System.getenv(name);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}