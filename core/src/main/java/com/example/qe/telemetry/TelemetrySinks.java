package com.example.qe.telemetry;

import com.example.qe.core.CoreConfig;

import java.net.URI;
import java.util.Optional;

/** Chooses the telemetry sink from project configuration. */
public final class TelemetrySinks {
    private TelemetrySinks() {
    }

    /**
     * Returns an HTTP sink when {@code stc.telemetry.url} is set, otherwise a no-op sink.
     * The token is read from {@code STC_TELEMETRY_TOKEN}; keep it out of files.
     */
    public static TelemetrySink fromConfig() {
        CoreConfig config = CoreConfig.get();
        Optional<String> url = config.value("stc.telemetry.url");
        if (url.isEmpty()) {
            return new NoOpTelemetrySink();
        }
        return new HttpTelemetrySink(URI.create(url.get()), config.value("stc.telemetry.token").orElse(null));
    }
}
