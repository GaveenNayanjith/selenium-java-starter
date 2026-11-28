package io.qastarter.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qastarter.data.Users;
import io.qastarter.pages.InventoryPage;
import io.qastarter.pages.LoginPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Authentication")
public class LoginTest extends BaseTest {

    private static final String NO_MATCH = "Epic sadface: Username and password do not match any user in this service";

    @Test(groups = {"smoke", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("A valid user lands on the product catalogue")
    public void validUserCanLogIn() {
        InventoryPage inventory = loginAsStandardUser();

        assertThat(inventory.title()).isEqualTo("Products");
        assertThat(inventory.currentUrl()).endsWith("/inventory.html");
    }

    @Test(groups = "regression")
    @Severity(SeverityLevel.CRITICAL)
    public void lockedOutUserIsRejected() {
        LoginPage login = openLogin().submit(Users.lockedOut(), Users.password());

        assertThat(login.errorMessage()).isEqualTo("Epic sadface: Sorry, this user has been locked out.");
        assertThat(login.currentUrl()).doesNotContain("inventory");
    }

    @DataProvider(name = "invalidCredentials", parallel = true)
    public Object[][] invalidCredentials() {
        String valid = Users.standard();
        String pwd = Users.password();
        return new Object[][]{
                // description,                        username,             password,          expected error
                {"empty username and password",        "",                   "",                "Epic sadface: Username is required"},
                {"empty username",                     "",                   pwd,               "Epic sadface: Username is required"},
                {"empty password",                     valid,                "",                "Epic sadface: Password is required"},
                {"wrong password",                     valid,                "wrong_password",  NO_MATCH},
                {"unknown user",                       "no_such_user",       pwd,               NO_MATCH},
                // Boundary / edge cases
                {"username wrong case",                valid.toUpperCase(),  pwd,               NO_MATCH},
                {"password wrong case",                valid,                pwd.toUpperCase(), NO_MATCH},
                {"password with trailing space",       valid,                pwd + " ",         NO_MATCH},
                {"password one char short",            valid,                pwd.substring(0, pwd.length() - 1), NO_MATCH},
                {"very long username (256 chars)",     "a".repeat(256),      pwd,               NO_MATCH},
                {"SQL-injection style input",          "' OR '1'='1",        "' OR '1'='1",     NO_MATCH},
        };
    }

    @Test(groups = "regression", dataProvider = "invalidCredentials")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Invalid, empty and boundary credentials show the right error and never log in")
    public void invalidCredentialsAreRejected(String caseName, String username, String password, String expectedError) {
        LoginPage login = openLogin().submit(username, password);

        assertThat(login.errorMessage()).as(caseName).isEqualTo(expectedError);
        assertThat(login.currentUrl()).as(caseName).doesNotContain("inventory");
    }

    @Test(groups = "regression")
    public void errorMessageCanBeDismissed() {
        LoginPage login = openLogin().submit("", "");
        assertThat(login.isErrorShown()).isTrue();

        login.dismissError();

        assertThat(login.isErrorShown()).isFalse();
    }

    @Test(groups = "regression")
    @Severity(SeverityLevel.CRITICAL)
    public void userCanLogOut() {
        LoginPage login = loginAsStandardUser().header().logout();

        assertThat(login.isLoaded()).isTrue();
    }
}
