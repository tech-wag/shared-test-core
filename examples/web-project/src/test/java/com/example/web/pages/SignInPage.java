package com.example.web.pages;

import com.example.qe.ui.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page object owned by the team: locators for this page live here and nowhere else. */
public class SignInPage extends BasePage {
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.id("submit");
    private static final By MESSAGE = By.id("message");

    public SignInPage(WebDriver driver) {
        super(driver);
    }

    public SignInPage open(String baseUrl) {
        driver.get(baseUrl + "/");
        visible(USERNAME);
        return this;
    }

    public void signIn(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(SUBMIT);
    }

    public String message() {
        return text(MESSAGE);
    }
}
