package com.example.api.steps;

import com.example.qe.api.ApiClient;
import com.example.qe.api.ApiResponse;
import com.sun.net.httpserver.HttpServer;
import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Team-owned steps. The service under test is a tiny in-process server so the
 * example runs anywhere without external systems or test data.
 */
public class HealthSteps {
    private static HttpServer server;
    private static ApiClient apiClient;
    private ApiResponse response;

    @BeforeAll
    public static void startService() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            boolean healthy = exchange.getRequestURI().getPath().equals("/health");
            byte[] body = (healthy ? "healthy" : "not found").getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(healthy ? 200 : 404, body.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.start();
        apiClient = new ApiClient(URI.create("http://127.0.0.1:" + server.getAddress().getPort()));
    }

    @AfterAll
    public static void stopService() {
        if (server != null) {
            server.stop(0);
        }
    }

    @When("the client requests {string}")
    public void requestPath(String path) throws IOException, InterruptedException {
        response = apiClient.get(path);
    }

    @Then("the response status is {int}")
    public void verifyStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode());
    }

    @Then("the response body is {string}")
    public void verifyBody(String expectedBody) {
        assertEquals(expectedBody, response.body());
    }
}
