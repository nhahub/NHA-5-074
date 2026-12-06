package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.CheckoutPage;
import com.automationexercise.pages.PaymentPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class CheckoutPageTest extends BaseTest {

    private static final int PRODUCT_ID = 1;
    private static final String PASSWORD = "Passw0rd!123";
    private static final String CARD_NAME = "Test User";
    private static final String CARD_NUMBER = "4111111111111111";
    private static final String CARD_CVC = "123";
    private static final String CARD_MONTH = "12";
    private static final String CARD_YEAR = "2030";

    private CheckoutPage checkout;
    private PaymentPage payment;
    private String userName;
    private String userEmail;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        checkout = new CheckoutPage(driver);
        payment = new PaymentPage(driver);
    }

    private String msg(String tc, String module, String reason) {
        return (tc.equals("PRE") ? "[EP4_PRE | epic4 | " : "[EP4_TC" + tc + " | epic4 | ") + module + "] " + reason + " at URL: " + driver.getCurrentUrl();
    }

    private void newUserCredentials(String module) {
        String id = String.valueOf(System.currentTimeMillis());
        userName = "tc_" + module + "_" + id;
        userEmail = "tc_" + module + "_" + id + "@gmail.com";
    }

    private void registerUserFromHome(String module) {
        newUserCredentials(module);
        checkout.clickSignupLoginLink();
        checkout.registerAccount(userName, userEmail, PASSWORD);
        Assert.assertTrue(checkout.isAccountCreatedVisible(),
                msg("PRE", module, "Precondition failed: account was not created"));
        checkout.clickContinue();
    }

    private void guestCartWithProduct() {
        checkout.addProductAndOpenCart(PRODUCT_ID);
    }

    private void openCheckoutAsLoggedInUser(String module) {
        registerUserFromHome(module);
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
    }

    private void openPaymentAsLoggedInUser(String module) {
        openCheckoutAsLoggedInUser(module);
        checkout.clickPlaceOrder();
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCreatedUser() {
        if (userEmail == null) {
            return;
        }
        try {
            checkout.openHomePage();
            if (!checkout.isLoggedInAsVisible()) {
                checkout.clickSignupLoginLink();
                checkout.login(userEmail, PASSWORD);
            }
            checkout.clickDeleteAccount();
        } catch (RuntimeException e) {
            System.err.println("Cleanup failed for " + userEmail + ": " + e.getMessage());
        } finally {
            userEmail = null;
        }
    }

    @Test(priority = 1, groups = {"epic4", "cart"},
            description = "EP4_TC243 Verify guest user is prompted to Login/Register when clicking 'Proceed to Checkout'")
    public void ep4_tc243_guestIsPromptedOnProceedToCheckout() {
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        Assert.assertTrue(checkout.isCheckoutModalVisible(), msg("243", "cart", "Checkout modal should appear for a guest"));
        Assert.assertTrue(checkout.isModalRegisterLoginLinkVisible(),
                msg("243", "cart", "'Register / Login' link should be shown in the modal"));
    }

    @Test(priority = 2, groups = {"epic4", "cart"},
            description = "EP4_TC244 Verify guest can navigate to Signup page from modal prompt")
    public void ep4_tc244_modalNavigatesToSignupPage() {
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalRegisterLogin();
        Assert.assertTrue(checkout.isLoginPageVisible(),
                msg("244", "cart", "Guest should be redirected to the Login/Signup page"));
    }

    @Test(priority = 3, groups = {"epic4", "cart"},
            description = "EP4_TC249 Verify 'Continue On Cart' link inside Checkout modal closes modal and keeps user on Cart")
    public void ep4_tc249_continueOnCartClosesModalAndStaysOnCart() {
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalContinueOnCart();
        Assert.assertTrue(checkout.isCheckoutModalClosed(), msg("249", "cart", "Modal should be closed"));
        Assert.assertTrue(checkout.isOnCartPage(), msg("249", "cart", "User should remain on the cart page"));
        Assert.assertEquals(checkout.getCartItemsCount(), 1, msg("249", "cart", "Cart items should be unchanged"));
    }

    @Test(priority = 4, groups = {"epic4", "checkout"},
            description = "EP4_TC246 Verify already logged-in user bypasses Login/Register modal prompt")
    public void ep4_tc246_loggedInUserBypassesLoginModal() {
        openCheckoutAsLoggedInUser("checkout");
        Assert.assertTrue(checkout.isCheckoutPageVisible(),
                msg("246", "checkout", "Logged-in user should land directly on the checkout page"));
    }

    @Test(priority = 5, groups = {"epic4", "cart"},
            description = "EP4_TC248 Verify Proceed to Checkout button behavior when cart is empty")
    public void ep4_tc248_emptyCartHasNoCheckoutOption() {
        checkout.openCartPage();
        Assert.assertTrue(checkout.isEmptyCartMessageVisible(), msg("248", "cart", "Empty cart message should be shown"));
        Assert.assertFalse(checkout.isProceedToCheckoutVisible(),
                msg("248", "cart", "Proceed To Checkout must not be available for an empty cart"));
    }

    @Test(priority = 6, groups = {"epic4", "auth"},
            description = "EP4_TC250 Verify first-time buyer can register during checkout and retain cart items")
    public void ep4_tc250_registerDuringCheckoutKeepsCartItems() {
        newUserCredentials("auth");
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalRegisterLogin();
        checkout.registerAccount(userName, userEmail, PASSWORD);
        Assert.assertTrue(checkout.isAccountCreatedVisible(), msg("250", "auth", "Account should be created"));
        checkout.clickContinue();
        Assert.assertTrue(checkout.isLoggedInAsVisible(), msg("250", "auth", "User should be logged in after registration"));
        checkout.openCartPage();
        Assert.assertEquals(checkout.getCartItemsCount(), 1,
                msg("250", "auth", "Guest cart item should be retained after registration"));
    }

    @Test(priority = 7, groups = {"epic4", "auth"},
            description = "EP4_TC256 Verify returning user can login during checkout and merge guest cart with saved profile")
    public void ep4_tc256_loginDuringCheckoutKeepsGuestCart() {
        registerUserFromHome("auth");
        checkout.clickLogout();
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalRegisterLogin();
        checkout.login(userEmail, PASSWORD);
        Assert.assertTrue(checkout.isLoggedInAsVisible(), msg("256", "auth", "User should be logged in"));
        checkout.openCartPage();
        Assert.assertEquals(checkout.getCartItemsCount(), 1,
                msg("256", "auth", "Guest cart item should be kept after login"));
    }

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][]{
                {"tc_auth_missing_user_1@gmail.com", "wrong-password"},
                {"tc_auth_missing_user_2@gmail.com", "12345678"}
        };
    }

    @Test(priority = 8, groups = {"epic4", "auth"}, dataProvider = "invalidLogins",
            description = "EP4_TC257 Verify invalid login attempt during checkout shows error message")
    public void ep4_tc257_invalidLoginDuringCheckoutShowsError(String email, String password) {
        guestCartWithProduct();
        checkout.clickProceedToCheckout();
        checkout.clickModalRegisterLogin();
        checkout.login(email, password);
        Assert.assertEquals(checkout.getLoginErrorMessage(), "Your email or password is incorrect!",
                msg("257", "auth", "Invalid login should show an error"));
    }

    @Test(priority = 9, groups = {"epic4", "checkout"},
            description = "EP4_TC289 Verify clicking 'Place Order' redirects seamlessly to secure Payment Gateway page")
    public void ep4_tc289_placeOrderRedirectsToPaymentPage() {
        openPaymentAsLoggedInUser("checkout");
        Assert.assertTrue(payment.isPaymentPageVisible(), msg("289", "checkout", "Should be on the Payment page"));
    }

    @Test(priority = 10, groups = {"epic4", "cart"},
            description = "EP4_TC282 Verify removing a product from Cart updates Checkout Order Review items and Grand Total")
    public void ep4_tc282_removingProductUpdatesCart() {
        guestCartWithProduct();
        Assert.assertEquals(checkout.getCartItemsCount(), 1, msg("282", "cart", "Cart should hold the added product"));
        checkout.clickRemoveFirstItem();
        Assert.assertTrue(checkout.isEmptyCartMessageVisible(),
                msg("282", "cart", "Cart should be empty after removing the only product"));
    }

    @Test(priority = 11, groups = {"epic4", "checkout"},
            description = "EP4_TC285 Verify placing an order with empty/blank Order Comment field succeeds as optional")
    public void ep4_tc285_placeOrderWithEmptyCommentSucceeds() {
        openPaymentAsLoggedInUser("checkout");
        payment.enterCardDetails(CARD_NAME, CARD_NUMBER, CARD_CVC, CARD_MONTH, CARD_YEAR);
        payment.clickPay();
        Assert.assertTrue(payment.isOrderPlacedVisible(),
                msg("285", "checkout", "Order should succeed when the comment is empty"));
    }
}
