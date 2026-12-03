package com.example.qe.telemetry;

public final class NoOpTelemetrySink implements TelemetrySink {
    @Override
    public void publish(ScenarioResult result) {
        // Telemetry not configured: the local Cucumber report remains the run record.
    }
}
