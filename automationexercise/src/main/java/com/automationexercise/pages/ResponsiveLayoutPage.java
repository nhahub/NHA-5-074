package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ResponsiveLayoutPage extends BasePage {

    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    // css
    private final By hamburgerToggleCssAttr = By.cssSelector("button.navbar-toggle");
    private final By navigationMenuCssAttr = By.cssSelector(".shop-menu ul.navbar-nav");
    private final By navigationLinksCssAttr = By.cssSelector(".shop-menu ul.navbar-nav > li > a");
    private final By loginFormCssAttr = By.cssSelector(".login-form");
    private final By signupFormCssAttr = By.cssSelector(".signup-form");

    public ResponsiveLayoutPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ---------------------------------------------------------------- helpers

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
                if (attempt == 1) {
                    throw e;
                }
            } catch (TimeoutException e) {
                if (attempt == 0 && isServiceUnavailablePage()) {
                    driver.navigate().refresh();
                    continue;
                }
                throw e;
            }
        }
        throw new TimeoutException("Timed out waiting for " + locator + " at URL " + driver.getCurrentUrl());
    }

    private boolean isServiceUnavailablePage() {
        String pageSource = driver.getPageSource().toLowerCase();
        return pageSource.contains("503 service unavailable")
                || pageSource.contains("service temporarily unavailable");
    }

    private void safeClick(By locator) {
        WebElement el = waitForVisible(locator);
        try {
            el.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void waitForPageReady() {
        wait.until(currentDriver -> "complete".equals(
                ((JavascriptExecutor) currentDriver).executeScript("return document.readyState")));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }

    private boolean isPresentAndDisplayed(By locator) {
        try {
            List<WebElement> elements = driver.findElements(locator);
            return !elements.isEmpty() && elements.get(0).isDisplayed();
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    // --------------------------------------------------------------- viewport

    /**
     * Emulates a viewport through the browser's devtools protocol. The operating system will not
     * shrink a real browser window below about 500 px, so window resizing cannot reach 375 px.
     */
    public void setViewport(int width, int height, boolean mobile) {
        if (!(driver instanceof HasCdp)) {
            throw new IllegalStateException("The current driver cannot emulate a viewport");
        }
        ((HasCdp) driver).executeCdpCommand("Emulation.setDeviceMetricsOverride", Map.of(
                "width", width,
                "height", height,
                "deviceScaleFactor", 1,
                "mobile", mobile));
    }

    public void resetViewport() {
        if (driver instanceof HasCdp) {
            ((HasCdp) driver).executeCdpCommand("Emulation.clearDeviceMetricsOverride", Map.of());
        }
    }

    public long getViewportWidth() {
        Object width = ((JavascriptExecutor) driver).executeScript("return window.innerWidth;");
        return width instanceof Number ? ((Number) width).longValue() : -1L;
    }

    // ------------------------------------------------------------ navigation

    public void openPage(String path) {
        for (int attempt = 0; attempt < 2; attempt++) {
            driver.navigate().to(SITE_ORIGIN + path);
            try {
                waitForPageReady();
                wait.until(ExpectedConditions.presenceOfElementLocated(navigationMenuCssAttr));
                return;
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    throw e;
                }
                driver.navigate().refresh();
            }
        }
    }

    // ------------------------------------------------------------- navigation

    public boolean isHamburgerToggleDisplayed() {
        return isPresentAndDisplayed(hamburgerToggleCssAttr);
    }

    public boolean isFullNavigationMenuDisplayed() {
        return isPresentAndDisplayed(navigationMenuCssAttr);
    }

    public void clickHamburgerToggle() {
        safeClick(hamburgerToggleCssAttr);
    }

    public boolean waitForNavigationExpanded() {
        try {
            return shortWait.until(currentDriver -> isPresentAndDisplayed(navigationMenuCssAttr) ? Boolean.TRUE : null);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean waitForNavigationCollapsed() {
        try {
            return shortWait.until(currentDriver -> !isPresentAndDisplayed(navigationMenuCssAttr) ? Boolean.TRUE : null);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public List<String> getDisplayedNavigationLinkTexts() {
        List<String> texts = new ArrayList<>();
        for (WebElement link : driver.findElements(navigationLinksCssAttr)) {
            if (link.isDisplayed()) {
                String text = normalize(link.getText());
                if (!text.isBlank()) {
                    texts.add(text);
                }
            }
        }
        return texts;
    }

    /** Taps a link in the expanded mobile menu, bypassing a #google_vignette ad when one takes over the click. */
    public void tapNavigationLink(String linkText) {
        By link = By.xpath("//div[contains(@class,'shop-menu')]//ul/li/a[normalize-space(.)='" + linkText + "']");
        String href = waitForVisible(link).getDomAttribute("href");
        safeClick(link);
        if (driver.getCurrentUrl().contains("#google_vignette") && href != null && !href.isBlank()) {
            driver.navigate().to(href.startsWith("/") ? SITE_ORIGIN + href : href);
        }
        waitForPageReady();
    }

    // ----------------------------------------------------------------- layout

    public boolean hasHorizontalScroll() {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return document.documentElement.scrollWidth > document.documentElement.clientWidth + 1;");
        return Boolean.TRUE.equals(result);
    }

    /** Scrolls the whole page top to bottom, one viewport at a time, so every section is rendered. */
    public void scrollThroughWholePage() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        long position = 0;
        long height = ((Number) js.executeScript("return document.body.scrollHeight;")).longValue();
        long step = Math.max(300, ((Number) js.executeScript("return window.innerHeight;")).longValue() - 100);
        while (position < height) {
            position += step;
            js.executeScript("window.scrollTo(0, arguments[0]);", position);
            height = ((Number) js.executeScript("return document.body.scrollHeight;")).longValue();
        }
        js.executeScript("window.scrollTo(0, 0);");
    }

    public boolean areLoginAndSignupFormsFittingViewport() {
        waitForVisible(loginFormCssAttr);
        waitForVisible(signupFormCssAttr);
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var width = document.documentElement.clientWidth;"
                        + "for (var i = 0; i < arguments.length; i++) {"
                        + "  var r = arguments[i].getBoundingClientRect();"
                        + "  if (r.left < 0 || r.right > width + 1) { return false; }"
                        + "}"
                        + "return true;",
                driver.findElement(loginFormCssAttr), driver.findElement(signupFormCssAttr));
        return Boolean.TRUE.equals(result);
    }

    /** True when the first element matching the locator stays inside the viewport width. */
    public boolean isElementFittingViewportWidth(By locator) {
        WebElement element = waitForVisible(locator);
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var r = arguments[0].getBoundingClientRect();"
                        + "return r.left >= 0 && r.right <= document.documentElement.clientWidth + 1;", element);
        return Boolean.TRUE.equals(result);
    }

    public boolean areNavigationLinksOverlapping() {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var nodes = Array.prototype.filter.call(document.querySelectorAll('.shop-menu ul.navbar-nav > li > a'),"
                        + " function (n) { return n.offsetWidth > 0 && n.offsetHeight > 0; });"
                        + "for (var i = 0; i < nodes.length; i++) {"
                        + "  for (var j = i + 1; j < nodes.length; j++) {"
                        + "    var a = nodes[i].getBoundingClientRect(), b = nodes[j].getBoundingClientRect();"
                        + "    var overlapX = Math.min(a.right, b.right) - Math.max(a.left, b.left);"
                        + "    var overlapY = Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top);"
                        + "    if (overlapX > 1 && overlapY > 1) { return true; }"
                        + "  }"
                        + "}"
                        + "return false;");
        return Boolean.TRUE.equals(result);
    }
}
