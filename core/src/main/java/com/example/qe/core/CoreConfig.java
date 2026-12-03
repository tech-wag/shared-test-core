package com.example.qe.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/**
 * Project-level configuration for the shared core.
 *
 * <p>Values are looked up in this order: JVM system property, environment variable,
 * then {@code shared-test-core.properties} on the team project's classpath. The
 * environment variable name is the key in upper case with dots replaced by
 * underscores, so {@code stc.telemetry.url} can be set as {@code STC_TELEMETRY_URL}.
 * Secrets such as tokens belong in environment variables, never in the file.
 */
public final class CoreConfig {
    public static final String FILE_NAME = "shared-test-core.properties";

    private static volatile CoreConfig instance;

    private final Properties file;

    CoreConfig(Properties file) {
        this.file = file;
    }

    public static CoreConfig get() {
        CoreConfig local = instance;
        if (local == null) {
            synchronized (CoreConfig.class) {
                local = instance;
                if (local == null) {
                    local = new CoreConfig(loadFile());
                    instance = local;
                }
            }
        }
        return local;
    }

    public Optional<String> value(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
        }
        if (isBlank(value)) {
            value = file.getProperty(key);
        }
        return isBlank(value) ? Optional.empty() : Optional.of(value.trim());
    }

    public String value(String key, String fallback) {
        return value(key).orElse(fallback);
    }

    public boolean flag(String key, boolean fallback) {
        return value(key).map(Boolean::parseBoolean).orElse(fallback);
    }

    private static Properties loadFile() {
        Properties properties = new Properties();
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) {
            loader = CoreConfig.class.getClassLoader();
        }
        try (InputStream input = loader.getResourceAsStream(FILE_NAME)) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read " + FILE_NAME, exception);
        }
        return properties;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
