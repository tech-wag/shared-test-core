package com.example.qe.telemetry;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScenarioResultTest {
    private static final Instant AT = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void omitsScenarioNameWhenNotIncluded() {
        String json = result(null).toJson();
        assertFalse(json.contains("scenarioName"));
        assertTrue(json.contains("\"outcome\":\"PASSED\""));
        assertTrue(json.contains("\"durationMillis\":12"));
        assertTrue(json.contains("\"completedAt\":\"2026-01-01T00:00:00Z\""));
    }

    @Test
    void escapesSpecialCharacters() {
        assertEquals("a\\\"b\\\\c\\nd\\u0001", ScenarioResult.escape("a\"b\\c\nd\u0001"));
        assertTrue(result("say \"hi\"").toJson().contains("\"scenarioName\":\"say \\\"hi\\\"\""));
    }

    @Test
    void rejectsNegativeDuration() {
        assertThrows(IllegalArgumentException.class, () -> new ScenarioResult(
                "team", "project", "run", "id", "features/a.feature", null, "PASSED", -1, AT));
    }

    private static ScenarioResult result(String name) {
        return new ScenarioResult("team", "project", "run", "id", "features/a.feature", name, "PASSED", 12, AT);
    }
}
