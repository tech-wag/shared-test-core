package com.example.qe.telemetry;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Sends scenario results on a background thread so telemetry never slows down or
 * fails a test run. The queue is bounded: when it is full, events are dropped and
 * counted rather than blocking the tests. On close, queued events get a short grace
 * period to finish before the worker stops.
 */
public final class AsyncTelemetryPublisher implements AutoCloseable {
    private static final System.Logger LOGGER = System.getLogger(AsyncTelemetryPublisher.class.getName());

    private final TelemetrySink sink;
    private final ThreadPoolExecutor executor;
    private final Duration closeGracePeriod;
    private final AtomicLong droppedEvents = new AtomicLong();
    private final AtomicLong failedEvents = new AtomicLong();

    public AsyncTelemetryPublisher(TelemetrySink sink, int queueCapacity, Duration closeGracePeriod) {
        this.sink = Objects.requireNonNull(sink, "sink");
        this.closeGracePeriod = Objects.requireNonNull(closeGracePeriod, "closeGracePeriod");
        if (queueCapacity < 1) {
            throw new IllegalArgumentException("queueCapacity must be positive");
        }
        executor = new ThreadPoolExecutor(
                1, 1, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                task -> {
                    Thread thread = new Thread(task, "shared-test-core-telemetry");
                    thread.setDaemon(true);
                    return thread;
                },
                new ThreadPoolExecutor.AbortPolicy());
    }

    /** Queues a result. Returns false if it was dropped because the queue is full or the publisher is closed. */
    public boolean publish(ScenarioResult result) {
        Objects.requireNonNull(result, "result");
        try {
            executor.execute(() -> deliver(result));
            return true;
        } catch (RejectedExecutionException exception) {
            droppedEvents.incrementAndGet();
            return false;
        }
    }

    private void deliver(ScenarioResult result) {
        try {
            sink.publish(result);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            failedEvents.incrementAndGet();
        } catch (Exception exception) {
            failedEvents.incrementAndGet();
            LOGGER.log(System.Logger.Level.WARNING, "Telemetry delivery failed: " + exception.getMessage());
        }
    }

    public long droppedEventCount() {
        return droppedEvents.get();
    }

    public long failedEventCount() {
        return failedEvents.get();
    }

    @Override
    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(closeGracePeriod.toMillis(), TimeUnit.MILLISECONDS)) {
                int abandoned = executor.shutdownNow().size();
                droppedEvents.addAndGet(abandoned);
                LOGGER.log(System.Logger.Level.WARNING,
                        "Telemetry grace period ended; " + abandoned + " queued event(s) were not sent");
            }
        } catch (InterruptedException exception) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
