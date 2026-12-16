package com.logistream.common;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;

public final class AppLogger {
    private static final Path LOG = Path.of("logs", "logistream.log");
    private AppLogger() {}
    public static synchronized void log(String message) {
        try {
            Files.createDirectories(LOG.getParent());
            Files.writeString(LOG, LocalDateTime.now() + " | " + message + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            System.err.println("Could not write log: " + ex.getMessage());
        }
    }
}
