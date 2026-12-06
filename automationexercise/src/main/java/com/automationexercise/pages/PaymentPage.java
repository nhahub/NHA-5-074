package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class PaymentPage extends BasePage {
    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    private final By nameOnCardCssAttr = By.cssSelector("[data-qa='name-on-card']");
    private final By cardNumberCssAttr = By.cssSelector("[data-qa='card-number']");
    private final By cvcCssAttr = By.cssSelector("[data-qa='cvc']");
    private final By expiryMonthCssAttr = By.cssSelector("[data-qa='expiry-month']");
    private final By expiryYearCssAttr = By.cssSelector("[data-qa='expiry-year']");
    private final By payButtonCssAttr = By.cssSelector("[data-qa='pay-button']");
    private final By cardBrandIconCss = By.cssSelector(
            "i[class*='fa-cc-'], img[alt*='visa'], img[alt*='master'], img[alt*='amex']");

    private final By orderPlacedTitleCssAttr = By.cssSelector("[data-qa='order-placed']");
    private final By confirmationMessageCss = By.cssSelector("#form p");
    private final By downloadInvoiceCss = By.cssSelector("a[href^='/download_invoice']");
    private final By continueButtonCssAttr = By.cssSelector("[data-qa='continue-button']");
    private final By bodyCss = By.tagName("body");

    public PaymentPage(WebDriver driver) {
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

    private boolean isVisible(By locator) {
        try {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ================= Payment page =================

    public boolean isPaymentPageVisible() {
        return driver.getCurrentUrl().contains("/payment") && isVisible(cardNumberCssAttr);
    }

    public boolean isHttps() {
        return driver.getCurrentUrl().startsWith("https://");
    }

    public void enterCardDetails(String nameOnCard, String cardNumber, String cvc, String month, String year) {
        enterText(nameOnCardCssAttr, nameOnCard);
        enterText(cardNumberCssAttr, cardNumber);
        enterText(cvcCssAttr, cvc);
        enterText(expiryMonthCssAttr, month);
        enterText(expiryYearCssAttr, year);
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

    public boolean isPaymentFormEmpty() {
        return getCardNumberValue().isEmpty()
                && waitForVisible(cvcCssAttr).getDomProperty("value").isEmpty()
                && waitForVisible(nameOnCardCssAttr).getDomProperty("value").isEmpty();
    }

    public void clickPay() {
        safeClick(payButtonCssAttr);
    }

    public void openPreviousPage() {
        driver.navigate().back();
    }

    public void reloadPage() {
        driver.navigate().refresh();
    }

    // ================= Order confirmation =================

    public void openPaymentDonePage(int amount) {
        driver.get(SITE_ORIGIN + "/payment_done/" + amount);
    }

    public void openPageByUrl(String url) {
        driver.get(url);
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

    public int getAmountFromPaymentDoneUrl() {
        String url = driver.getCurrentUrl();
        return Integer.parseInt(url.substring(url.lastIndexOf("/") + 1));
    }

    public String getPageText() {
        return waitForVisible(bodyCss).getText();
    }

    public void clickContinue() {
        safeClick(continueButtonCssAttr);
    }
}
