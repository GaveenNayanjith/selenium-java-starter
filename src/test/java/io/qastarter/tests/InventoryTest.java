package io.qastarter.tests;

import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qastarter.data.Products;
import io.qastarter.pages.InventoryPage;
import io.qastarter.pages.InventoryPage.SortOption;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Product catalogue")
public class InventoryTest extends BaseTest {

    @Test(groups = {"smoke", "regression"})
    public void catalogueShowsAllProductsWithPrices() {
        InventoryPage inventory = loginAsStandardUser();

        assertThat(inventory.productNames()).hasSize(Products.CATALOGUE_SIZE).doesNotHaveDuplicates();
        assertThat(inventory.productPrices()).allSatisfy(p -> assertThat(p).isPositive());
    }

    @Test(groups = "regression")
    public void defaultSortIsNameAscending() {
        List<String> names = loginAsStandardUser().productNames();

        assertThat(names).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
    }

    @Test(groups = "regression")
    public void sortByNameDescending() {
        List<String> names = loginAsStandardUser().sortBy(SortOption.NAME_Z_TO_A).productNames();

        assertThat(names).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER.reversed());
    }

    @Test(groups = "regression")
    @Severity(SeverityLevel.CRITICAL)
    public void sortByPriceLowToHigh() {
        List<BigDecimal> prices = loginAsStandardUser().sortBy(SortOption.PRICE_LOW_TO_HIGH).productPrices();

        assertThat(prices).isSorted();
    }

    @Test(groups = "regression")
    @Severity(SeverityLevel.CRITICAL)
    public void sortByPriceHighToLow() {
        List<BigDecimal> prices = loginAsStandardUser().sortBy(SortOption.PRICE_HIGH_TO_LOW).productPrices();

        assertThat(prices).isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test(groups = {"smoke", "regression"})
    @Severity(SeverityLevel.CRITICAL)
    public void addingAndRemovingUpdatesCartBadge() {
        InventoryPage inventory = loginAsStandardUser();
        assertThat(inventory.header().cartCount()).isZero();

        inventory.addToCart(Products.BACKPACK).addToCart(Products.BIKE_LIGHT);
        assertThat(inventory.header().cartCount()).isEqualTo(2);
        assertThat(inventory.isInCart(Products.BACKPACK)).isTrue();

        inventory.removeFromCart(Products.BACKPACK);
        assertThat(inventory.header().cartCount()).isEqualTo(1);
        assertThat(inventory.isInCart(Products.BACKPACK)).isFalse();
    }

    @Test(groups = "regression")
    @Severity(SeverityLevel.NORMAL)
    public void boundaryAddEveryProductToCart() {
        InventoryPage inventory = loginAsStandardUser();

        for (String name : inventory.productNames()) {
            inventory.addToCart(name);
        }

        assertThat(inventory.header().cartCount()).isEqualTo(Products.CATALOGUE_SIZE);
    }
}
