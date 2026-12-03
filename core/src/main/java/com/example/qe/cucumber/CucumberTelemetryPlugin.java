package com.example.qe.cucumber;

import com.example.qe.core.CoreConfig;
import com.example.qe.core.Modules;
import com.example.qe.telemetry.AsyncTelemetryPublisher;
import com.example.qe.telemetry.NoOpTelemetrySink;
import com.example.qe.telemetry.ScenarioResult;
import com.example.qe.telemetry.TelemetrySink;
import com.example.qe.telemetry.TelemetrySinks;
import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestRunFinished;

import java.time.Duration;
import java.time.Instant;

/**
 * Cucumber plugin that reports each scenario's outcome to central telemetry.
 *
 * <p>Register it with {@code cucumber.plugin=com.example.qe.cucumber.CucumberTelemetryPlugin}.
 * It does nothing unless the {@code telemetry} module is enabled, and it never
 * changes a test result.
 */
public final class CucumberTelemetryPlugin implements ConcurrentEventListener {
    private final AsyncTelemetryPublisher publisher;
    private final String teamId;
    private final String projectId;
    private final String runId;
    private final boolean includeScenarioName;

    public CucumberTelemetryPlugin() {
        CoreConfig config = CoreConfig.get();
        TelemetrySink sink = Modules.fromConfig().isEnabled(Modules.TELEMETRY)
                ? TelemetrySinks.fromConfig()
                : new NoOpTelemetrySink();
        publisher = new AsyncTelemetryPublisher(sink, 256, Duration.ofSeconds(5));
        teamId = config.value("stc.team.id", "unknown-team");
        projectId = config.value("stc.project.id", "unknown-project");
        runId = config.value("stc.run.id", "local");
        includeScenarioName = config.flag("stc.telemetry.include-scenario-name", false);
    }

    @Override
    public void setEventPublisher(EventPublisher eventPublisher) {
        eventPublisher.registerHandlerFor(TestCaseFinished.class, this::onTestCaseFinished);
        eventPublisher.registerHandlerFor(TestRunFinished.class, event -> publisher.close());
    }

    private void onTestCaseFinished(TestCaseFinished event) {
        var testCase = event.getTestCase();
        var result = event.getResult();
        publisher.publish(new ScenarioResult(
                teamId,
                projectId,
                runId,
                testCase.getId().toString(),
                testCase.getUri().toString(),
                includeScenarioName ? testCase.getName() : null,
                result.getStatus().name(),
                result.getDuration().toMillis(),
                Instant.now()));
    }
}
