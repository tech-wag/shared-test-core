package com.example.qe.telemetry;

import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpTelemetrySinkTest {
    @Test
    void acceptsHttpsEndpoints() {
        assertDoesNotThrow(() -> HttpTelemetrySink.requireSecure(URI.create("https://telemetry.example.com/events")));
    }

    @Test
    void acceptsPlainHttpOnlyForLocalhost() {
        assertDoesNotThrow(() -> HttpTelemetrySink.requireSecure(URI.create("http://localhost:8080/events")));
        assertDoesNotThrow(() -> HttpTelemetrySink.requireSecure(URI.create("http://127.0.0.1:8080/events")));
        assertThrows(IllegalArgumentException.class,
                () -> HttpTelemetrySink.requireSecure(URI.create("http://telemetry.example.com/events")));
    }

    @Test
    void rejectsOtherSchemes() {
        assertThrows(IllegalArgumentException.class,
                () -> HttpTelemetrySink.requireSecure(URI.create("ftp://telemetry.example.com/events")));
    }
}
