package com.example.qe.telemetry;

import java.time.Instant;
import java.util.Objects;

/**
 * One scenario outcome sent to central telemetry.
 *
 * <p>Deliberately small: identifiers, outcome, duration and time. Step arguments,
 * response bodies and exception text are never included. The scenario name is
 * optional ({@code null} unless {@code stc.telemetry.include-scenario-name=true}),
 * because names can contain data that should not leave the project.
 */
public record ScenarioResult(
        String teamId,
        String projectId,
        String runId,
        String scenarioId,
        String featureUri,
        String scenarioName,
        String outcome,
        long durationMillis,
        Instant completedAt) {

    public ScenarioResult {
        Objects.requireNonNull(teamId, "teamId");
        Objects.requireNonNull(projectId, "projectId");
        Objects.requireNonNull(runId, "runId");
        Objects.requireNonNull(scenarioId, "scenarioId");
        Objects.requireNonNull(featureUri, "featureUri");
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(completedAt, "completedAt");
        if (durationMillis < 0) {
            throw new IllegalArgumentException("durationMillis must not be negative");
        }
    }

    /** Serializes this result as a compact JSON object. */
    public String toJson() {
        StringBuilder json = new StringBuilder(256).append('{');
        field(json, "teamId", teamId).append(',');
        field(json, "projectId", projectId).append(',');
        field(json, "runId", runId).append(',');
        field(json, "scenarioId", scenarioId).append(',');
        field(json, "featureUri", featureUri).append(',');
        if (scenarioName != null) {
            field(json, "scenarioName", scenarioName).append(',');
        }
        field(json, "outcome", outcome).append(',');
        json.append("\"durationMillis\":").append(durationMillis).append(',');
        field(json, "completedAt", completedAt.toString());
        return json.append('}').toString();
    }

    private static StringBuilder field(StringBuilder json, String name, String value) {
        return json.append('"').append(name).append("\":\"").append(escape(value)).append('"');
    }

    static String escape(String value) {
        StringBuilder out = new StringBuilder(value.length() + 8);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.toString();
    }
}
