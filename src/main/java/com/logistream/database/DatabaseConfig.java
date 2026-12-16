package com.logistream.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class DatabaseConfig {
    private static final Map<String, String> DOTENV = loadDotEnv();

    private DatabaseConfig() {}

    public static final String URL = setting("LOGISTREAM_DB_URL",
            "jdbc:mysql://localhost:3306/logistream_final_db?useSSL=false&serverTimezone=UTC");
    public static final String USER = setting("LOGISTREAM_DB_USER", "");
    public static final String PASSWORD = setting("LOGISTREAM_DB_PASSWORD", "");

    // Environment variables take precedence; .env is for local development only.
    private static String setting(String key, String fallback) {
        return System.getenv().getOrDefault(key, DOTENV.getOrDefault(key, fallback));
    }

    private static Map<String, String> loadDotEnv() {
        Map<String, String> values = new HashMap<>();
        Path file = Path.of(".env");
        if (!Files.isRegularFile(file)) return values;
        try {
            for (String line : Files.readAllLines(file)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                int separator = trimmed.indexOf('=');
                if (separator <= 0) continue;
                String key = trimmed.substring(0, separator).trim();
                String value = trimmed.substring(separator + 1).trim();
                if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                values.put(key, value);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Could not read local .env file: " + e.getMessage());
        }
        return values;
    }
}
