package io.qastarter.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qastarter.data.Products;
import io.qastarter.model.Customer;
import io.qastarter.pages.CartPage;
import io.qastarter.pages.CheckoutCompletePage;
import io.qastarter.pages.CheckoutInfoPage;
import io.qastarter.pages.CheckoutOverviewPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Checkout")
public class CheckoutTest extends BaseTest {

    /** Tax rate the demo shop applies. For a client app this belongs in test data or config. */
    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    private CheckoutInfoPage checkoutWith(String... products) {
        var inventory = loginAsStandardUser();
        for (String p : products) {
            inventory.addToCart(p);
        }
        return inventory.header().openCart().checkout();
    }

    @Test(groups = {"smoke", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("Happy path: two items, customer details, finish, confirmation, cart emptied")
    public void userCanCompleteAnOrder() {
        CheckoutCompletePage complete = checkoutWith(Products.BACKPACK, Products.BOLT_TSHIRT)
                .fill(Customer.sample())
                .continueToOverview()
                .finish();

        assertThat(complete.confirmationHeader()).isEqualTo("Thank you for your order!");
        assertThat(complete.backHome().header().cartCount()).isZero();
    }

    @Test(groups = "regression")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Subtotal equals the sum of line items; tax is 8% rounded half-up; total = subtotal + tax")
    public void orderTotalsAreCalculatedCorrectly() {
        CheckoutOverviewPage overview = checkoutWith(Products.BACKPACK, Products.BIKE_LIGHT, Products.ONESIE)
                .fill(Customer.sample())
                .continueToOverview();

        BigDecimal expectedSubtotal = overview.itemPrices().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expectedTax = expectedSubtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);

        assertThat(overview.subtotal()).isEqualByComparingTo(expectedSubtotal);
        assertThat(overview.subtotal()).isEqualByComparingTo("47.97");
        assertThat(overview.tax()).isEqualByComparingTo(expectedTax);
        assertThat(overview.total()).isEqualByComparingTo(expectedSubtotal.add(expectedTax));
    }

    @DataProvider(name = "missingFields", parallel = true)
    public Object[][] missingFields() {
        Customer valid = Customer.sample();
        return new Object[][]{
                {"all fields empty",    new Customer("", "", ""),     "Error: First Name is required"},
                {"first name missing",  valid.withFirstName(""),      "Error: First Name is required"},
                {"last name missing",   valid.withLastName(""),       "Error: Last Name is required"},
                {"postal code missing", valid.withPostalCode(""),     "Error: Postal Code is required"},
        };
    }

    @Test(groups = "regression", dataProvider = "missingFields")
    @Severity(SeverityLevel.CRITICAL)
    public void requiredCustomerFieldsAreValidated(String caseName, Customer customer, String expectedError) {
        CheckoutInfoPage info = checkoutWith(Products.ONESIE)
                .fill(customer)
                .continueExpectingError();

        assertThat(info.errorMessage()).as(caseName).isEqualTo(expectedError);
    }

    @DataProvider(name = "boundaryCustomers", parallel = true)
    public Object[][] boundaryCustomers() {
        return new Object[][]{
                {"single-character fields", new Customer("A", "B", "1")},
                {"long fields (100 chars)", new Customer("F".repeat(100), "L".repeat(100), "9".repeat(100))},
                {"unicode and punctuation", new Customer("José", "O'Brien-Núñez", "SW1A 1AA")},
        };
    }

    @Test(groups = "regression", dataProvider = "boundaryCustomers")
    @Description("Boundary inputs that the form should accept")
    public void boundaryCustomerDetailsAreAccepted(String caseName, Customer customer) {
        CheckoutOverviewPage overview = checkoutWith(Products.ONESIE)
                .fill(customer)
                .continueToOverview();

        assertThat(overview.currentUrl()).as(caseName).endsWith("/checkout-step-two.html");
    }

    @Test(groups = "regression")
    public void cancellingCheckoutReturnsToCartWithItemsKept() {
        CartPage cart = checkoutWith(Products.BACKPACK).cancel();

        assertThat(cart.itemNames()).containsExactly(Products.BACKPACK);
    }
}
