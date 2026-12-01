package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Env {

    private static final Map<String, String> FILE_VALUES = loadFiles(".env", "/etc/secrets/.env");

    private Env() {}

    public static String required(final String name) {
        final String value = get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta la variable de configuracion obligatoria: " + name);
        }
        return value;
    }

    public static String optional(final String name, final String defaultValue) {
        final String value = get(name);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    private static String get(final String name) {
        final String fromSystem = System.getenv(name);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem;
        }
        return FILE_VALUES.get(name);
    }

    private static Map<String, String> loadFiles(final String... paths) {
        final Map<String, String> values = new HashMap<>();
        for (final String path : paths) {
            final Path file = Path.of(path);
            if (Files.isRegularFile(file)) {
                parseInto(values, file);
            }
        }
        return values;
    }

    private static void parseInto(final Map<String, String> values, final Path file) {
        final List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (final IOException exception) {
            throw new IllegalStateException("No se pudo leer el archivo " + file, exception);
        }
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).trim();
            }
            final int separator = line.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            final String key = line.substring(0, separator).trim();
            final String value = unquote(line.substring(separator + 1).trim());
            values.putIfAbsent(key, value);
        }
    }

    private static String unquote(final String value) {
        if (value.length() >= 2
                && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}