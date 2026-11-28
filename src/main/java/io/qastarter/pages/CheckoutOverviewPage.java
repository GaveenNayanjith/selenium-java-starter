package io.qastarter.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Checkout step two: order summary with subtotal, tax and total. */
public class CheckoutOverviewPage extends BasePage {

    private static final By CONTAINER = testId("checkout-summary-container");
    private static final By ITEM_PRICES = testId("inventory-item-price");
    private static final By SUBTOTAL = testId("subtotal-label");
    private static final By TAX = testId("tax-label");
    private static final By TOTAL = testId("total-label");
    private static final By FINISH = testId("finish");
    private static final Pattern MONEY = Pattern.compile("\\$(\\d+\\.\\d{2})");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutOverviewPage waitUntilLoaded() {
        waitForUrlContaining("/checkout-step-two.html");
        visible(CONTAINER);
        return this;
    }

    public List<BigDecimal> itemPrices() {
        return driver.findElements(ITEM_PRICES).stream().map(e -> money(e.getText())).toList();
    }

    public BigDecimal subtotal() {
        return money(text(SUBTOTAL));
    }

    public BigDecimal tax() {
        return money(text(TAX));
    }

    public BigDecimal total() {
        return money(text(TOTAL));
    }

    @Step("Finish order")
    public CheckoutCompletePage finish() {
        click(FINISH);
        return new CheckoutCompletePage(driver).waitUntilLoaded();
    }

    /** Parses "$12.34" or "Item total: $12.34" into an exact decimal (never use double for money). */
    static BigDecimal money(String label) {
        Matcher m = MONEY.matcher(label);
        if (!m.find()) {
            throw new IllegalStateException("No money amount found in '" + label + "'");
        }
        return new BigDecimal(m.group(1));
    }
}
