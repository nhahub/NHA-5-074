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

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ProductsPage extends BasePage {

    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    private final By productsNavLinkCss = By.cssSelector("a[href='/products']");
    private final By pageHeadingCss = By.cssSelector("h2.title.text-center");
    private final By breadcrumbActiveCss = By.cssSelector(".breadcrumb li.active");
    private final By breadcrumbProductsLinkCss = By.cssSelector(".breadcrumb li a[href='/products']");

    private final By searchInputId = By.id("search_product");
    private final By searchButtonId = By.id("submit_search");

    private final By productCardsCss = By.cssSelector(".features_items .product-image-wrapper");
    private final By productNamesCss = By.cssSelector(".features_items .productinfo p");
    private final By productPricesCss = By.cssSelector(".features_items .productinfo h2");
    private final By productImagesCss = By.cssSelector(".features_items .productinfo img");
    private final By firstViewProductLinkCss = By.cssSelector(".features_items .choose a[href^='/product_details/']");
    private final By productDetailImageCss = By.cssSelector(".view-product img");
    private final By productDetailNameCss = By.cssSelector(".product-information h2");
    private final By productDetailCategoryCss = By.xpath("//div[contains(@class,'product-information')]/p[contains(.,'Category:')]");
    private final By productDetailPriceCss = By.cssSelector(".product-information span span");
    private final By productDetailAvailabilityCss = By.xpath("//div[contains(@class,'product-information')]/p[b[contains(.,'Availability:')]]");
    private final By productDetailConditionCss = By.xpath("//div[contains(@class,'product-information')]/p[b[contains(.,'Condition:')]]");
    private final By productDetailBrandCss = By.xpath("//div[contains(@class,'product-information')]/p[b[contains(.,'Brand:')]]");

    private final By quantityInputId = By.id("quantity");
    private final By detailAddToCartButtonCss = By.cssSelector("button.cart");
    private final By firstProductAddToCartCss = By.cssSelector(".features_items .product-image-wrapper .productinfo a.add-to-cart");
    private final By cartModalCss = By.id("cartModal");
    private final By cartModalMessageCss = By.cssSelector("#cartModal .modal-body p");
    private final By cartModalTitleCss = By.cssSelector("#cartModal .modal-title");
    private final By viewCartInModalCss = By.cssSelector("#cartModal a[href='/view_cart']");
    private final By continueShoppingButtonCss = By.cssSelector("#cartModal button.close-modal");

    private final By leftSidebarCss = By.cssSelector(".left-sidebar");
    private final By categoryPanelHeadingsCss = By.cssSelector("#accordian .panel-heading .panel-title a");
    private final By brandLinksCss = By.cssSelector(".brands_products .brands-name ul li a");

    private final By reviewNameInputId = By.id("name");
    private final By reviewEmailInputId = By.id("email");
    private final By reviewTextareaId = By.id("review");
    private final By reviewSubmitButtonId = By.id("button-review");
    private final By reviewSuccessAlertCss = By.cssSelector("#review-section .alert-success span");

    private final By validationAlertsCss = By.cssSelector(
            ".alert-danger, .alert-warning, .error-message, #search_error, #quantity_error"
    );

    public ProductsPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private void clearAdOverlays() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript(
                    "if (window.location.hash && window.location.hash.includes('google_vignette')) {" +
                            "  try { history.replaceState(null, '', window.location.pathname + window.location.search); } catch (e) {}" +
                            "}" +
                            "const selectors = [" +
                            "  'iframe[id^=\"aswift_\"]'," +
                            "  'iframe[id^=\"google_ads_iframe\"]'," +
                            "  'ins.adsbygoogle'," +
                            "  'div[id^=\"ad_position_\"]'," +
                            "  'div[data-google-query-id]'," +
                            "  'div[id^=\"google_vignette\"]'" +
                            "];" +
                            "for (const sel of selectors) {" +
                            "  document.querySelectorAll(sel).forEach(el => {" +
                            "    el.style.setProperty('display', 'none', 'important');" +
                            "    el.style.setProperty('visibility', 'hidden', 'important');" +
                            "    el.style.setProperty('pointer-events', 'none', 'important');" +
                            "    try { el.remove(); } catch (e) {}" +
                            "  });" +
                            "}" +
                            "if (document.body) { document.body.style.removeProperty('overflow'); }"
            );
        } catch (Exception ignored) {
        }
    }

    private WebElement waitForVisible(By locator) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                WebElement el = wait.until(d -> {
                    clearAdOverlays();
                    List<WebElement> items = d.findElements(locator);
                    for (WebElement item : items) {
                        if (item.isDisplayed()) {
                            return item;
                        }
                    }
                    return items.isEmpty() ? null : items.get(0);
                });
                try {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
                } catch (Exception ignored) {
                }
                clearAdOverlays();
                return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            } catch (StaleElementReferenceException e) {
                if (attempt == 2) {
                    throw e;
                }
            }
        }
        throw new TimeoutException("Timed out waiting for " + locator + " at URL " + driver.getCurrentUrl());
    }

    private void safeClick(By locator) {
        clearAdOverlays();
        WebElement el = waitForVisible(locator);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (Exception e) {
            clearAdOverlays();
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
        clearAdOverlays();
    }

    private void clickAndEnsureUrlContains(By locator, String urlPart) {
        clearAdOverlays();
        WebElement link = waitForVisible(locator);
        String href = link.getAttribute("href");
        safeClick(locator);
        try {
            shortWait.until(d -> {
                clearAdOverlays();
                return d.getCurrentUrl().contains(urlPart);
            });
        } catch (TimeoutException e) {
            clearAdOverlays();
            if (href != null && !href.isEmpty() && !driver.getCurrentUrl().contains(urlPart)) {
                driver.get(href);
                clearAdOverlays();
            }
        }
    }

    private void waitForHeadingToContain(String expectedPart) {
        String expectedUpper = expectedPart.toUpperCase();
        wait.until(d -> {
            clearAdOverlays();
            List<WebElement> headings = d.findElements(pageHeadingCss);
            if (headings.isEmpty()) {
                return false;
            }
            String text = headings.get(0).getText().trim().replaceAll("\\s+", " ").toUpperCase();
            return text.contains(expectedUpper);
        });
    }

    private boolean isVisible(By locator) {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    private String productCardXpath(String productName) {
        return "//div[contains(@class,'features_items')]//div[contains(@class,'product-image-wrapper')]"
                + "[.//div[contains(@class,'productinfo')]/p[normalize-space()='" + productName + "']]";
    }

    public void openProductsPage() {
        clearAdOverlays();
        String targetUrl = SITE_ORIGIN + "/products";
        if (!driver.getCurrentUrl().startsWith(SITE_ORIGIN)) {
            driver.get(targetUrl);
        } else {
            clickAndEnsureUrlContains(productsNavLinkCss, "/products");
        }
        clearAdOverlays();
        if (!driver.getCurrentUrl().contains("/products") && driver.findElements(searchInputId).isEmpty()) {
            driver.get(targetUrl);
            clearAdOverlays();
        }
        waitForVisible(searchInputId);
    }

    public void openProductDetailsById(int productId) {
        clearAdOverlays();
        driver.get(SITE_ORIGIN + "/product_details/" + productId);
        clearAdOverlays();
        waitForVisible(productDetailNameCss);
    }

    public boolean isAllProductsPageVisible() {
        clearAdOverlays();
        String heading = waitForVisible(pageHeadingCss).getText().trim();
        return heading.equalsIgnoreCase("ALL PRODUCTS") && driver.getCurrentUrl().contains("/products");
    }

    public int getDisplayedProductsCount() {
        waitForVisible(productCardsCss);
        return driver.findElements(productCardsCss).size();
    }

    public void hoverFirstProductCard() {
        WebElement firstCard = waitForVisible(productCardsCss);
        new Actions(driver).moveToElement(firstCard).perform();
    }

    public boolean areAllProductCardsComplete() {
        int cardCount = getDisplayedProductsCount();
        if (cardCount == 0) {
            return false;
        }
        List<WebElement> names = driver.findElements(productNamesCss);
        List<WebElement> prices = driver.findElements(productPricesCss);
        List<WebElement> images = driver.findElements(productImagesCss);
        List<WebElement> addLinks = driver.findElements(firstProductAddToCartCss);
        List<WebElement> viewLinks = driver.findElements(firstViewProductLinkCss);

        if (names.size() != cardCount
                || prices.size() != cardCount
                || images.size() != cardCount
                || addLinks.size() != cardCount
                || viewLinks.size() != cardCount) {
            return false;
        }

        for (int i = 0; i < cardCount; i++) {
            String priceText = prices.get(i).getText().trim();
            Object imgLoaded = ((JavascriptExecutor) driver).executeScript(
                    "return arguments[0].complete && arguments[0].naturalWidth > 0;", images.get(i)
            );
            if (names.get(i).getText().trim().isEmpty()
                    || !priceText.contains("Rs.")
                    || !Boolean.TRUE.equals(imgLoaded)) {
                return false;
            }
        }
        return true;
    }

    public List<String> getDisplayedProductNames() {
        waitForVisible(pageHeadingCss);
        List<WebElement> elements = driver.findElements(productNamesCss);
        List<String> names = new ArrayList<>();
        for (WebElement el : elements) {
            String text = el.getText().trim();
            if (!text.isEmpty()) {
                names.add(text);
            }
        }
        return names;
    }

    public void enterSearchKeyword(String keyword) {
        clearAdOverlays();
        WebElement input = waitForVisible(searchInputId);
        input.clear();
        if (keyword != null && !keyword.isEmpty()) {
            input.sendKeys(keyword);
        }
    }

    public void clickSearchButton() {
        safeClick(searchButtonId);
        waitForHeadingToContain("SEARCHED PRODUCTS");
    }

    public void clickSearchButtonWithoutHeadingWait() {
        safeClick(searchButtonId);
        clearAdOverlays();
    }

    public void searchProduct(String keyword) {
        enterSearchKeyword(keyword);
        clickSearchButton();
    }

    public void searchProductUsingEnterKey(String keyword) {
        clearAdOverlays();
        WebElement input = waitForVisible(searchInputId);
        input.clear();
        if (keyword != null) {
            input.sendKeys(keyword);
        }
        input.sendKeys(Keys.ENTER);
        clearAdOverlays();
    }

    public boolean isSearchedProductsHeadingVisible() {
        String heading = waitForVisible(pageHeadingCss).getText().trim();
        return heading.equalsIgnoreCase("SEARCHED PRODUCTS");
    }

    public void openFirstProductDetails() {
        clickAndEnsureUrlContains(firstViewProductLinkCss, "/product_details/");
        clearAdOverlays();
        waitForVisible(productDetailNameCss);
    }

    public void openProductDetailsByName(String productName) {
        By viewLinkForProduct = By.xpath(
                "//div[contains(@class,'features_items')]//div[contains(@class,'productinfo')][p[normalize-space()='"
                        + productName + "']]/ancestor::div[contains(@class,'product-image-wrapper')]//a[contains(@href,'/product_details/')]"
        );
        clickAndEnsureUrlContains(viewLinkForProduct, "/product_details/");
        clearAdOverlays();
        waitForVisible(productDetailNameCss);
    }

    public boolean isProductDetailsVisible() {
        return waitForVisible(productDetailNameCss).isDisplayed()
                && waitForVisible(productDetailCategoryCss).isDisplayed()
                && waitForVisible(productDetailPriceCss).isDisplayed()
                && waitForVisible(productDetailAvailabilityCss).isDisplayed()
                && waitForVisible(productDetailConditionCss).isDisplayed()
                && waitForVisible(productDetailBrandCss).isDisplayed();
    }

    public boolean isProductDetailImageLoaded() {
        WebElement img = waitForVisible(productDetailImageCss);
        Object complete = ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].complete && arguments[0].naturalWidth > 0;", img
        );
        return Boolean.TRUE.equals(complete);
    }

    public String getProductDetailName() {
        return waitForVisible(productDetailNameCss).getText().trim();
    }

    public String getProductDetailBrand() {
        return waitForVisible(productDetailBrandCss).getText().trim();
    }

    public String getDefaultProductQuantity() {
        WebElement qtyInput = waitForVisible(quantityInputId);
        String val = qtyInput.getAttribute("value");
        return val == null ? "" : val.trim();
    }

    public void setProductQuantity(String quantity) {
        WebElement qtyInput = waitForVisible(quantityInputId);
        qtyInput.clear();
        if (quantity != null && !quantity.isEmpty()) {
            qtyInput.sendKeys(quantity);
        }
    }

    public void clickAddToCartOnDetailsPage() {
        safeClick(detailAddToCartButtonCss);
        waitForVisible(cartModalCss);
    }

    public void clickAddToCartOnDetailsPageWithoutModalWait() {
        safeClick(detailAddToCartButtonCss);
    }

    public void addFirstProductToCartFromList() {
        safeClick(firstProductAddToCartCss);
        waitForVisible(cartModalCss);
    }

    public void hoverProduct(String productName) {
        WebElement card = waitForVisible(By.xpath(productCardXpath(productName)));
        new Actions(driver).moveToElement(card).perform();
    }

    public boolean isAddToCartOverlayVisible(String productName) {
        By overlayAddToCart = By.xpath(
                "(" + productCardXpath(productName) + ")//div[contains(@class,'product-overlay')]//a[contains(@class,'add-to-cart')]"
        );
        return isVisible(overlayAddToCart);
    }

    public void addProductFromCard(String productName) {
        By addToCart = By.xpath(
                "(" + productCardXpath(productName) + ")//div[contains(@class,'productinfo')]//a[contains(@class,'add-to-cart')]"
        );
        safeClick(addToCart);
        waitForVisible(cartModalCss);
    }

    public String getAddedModalTitle() {
        return waitForVisible(cartModalTitleCss).getText().trim();
    }

    public boolean isViewCartOptionDisplayed() {
        return isVisible(viewCartInModalCss);
    }

    public boolean isContinueShoppingOptionDisplayed() {
        return isVisible(continueShoppingButtonCss);
    }

    public void clickViewCartInModal() {
        clickAndEnsureUrlContains(viewCartInModalCss, "/view_cart");
    }

    public boolean isCartModalVisible() {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(cartModalCss)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getCartModalMessage() {
        return waitForVisible(cartModalMessageCss).getText().trim();
    }

    public void clickContinueShopping() {
        safeClick(continueShoppingButtonCss);
        shortWait.until(ExpectedConditions.invisibilityOfElementLocated(cartModalCss));
    }

    public List<String> getMainCategoryNames() {
        waitForVisible(leftSidebarCss);
        List<WebElement> headers = driver.findElements(categoryPanelHeadingsCss);
        List<String> names = new ArrayList<>();
        for (WebElement h : headers) {
            String text = h.getText().trim();
            if (!text.isEmpty()) {
                names.add(text.toUpperCase());
            }
        }
        return names;
    }

    public void expandMainCategory(String mainCategory) {
        waitForVisible(leftSidebarCss);
        By mainCategoryToggle = By.xpath("//div[@id='accordian']//a[normalize-space()='" + mainCategory + "']");
        safeClick(mainCategoryToggle);
        By panelCollapse = By.id(mainCategory);
        shortWait.until(d -> {
            clearAdOverlays();
            List<WebElement> panels = d.findElements(panelCollapse);
            if (panels.isEmpty()) {
                return false;
            }
            String cls = panels.get(0).getAttribute("class");
            return cls != null && (cls.contains("in") || cls.contains("show"));
        });
    }

    public boolean isSubCategoryVisibleByName(String mainCategory, String subCategoryName) {
        By subLink = By.xpath("//div[@id='" + mainCategory + "']//a[normalize-space()='" + subCategoryName + "']");
        return waitForVisible(subLink).isDisplayed();
    }

    public boolean isSubCategoryVisible(String subCategoryHrefPart) {
        By subLink = By.xpath("//div[@id='accordian']//a[contains(@href,'" + subCategoryHrefPart + "')]");
        return waitForVisible(subLink).isDisplayed();
    }

    public void selectCategory(String mainCategory, String subCategoryHrefPart) {
        expandMainCategory(mainCategory);
        By subCategoryLink = By.xpath("//div[@id='accordian']//a[contains(@href,'" + subCategoryHrefPart + "')]");
        clickAndEnsureUrlContains(subCategoryLink, subCategoryHrefPart);
        clearAdOverlays();
    }

    public void selectCategoryAndWaitForHeading(String mainCategory, String subCategoryHrefPart, String expectedHeadingPart) {
        selectCategory(mainCategory, subCategoryHrefPart);
        waitForHeadingToContain(expectedHeadingPart);
    }

    public String getBreadcrumbText() {
        return waitForVisible(breadcrumbActiveCss).getText().trim();
    }

    public void clickBreadcrumbProductsLink() {
        clickAndEnsureUrlContains(breadcrumbProductsLinkCss, "/products");
        clearAdOverlays();
        waitForVisible(searchInputId);
    }

    public List<String> getBrandTexts() {
        waitForVisible(brandLinksCss);
        List<WebElement> links = driver.findElements(brandLinksCss);
        List<String> texts = new ArrayList<>();
        for (WebElement link : links) {
            String text = link.getText().trim().replaceAll("\\s+", " ");
            if (!text.isEmpty()) {
                texts.add(text);
            }
        }
        return texts;
    }

    public void selectBrand(String brandName) {
        waitForVisible(brandLinksCss);
        By brandLink = By.xpath("//div[contains(@class,'brands-name')]//a[contains(.,'" + brandName + "')]");
        clickAndEnsureUrlContains(brandLink, "/brand_products/");
        clearAdOverlays();
    }
    public String getProductDetailPrice() {
        return waitForVisible(productDetailPriceCss).getText().trim();
    }

    public void selectBrandAndWaitForHeading(String brandName, String expectedHeadingPart) {
        selectBrand(brandName);
        waitForHeadingToContain(expectedHeadingPart);
    }

    public String getSectionHeadingText() {
        return waitForVisible(pageHeadingCss).getText().trim().replaceAll("\\s+", " ");
    }

    public boolean isValidationPromptDisplayed() {
        clearAdOverlays();
        for (WebElement alert : driver.findElements(validationAlertsCss)) {
            try {
                if (alert.isDisplayed() && !alert.getText().trim().isEmpty()) {
                    return true;
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    public void submitProductReview(String name, String email, String reviewText) {
        WebElement nameEl = waitForVisible(reviewNameInputId);
        nameEl.clear();
        if (name != null) {
            nameEl.sendKeys(name);
        }

        WebElement emailEl = waitForVisible(reviewEmailInputId);
        emailEl.clear();
        if (email != null) {
            emailEl.sendKeys(email);
        }

        WebElement reviewEl = waitForVisible(reviewTextareaId);
        reviewEl.clear();
        if (reviewText != null) {
            reviewEl.sendKeys(reviewText);
        }

        safeClick(reviewSubmitButtonId);
    }

    public String getReviewSuccessMessage() {
        return shortWait.until(ExpectedConditions.visibilityOfElementLocated(reviewSuccessAlertCss)).getText().trim();
    }
}
