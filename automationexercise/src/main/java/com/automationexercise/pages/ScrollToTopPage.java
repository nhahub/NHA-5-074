package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ScrollToTopPage extends BasePage {

    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    // css
    private final By scrollUpArrowCssAttr = By.cssSelector("#scrollUp");
    private final By headerMenuCssAttr = By.cssSelector(".shop-menu ul.navbar-nav");
    private final By subscriptionEmailInputCssAttr = By.cssSelector("#susbscribe_email");
    private final By subscriptionSubmitButtonCssAttr = By.cssSelector("#subscribe");

    public ScrollToTopPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ---------------------------------------------------------------- helpers

    private WebElement waitForPresent(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    private void waitForPageReady() {
        wait.until(currentDriver -> "complete".equals(
                ((JavascriptExecutor) currentDriver).executeScript("return document.readyState")));
    }

    private long getScrollPosition() {
        Object position = ((JavascriptExecutor) driver).executeScript("return Math.round(window.pageYOffset);");
        return position instanceof Number ? ((Number) position).longValue() : 0L;
    }

    // ------------------------------------------------------------ navigation

    public void openPage(String path) {
        for (int attempt = 0; attempt < 2; attempt++) {
            driver.navigate().to(SITE_ORIGIN + path);
            try {
                waitForPageReady();
                waitForPresent(headerMenuCssAttr);
                return;
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    throw e;
                }
                driver.navigate().refresh();
            }
        }
    }

    public void setDesktopViewport(int width, int height) {
        driver.manage().window().setSize(new Dimension(width, height));
    }

    // -------------------------------------------------------------- scrolling

    public void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    public void scrollToTopManually() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
    }

    /** Scrolls down in steps, as a user would, until the arrow shows up. */
    public void scrollDownUntilArrowAppears() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, Math.max(600, window.innerHeight));");
    }

    public boolean isScrolledToTop() {
        return getScrollPosition() == 0L;
    }

    public boolean waitUntilScrolledToTop() {
        try {
            return shortWait.until(currentDriver -> getScrollPosition() == 0L);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isPageLongerThanViewport() {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return document.body.scrollHeight > window.innerHeight;");
        return Boolean.TRUE.equals(result);
    }

    // ---------------------------------------------------------------- arrow

    /** Waits up to the short timeout for the arrow to be displayed. */
    public boolean isScrollUpArrowVisible() {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(scrollUpArrowCssAttr)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Waits up to the short timeout for the arrow to be hidden or absent (it fades out). */
    public boolean isScrollUpArrowHidden() {
        try {
            return shortWait.until(ExpectedConditions.invisibilityOfElementLocated(scrollUpArrowCssAttr));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public int getScrollUpArrowCount() {
        return driver.findElements(scrollUpArrowCssAttr).size();
    }

    public boolean isScrollUpArrowInBottomRightCorner() {
        WebElement arrow = shortWait.until(ExpectedConditions.visibilityOfElementLocated(scrollUpArrowCssAttr));
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var r = arguments[0].getBoundingClientRect();"
                        + "return r.left > window.innerWidth / 2 && r.top > window.innerHeight / 2;", arrow);
        return Boolean.TRUE.equals(result);
    }

    public void clickScrollUpArrow() {
        WebElement arrow = shortWait.until(ExpectedConditions.elementToBeClickable(scrollUpArrowCssAttr));
        try {
            arrow.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", arrow);
        }
    }

    /**
     * Clicks the arrow and samples the scroll position until the page reaches the top.
     * A smooth scroll is a run of positions that never move back down and that ends at 0.
     */
    public List<Long> clickScrollUpArrowAndCapturePositions() {
        List<Long> positions = new ArrayList<>();
        positions.add(getScrollPosition());
        clickScrollUpArrow();
        long deadline = System.currentTimeMillis() + 10000;
        while (System.currentTimeMillis() < deadline) {
            long position = getScrollPosition();
            positions.add(position);
            if (position == 0L) {
                break;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return positions;
    }

    public boolean isHeaderMenuInViewport() {
        try {
            WebElement header = shortWait.until(ExpectedConditions.visibilityOfElementLocated(headerMenuCssAttr));
            Object result = ((JavascriptExecutor) driver).executeScript(
                    "var r = arguments[0].getBoundingClientRect();"
                            + "return r.top >= 0 && r.bottom <= window.innerHeight;", header);
            return Boolean.TRUE.equals(result);
        } catch (TimeoutException | StaleElementReferenceException e) {
            return false;
        }
    }

    /** True when the arrow's box overlaps the subscription email input or its submit button. */
    public boolean doesArrowOverlapSubscriptionControls() {
        WebElement arrow = shortWait.until(ExpectedConditions.visibilityOfElementLocated(scrollUpArrowCssAttr));
        WebElement input = waitForPresent(subscriptionEmailInputCssAttr);
        WebElement button = waitForPresent(subscriptionSubmitButtonCssAttr);
        Object result = ((JavascriptExecutor) driver).executeScript(
                "function overlaps(a, b) {"
                        + "  var x = a.getBoundingClientRect(), y = b.getBoundingClientRect();"
                        + "  return x.left < y.right && x.right > y.left && x.top < y.bottom && x.bottom > y.top;"
                        + "}"
                        + "return overlaps(arguments[0], arguments[1]) || overlaps(arguments[0], arguments[2]);",
                arrow, input, button);
        return Boolean.TRUE.equals(result);
    }
}
