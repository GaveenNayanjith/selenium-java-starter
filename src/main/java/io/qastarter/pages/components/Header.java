package io.qastarter.pages.components;

import io.qameta.allure.Step;
import io.qastarter.pages.BasePage;
import io.qastarter.pages.CartPage;
import io.qastarter.pages.LoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Header shown on every logged-in page: cart badge, cart link and the side menu. */
public class Header extends BasePage {

    private static final By CART_LINK = testId("shopping-cart-link");
    private static final By CART_BADGE = testId("shopping-cart-badge");
    private static final By MENU_OPEN = By.id("react-burger-menu-btn"); // the img inside it intercepts clicks
    private static final By LOGOUT = testId("logout-sidebar-link");

    public Header(WebDriver driver) {
        super(driver);
    }

    /** Number shown on the cart badge; 0 when the badge is absent. */
    public int cartCount() {
        return isDisplayed(CART_BADGE) ? Integer.parseInt(text(CART_BADGE)) : 0;
    }

    @Step("Open cart")
    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver).waitUntilLoaded();
    }

    @Step("Log out")
    public LoginPage logout() {
        click(MENU_OPEN);
        click(LOGOUT);
        LoginPage login = new LoginPage(driver);
        wait.until(d -> login.isLoaded());
        return login;
    }
}
