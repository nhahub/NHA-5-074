package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Set;

public class VideoTutorialsPage extends BasePage {

    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    // xpath
    private final By videoTutorialsLink = By.xpath("//div[contains(@class,'shop-menu')]//ul/li/a[normalize-space(.)='Video Tutorials']");

    public VideoTutorialsPage(WebDriver driver) {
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

    // ------------------------------------------------------------ navigation

    public void openPage(String path) {
        for (int attempt = 0; attempt < 2; attempt++) {
            driver.navigate().to(SITE_ORIGIN + path);
            try {
                waitForPageReady();
                waitForVisible(videoTutorialsLink);
                return;
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    throw e;
                }
                driver.navigate().refresh();
            }
        }
    }

    public boolean isVideoTutorialsLinkDisplayed() {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(videoTutorialsLink)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getVideoTutorialsLinkHref() {
        String href = waitForVisible(videoTutorialsLink).getDomAttribute("href");
        return href == null ? "" : href.trim();
    }

    /**
     * Clicks 'Video Tutorials'. The link may open the channel in the same tab or in a new one,
     * so the driver follows whichever window shows YouTube. A #google_vignette ad that swallows
     * the click is bypassed by opening the link target directly.
     */
    public void clickVideoTutorialsLink() {
        String originalHandle = driver.getWindowHandle();
        Set<String> handlesBefore = driver.getWindowHandles();
        String href = getVideoTutorialsLinkHref();
        safeClick(videoTutorialsLink);

        if (driver.getCurrentUrl().contains("#google_vignette") && !href.isBlank()) {
            driver.navigate().to(href);
        }

        try {
            wait.until(currentDriver -> currentDriver.getWindowHandles().size() > handlesBefore.size()
                    || currentDriver.getCurrentUrl().contains("youtube.com"));
        } catch (TimeoutException e) {
            if (!href.isBlank()) {
                driver.navigate().to(href);
            }
        }

        if (driver.getWindowHandles().size() > handlesBefore.size()) {
            for (String handle : driver.getWindowHandles()) {
                if (!handlesBefore.contains(handle) && !handle.equals(originalHandle)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }
        }
    }

    public boolean isYouTubeOpened() {
        try {
            return wait.until(currentDriver -> currentDriver.getCurrentUrl().contains("youtube.com"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
