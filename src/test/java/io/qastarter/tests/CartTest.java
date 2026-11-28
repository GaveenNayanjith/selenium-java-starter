package io.qastarter.tests;

import io.qameta.allure.Feature;
import io.qastarter.data.Products;
import io.qastarter.pages.CartPage;
import io.qastarter.pages.InventoryPage;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Cart")
public class CartTest extends BaseTest {

    @Test(groups = "regression")
    public void cartListsAddedItems() {
        CartPage cart = loginAsStandardUser()
                .addToCart(Products.BACKPACK)
                .addToCart(Products.ONESIE)
                .header().openCart();

        assertThat(cart.itemNames()).containsExactlyInAnyOrder(Products.BACKPACK, Products.ONESIE);
    }

    @Test(groups = "regression")
    public void removingFromCartUpdatesListAndBadge() {
        CartPage cart = loginAsStandardUser()
                .addToCart(Products.BACKPACK)
                .addToCart(Products.ONESIE)
                .header().openCart()
                .remove(Products.BACKPACK);

        assertThat(cart.itemNames()).containsExactly(Products.ONESIE);
        assertThat(cart.header().cartCount()).isEqualTo(1);
    }

    @Test(groups = "regression")
    public void emptyCartShowsNoItems() {
        CartPage cart = loginAsStandardUser().header().openCart();

        assertThat(cart.itemNames()).isEmpty();
        assertThat(cart.header().cartCount()).isZero();
    }

    @Test(groups = "regression")
    public void cartPersistsWhenContinuingShopping() {
        InventoryPage inventory = loginAsStandardUser()
                .addToCart(Products.FLEECE_JACKET)
                .header().openCart()
                .continueShopping();

        assertThat(inventory.header().cartCount()).isEqualTo(1);
        assertThat(inventory.isInCart(Products.FLEECE_JACKET)).isTrue();
    }
}
