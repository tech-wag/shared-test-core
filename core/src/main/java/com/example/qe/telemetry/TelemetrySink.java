package com.example.qe.telemetry;

/** Destination for scenario results. Implementations may block; they are always called off the test thread. */
public interface TelemetrySink {
    void publish(ScenarioResult result) throws Exception;
}
