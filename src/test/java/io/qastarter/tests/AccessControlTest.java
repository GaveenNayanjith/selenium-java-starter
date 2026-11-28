package io.qastarter.tests;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qastarter.config.Config;
import io.qastarter.pages.LoginPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Access control")
public class AccessControlTest extends BaseTest {

    @DataProvider(name = "protectedPages", parallel = true)
    public Object[][] protectedPages() {
        return new Object[][]{
                {"/inventory.html"},
                {"/cart.html"},
                {"/checkout-step-one.html"},
                {"/checkout-step-two.html"},
                {"/checkout-complete.html"},
        };
    }

    @Test(groups = {"smoke", "regression"}, dataProvider = "protectedPages")
    @Severity(SeverityLevel.CRITICAL)
    public void protectedPageRedirectsAnonymousUserToLogin(String path) {
        driver().get(Config.baseUrl() + path);
        LoginPage login = new LoginPage(driver());

        assertThat(login.errorMessage())
                .isEqualTo("Epic sadface: You can only access '" + path + "' when you are logged in.");
        assertThat(login.isLoaded()).isTrue();
    }

    @Test(groups = "regression")
    public void loggedOutUserCannotUseBackButtonToReturn() {
        loginAsStandardUser().header().logout();

        driver().navigate().back();
        LoginPage login = new LoginPage(driver());

        assertThat(login.errorMessage()).contains("when you are logged in");
    }
}
