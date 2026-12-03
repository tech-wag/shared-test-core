package com.example.qe.telemetry;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AsyncTelemetryPublisherTest {
    private static ScenarioResult result(String id) {
        return new ScenarioResult("team", "project", "run", id, "features/a.feature", null, "PASSED", 5, Instant.now());
    }

    @Test
    void deliversQueuedEventsBeforeCloseReturns() {
        List<String> delivered = new CopyOnWriteArrayList<>();
        TelemetrySink slowSink = r -> {
            Thread.sleep(50);
            delivered.add(r.scenarioId());
        };
        try (AsyncTelemetryPublisher publisher = new AsyncTelemetryPublisher(slowSink, 10, Duration.ofSeconds(5))) {
            for (int i = 0; i < 3; i++) {
                assertTrue(publisher.publish(result("s" + i)));
            }
        }
        assertEquals(List.of("s0", "s1", "s2"), delivered);
    }

    @Test
    void dropsInsteadOfBlockingWhenQueueIsFull() throws InterruptedException {
        CountDownLatch release = new CountDownLatch(1);
        TelemetrySink blockedSink = r -> release.await(5, TimeUnit.SECONDS);
        AsyncTelemetryPublisher publisher = new AsyncTelemetryPublisher(blockedSink, 1, Duration.ofSeconds(5));
        publisher.publish(result("running"));
        Thread.sleep(100); // let the worker take the first event
        assertTrue(publisher.publish(result("queued")));
        assertFalse(publisher.publish(result("dropped")));
        assertEquals(1, publisher.droppedEventCount());
        release.countDown();
        publisher.close();
    }

    @Test
    void sinkFailuresNeverReachTheCaller() {
        TelemetrySink failingSink = r -> {
            throw new IllegalStateException("endpoint down");
        };
        try (AsyncTelemetryPublisher publisher = new AsyncTelemetryPublisher(failingSink, 4, Duration.ofSeconds(5))) {
            assertTrue(publisher.publish(result("s1")));
        }
    }
}
