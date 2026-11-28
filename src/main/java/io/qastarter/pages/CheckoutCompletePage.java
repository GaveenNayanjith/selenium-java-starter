package io.qastarter.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {

    private static final By HEADER = testId("complete-header");
    private static final By BACK_HOME = testId("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public CheckoutCompletePage waitUntilLoaded() {
        waitForUrlContaining("/checkout-complete.html");
        visible(HEADER);
        return this;
    }

    public String confirmationHeader() {
        return text(HEADER);
    }

    @Step("Back to products")
    public InventoryPage backHome() {
        click(BACK_HOME);
        return new InventoryPage(driver).waitUntilLoaded();
    }
}
