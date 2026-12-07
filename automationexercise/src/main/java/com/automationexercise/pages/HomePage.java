package com.automationexercise.pages;

import com.automationexercise.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class HomePage extends BasePage {

    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    // banner / slider
    private final By sliderCssAttr = By.cssSelector("#slider");
    private final By bannerHeadingCssAttr = By.cssSelector("#slider h1");
    private final By bannerSlidesCssAttr = By.cssSelector("#slider-carousel .carousel-inner .item");
    private final By activeBannerSlideCssAttr = By.cssSelector("#slider-carousel .carousel-inner .item.active");
    private final By bannerNextControlCssAttr = By.cssSelector("#slider-carousel .right.control-carousel");
    private final By bannerPreviousControlCssAttr = By.cssSelector("#slider-carousel .left.control-carousel");
    private final By bannerTestCasesButtonCssAttr = By.cssSelector("#slider a[href='/test_cases']");
    private final By bannerApiListButtonCssAttr = By.cssSelector("#slider a[href='/api_list']");

    // sidebars
    private final By categorySidebarCssAttr = By.cssSelector(".left-sidebar .category-products");
    private final By brandsSidebarCssAttr = By.cssSelector(".left-sidebar .brands_products");
    private final By categoryNamesCssAttr = By.cssSelector(".left-sidebar .category-products .panel-title a");
    private final By brandEntriesCssAttr = By.cssSelector(".left-sidebar .brands-name ul li a");

    // features items
    private final By featuresItemsTitleCssAttr = By.cssSelector(".features_items h2.title");
    private final By featuredProductCardsCssAttr = By.cssSelector(".features_items .product-image-wrapper");
    private final By firstFeaturedProductCardCssAttr = By.cssSelector(".features_items .product-image-wrapper:first-child");
    private final By firstFeaturedProductImageCssAttr = By.cssSelector(".features_items .product-image-wrapper .productinfo img");
    private final By firstFeaturedProductPriceCssAttr = By.cssSelector(".features_items .product-image-wrapper .productinfo h2");
    private final By firstFeaturedProductNameCssAttr = By.cssSelector(".features_items .product-image-wrapper .productinfo p");
    private final By firstFeaturedProductAddToCartCssAttr = By.cssSelector(".features_items .product-image-wrapper .product-overlay .add-to-cart");
    private final By firstFeaturedProductViewProductCssAttr = By.cssSelector(".features_items .product-image-wrapper .choose a[href^='/product_details/']");

    // product details
    private final By productInformationCssAttr = By.cssSelector(".product-information");
    private final By productInformationNameCssAttr = By.cssSelector(".product-information h2");
    private final By productInformationPriceCssAttr = By.cssSelector(".product-information span span");

    // recommended items
    private final By recommendedItemsTitleCssAttr = By.cssSelector(".recommended_items h2.title");
    private final By recommendedProductCardsCssAttr = By.cssSelector(".recommended_items .product-image-wrapper");

    // subscription / footer
    private final By subscriptionHeadingCssAttr = By.cssSelector("#footer .footer-widget .single-widget h2");
    private final By subscriptionEmailInputCssAttr = By.cssSelector("#susbscribe_email");
    private final By subscriptionSubmitButtonCssAttr = By.cssSelector("#subscribe");
    private final By footerCssAttr = By.cssSelector("#footer");
    private final By footerCopyrightCssAttr = By.cssSelector("#footer .footer-bottom p");

    // xpath
    private final By subscriptionSection = By.xpath("//div[contains(@class,'single-widget')][.//input[@id='susbscribe_email']]");
    private final By subscriptionDescription = By.xpath("//div[contains(@class,'single-widget')][.//input[@id='susbscribe_email']]//p");

    public HomePage(WebDriver driver) {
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

    private boolean isDisplayedWithinShortWait(By locator) {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean isAnyDisplayed(By locator) {
        try {
            return shortWait.until(currentDriver -> {
                try {
                    for (WebElement element : currentDriver.findElements(locator)) {
                        if (element.isDisplayed()) {
                            return true;
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                }
                return null;
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    private boolean isAnyClickable(By locator) {
        try {
            return shortWait.until(currentDriver -> {
                try {
                    for (WebElement element : currentDriver.findElements(locator)) {
                        if (element.isDisplayed() && element.isEnabled()) {
                            return true;
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                }
                return null;
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void scrollTo(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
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

    public String getPageTitle() {
        return driver.getTitle();
    }

    public void openHomePage() {
        for (int attempt = 0; attempt < 2; attempt++) {
            driver.navigate().to(SITE_ORIGIN + "/");
            try {
                waitForVisible(sliderCssAttr);
                return;
            } catch (TimeoutException e) {
                if (attempt == 1) {
                    throw e;
                }
                driver.navigate().refresh();
            }
        }
    }

    public void openHomePageOverHttp() {
        driver.navigate().to("http://automationexercise.com/");
        waitForPageReady();
        waitForVisible(sliderCssAttr);
    }

    public boolean isHomePageUrl() {
        try {
            return shortWait.until(currentDriver -> {
                String path = java.net.URI.create(currentDriver.getCurrentUrl()).getPath();
                return path == null || path.isEmpty() || "/".equals(path);
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------- banner

    public String getBannerHeadingText() {
        return normalize(waitForVisible(bannerHeadingCssAttr).getText());
    }

    public boolean isTestCasesBannerButtonDisplayed() {
        return isAnyDisplayed(bannerTestCasesButtonCssAttr);
    }

    public boolean isApiListBannerButtonDisplayed() {
        return isAnyDisplayed(bannerApiListButtonCssAttr);
    }

    public boolean isTestCasesBannerButtonClickable() {
        return isAnyClickable(bannerTestCasesButtonCssAttr);
    }

    public boolean isApiListBannerButtonClickable() {
        return isAnyClickable(bannerApiListButtonCssAttr);
    }

    public int getBannerSlideCount() {
        waitForVisible(sliderCssAttr);
        return driver.findElements(bannerSlidesCssAttr).size();
    }

    public int getActiveBannerSlideIndex() {
        List<WebElement> slides = driver.findElements(bannerSlidesCssAttr);
        for (int i = 0; i < slides.size(); i++) {
            String cssClass = slides.get(i).getDomAttribute("class");
            if (cssClass != null && cssClass.contains("active")) {
                return i;
            }
        }
        return -1;
    }

    /** Waits for the carousel to leave the given slide; returns false when it never changes. */
    public boolean waitForBannerSlideToChangeFrom(int previousIndex) {
        try {
            return shortWait.until(currentDriver -> {
                int current = getActiveBannerSlideIndex();
                return current != previousIndex && current != -1 ? Boolean.TRUE : null;
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void clickNextBannerSlide() {
        safeClick(bannerNextControlCssAttr);
    }

    public void clickPreviousBannerSlide() {
        safeClick(bannerPreviousControlCssAttr);
    }

    /** Checks every slide (visible or not) for the AutomationExercise heading and both banner buttons. */
    public boolean doAllBannerSlidesShowHeadingAndButtons() {
        waitForVisible(sliderCssAttr);
        List<WebElement> slides = driver.findElements(bannerSlidesCssAttr);
        if (slides.isEmpty()) {
            return false;
        }
        for (WebElement slide : slides) {
            String heading = normalize(slide.findElement(By.tagName("h1")).getDomProperty("textContent"))
                    .replace(" ", "").toLowerCase();
            boolean hasHeading = heading.contains("automationexercise");
            boolean hasTestCasesButton = !slide.findElements(By.cssSelector("a[href='/test_cases']")).isEmpty();
            boolean hasApiButton = !slide.findElements(By.cssSelector("a[href='/api_list']")).isEmpty();
            if (!hasHeading || !hasTestCasesButton || !hasApiButton) {
                return false;
            }
        }
        return true;
    }

    // -------------------------------------------------------------- sidebars

    public boolean isCategorySidebarDisplayed() {
        return isDisplayedWithinShortWait(categorySidebarCssAttr);
    }

    public boolean isBrandsSidebarDisplayed() {
        return isDisplayedWithinShortWait(brandsSidebarCssAttr);
    }

    public List<String> getCategoryNames() {
        waitForVisible(categorySidebarCssAttr);
        List<String> names = new ArrayList<>();
        for (WebElement element : driver.findElements(categoryNamesCssAttr)) {
            String text = normalize(element.getText());
            if (!text.isBlank()) {
                names.add(text);
            }
        }
        return names;
    }

    public List<String> getBrandEntries() {
        waitForVisible(brandsSidebarCssAttr);
        List<String> entries = new ArrayList<>();
        for (WebElement element : driver.findElements(brandEntriesCssAttr)) {
            String text = normalize(element.getDomProperty("textContent"));
            if (!text.isBlank()) {
                entries.add(text);
            }
        }
        return entries;
    }

    /** True when the sidebar entries are displayed and none of them overlaps the next one. */
    public boolean areSidebarEntriesReadableWithoutOverlap() {
        waitForVisible(brandsSidebarCssAttr);
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var nodes = document.querySelectorAll('.left-sidebar .brands-name ul li a');"
                        + "var prev = null;"
                        + "for (var i = 0; i < nodes.length; i++) {"
                        + "  var r = nodes[i].getBoundingClientRect();"
                        + "  if (r.width === 0 || r.height === 0) { return false; }"
                        + "  if (prev !== null && r.top < prev.bottom - 1) { return false; }"
                        + "  prev = r;"
                        + "}"
                        + "return nodes.length > 0;");
        return Boolean.TRUE.equals(result);
    }

    public void clickBrand(String brandName) {
        By brandLink = By.xpath("//div[contains(@class,'brands-name')]//a[contains(normalize-space(.),'" + brandName + "')]");
        clickLinkAndWaitForNavigation(brandLink);
    }

    public boolean isBrandPageOpened(String brandName) {
        try {
            return shortWait.until(ExpectedConditions.urlContains("/brand_products/" + brandName));
        } catch (TimeoutException e) {
            return false;
        }
    }

    // -------------------------------------------------------- features items

    public boolean isFeaturesItemsDisplayed() {
        return isDisplayedWithinShortWait(featuresItemsTitleCssAttr);
    }

    public String getFeaturesItemsTitle() {
        return normalize(waitForVisible(featuresItemsTitleCssAttr).getDomProperty("textContent"));
    }

    public int getFeaturedProductCount() {
        waitForVisible(featuresItemsTitleCssAttr);
        return driver.findElements(featuredProductCardsCssAttr).size();
    }

    public void scrollToFeaturesItems() {
        scrollTo(featuresItemsTitleCssAttr);
    }

    public void hoverFirstFeaturedProduct() {
        WebElement card = waitForVisible(firstFeaturedProductCardCssAttr);
        new Actions(driver).moveToElement(card).perform();
    }

    public boolean isFirstFeaturedProductImageLoaded() {
        WebElement image = waitForVisible(firstFeaturedProductImageCssAttr);
        Object loaded = ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].complete && arguments[0].naturalWidth > 0;", image);
        return Boolean.TRUE.equals(loaded);
    }

    public String getFirstFeaturedProductPrice() {
        return normalize(waitForVisible(firstFeaturedProductPriceCssAttr).getText());
    }

    public String getFirstFeaturedProductName() {
        return normalize(waitForVisible(firstFeaturedProductNameCssAttr).getText());
    }

    public boolean isFirstFeaturedProductAddToCartDisplayed() {
        return isAnyDisplayed(firstFeaturedProductAddToCartCssAttr);
    }

    public boolean isFirstFeaturedProductViewProductDisplayed() {
        return isAnyDisplayed(firstFeaturedProductViewProductCssAttr);
    }

    public void clickViewProductOnFirstFeaturedProduct() {
        scrollToFeaturesItems();
        hoverFirstFeaturedProduct();
        clickLinkAndWaitForNavigation(firstFeaturedProductViewProductCssAttr);
    }

    public boolean isProductDetailsPageOpened() {
        try {
            return shortWait.until(ExpectedConditions.urlContains("/product_details/"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getProductDetailsName() {
        return normalize(waitForVisible(productInformationNameCssAttr).getText());
    }

    public String getProductDetailsPrice() {
        return normalize(waitForVisible(productInformationPriceCssAttr).getText());
    }

    public String getProductDetailsInformationText() {
        return normalize(waitForVisible(productInformationCssAttr).getText());
    }

    // ------------------------------------------------------ recommended items

    public void scrollToRecommendedItems() {
        scrollTo(recommendedItemsTitleCssAttr);
    }

    public boolean isRecommendedItemsDisplayed() {
        return isDisplayedWithinShortWait(recommendedItemsTitleCssAttr);
    }

    public String getRecommendedItemsTitle() {
        return normalize(waitForVisible(recommendedItemsTitleCssAttr).getDomProperty("textContent"));
    }

    public int getRecommendedProductCount() {
        waitForVisible(recommendedItemsTitleCssAttr);
        return driver.findElements(recommendedProductCardsCssAttr).size();
    }

    // ---------------------------------------------------- subscription/footer

    public void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    public void scrollToSubscription() {
        scrollTo(subscriptionEmailInputCssAttr);
    }

    public boolean isSubscriptionHeadingDisplayed() {
        return isDisplayedWithinShortWait(subscriptionHeadingCssAttr);
    }

    public String getSubscriptionHeadingText() {
        return normalize(waitForVisible(subscriptionHeadingCssAttr).getDomProperty("textContent"));
    }

    public String getSubscriptionDescriptionText() {
        waitForVisible(subscriptionSection);
        List<WebElement> paragraphs = driver.findElements(subscriptionDescription);
        return paragraphs.isEmpty() ? "" : normalize(paragraphs.get(0).getText());
    }

    public boolean isSubscriptionEmailInputDisplayed() {
        return isDisplayedWithinShortWait(subscriptionEmailInputCssAttr);
    }

    public boolean isSubscriptionSubmitButtonDisplayed() {
        return isDisplayedWithinShortWait(subscriptionSubmitButtonCssAttr);
    }

    /** True when the subscription email input and the submit button sit on the same row of the form. */
    public boolean areSubscriptionControlsAligned() {
        WebElement input = waitForVisible(subscriptionEmailInputCssAttr);
        WebElement button = waitForVisible(subscriptionSubmitButtonCssAttr);
        int inputMiddle = input.getRect().getY() + input.getRect().getHeight() / 2;
        int buttonTop = button.getRect().getY();
        int buttonBottom = buttonTop + button.getRect().getHeight();
        return inputMiddle >= buttonTop && inputMiddle <= buttonBottom;
    }

    public boolean isFooterDisplayed() {
        return isDisplayedWithinShortWait(footerCssAttr);
    }

    public String getFooterCopyrightText() {
        return normalize(waitForVisible(footerCopyrightCssAttr).getText());
    }

    public boolean isFooterBelowSubscription() {
        WebElement subscription = waitForVisible(subscriptionEmailInputCssAttr);
        WebElement copyright = waitForVisible(footerCopyrightCssAttr);
        return copyright.getRect().getY() > subscription.getRect().getY();
    }

    public boolean isFooterTextFullyVisible() {
        WebElement copyright = waitForVisible(footerCopyrightCssAttr);
        Object result = ((JavascriptExecutor) driver).executeScript(
                "var r = arguments[0].getBoundingClientRect();"
                        + "return r.left >= 0 && r.right <= document.documentElement.clientWidth"
                        + " && arguments[0].scrollWidth <= arguments[0].clientWidth + 1;", copyright);
        return Boolean.TRUE.equals(result);
    }
}
