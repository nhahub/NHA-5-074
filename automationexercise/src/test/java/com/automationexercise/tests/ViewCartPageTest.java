package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.ProductsPage;
import com.automationexercise.pages.ViewCartPage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;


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

    // --- 7 Additional Cart Test Cases from Malak's range (TC-147 to TC-242) ---

    @Test(priority = 15, groups = {"epic3", "cart", "positive"}, description = "EP3_TC160 Add a Second Product After Continue Shopping")
    public void ep3_tc160_addSecondProductAfterContinueShopping() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickContinueShopping();
        products.addProductFromCard("Men Tshirt");
        products.clickViewCartInModal();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[EP3_TC160] Blue Top should be listed in the cart.");
        Assert.assertTrue(cart.containsProduct("Men Tshirt"), "[EP3_TC160] Men Tshirt should be listed in the cart.");
        Assert.assertEquals(cart.getCartItemCount(), 2, "[EP3_TC160] Cart should list both products as separate rows.");
    }

    @Test(priority = 16, groups = {"epic3", "cart", "positive"}, description = "EP3_TC161 View Cart After Adding Multiple Products Lists All of Them")
    public void ep3_tc161_viewCartAfterAddingMultipleProductsListsAll() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickContinueShopping();
        products.addProductFromCard("Men Tshirt");
        products.clickContinueShopping();
        products.addProductFromCard("Sleeveless Dress");
        products.clickViewCartInModal();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[EP3_TC161] Blue Top should be present in cart.");
        Assert.assertTrue(cart.containsProduct("Men Tshirt"), "[EP3_TC161] Men Tshirt should be present in cart.");
        Assert.assertTrue(cart.containsProduct("Sleeveless Dress"), "[EP3_TC161] Sleeveless Dress should be present in cart.");
        Assert.assertEquals(cart.getCartItemCount(), 3, "[EP3_TC161] Cart should contain all three added products.");
    }

    @Test(priority = 17, groups = {"epic3", "cart", "positive"}, description = "EP3_TC172 Verify Quantities Accumulate When Same Product Is Added Twice from Detail Page")
    public void ep3_tc172_quantitiesAccumulateWhenAddedTwiceFromDetails() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        products.setProductQuantity("2");
        products.clickAddToCartOnDetailsPage();
        products.clickContinueShopping();
        products.setProductQuantity("3");
        products.clickAddToCartOnDetailsPage();
        products.clickViewCartInModal();
        Assert.assertEquals(cart.getCartItemCount(), 1, "[EP3_TC172] Blue Top should appear in a single row.");
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "5", "[EP3_TC172] Accumulated quantity should be 5.");
        Assert.assertEquals(cart.getProductLineTotal("Blue Top"), "Rs. 2500", "[EP3_TC172] Line total should be Rs. 2500.");
    }

    @Test(priority = 18, groups = {"epic3", "cart", "positive"}, description = "EP3_TC199 Verify Line Totals for Two Different Products")
    public void ep3_tc199_lineTotalsForTwoDifferentProducts() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickContinueShopping();
        products.openProductDetailsByName("Men Tshirt");
        products.setProductQuantity("2");
        products.clickAddToCartOnDetailsPage();
        products.clickViewCartInModal();
        Assert.assertEquals(cart.getProductLineTotal("Blue Top"), "Rs. 500", "[EP3_TC199] Blue Top line total should be Rs. 500.");
        Assert.assertEquals(cart.getProductLineTotal("Men Tshirt"), "Rs. 800", "[EP3_TC199] Men Tshirt line total for quantity 2 should be Rs. 800.");
    }

    @Test(priority = 19, groups = {"epic3", "cart", "positive"}, description = "EP3_TC200 Verify Line Total Equals Unit Price for Quantity 1")
    public void ep3_tc200_lineTotalEqualsUnitPriceForQuantityOne() {
        products.openProductsPage();
        products.addProductFromCard("Sleeveless Dress");
        products.clickViewCartInModal();
        Assert.assertEquals(cart.getProductQuantity("Sleeveless Dress"), "1", "[EP3_TC200] Quantity should be 1.");
        Assert.assertEquals(cart.getProductLineTotal("Sleeveless Dress"), cart.getProductUnitPrice("Sleeveless Dress"), "[EP3_TC200] Line total should equal unit price for quantity 1.");
    }

    @Test(priority = 20, groups = {"epic3", "cart", "positive"}, description = "EP3_TC201 Verify Line Total Updates After Quantity Increases by Re-adding")
    public void ep3_tc201_lineTotalUpdatesAfterIncreasingQuantityByReAdding() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickContinueShopping();
        products.openProductDetailsByName("Blue Top");
        products.setProductQuantity("2");
        products.clickAddToCartOnDetailsPage();
        products.clickViewCartInModal();
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "3", "[EP3_TC201] Blue Top quantity should be 3.");
        Assert.assertEquals(cart.getProductLineTotal("Blue Top"), "Rs. 1500", "[EP3_TC201] Blue Top line total should update to Rs. 1500.");
    }

    @Test(priority = 21, groups = {"epic3", "cart", "negative"}, description = "EP3_TC210 Removed Product Does Not Reappear After Page Refresh")
    public void ep3_tc210_removedProductDoesNotReappearAfterRefresh() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickContinueShopping();
        products.addProductFromCard("Sleeveless Dress");
        products.clickViewCartInModal();
        cart.removeProduct("Sleeveless Dress");
        driver.navigate().refresh();
        Assert.assertFalse(cart.containsProduct("Sleeveless Dress"), "[EP3_TC210] Removed product should not reappear after refresh.");
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[EP3_TC210] Remaining product Blue Top should still be present.");
    }

    // --- 9 Bug Test Cases from Malak's Bug Report (BUG-021 to BUG-029) ---

    @Test(priority = 22, groups = {"epic3", "cart", "bug"}, description = "BUG-021 (TC-154) Pressing Esc Should Close Confirmation Modal")
    public void bug021_escKeyClosesConfirmationModal() {
        products.openProductsPage();
        products.hoverProduct("Blue Top");
        products.addProductFromCard("Blue Top");
        Assert.assertTrue(products.isCartModalVisible(), "[BUG-021] Confirmation modal should be visible before pressing Esc.");
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        Assert.assertFalse(products.isCartModalVisible(), "[BUG-021] Confirmation modal should close after pressing Esc.");
    }

    @Test(priority = 23, groups = {"epic3", "cart", "bug"}, description = "BUG-022 (TC-162) Confirmation Modal Should Not Re-appear on Browser Back from Cart")
    public void bug022_modalDoesNotReappearOnBrowserBackFromCart() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        products.clickViewCartInModal();
        driver.navigate().back();
        Assert.assertFalse(products.isCartModalVisible(), "[BUG-022] Added modal should not re-appear when navigating back from Cart.");
        cart.openCartPage();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[BUG-022] Cart should still list Blue Top.");
        Assert.assertEquals(cart.getProductQuantity("Blue Top"), "1", "[BUG-022] Blue Top quantity should remain 1.");
    }

    @Test(priority = 24, groups = {"epic3", "cart", "bug"}, description = "BUG-023 (TC-164) Modal Actions Should Be Keyboard Accessible via Tab and Enter")
    public void bug023_modalButtonsKeyboardAccessible() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        Assert.assertTrue(products.isCartModalVisible(), "[BUG-023] Confirmation modal should be displayed.");
        new Actions(driver).sendKeys(Keys.TAB).perform();
        WebElement focused = driver.switchTo().activeElement();
        boolean modalButtonFocused = focused != null
                && ("View Cart".equalsIgnoreCase(focused.getText().trim())
                || "Continue Shopping".equalsIgnoreCase(focused.getText().trim()));
        Assert.assertTrue(modalButtonFocused, "[BUG-023] Pressing Tab should move keyboard focus to View Cart or Continue Shopping inside the modal.");
    }

    @Test(priority = 25, groups = {"epic3", "cart", "bug"}, description = "BUG-024 (TC-173) Product Detail Page Should Not Add Quantity 0 to Cart")
    public void bug024_rejectZeroQuantityFromProductDetails() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        products.setProductQuantity("0");
        products.clickAddToCartOnDetailsPageWithoutModalWait();
        products.isCartModalVisible();
        cart.openCartPage();
        Assert.assertFalse(cart.containsProduct("Blue Top"), "[BUG-024] Product with quantity 0 should not be added to the cart.");
    }

    @Test(priority = 26, groups = {"epic3", "cart", "bug"}, description = "BUG-025 (TC-174) Product Detail Page Should Not Add Negative Quantity to Cart")
    public void bug025_rejectNegativeQuantityFromProductDetails() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        products.setProductQuantity("-3");
        products.clickAddToCartOnDetailsPageWithoutModalWait();
        products.isCartModalVisible();
        cart.openCartPage();
        Assert.assertFalse(cart.containsProduct("Blue Top"), "[BUG-025] Product with negative quantity should not be added to the cart.");
    }

    @Test(priority = 27, groups = {"epic3", "cart", "bug"}, description = "BUG-026 (TC-177) Out of Limit Quantity '99999999999' Handled Gracefully")
    public void bug026_extremeQuantityHandledGracefully() {
        products.openProductsPage();
        products.openProductDetailsByName("Blue Top");
        products.setProductQuantity("99999999999");
        products.clickAddToCartOnDetailsPageWithoutModalWait();
        products.isCartModalVisible();
        cart.openCartPage();
        Assert.assertFalse(cart.containsProduct("Blue Top"), "[BUG-026] Extreme out-of-limit quantity should not be added to cart.");
    }

    @Test(priority = 28, groups = {"epic3", "cart", "bug"}, description = "BUG-027 (TC-203) Cart Page Should Support Decreasing Quantity by One")
    public void bug027_decreaseQuantityByOneInCart() {
        products.openProductsPage();
        products.openProductDetailsByName("Men Tshirt");
        products.setProductQuantity("4");
        products.clickAddToCartOnDetailsPage();
        products.clickViewCartInModal();
        Assert.assertEquals(cart.getProductQuantity("Men Tshirt"), "4", "[BUG-027] Initial Men Tshirt quantity should be 4.");
        Assert.assertFalse(driver.findElements(By.xpath("//tr[starts-with(@id,'product-')][.//a[normalize-space()='Men Tshirt']]//button[contains(@class,'dec') or normalize-space()='-']")).isEmpty(),
                "[BUG-027] A decrease quantity control should be available on the cart row.");
    }

    @Test(priority = 29, groups = {"epic3", "cart", "bug"}, description = "BUG-028 (TC-242) Wrong Cart URL '/view_ar' Should Not Redirect to Home")
    public void bug028_wrongCartUrlShouldNotRedirectToHome() {
        driver.navigate().to("https://automationexercise.com/view_ar");
        String currentUrl = driver.getCurrentUrl();
        boolean redirectedToHome = currentUrl.equals("https://automationexercise.com/")
                || currentUrl.equals("https://www.automationexercise.com/");
        Assert.assertFalse(redirectedToHome, "[BUG-028] Invalid cart URL /view_ar should not redirect silently to Home page.");
    }

    @Test(priority = 30, groups = {"epic3", "cart", "bug"}, description = "BUG-029 (TC-215) Non-Existent Product ID Request Should Not Render Incomplete Product Page")
    public void bug029_nonExistentProductIdShouldNotRenderIncompletePage() {
        products.openProductsPage();
        products.addProductFromCard("Blue Top");
        driver.navigate().to("https://automationexercise.com/9999");
        Assert.assertFalse(products.isProductDetailsVisible(), "[BUG-029] Invalid URL /9999 should not render a product details view.");
        cart.openCartPage();
        Assert.assertTrue(cart.containsProduct("Blue Top"), "[BUG-029] Existing cart items should remain intact.");
    }
}
