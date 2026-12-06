package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CheckoutPage extends BasePage {
    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    private final By signupLoginLinkCssHref = By.cssSelector("a[href='/login']");
    private final By logoutLinkCssHref = By.cssSelector("a[href='/logout']");
    private final By deleteAccountLinkCssHref = By.cssSelector("a[href='/delete_account']");
    private final By loggedInAsXpath = By.xpath("//a[contains(.,'Logged in as')]");
    private final By accountDeletedCssAttr = By.cssSelector("[data-qa='account-deleted']");

    private final By cartModalId = By.id("cartModal");
    private final By viewCartInModalCss = By.cssSelector("#cartModal a[href='/view_cart']");

    private final By proceedToCheckoutCss = By.cssSelector("a.check_out");
    private final By checkoutModalId = By.id("checkoutModal");
    private final By modalRegisterLoginCss = By.cssSelector("#checkoutModal a[href='/login']");
    private final By modalContinueOnCartCss = By.cssSelector("#checkoutModal button.close-checkout-modal");
    private final By cartRowsCss = By.cssSelector("#cart_info_table tbody tr");
    private final By deleteItemCss = By.cssSelector("a.cart_quantity_delete");
    private final By emptyCartMessageId = By.id("empty_cart");

    private final By loginEmailCssAttr = By.cssSelector("[data-qa='login-email']");
    private final By loginPasswordCssAttr = By.cssSelector("[data-qa='login-password']");
    private final By loginButtonCssAttr = By.cssSelector("[data-qa='login-button']");
    private final By loginErrorCss = By.cssSelector(".login-form p");
    private final By signupNameCssAttr = By.cssSelector("[data-qa='signup-name']");
    private final By signupEmailCssAttr = By.cssSelector("[data-qa='signup-email']");
    private final By signupButtonCssAttr = By.cssSelector("[data-qa='signup-button']");

    private final By genderMrId = By.id("id_gender1");
    private final By passwordCssAttr = By.cssSelector("[data-qa='password']");
    private final By daysCssAttr = By.cssSelector("[data-qa='days']");
    private final By monthsCssAttr = By.cssSelector("[data-qa='months']");
    private final By yearsCssAttr = By.cssSelector("[data-qa='years']");
    private final By firstNameCssAttr = By.cssSelector("[data-qa='first_name']");
    private final By lastNameCssAttr = By.cssSelector("[data-qa='last_name']");
    private final By addressCssAttr = By.cssSelector("[data-qa='address']");
    private final By countryCssAttr = By.cssSelector("[data-qa='country']");
    private final By stateCssAttr = By.cssSelector("[data-qa='state']");
    private final By cityCssAttr = By.cssSelector("[data-qa='city']");
    private final By zipcodeCssAttr = By.cssSelector("[data-qa='zipcode']");
    private final By mobileCssAttr = By.cssSelector("[data-qa='mobile_number']");
    private final By createAccountCssAttr = By.cssSelector("[data-qa='create-account']");
    private final By accountCreatedCssAttr = By.cssSelector("[data-qa='account-created']");
    private final By continueButtonCssAttr = By.cssSelector("[data-qa='continue-button']");

    private final By deliveryAddressId = By.id("address_delivery");
    private final By orderCommentCss = By.cssSelector("textarea[name='message']");
    private final By placeOrderCss = By.cssSelector("a[href='/payment']");

    private final By nameOnCardCssAttr = By.cssSelector("[data-qa='name-on-card']");
    private final By cardNumberCssAttr = By.cssSelector("[data-qa='card-number']");
    private final By cvcCssAttr = By.cssSelector("[data-qa='cvc']");
    private final By expiryMonthCssAttr = By.cssSelector("[data-qa='expiry-month']");
    private final By expiryYearCssAttr = By.cssSelector("[data-qa='expiry-year']");
    private final By payButtonCssAttr = By.cssSelector("[data-qa='pay-button']");

    private final By orderPlacedTitleCssAttr = By.cssSelector("[data-qa='order-placed']");
    private final By confirmationMessageCss = By.cssSelector("#form p");
    private final By downloadInvoiceCss = By.cssSelector("a[href^='/download_invoice']");

    // ---- Payment-related locators ----
    private final By cardBrandIconCss = By.cssSelector(
            "i[class*='fa-cc-'], img[alt*='visa'], img[alt*='master'], img[alt*='amex']");
    private final By checkoutItemRowsCss = By.cssSelector("#cart_info_table tbody tr[id^='product-']");
    private final By checkoutTotalXpath = By.xpath("(//p[@class='cart_total_price'])[last()]");
    private final By bodyCss = By.tagName("body");

    public CheckoutPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    private WebElement waitForVisible(By locator) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
                try {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
                } catch (Exception ignored) {
                }
                return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            } catch (StaleElementReferenceException e) {
                if (attempt == 1) throw e;
            }
        }
        throw new TimeoutException("Timed out waiting for " + locator + " at URL " + driver.getCurrentUrl());
    }

    private void safeClick(By locator) {
        WebElement el = waitForVisible(locator);
        try {
            el.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void enterText(By locator, String value) {
        WebElement el = waitForVisible(locator);
        el.clear();
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    private void selectOption(By locator, String visibleText) {
        new Select(waitForVisible(locator)).selectByVisibleText(visibleText);
    }

    private boolean isVisible(By locator) {
        try {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void openHomePage() {
        driver.get(SITE_ORIGIN + "/");
    }

    public boolean isHomePageVisible() {
        return driver.getTitle().contains("Automation Exercise")
                && driver.getCurrentUrl().replaceAll("/+$", "").equals(SITE_ORIGIN);
    }

    public void openProductsPage() {
        driver.get(SITE_ORIGIN + "/products");
    }

    public void openCartPage() {
        driver.get(SITE_ORIGIN + "/view_cart");
    }

    public boolean isOnCartPage() {
        return driver.getCurrentUrl().contains("/view_cart");
    }

    public void clickAddToCart(int productId) {
        safeClick(By.cssSelector(".productinfo a.add-to-cart[data-product-id='" + productId + "']"));
        waitForVisible(cartModalId);
    }

    public void clickViewCartInModal() {
        safeClick(viewCartInModalCss);
    }

    public void addProductAndOpenCart(int productId) {
        openProductsPage();
        clickAddToCart(productId);
        clickViewCartInModal();
    }

    public int getCartItemsCount() {
        return driver.findElements(cartRowsCss).size();
    }

    public boolean isEmptyCartMessageVisible() {
        return isVisible(emptyCartMessageId);
    }

    public boolean isProceedToCheckoutVisible() {
        return isVisible(proceedToCheckoutCss);
    }

    public void clickProceedToCheckout() {
        safeClick(proceedToCheckoutCss);
    }

    public boolean isCheckoutModalVisible() {
        return isVisible(checkoutModalId);
    }

    public boolean isModalRegisterLoginLinkVisible() {
        return isVisible(modalRegisterLoginCss);
    }

    public void clickModalRegisterLogin() {
        safeClick(modalRegisterLoginCss);
    }

    public void clickModalContinueOnCart() {
        safeClick(modalContinueOnCartCss);
    }

    public boolean isCheckoutModalClosed() {
        try {
            return shortWait.until(ExpectedConditions.invisibilityOfElementLocated(checkoutModalId));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void clickRemoveFirstItem() {
        safeClick(deleteItemCss);
    }

    public void clickSignupLoginLink() {
        safeClick(signupLoginLinkCssHref);
    }

    public boolean isLoginPageVisible() {
        return driver.getCurrentUrl().contains("/login") && isVisible(loginEmailCssAttr);
    }

    public void enterLoginEmail(String email) {
        enterText(loginEmailCssAttr, email);
    }

    public void enterLoginPassword(String password) {
        enterText(loginPasswordCssAttr, password);
    }

    public void clickLoginButton() {
        safeClick(loginButtonCssAttr);
    }

    public void login(String email, String password) {
        enterLoginEmail(email);
        enterLoginPassword(password);
        clickLoginButton();
    }

    public String getLoginErrorMessage() {
        return waitForVisible(loginErrorCss).getText().trim();
    }

    public void registerAccount(String name, String email, String password) {
        enterText(signupNameCssAttr, name);
        enterText(signupEmailCssAttr, email);
        safeClick(signupButtonCssAttr);
        safeClick(genderMrId);
        enterText(passwordCssAttr, password);
        selectOption(daysCssAttr, "10");
        selectOption(monthsCssAttr, "May");
        selectOption(yearsCssAttr, "1995");
        enterText(firstNameCssAttr, "Test");
        enterText(lastNameCssAttr, "User");
        enterText(addressCssAttr, "1 Test Street");
        selectOption(countryCssAttr, "Canada");
        enterText(stateCssAttr, "Ontario");
        enterText(cityCssAttr, "Toronto");
        enterText(zipcodeCssAttr, "12345");
        enterText(mobileCssAttr, "01000000000");
        safeClick(createAccountCssAttr);
    }

    public boolean isAccountCreatedVisible() {
        return isVisible(accountCreatedCssAttr);
    }

    public void clickContinue() {
        safeClick(continueButtonCssAttr);
    }

    public boolean isLoggedInAsVisible() {
        return isVisible(loggedInAsXpath);
    }

    public void clickLogout() {
        safeClick(logoutLinkCssHref);
    }

    public void clickDeleteAccount() {
        safeClick(deleteAccountLinkCssHref);
    }

    public boolean isAccountDeletedVisible() {
        return isVisible(accountDeletedCssAttr);
    }

    public boolean isCheckoutPageVisible() {
        return driver.getCurrentUrl().contains("/checkout") && isVisible(deliveryAddressId);
    }

    public void enterComment(String comment) {
        enterText(orderCommentCss, comment);
    }

    public void clickPlaceOrder() {
        safeClick(placeOrderCss);
    }

    public boolean isPaymentPageVisible() {
        return driver.getCurrentUrl().contains("/payment") && isVisible(cardNumberCssAttr);
    }

    public void enterCardDetails(String nameOnCard, String cardNumber, String cvc, String month, String year) {
        enterText(nameOnCardCssAttr, nameOnCard);
        enterText(cardNumberCssAttr, cardNumber);
        enterText(cvcCssAttr, cvc);
        enterText(expiryMonthCssAttr, month);
        enterText(expiryYearCssAttr, year);
    }

    public void clickPay() {
        safeClick(payButtonCssAttr);
    }

    public boolean isOrderPlacedVisible() {
        return driver.getCurrentUrl().contains("/payment_done") && isVisible(orderPlacedTitleCssAttr);
    }

    public String getOrderPlacedTitle() {
        return waitForVisible(orderPlacedTitleCssAttr).getText().trim();
    }

    public String getConfirmationMessage() {
        return waitForVisible(confirmationMessageCss).getText().trim();
    }

    public boolean isDownloadInvoiceVisible() {
        return isVisible(downloadInvoiceCss);
    }

    // ================= Payment helpers =================

    public boolean isHttps() {
        return driver.getCurrentUrl().startsWith("https://");
    }

    public void openPreviousPage() {
        driver.navigate().back();
    }

    public void reloadPage() {
        driver.navigate().refresh();
    }

    public void openPaymentDonePage(int amount) {
        driver.get(SITE_ORIGIN + "/payment_done/" + amount);
    }

    public void openPageByUrl(String url) {
        driver.get(url);
    }

    public String getPageText() {
        return waitForVisible(bodyCss).getText();
    }

    public int getCheckoutItemsCount() {
        return driver.findElements(checkoutItemRowsCss).size();
    }

    public String getCommentValue() {
        return waitForVisible(orderCommentCss).getDomProperty("value");
    }

    public int getCheckoutTotalAmount() {
        String text = waitForVisible(checkoutTotalXpath).getText();
        return Integer.parseInt(text.replaceAll("\\D", ""));
    }

    public int getAmountFromPaymentDoneUrl() {
        String url = driver.getCurrentUrl();
        return Integer.parseInt(url.substring(url.lastIndexOf("/") + 1));
    }

    public void enterCardNumber(String cardNumber) {
        enterText(cardNumberCssAttr, cardNumber);
    }

    public String getCardNumberValue() {
        return waitForVisible(cardNumberCssAttr).getDomProperty("value");
    }

    public boolean isCardBrandIconVisible() {
        return driver.findElements(cardBrandIconCss).size() > 0;
    }
}
