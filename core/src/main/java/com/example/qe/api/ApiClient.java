package com.example.qe.api;

import com.example.qe.core.Modules;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;

/** Minimal HTTP client for API scenarios. Requires the {@code api} module. */
public final class ApiClient {
    private final URI baseUri;
    private final HttpClient client;

    public ApiClient(URI baseUri) {
        this(baseUri, Modules.fromConfig());
    }

    ApiClient(URI baseUri, Modules modules) {
        modules.require(Modules.API);
        this.baseUri = Objects.requireNonNull(baseUri, "baseUri");
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    }

    public ApiResponse get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve(path))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return new ApiResponse(response.statusCode(), response.body());
    }
}
