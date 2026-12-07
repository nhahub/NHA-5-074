package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class HeaderNavigationPage extends BasePage {

    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private static final int HTTP_TIMEOUT_MILLIS = 10000;
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    // css
    private final By headerMenuCssAttr = By.cssSelector(".shop-menu ul.navbar-nav");
    private final By siteLogoCssAttr = By.cssSelector(".logo a[href='/']");
    private final By homeLinkAnywhereCssAttr = By.cssSelector("a[href='/']");
    private final By emptyCartMessageCssAttr = By.cssSelector("#empty_cart");
    private final By cartSectionCssAttr = By.cssSelector("#cart_items");

    // xpath
    private final By headerLinks = By.xpath("//div[contains(@class,'shop-menu')]//ul/li/a");
    private final By loggedInAsText = By.xpath("//div[contains(@class,'shop-menu')]//a[contains(., 'Logged in as')]");
    private final By loginFormHeading = By.xpath("//div[contains(@class,'login-form')]/h2[contains(., 'Login to your account')]");
    private final By signupFormHeading = By.xpath("//div[contains(@class,'signup-form')]/h2[contains(., 'New User Signup!')]");

    public HeaderNavigationPage(WebDriver driver) {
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

    private By headerLinkByText(String linkText) {
        return By.xpath("//div[contains(@class,'shop-menu')]//ul/li/a[normalize-space(.)='" + linkText + "']");
    }

    private By headingContaining(String lowerCaseText) {
        return By.xpath("//h2[contains(translate(normalize-space(.),'" + UPPER + "','" + LOWER + "'),'" + lowerCaseText + "')]");
    }

    private boolean isDisplayedWithinShortWait(By locator) {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Clicks a link and, when a #google_vignette ad hijacks the click, opens the link target directly. */
    private void clickLinkAndWaitForNavigation(By locator) {
        WebElement link = waitForVisible(locator);
        String href = link.getDomAttribute("href");
        safeClick(locator);
        if (driver.getCurrentUrl().contains("#google_vignette") && href != null && !href.isBlank()) {
            driver.navigate().to(href.startsWith("/") ? SITE_ORIGIN + href : href);
        }
        waitForPageReady();
    }

    // ------------------------------------------------------------ navigation

    public void openPage(String path) {
        for (int attempt = 0; attempt < 2; attempt++) {
            driver.navigate().to(SITE_ORIGIN + path);
            try {
                waitForPageReady();
                waitForVisible(headerMenuCssAttr);
                return;
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    throw e;
                }
                driver.navigate().refresh();
            }
        }
    }

    public void clickHeaderLink(String linkText) {
        clickLinkAndWaitForNavigation(headerLinkByText(linkText));
        waitForVisible(headerMenuCssAttr);
    }

    public void clickSiteLogo() {
        clickLinkAndWaitForNavigation(siteLogoCssAttr);
    }

    public boolean isSiteLogoDisplayed() {
        return isDisplayedWithinShortWait(siteLogoCssAttr);
    }

    public String getCurrentPath() {
        String path = URI.create(driver.getCurrentUrl()).getPath();
        return path == null || path.isEmpty() ? "/" : path;
    }

    public boolean waitForPath(String expectedPath) {
        try {
            return shortWait.until(currentDriver -> expectedPath.equals(getCurrentPath()));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void goBack() {
        driver.navigate().back();
        waitForPageReady();
        waitForVisible(headerMenuCssAttr);
    }

    public void goForward() {
        driver.navigate().forward();
        waitForPageReady();
        waitForVisible(headerMenuCssAttr);
    }

    public void refreshPage() {
        driver.navigate().refresh();
        waitForPageReady();
        waitForVisible(headerMenuCssAttr);
    }

    // ---------------------------------------------------------- header state

    public List<String> getHeaderLinkTexts() {
        waitForVisible(headerMenuCssAttr);
        List<String> texts = new ArrayList<>();
        for (WebElement link : driver.findElements(headerLinks)) {
            String text = normalize(link.getText());
            if (!text.isBlank()) {
                texts.add(text);
            }
        }
        return texts;
    }

    public boolean isHeaderLinkDisplayed(String linkText) {
        waitForVisible(headerMenuCssAttr);
        for (WebElement link : driver.findElements(headerLinkByText(linkText))) {
            if (link.isDisplayed()) {
                return true;
            }
        }
        return false;
    }

    public boolean isHeaderLinkClickable(String linkText) {
        waitForVisible(headerMenuCssAttr);
        for (WebElement link : driver.findElements(headerLinkByText(linkText))) {
            String href = link.getDomAttribute("href");
            if (link.isDisplayed() && link.isEnabled() && href != null && !href.isBlank()) {
                return true;
            }
        }
        return false;
    }

    public boolean areHeaderLinksClickable(List<String> linkTexts) {
        for (String linkText : linkTexts) {
            if (!isHeaderLinkClickable(linkText)) {
                return false;
            }
        }
        return true;
    }

    public boolean isLoggedInAsDisplayed() {
        waitForVisible(headerMenuCssAttr);
        for (WebElement element : driver.findElements(loggedInAsText)) {
            if (element.isDisplayed()) {
                return true;
            }
        }
        return false;
    }

    public String getHeaderLinkHref(String linkText) {
        return waitForVisible(headerLinkByText(linkText)).getDomAttribute("href");
    }

    // ----------------------------------------------------- page content checks

    public boolean isProductsPageDisplayed() {
        return waitForPath("/products") && isDisplayedWithinShortWait(headingContaining("all products"));
    }

    public boolean isCartPageDisplayed() {
        return waitForPath("/view_cart") && isDisplayedWithinShortWait(cartSectionCssAttr);
    }

    public boolean isEmptyCartMessageDisplayed() {
        try {
            WebElement message = shortWait.until(ExpectedConditions.visibilityOfElementLocated(emptyCartMessageCssAttr));
            return message.getText().toLowerCase().contains("cart is empty");
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isContactUsPageDisplayed() {
        return waitForPath("/contact_us") && isDisplayedWithinShortWait(headingContaining("get in touch"));
    }

    public boolean isFeedbackSectionDisplayed() {
        return isDisplayedWithinShortWait(headingContaining("feedback for us"));
    }

    public boolean isLoginAndSignupPageDisplayed() {
        return waitForPath("/login")
                && isDisplayedWithinShortWait(loginFormHeading)
                && isDisplayedWithinShortWait(signupFormHeading);
    }

    // ---------------------------------------------------------------- keyboard

    private String getFocusedHeaderLinkText() {
        try {
            WebElement active = driver.switchTo().activeElement();
            boolean insideHeader = !active.findElements(
                    By.xpath("ancestor-or-self::div[contains(@class,'shop-menu')]")).isEmpty();
            return insideHeader ? normalize(active.getText()) : null;
        } catch (StaleElementReferenceException e) {
            return null;
        }
    }

    private void resetKeyboardFocus() {
        ((JavascriptExecutor) driver).executeScript(
                "if (document.activeElement) { document.activeElement.blur(); } window.scrollTo(0, 0);");
    }

    /** Presses Tab from the top of the page and returns the header links in the order they received focus. */
    public List<String> tabThroughHeaderLinks(int maxTabs) {
        waitForVisible(headerMenuCssAttr);
        resetKeyboardFocus();
        List<String> focusedLinks = new ArrayList<>();
        for (int i = 0; i < maxTabs; i++) {
            new Actions(driver).sendKeys(Keys.TAB).perform();
            String text = getFocusedHeaderLinkText();
            if (text != null && !text.isBlank() && !focusedLinks.contains(text)) {
                focusedLinks.add(text);
            }
            if ("Contact us".equals(text)) {
                break;
            }
        }
        return focusedLinks;
    }

    public boolean tabToHeaderLink(String linkText, int maxTabs) {
        waitForVisible(headerMenuCssAttr);
        resetKeyboardFocus();
        for (int i = 0; i < maxTabs; i++) {
            new Actions(driver).sendKeys(Keys.TAB).perform();
            if (linkText.equals(getFocusedHeaderLinkText())) {
                return true;
            }
        }
        return false;
    }

    /** Presses Enter on the focused header link, with the same #google_vignette fallback as mouse clicks. */
    public void pressEnterOnFocusedHeaderLink() {
        String href = driver.switchTo().activeElement().getDomAttribute("href");
        new Actions(driver).sendKeys(Keys.ENTER).perform();
        if (driver.getCurrentUrl().contains("#google_vignette") && href != null && !href.isBlank()) {
            driver.navigate().to(href.startsWith("/") ? SITE_ORIGIN + href : href);
        }
        waitForPageReady();
    }

    // ------------------------------------------------------- unknown pages

    public int getHttpStatus(String path) {
        try {
            URL url = new URI(SITE_ORIGIN + path).toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            try {
                connection.setConnectTimeout(HTTP_TIMEOUT_MILLIS);
                connection.setReadTimeout(HTTP_TIMEOUT_MILLIS);
                connection.setRequestMethod("GET");
                return connection.getResponseCode();
            } finally {
                connection.disconnect();
            }
        } catch (IOException | java.net.URISyntaxException e) {
            throw new IllegalStateException("Failed to request " + path, e);
        }
    }

    public void openNonExistentPage(String path) {
        driver.navigate().to(SITE_ORIGIN + path);
        waitForPageReady();
    }

    public boolean isServerErrorDetailsExposed() {
        String pageSource = driver.getPageSource().toLowerCase();
        String[] leakMarkers = {"traceback", "stack trace", "stacktrace", "whoops", "werkzeug",
                "laravel", "django", "apache/", "nginx/", "exception in", "at line"};
        for (String marker : leakMarkers) {
            if (pageSource.contains(marker)) {
                return true;
            }
        }
        return false;
    }

    public String getVisiblePageText() {
        return normalize(driver.findElement(By.tagName("body")).getText());
    }

    /** Uses an on-page Home link when there is one, otherwise opens the site root directly. */
    public void returnToHomePage() {
        List<WebElement> homeLinks = driver.findElements(homeLinkAnywhereCssAttr);
        for (WebElement homeLink : homeLinks) {
            if (homeLink.isDisplayed()) {
                clickLinkAndWaitForNavigation(homeLinkAnywhereCssAttr);
                return;
            }
        }
        driver.navigate().to(SITE_ORIGIN + "/");
        waitForPageReady();
    }
}
