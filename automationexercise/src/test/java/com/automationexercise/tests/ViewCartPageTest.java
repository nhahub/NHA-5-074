package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.ProductsPage;
import com.automationexercise.pages.ViewCartPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/** Automated coverage for Jira epic AE-3 (Cart &amp; Bag Management). EP3_TC146 is Jira test case TC-146. */
public class ViewCartPageTest extends BaseTest {
    private ProductsPage products;
    private ViewCartPage cart;

    @BeforeMethod(alwaysRun = true)
    public void prepareCartScenario() {
        driver.manage().deleteAllCookies();
        driver.navigate().to(BASE_URL);
        products = new ProductsPage(driver);
        cart = new ViewCartPage(driver);
    }

    @Test(priority = 1, groups = {"epic3", "cart", "positive"}, description = "EP3_TC146 Add Product to Cart from Products Page via Hover")
    public void ep3_tc146_addProductToCartFromProductsPageViaHover() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        Assert.assertTrue(products.isCartModalVisible(), "[EP3_TC146] The Added confirmation modal should be displayed.");
        Assert.assertEquals(products.getAddedModalTitle(), "Added!", "[EP3_TC146] Modal title should be Added!.");
    }

    @Test(priority = 2, groups = {"epic3", "cart", "positive"}, description = "EP3_TC147 Verify Add-to-Cart Modal Provides View Cart and Continue Shopping Options")
    public void ep3_tc147_modalShowsViewCartAndContinueShopping() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        Assert.assertTrue(products.isViewCartOptionDisplayed(), "[EP3_TC147] View Cart option should be visible.");
        Assert.assertTrue(products.isContinueShoppingOptionDisplayed(), "[EP3_TC147] Continue Shopping option should be visible.");
    }

    @Test(priority = 3, groups = {"epic3", "cart", "positive"}, description = "EP3_TC148 Verify Add to Cart Overlay Appears on Product Card Hover")
    public void ep3_tc148_addToCartOverlayAppearsOnProductHover() {
        products.openProductsPage();
        products.hoverProduct("Blue Top");
        Assert.assertTrue(products.isAddToCartOverlayVisible("Blue Top"), "[EP3_TC148] Add to cart overlay should appear for Blue Top after hover.");
    }

    @Test(priority = 4, groups = {"epic3", "cart", "positive"}, description = "EP3_TC150 Verify Added Product Appears in Cart with Default Quantity 1")
    public void ep3_tc150_addedProductHasDefaultQuantityOne() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        cart.openCartPage();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[EP3_TC150] Blue Top should be present in the cart.");
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "1", "[EP3_TC150] Product card add should add one unit by default.");
    }

    @Test(priority = 5, groups = {"epic3", "cart", "negative"}, description = "EP3_TC151 Verify Clicking 'View Product' Does Not Add the Product to Cart")
    public void ep3_tc151_viewProductDoesNotAddItToCart() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        cart.openCartPage();
        Assert.assertFalse(cart.containsProduct("Blue Top"), "[EP3_TC151] Opening product details alone must not add it to the cart.");
    }

    @Test(priority = 6, groups = {"epic3", "cart", "positive"}, description = "EP3_TC158, EP3_TC163")
    public void ep3_tc158_tc163_continueShoppingClosesModalAndKeepsProduct() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickContinueShopping();
        Assert.assertTrue(driver.getCurrentUrl().contains("/products"), "[EP3_TC158] User should remain on the Products page.");
        cart.openCartPage();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[EP3_TC163] Continuing shopping must not remove the added product.");
    }

    @Test(priority = 7, groups = {"epic3", "cart", "positive"}, description = "EP3_TC159 View Cart Opens Cart Page Listing the Added Product")
    public void ep3_tc159_viewCartOpensCartWithAddedProduct() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        Assert.assertTrue(driver.getCurrentUrl().contains("/view_cart"), "[EP3_TC159] View Cart should navigate to /view_cart.");
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[EP3_TC159] Cart should list Blue Top.");
    }

    @Test(priority = 8, groups = {"epic3", "cart", "positive"}, description = "EP3_TC168 Verify Default Quantity on Product Detail Page Is 1")
    public void ep3_tc168_productDetailsQuantityDefaultsToOne() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        Assert.assertEquals(products.getDefaultProductQuantity(), "1", "[EP3_TC168] Quantity field should default to 1.");
    }

    @Test(priority = 9, groups = {"epic3", "cart", "positive"}, description = "EP3_TC169, EP3_TC170")
    public void ep3_tc169_tc170_addFourUnitsFromProductDetails() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        products.setProductQuantity("4");
        products.clickAddToCartOnDetailsPage();
        Assert.assertTrue(products.isCartModalVisible(), "[EP3_TC169] The Added confirmation modal should be displayed after adding 4 units.");
        products.clickViewCartInModal();
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "4", "[EP3_TC170] Cart should show quantity 4.");
    }

    @Test(priority = 10, groups = {"epic3", "cart", "positive"}, description = "EP3_TC187, EP3_TC189")
    public void ep3_tc187_tc189_cartShowsColumnsAndCheckoutButton() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        List<String> headers = cart.getColumnHeaders();
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Item")), "[EP3_TC187] Item column should be displayed.");
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Description")), "[EP3_TC187] Description column should be displayed.");
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Price")), "[EP3_TC187] Price column should be displayed.");
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Quantity")), "[EP3_TC187] Quantity column should be displayed.");
        Assert.assertTrue(headers.stream().anyMatch(h -> h.equalsIgnoreCase("Total")), "[EP3_TC187] Total column should be displayed.");
        Assert.assertTrue(cart.isCheckoutButtonDisplayed(), "[EP3_TC189] Proceed To Checkout should be displayed for a non-empty cart.");
    }

    @Test(priority = 11, groups = {"epic3", "cart", "positive"}, description = "EP3_TC198 Verify Line Total for Blue Top with Quantity 3")
    public void ep3_tc198_lineTotalEqualsUnitPriceTimesQuantity() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        products.setProductQuantity("3");
        products.clickAddToCartOnDetailsPage();
        products.clickViewCartInModal();
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "3", "[EP3_TC198] Quantity should be 3.");
        Assert.assertEquals(cart.getProductLineTotal("Blue Top"), "Rs. 1500", "[EP3_TC198] Blue Top line total should be Rs. 1500 when unit price is Rs. 500 and quantity is 3.");
    }

    @Test(priority = 12, groups = {"epic3", "cart", "positive"}, description = "EP3_TC207, EP3_TC208")
    public void ep3_tc207_tc208_removeProductUsingXButton() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        cart.removeProduct("Blue Top");
        Assert.assertFalse(cart.containsProduct("Blue Top"), "[EP3_TC207] Blue Top row should be removed after clicking X.");
        Assert.assertTrue(cart.isEmptyCartMessageDisplayed(), "[EP3_TC208] Removing the last product should show the empty-cart message.");
    }

    @Test(priority = 13, groups = {"epic3", "cart", "positive"}, description = "EP3_TC216, EP3_TC217, EP3_TC218")
    public void ep3_tc216_tc217_tc218_emptyCartMessageAndBuyProductsLink() {
        cart.openCartPage();
        Assert.assertTrue(cart.isEmptyCartMessageDisplayed(), "[EP3_TC216] Empty cart message should be displayed.");
        Assert.assertTrue(cart.getEmptyCartMessage().contains("Cart is empty!"), "[EP3_TC216] Empty cart message should start with Cart is empty!.");
        Assert.assertFalse(cart.isCartTableDisplayed(), "[EP3_TC218] Cart table should not be displayed when the cart is empty.");
        Assert.assertFalse(cart.isCheckoutButtonDisplayed(), "[EP3_TC218] Checkout button should not be displayed when the cart is empty.");
        cart.clickBuyProductsLink();
        Assert.assertTrue(driver.getCurrentUrl().contains("/products"), "[EP3_TC217] Click here should navigate to the Products page.");
    }

    @Test(priority = 14, groups = {"epic3", "cart", "positive"}, description = "EP3_TC209 Re-add a Product After Removing It")
    public void ep3_tc209_reAddProductAfterRemovingIt() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        cart.removeProduct("Blue Top");
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[EP3_TC209] Blue Top should be available in cart after re-adding it.");
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "1", "[EP3_TC209] Re-added Blue Top should have quantity 1.");
    }
}
