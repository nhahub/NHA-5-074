package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.CheckoutPage;
import com.automationexercise.pages.PaymentPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class PaymentPageTest extends BaseTest {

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

    private void placeOrderSuccessfully(String module) {
        openCheckoutAsLoggedInUser(module);
        checkout.enterComment("Please deliver after 5 PM");
        checkout.clickPlaceOrder();
        payment.enterCardDetails(CARD_NAME, CARD_NUMBER, CARD_CVC, CARD_MONTH, CARD_YEAR);
        payment.clickPay();
    }

    private void payWithCard(String module, String name, String number, String cvc, String month, String year) {
        openPaymentAsLoggedInUser(module);
        payment.enterCardDetails(name, number, cvc, month, year);
        payment.clickPay();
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

    @Test(priority = 1, groups = {"epic4", "payment"},
            description = "EP4_TC295 Verify successful payment processing with valid Credit Card")
    public void ep4_tc295_successfulPaymentWithValidCard() {
        placeOrderSuccessfully("payment");
        Assert.assertTrue(payment.isOrderPlacedVisible(), msg("295", "payment", "Order should be placed successfully"));
    }

    @Test(priority = 2, groups = {"epic4", "payment"},
            description = "EP4_TC306 Verify Order Confirmation Page details upon successful transaction")
    public void ep4_tc306_orderConfirmationPageDetails() {
        placeOrderSuccessfully("payment");
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(payment.isOrderPlacedVisible(), msg("306", "payment", "Should be on the payment_done page"));
        soft.assertEquals(payment.getOrderPlacedTitle().toUpperCase(), "ORDER PLACED!",
                msg("306", "payment", "Order Placed title"));
        soft.assertTrue(payment.getConfirmationMessage().contains("Congratulations"),
                msg("306", "payment", "Confirmation message should be displayed"));
        soft.assertTrue(payment.isDownloadInvoiceVisible(),
                msg("306", "payment", "Download Invoice button should be displayed"));
        soft.assertAll();
    }

    @Test(priority = 3, groups = {"epic4", "confirmation"},
            description = "EP4_TC313 Verify clicking 'Continue Shopping' clears checkout session & returns to Homepage")
    public void ep4_tc313_continueReturnsToHomePage() {
        placeOrderSuccessfully("confirmation");
        payment.clickContinue();
        Assert.assertTrue(checkout.isHomePageVisible(), msg("313", "confirmation", "Should be back on the home page"));
        Assert.assertTrue(checkout.isLoggedInAsVisible(), msg("313", "confirmation", "Session should still be active"));
    }

    @Test(priority = 4, groups = {"epic4", "confirmation"},
            description = "EP4_TC317 Verify Delete Account flow after completing Order Confirmation removes user session cleanly")
    public void ep4_tc317_deleteAccountAfterOrderEndsSessionCleanly() {
        placeOrderSuccessfully("confirmation");
        payment.clickContinue();
        checkout.clickDeleteAccount();
        Assert.assertTrue(checkout.isAccountDeletedVisible(),
                msg("317", "confirmation", "Account deleted message should be displayed"));
        userEmail = null;
    }

    @Test(priority = 5, groups = {"epic4", "payment"},
            description = "EP4_TC304 Verify Payment form blocks submission when mandatory fields (Name, Card Number, CVC, Expiry Month/Year) are empty")
    public void ep4_tc304_paymentFormBlocksEmptySubmission() {
        openPaymentAsLoggedInUser("payment");
        payment.clickPay();
        Assert.assertFalse(payment.isOrderPlacedVisible(),
                msg("304", "payment", "Order must not be placed with empty card fields"));
        Assert.assertTrue(payment.isPaymentPageVisible(),
                msg("304", "payment", "User should stay on the Payment page"));
    }

    @Test(priority = 6, groups = {"epic4", "payment"},
            description = "EP4_TC296 Verify payment failure handling with declined credit card")
    public void ep4_tc296_declinedCardIsRejected() {
        payWithCard("payment", CARD_NAME, "4000000000000005", CARD_CVC, CARD_MONTH, CARD_YEAR);
        Assert.assertFalse(payment.isOrderPlacedVisible(),
                msg("296", "payment", "Declined card (4000...0005) must not confirm the order"));
    }

    @Test(priority = 7, groups = {"epic4", "payment"},
            description = "EP4_TC297 Verify validation on expired card or invalid CVC format")
    public void ep4_tc297_expiredCardAndShortCvcAreRejected() {
        payWithCard("payment", CARD_NAME, CARD_NUMBER, "12", "01", "2022");
        Assert.assertFalse(payment.isOrderPlacedVisible(),
                msg("297", "payment", "Expired card (01/2022) and 2-digit CVC must be blocked"));
    }

    @Test(priority = 8, groups = {"epic4", "payment"},
            description = "EP4_TC293 Verify Payment Page enforces HTTPS and displays exact Grand Total matching Order Review")
    public void ep4_tc293_paymentPageIsHttpsAndTotalMatchesReview() {
        openCheckoutAsLoggedInUser("payment");
        int reviewTotal = checkout.getCheckoutTotalAmount();
        checkout.clickPlaceOrder();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(payment.isPaymentPageVisible(), msg("293", "payment", "Should be on the Payment page"));
        soft.assertTrue(payment.isHttps(), msg("293", "payment", "Payment page must use HTTPS"));
        payment.enterCardDetails(CARD_NAME, CARD_NUMBER, CARD_CVC, CARD_MONTH, CARD_YEAR);
        payment.clickPay();
        boolean placed = payment.isOrderPlacedVisible();
        soft.assertTrue(placed, msg("293", "payment", "Order should be placed"));
        if (placed) {
            soft.assertEquals(payment.getAmountFromPaymentDoneUrl(), reviewTotal,
                    msg("293", "payment", "Paid amount must equal the Order Review total"));
        }
        soft.assertAll();
    }

    @Test(priority = 9, groups = {"epic4", "payment"},
            description = "EP4_TC294 Verify navigating Back from Payment Page preserves order details and releases temporary lock safely")
    public void ep4_tc294_backFromPaymentPreservesOrderDetails() {
        openCheckoutAsLoggedInUser("payment");
        String comment = "Please deliver after 5 PM";
        checkout.enterComment(comment);
        int itemsBefore = checkout.getCheckoutItemsCount();
        checkout.clickPlaceOrder();
        Assert.assertTrue(payment.isPaymentPageVisible(), msg("294", "payment", "Should reach the Payment page"));
        payment.openPreviousPage();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(checkout.isCheckoutPageVisible(), msg("294", "payment", "Should be back on the checkout page"));
        soft.assertEquals(checkout.getCheckoutItemsCount(), itemsBefore, msg("294", "payment", "Items should be preserved"));
        soft.assertEquals(checkout.getCommentValue(), comment, msg("294", "payment", "Order comment should be preserved"));
        soft.assertAll();
    }

    @DataProvider(name = "validCards")
    public Object[][] validCards() {
        return new Object[][]{
                {"Mastercard", "5555555555554444", "123"},
                {"American Express", "371449635398431", "1234"}
        };
    }

    @Test(priority = 10, groups = {"epic4", "payment"}, dataProvider = "validCards",
            description = "EP4_TC298 Verify successful payment using Mastercard and American Express (4-digit CVC)")
    public void ep4_tc298_successfulPaymentWithMastercardAndAmex(String brand, String number, String cvc) {
        payWithCard("payment", CARD_NAME, number, cvc, CARD_MONTH, CARD_YEAR);
        Assert.assertTrue(payment.isOrderPlacedVisible(),
                msg("298", "payment", brand + " payment should complete successfully"));
    }

    @Test(priority = 11, groups = {"epic4", "payment"},
            description = "EP4_TC299 Verify Luhn algorithm validation rejects invalid credit card numbers prior to submission")
    public void ep4_tc299_invalidLuhnCardIsRejected() {
        payWithCard("payment", CARD_NAME, "4111111111111112", CARD_CVC, CARD_MONTH, CARD_YEAR);
        Assert.assertFalse(payment.isOrderPlacedVisible(),
                msg("299", "payment", "Card failing the Luhn checksum must be rejected"));
    }

    @Test(priority = 12, groups = {"epic4", "payment"},
            description = "EP4_TC301 Verify card number auto-formatting (spacing) and card brand icon auto-detection (Visa/MC/Amex)")
    public void ep4_tc301_cardNumberAutoFormatAndBrandIcon() {
        openPaymentAsLoggedInUser("payment");
        String[][] cards = {{"Visa", "4111111111111111"}, {"Mastercard", "5555555555554444"}, {"Amex", "371449635398431"}};
        SoftAssert soft = new SoftAssert();
        for (String[] card : cards) {
            payment.enterCardNumber(card[1]);
            soft.assertTrue(payment.getCardNumberValue().contains(" "),
                    msg("301", "payment", card[0] + " number should be auto-formatted with spaces"));
            soft.assertTrue(payment.isCardBrandIconVisible(),
                    msg("301", "payment", card[0] + " brand icon should be displayed"));
        }
        soft.assertAll();
    }

    @Test(priority = 13, groups = {"epic4", "payment"},
            description = "EP4_TC305 Verify Payment form rejects alphabetic characters in Card Number, CVC, and Expiration fields")
    public void ep4_tc305_alphabeticCardFieldsAreRejected() {
        payWithCard("payment", CARD_NAME, "abcd", "xyz", "aa", "bbbb");
        Assert.assertFalse(payment.isOrderPlacedVisible(),
                msg("305", "payment", "Non-numeric card number / CVC / expiry must be rejected"));
    }

    @Test(priority = 14, groups = {"epic4", "confirmation"},
            description = "EP4_TC307 Verify Order Confirmation page displays accurate shipping address, payment method (last 4 digits), and ETA")
    public void ep4_tc307_confirmationShowsMaskedCardAndAddress() {
        placeOrderSuccessfully("confirmation");
        Assert.assertTrue(payment.isOrderPlacedVisible(), msg("307", "confirmation", "Order should be placed"));
        String page = payment.getPageText();
        SoftAssert soft = new SoftAssert();
        soft.assertTrue(page.contains("1111"), msg("307", "confirmation", "Masked card last 4 digits should be shown"));
        soft.assertTrue(page.contains("1 Test Street"), msg("307", "confirmation", "Shipping address should be shown"));
        soft.assertTrue(page.toLowerCase().contains("order id"), msg("307", "confirmation", "Order ID should be shown"));
        soft.assertAll();
    }

    @Test(priority = 15, groups = {"epic4", "confirmation"},
            description = "EP4_TC309 Verify refreshing or pressing Back button on Order Confirmation page does not resubmit payment")
    public void ep4_tc309_refreshAndBackDoNotResubmitPayment() {
        placeOrderSuccessfully("confirmation");
        Assert.assertTrue(payment.isOrderPlacedVisible(), msg("309", "confirmation", "Order should be placed"));
        payment.reloadPage();
        Assert.assertTrue(payment.isOrderPlacedVisible(),
                msg("309", "confirmation", "Confirmation should reload cleanly after refresh"));
        payment.openPreviousPage();
        Assert.assertFalse(payment.isOrderPlacedVisible(),
                msg("309", "confirmation", "Back must not show a re-submitted confirmation"));
        if (payment.isPaymentPageVisible()) {
            Assert.assertTrue(payment.isPaymentFormEmpty(),
                    msg("309", "confirmation", "Payment form must not be pre-filled / resubmitted"));
        }
    }

    @Test(priority = 16, groups = {"epic4", "confirmation"},
            description = "EP4_TC311 Verify direct URL tampering on /payment_done/{amount} allows arbitrary order confirmation display")
    public void ep4_tc311_directPaymentDoneUrlTamperingIsBlocked() {
        registerUserFromHome("confirmation");
        payment.openPaymentDonePage(99999);
        Assert.assertFalse(payment.isOrderPlacedVisible(),
                msg("311", "confirmation", "Confirmation must not be shown for an order that was never placed"));
    }

    @Test(priority = 17, groups = {"epic4", "confirmation"},
            description = "EP4_TC310 Verify unauthorized user cannot view another user’s Order Confirmation page via URL manipulation")
    public void ep4_tc310_otherUserCannotViewConfirmationUrl() {
        placeOrderSuccessfully("confirmation");
        Assert.assertTrue(payment.isOrderPlacedVisible(), msg("310", "confirmation", "User A order should be placed"));
        String userAConfirmationUrl = driver.getCurrentUrl();
        checkout.clickDeleteAccount();
        Assert.assertTrue(checkout.isAccountDeletedVisible(), msg("310", "confirmation", "User A should be deleted"));
        checkout.clickContinue();
        registerUserFromHome("confirmation");
        payment.openPageByUrl(userAConfirmationUrl);
        Assert.assertFalse(payment.isOrderPlacedVisible(),
                msg("310", "confirmation", "User B must not access User A's confirmation page"));
    }
}
