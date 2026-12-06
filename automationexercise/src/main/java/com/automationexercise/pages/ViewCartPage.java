package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Page Object for the shopping cart. */
public class ViewCartPage extends BasePage {
    private static final String CART_URL = "https://www.automationexercise.com/view_cart";
    private static final By CART_ROWS = By.cssSelector("#cart_info_table tbody tr[id^='product-']");
    private static final By CART_TABLE = By.id("cart_info_table");
    private static final By EMPTY_CART_MESSAGE = By.id("empty_cart");
    private static final By EMPTY_CART_PRODUCTS_LINK = By.cssSelector("#empty_cart a[href='/products']");
    private static final By CHECKOUT_BUTTON = By.cssSelector("a.check_out");
    private static final By CART_HEADERS = By.cssSelector("#cart_info_table thead tr.cart_menu td");

    private final WebDriverWait wait;

    public ViewCartPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    private WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private boolean isVisible(By locator) {
        try {
            return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    public void openCartPage() {
        driver.navigate().to(CART_URL);
        wait.until(d -> isVisible(CART_TABLE) || isVisible(EMPTY_CART_MESSAGE));
    }

    public boolean isCartTableDisplayed() { return isVisible(CART_TABLE); }
    public boolean isEmptyCartMessageDisplayed() { return isVisible(EMPTY_CART_MESSAGE); }
    public String getEmptyCartMessage() {
        return visible(EMPTY_CART_MESSAGE).getText().replaceAll("\\s+", " ").trim();
    }
    public boolean isCheckoutButtonDisplayed() { return isVisible(CHECKOUT_BUTTON); }
    public void clickBuyProductsLink() { click(EMPTY_CART_PRODUCTS_LINK); }
    public void clickProceedToCheckout() { click(CHECKOUT_BUTTON); }

    public int getCartItemCount() {
        try {
            wait.until(d -> !d.findElements(CART_ROWS).isEmpty() || isVisible(EMPTY_CART_MESSAGE));
        } catch (Exception ignored) { }
        return driver.findElements(CART_ROWS).size();
    }

    private WebElement rowFor(String productName) {
        By row = By.xpath("//tr[starts-with(@id,'product-')][.//td[contains(@class,'cart_description')]//a[normalize-space()='" + productName + "']]");
        return visible(row);
    }

    public boolean containsProduct(String productName) {
        By row = By.xpath("//tr[starts-with(@id,'product-')][.//td[contains(@class,'cart_description')]//a[normalize-space()='" + productName + "']]");
        return !driver.findElements(row).isEmpty();
    }

    public String getProductQuantity(String productName) {
        return rowFor(productName).findElement(By.cssSelector("td.cart_quantity button")).getText().trim();
    }

    public String getProductUnitPrice(String productName) {
        return rowFor(productName).findElement(By.cssSelector("td.cart_price p")).getText().trim();
    }

    public String getProductLineTotal(String productName) {
        return rowFor(productName).findElement(By.cssSelector("td.cart_total p")).getText().trim();
    }

    public void removeProduct(String productName) {
        WebElement row = rowFor(productName);
        row.findElement(By.cssSelector("a.cart_quantity_delete")).click();
        wait.until(ExpectedConditions.stalenessOf(row));
    }

    public List<String> getColumnHeaders() {
        visible(CART_TABLE);
        List<String> headers = new ArrayList<>();
        for (WebElement header : driver.findElements(CART_HEADERS)) headers.add(header.getText().trim());
        return headers;
    }
}
