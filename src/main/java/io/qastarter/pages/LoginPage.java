package io.qastarter.pages;

import io.qameta.allure.Step;
import io.qastarter.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = testId("username");
    private static final By PASSWORD = testId("password");
    private static final By LOGIN_BUTTON = testId("login-button");
    private static final By ERROR = testId("error");
    private static final By ERROR_CLOSE = testId("error-button");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open login page")
    public LoginPage open() {
        driver.get(Config.baseUrl() + "/");
        visible(LOGIN_BUTTON);
        return this;
    }

    @Step("Log in as '{username}'")
    public InventoryPage loginAs(String username, String password) {
        submit(username, password);
        return new InventoryPage(driver).waitUntilLoaded();
    }

    /** Submits the form without asserting where it lands; used by negative tests. */
    @Step("Submit login form with username '{username}'")
    public LoginPage submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
        return this;
    }

    public String errorMessage() {
        return text(ERROR);
    }

    public boolean isErrorShown() {
        return isDisplayed(ERROR);
    }

    @Step("Dismiss login error")
    public LoginPage dismissError() {
        click(ERROR_CLOSE);
        wait.until(d -> !isErrorShown());
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(LOGIN_BUTTON);
    }
}
