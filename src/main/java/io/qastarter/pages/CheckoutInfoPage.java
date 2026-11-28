package io.qastarter.pages;

import io.qameta.allure.Step;
import io.qastarter.model.Customer;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Checkout step one: customer information form. */
public class CheckoutInfoPage extends BasePage {

    private static final By FIRST_NAME = testId("firstName");
    private static final By LAST_NAME = testId("lastName");
    private static final By POSTAL_CODE = testId("postalCode");
    private static final By CONTINUE = testId("continue");
    private static final By CANCEL = testId("cancel");
    private static final By ERROR = testId("error");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutInfoPage waitUntilLoaded() {
        waitForUrlContaining("/checkout-step-one.html");
        visible(FIRST_NAME);
        return this;
    }

    @Step("Fill customer details: {customer}")
    public CheckoutInfoPage fill(Customer customer) {
        type(FIRST_NAME, customer.firstName());
        type(LAST_NAME, customer.lastName());
        type(POSTAL_CODE, customer.postalCode());
        return this;
    }

    @Step("Continue to overview")
    public CheckoutOverviewPage continueToOverview() {
        click(CONTINUE);
        return new CheckoutOverviewPage(driver).waitUntilLoaded();
    }

    /** Clicks continue and stays on this page; used by validation tests. */
    @Step("Continue expecting a validation error")
    public CheckoutInfoPage continueExpectingError() {
        click(CONTINUE);
        visible(ERROR);
        return this;
    }

    public String errorMessage() {
        return text(ERROR);
    }

    @Step("Cancel checkout")
    public CartPage cancel() {
        click(CANCEL);
        return new CartPage(driver).waitUntilLoaded();
    }
}
