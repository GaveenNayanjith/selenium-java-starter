package io.qastarter.pages;

import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Fast, browser-free checks of page-object helper logic. */
public class PageHelpersTest {

    @Test(groups = "unit")
    public void moneyIsParsedExactlyFromLabels() {
        assertThat(CheckoutOverviewPage.money("Item total: $47.97")).isEqualByComparingTo(new BigDecimal("47.97"));
        assertThat(CheckoutOverviewPage.money("$0.01")).isEqualByComparingTo("0.01");
    }

    @Test(groups = "unit")
    public void labelWithoutAmountFailsLoudly() {
        assertThatThrownBy(() -> CheckoutOverviewPage.money("Total: n/a"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Total: n/a");
    }

    @Test(groups = "unit")
    public void productSlugMatchesAppTestIds() {
        assertThat(InventoryPage.slug("Sauce Labs Bolt T-Shirt")).isEqualTo("sauce-labs-bolt-t-shirt");
        assertThat(InventoryPage.slug("Test.allTheThings() T-Shirt (Red)")).isEqualTo("test.allthethings()-t-shirt-(red)");
    }
}
