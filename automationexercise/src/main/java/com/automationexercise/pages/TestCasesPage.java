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

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class TestCasesPage extends BasePage {

    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    // css
    private final By headerTestCasesLinkCssAttr = By.cssSelector(".shop-menu a[href='/test_cases']");
    private final By bannerTestCasesButtonCssAttr = By.cssSelector("#slider a[href='/test_cases']");

    // xpath
    private final By pageHeading = By.xpath("//h2[contains(translate(normalize-space(.),'" + UPPER + "','" + LOWER + "'),'test cases')]");
    private final By introText = By.xpath("//*[contains(normalize-space(.),'Below is the list of test Cases') "
            + "and not(.//*[contains(normalize-space(.),'Below is the list of test Cases')])]");
    private final By scenarioTitles = By.xpath("//a[starts-with(normalize-space(.),'Test Case ')]"
            + "[not(ancestor::div[contains(@class,'shop-menu')])]");
    private final By feedbackSection = By.xpath("//*[contains(translate(normalize-space(text()),'" + UPPER + "','" + LOWER + "'),'feedback for us')]");

    public TestCasesPage(WebDriver driver) {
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

    private void safeClick(WebElement el) {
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
        safeClick(link);
        if (driver.getCurrentUrl().contains("#google_vignette") && href != null && !href.isBlank()) {
            driver.navigate().to(href.startsWith("/") ? SITE_ORIGIN + href : href);
        }
        waitForPageReady();
    }

    private WebElement getScenarioTitleElement(int scenarioNumber) {
        waitForVisible(pageHeading);
        List<WebElement> titles = driver.findElements(scenarioTitles);
        if (scenarioNumber < 1 || scenarioNumber > titles.size()) {
            throw new IllegalArgumentException("Test case " + scenarioNumber + " is not in the list of " + titles.size());
        }
        return titles.get(scenarioNumber - 1);
    }

    /** The collapsible panel that a scenario title opens, found through the title's href (e.g. #collapse1). */
    private WebElement getScenarioPanel(WebElement title) {
        String href = title.getDomAttribute("href");
        if (href == null || href.isBlank() || !href.startsWith("#")) {
            throw new IllegalStateException("Scenario title has no collapse target: " + title.getText());
        }
        return driver.findElement(By.id(href.substring(1)));
    }

    // ------------------------------------------------------------ navigation

    public void openTestCasesPage() {
        for (int attempt = 0; attempt < 2; attempt++) {
            driver.navigate().to(SITE_ORIGIN + "/test_cases");
            try {
                waitForPageReady();
                waitForVisible(pageHeading);
                return;
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    throw e;
                }
                driver.navigate().refresh();
            }
        }
    }

    public void clickHeaderTestCasesLink() {
        clickLinkAndWaitForNavigation(headerTestCasesLinkCssAttr);
    }

    /** Clicks whichever slide's 'Test Cases' banner button is currently visible on the home page. */
    public void clickBannerTestCasesButton() {
        wait.until(currentDriver -> {
            for (WebElement button : currentDriver.findElements(bannerTestCasesButtonCssAttr)) {
                try {
                    if (button.isDisplayed()) {
                        String href = button.getDomAttribute("href");
                        safeClick(button);
                        if (currentDriver.getCurrentUrl().contains("#google_vignette") && href != null && !href.isBlank()) {
                            currentDriver.navigate().to(SITE_ORIGIN + href);
                        }
                        return true;
                    }
                } catch (StaleElementReferenceException ignored) {
                }
            }
            return null;
        });
        waitForPageReady();
    }

    public boolean isTestCasesPageOpened() {
        try {
            return shortWait.until(currentDriver -> {
                String path = URI.create(currentDriver.getCurrentUrl()).getPath();
                return "/test_cases".equals(path);
            }) && isDisplayedWithinShortWait(pageHeading);
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ---------------------------------------------------------- page content

    public String getPageHeadingText() {
        return normalize(waitForVisible(pageHeading).getDomProperty("textContent"));
    }

    public String getIntroText() {
        return normalize(waitForVisible(introText).getText());
    }

    public boolean isFeedbackSectionDisplayed() {
        return isDisplayedWithinShortWait(feedbackSection);
    }

    public boolean isFeedbackSectionAfterScenarioList() {
        List<WebElement> titles = driver.findElements(scenarioTitles);
        if (titles.isEmpty()) {
            return false;
        }
        WebElement last = titles.get(titles.size() - 1);
        WebElement feedback = waitForVisible(feedbackSection);
        return feedback.getRect().getY() > last.getRect().getY();
    }

    public void scrollToEndOfScenarioList() {
        List<WebElement> titles = driver.findElements(scenarioTitles);
        if (!titles.isEmpty()) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});", titles.get(titles.size() - 1));
        }
    }

    // ------------------------------------------------------------- scenarios

    public List<String> getScenarioTitles() {
        waitForVisible(pageHeading);
        List<String> titles = new ArrayList<>();
        for (WebElement title : driver.findElements(scenarioTitles)) {
            titles.add(normalize(title.getDomProperty("textContent")));
        }
        return titles;
    }

    public int getScenarioCount() {
        return getScenarioTitles().size();
    }

    /** Opens a scenario (1-based) and waits until its panel has finished expanding. */
    public void openScenario(int scenarioNumber) {
        WebElement title = getScenarioTitleElement(scenarioNumber);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", title);
        safeClick(title);
        WebElement panel = getScenarioPanel(getScenarioTitleElement(scenarioNumber));
        wait.until(currentDriver -> {
            String cssClass = panel.getDomAttribute("class");
            return panel.isDisplayed() && (cssClass == null || !cssClass.contains("collapsing"));
        });
    }

    public boolean isScenarioStepsDisplayed(int scenarioNumber) {
        try {
            WebElement panel = getScenarioPanel(getScenarioTitleElement(scenarioNumber));
            return shortWait.until(currentDriver -> panel.isDisplayed() && !panel.getText().isBlank());
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** The non-blank lines of a scenario's opened panel, in order. */
    public List<String> getScenarioSteps(int scenarioNumber) {
        WebElement panel = getScenarioPanel(getScenarioTitleElement(scenarioNumber));
        List<String> steps = new ArrayList<>();
        for (String line : panel.getText().split("\\R")) {
            String step = normalize(line);
            if (!step.isBlank()) {
                steps.add(step);
            }
        }
        return steps;
    }

    public boolean areScenarioStepsNumbered(int scenarioNumber) {
        WebElement panel = getScenarioPanel(getScenarioTitleElement(scenarioNumber));
        if (!panel.findElements(By.cssSelector("ol li")).isEmpty()) {
            return true;
        }
        List<String> steps = getScenarioSteps(scenarioNumber);
        for (int i = 0; i < steps.size(); i++) {
            if (!steps.get(i).startsWith((i + 1) + ".")) {
                return false;
            }
        }
        return !steps.isEmpty();
    }

    public boolean isScenarioListStillUsable() {
        List<WebElement> titles = driver.findElements(scenarioTitles);
        for (WebElement title : titles) {
            if (!title.isDisplayed()) {
                return false;
            }
        }
        return !titles.isEmpty();
    }

    /** True when every scenario title ends inside the viewport width (text wraps instead of being cut off). */
    public boolean areScenarioTitlesWithinViewportWidth() {
        waitForVisible(pageHeading);
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var width = document.documentElement.clientWidth;"
                        + "for (var i = 0; i < arguments[0].length; i++) {"
                        + "  var r = arguments[0][i].getBoundingClientRect();"
                        + "  if (r.left < 0 || r.right > width + 1) { return false; }"
                        + "}"
                        + "return arguments[0].length > 0;", driver.findElements(scenarioTitles));
        return Boolean.TRUE.equals(result);
    }

    public boolean isScenarioPanelWithinViewportWidth(int scenarioNumber) {
        WebElement panel = getScenarioPanel(getScenarioTitleElement(scenarioNumber));
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var r = arguments[0].getBoundingClientRect();"
                        + "return r.left >= 0 && r.right <= document.documentElement.clientWidth + 1;", panel);
        return Boolean.TRUE.equals(result);
    }
}
