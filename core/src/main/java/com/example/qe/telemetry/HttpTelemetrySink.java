package com.example.qe.telemetry;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Posts one JSON object per scenario to a team-owned telemetry endpoint.
 *
 * <p>The endpoint must use HTTPS. Plain HTTP is accepted only for a local
 * endpoint (localhost or 127.0.0.1), so a bearer token is never sent unencrypted
 * over a network.
 */
public final class HttpTelemetrySink implements TelemetrySink {
    private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1", "::1", "[::1]");

    private final URI endpoint;
    private final String token;
    private final HttpClient client;

    public HttpTelemetrySink(URI endpoint, String token) {
        this.endpoint = requireSecure(Objects.requireNonNull(endpoint, "endpoint"));
        this.token = token;
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    }

    static URI requireSecure(URI endpoint) {
        String scheme = endpoint.getScheme() == null ? "" : endpoint.getScheme().toLowerCase(Locale.ROOT);
        String host = endpoint.getHost() == null ? "" : endpoint.getHost().toLowerCase(Locale.ROOT);
        if (scheme.equals("https")) {
            return endpoint;
        }
        if (scheme.equals("http") && LOCAL_HOSTS.contains(host)) {
            return endpoint;
        }
        throw new IllegalArgumentException(
                "Telemetry endpoint must use https (plain http is allowed only for localhost): " + endpoint);
    }

    @Override
    public void publish(ScenarioResult result) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(endpoint)
                .timeout(Duration.ofSeconds(3))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(result.toJson(), StandardCharsets.UTF_8));
        if (token != null && !token.isBlank()) {
            request.header("Authorization", "Bearer " + token);
        }
        HttpResponse<Void> response = client.send(request.build(), HttpResponse.BodyHandlers.discarding());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Telemetry endpoint returned HTTP " + response.statusCode());
        }
    }
}
