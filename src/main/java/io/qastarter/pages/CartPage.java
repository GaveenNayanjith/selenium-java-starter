package io.qastarter.pages;

import io.qameta.allure.Step;
import io.qastarter.pages.components.Header;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class CartPage extends BasePage {

    private static final By CONTAINER = testId("cart-contents-container");
    private static final By ITEM_NAMES = testId("inventory-item-name");
    private static final By CHECKOUT = testId("checkout");
    private static final By CONTINUE_SHOPPING = testId("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage waitUntilLoaded() {
        waitForUrlContaining("/cart.html");
        visible(CONTAINER);
        return this;
    }

    public Header header() {
        return new Header(driver);
    }

    public List<String> itemNames() {
        visible(CONTAINER);
        return driver.findElements(ITEM_NAMES).stream().map(WebElement::getText).map(String::trim).toList();
    }

    @Step("Remove '{productName}' from cart page")
    public CartPage remove(String productName) {
        By button = testId("remove-" + InventoryPage.slug(productName));
        click(button);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(button));
        return this;
    }

    @Step("Continue shopping")
    public InventoryPage continueShopping() {
        click(CONTINUE_SHOPPING);
        return new InventoryPage(driver).waitUntilLoaded();
    }

    @Step("Proceed to checkout")
    public CheckoutInfoPage checkout() {
        click(CHECKOUT);
        return new CheckoutInfoPage(driver).waitUntilLoaded();
    }
}
