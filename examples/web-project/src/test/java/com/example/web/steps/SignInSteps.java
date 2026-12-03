package com.example.web.steps;

import com.example.qe.a11y.AccessibilityCheck;
import com.example.qe.ui.DriverFactory;
import com.example.web.pages.SignInPage;
import com.sun.net.httpserver.HttpServer;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Team-owned steps. The page under test is served from the test classpath by a
 * tiny in-process server, so the example needs only a local Chrome browser.
 */
public class SignInSteps {
    private static HttpServer server;
    private static String baseUrl;

    private WebDriver driver;
    private SignInPage page;

    @BeforeAll
    public static void startSite() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (InputStream html = SignInSteps.class.getResourceAsStream("/site/index.html");
                 OutputStream output = exchange.getResponseBody()) {
                byte[] body = html.readAllBytes();
                exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
                exchange.sendResponseHeaders(200, body.length);
                output.write(body);
            }
        });
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterAll
    public static void stopSite() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Before
    public void openBrowser() {
        driver = DriverFactory.create();
    }

    @After
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Given("the sign-in page is open")
    public void openSignInPage() {
        page = new SignInPage(driver).open(baseUrl);
    }

    @When("the user signs in as {string}")
    public void signIn(String username) {
        page.signIn(username, "example-password");
    }

    @Then("the page greets {string}")
    public void verifyGreeting(String username) {
        assertEquals("Welcome, " + username, page.message());
    }

    @Then("the page has no WCAG 2.1 AA violations")
    public void verifyAccessibility() {
        List<String> violations = AccessibilityCheck.wcag21aaViolations(driver);
        assertTrue(violations.isEmpty(), "Accessibility violations:\n" + String.join("\n", violations));
    }
}
