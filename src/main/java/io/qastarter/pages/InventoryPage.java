package io.qastarter.pages;

import io.qameta.allure.Step;
import io.qastarter.pages.components.Header;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;

public class InventoryPage extends BasePage {

    private static final By CONTAINER = testId("inventory-container");
    private static final By ITEM_NAMES = testId("inventory-item-name");
    private static final By ITEM_PRICES = testId("inventory-item-price");
    private static final By SORT = testId("product-sort-container");
    private static final By TITLE = testId("title");

    /** Sort options exposed by the product dropdown, keyed by their option value. */
    public enum SortOption {
        NAME_A_TO_Z("az"), NAME_Z_TO_A("za"), PRICE_LOW_TO_HIGH("lohi"), PRICE_HIGH_TO_LOW("hilo");

        private final String value;

        SortOption(String value) {
            this.value = value;
        }
    }

    private final Header header;

    public InventoryPage(WebDriver driver) {
        super(driver);
        this.header = new Header(driver);
    }

    public InventoryPage waitUntilLoaded() {
        waitForUrlContaining("/inventory.html");
        visible(CONTAINER);
        return this;
    }

    public Header header() {
        return header;
    }

    public String title() {
        return text(TITLE);
    }

    public List<String> productNames() {
        visible(CONTAINER);
        return driver.findElements(ITEM_NAMES).stream().map(WebElement::getText).map(String::trim).toList();
    }

    public List<BigDecimal> productPrices() {
        visible(CONTAINER);
        return driver.findElements(ITEM_PRICES).stream()
                .map(e -> new BigDecimal(e.getText().replace("$", "").trim()))
                .toList();
    }

    @Step("Sort products by {option}")
    public InventoryPage sortBy(SortOption option) {
        new Select(visible(SORT)).selectByValue(option.value);
        return this;
    }

    @Step("Add '{productName}' to cart")
    public InventoryPage addToCart(String productName) {
        int before = header.cartCount();
        click(testId("add-to-cart-" + slug(productName)));
        wait.until(d -> header.cartCount() == before + 1);
        return this;
    }

    @Step("Remove '{productName}' from cart on inventory page")
    public InventoryPage removeFromCart(String productName) {
        int before = header.cartCount();
        click(testId("remove-" + slug(productName)));
        wait.until(d -> header.cartCount() == before - 1);
        return this;
    }

    public boolean isInCart(String productName) {
        return isDisplayed(testId("remove-" + slug(productName)));
    }

    /** Mirrors how the app builds its data-test ids: lower-case, spaces become dashes. */
    static String slug(String productName) {
        return productName.trim().toLowerCase().replaceAll("\\s+", "-");
    }
}
