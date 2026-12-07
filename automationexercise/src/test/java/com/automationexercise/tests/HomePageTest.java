package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/** Automated coverage for Epic 6 (Platform Navigation &amp; QA Resources), Home Page module (US 51). */
public class HomePageTest extends BaseTest {

    private static final List<String> EXPECTED_CATEGORIES = List.of("Women", "Men", "Kids");
    private static final List<String> EXPECTED_BRANDS = List.of(
            "Polo", "H&M", "Madame", "Mast & Harbour", "Babyhug", "Allen Solly Junior", "Kookie Kids", "Biba");

    private static String msg(String id, String text) {
        return "[EP6_TC" + id + " | epic6 | home] " + text;
    }

    @Test(description = "EP6_TC379 Verify the browser tab title of the home page")
    public void ep6_tc379_verifyHomePageTitle() {
        HomePage homePage = new HomePage(driver);
        Assert.assertTrue(homePage.getPageTitle().contains("Automation Exercise"),"[EP6_TC379] home page failed to load");
    }

    @Test(priority = 1, groups = {"epic6", "home", "positive"}, description = "EP6_TC001 Verify home page loads with banner, sidebars and Features Items")
    public void ep6_tc001_verifyHomePageLoadsWithBannerSidebarsAndFeaturesItems() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();

        Assert.assertEquals(homePage.getBannerHeadingText().replace(" ", "").toLowerCase(), "automationexercise",
                msg("001", "Banner heading should read 'AutomationExercise'."));
        Assert.assertTrue(homePage.isCategorySidebarDisplayed(), msg("001", "'Category' sidebar should be visible."));
        Assert.assertTrue(homePage.isBrandsSidebarDisplayed(), msg("001", "'Brands' sidebar should be visible."));
        Assert.assertTrue(homePage.isFeaturesItemsDisplayed(), msg("001", "'Features Items' heading should be visible."));
        Assert.assertTrue(homePage.getFeaturesItemsTitle().toLowerCase().contains("features items"),
                msg("001", "Features section title should be 'Features Items' but was '" + homePage.getFeaturesItemsTitle() + "'."));
        Assert.assertTrue(homePage.getFeaturedProductCount() > 0, msg("001", "'Features Items' should list products."));
    }

    @Test(priority = 2, groups = {"epic6", "home", "positive"}, description = "EP6_TC002 Verify RECOMMENDED ITEMS and SUBSCRIPTION sections appear on scroll")
    public void ep6_tc002_verifyRecommendedItemsAndSubscriptionSectionsAppearOnScroll() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();

        homePage.scrollToRecommendedItems();
        Assert.assertTrue(homePage.isRecommendedItemsDisplayed(), msg("002", "'RECOMMENDED ITEMS' section should be visible."));
        Assert.assertTrue(homePage.getRecommendedItemsTitle().toLowerCase().contains("recommended items"),
                msg("002", "Recommended section title mismatch: '" + homePage.getRecommendedItemsTitle() + "'."));
        Assert.assertTrue(homePage.getRecommendedProductCount() > 0, msg("002", "'RECOMMENDED ITEMS' should list products."));

        homePage.scrollToBottom();
        homePage.scrollToSubscription();
        Assert.assertTrue(homePage.isSubscriptionHeadingDisplayed(), msg("002", "'SUBSCRIPTION' section should be visible."));
        Assert.assertTrue(homePage.getSubscriptionHeadingText().toLowerCase().contains("subscription"),
                msg("002", "Subscription heading mismatch: '" + homePage.getSubscriptionHeadingText() + "'."));
        Assert.assertTrue(homePage.isSubscriptionEmailInputDisplayed(), msg("002", "Subscription email field should be visible."));
        Assert.assertTrue(homePage.isSubscriptionSubmitButtonDisplayed(), msg("002", "Subscription submit button should be visible."));
    }

    @Test(priority = 3, groups = {"epic6", "home", "ui"}, description = "EP6_TC003 Verify Category and Brands sidebars list their entries")
    public void ep6_tc003_verifyCategoryAndBrandsSidebarsListTheirEntries() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();

        List<String> categories = homePage.getCategoryNames();
        for (String category : EXPECTED_CATEGORIES) {
            Assert.assertTrue(categories.contains(category),
                    msg("003", "Category sidebar should list '" + category + "' but showed " + categories + "."));
        }

        List<String> brands = homePage.getBrandEntries();
        Assert.assertEquals(brands.size(), EXPECTED_BRANDS.size(),
                msg("003", "Brands sidebar should show 8 brands but showed " + brands + "."));
        for (String brand : EXPECTED_BRANDS) {
            boolean found = brands.stream().anyMatch(entry -> entry.contains(brand));
            Assert.assertTrue(found, msg("003", "Brands sidebar should list '" + brand + "' but showed " + brands + "."));
        }
        for (String entry : brands) {
            Assert.assertTrue(entry.matches(".*\\(\\d+\\).*"),
                    msg("003", "Brand entry '" + entry + "' should show its product count."));
        }
        Assert.assertTrue(homePage.areSidebarEntriesReadableWithoutOverlap(),
                msg("003", "Sidebar entries should be readable and not overlap."));
    }

    @Test(priority = 4, groups = {"epic6", "home", "integration"}, description = "EP6_TC004 Verify a Brands sidebar link opens its brand page from the home page")
    public void ep6_tc004_verifyBrandsSidebarLinkOpensBrandPageFromHomePage() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();
        homePage.clickBrand("Polo");

        Assert.assertTrue(homePage.isBrandPageOpened("Polo"),
                msg("004", "URL should contain /brand_products/Polo but was " + driver.getCurrentUrl()));
        Assert.assertTrue(homePage.getFeaturedProductCount() > 0, msg("004", "Brand page should list Polo products."));
    }

    @Test(priority = 5, groups = {"epic6", "home", "ui"}, description = "EP6_TC005 Verify home page banner buttons 'Test Cases' and 'APIs list for practice' are displayed")
    public void ep6_tc005_verifyHomePageBannerButtonsTestCasesAndApisListForPracticeAreDisplayed() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();

        Assert.assertEquals(homePage.getBannerHeadingText().replace(" ", "").toLowerCase(), "automationexercise",
                msg("005", "Banner heading should read 'AutomationExercise'."));
        Assert.assertTrue(homePage.isTestCasesBannerButtonDisplayed(), msg("005", "'Test Cases' banner button should be displayed."));
        Assert.assertTrue(homePage.isApiListBannerButtonDisplayed(), msg("005", "'APIs list for practice' banner button should be displayed."));
        Assert.assertTrue(homePage.isTestCasesBannerButtonClickable(), msg("005", "'Test Cases' banner button should be clickable."));
        Assert.assertTrue(homePage.isApiListBannerButtonClickable(), msg("005", "'APIs list for practice' banner button should be clickable."));
    }

    @Test(priority = 6, groups = {"epic6", "home", "security"}, description = "EP6_TC033 Verify home page loads over HTTPS without security warnings")
    public void ep6_tc033_verifyHomePageLoadsOverHttpsWithoutSecurityWarnings() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePageOverHttp();

        Assert.assertTrue(driver.getCurrentUrl().startsWith("https://"),
                msg("033", "http:// should end up on https:// but was " + driver.getCurrentUrl()));
        Assert.assertTrue(homePage.getPageTitle().contains("Automation Exercise"),
                msg("033", "A certificate warning page was shown instead of the home page (title: '" + homePage.getPageTitle() + "')."));
        Assert.assertTrue(homePage.isFeaturesItemsDisplayed(), msg("033", "Home page content should be displayed."));
    }

    @Test(priority = 7, groups = {"epic6", "home", "ui"}, description = "EP6_TC034 Verify Features Items product cards show actions")
    public void ep6_tc034_verifyFeaturesItemsProductCardsShowActions() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();
        homePage.scrollToFeaturesItems();

        Assert.assertTrue(homePage.isFirstFeaturedProductImageLoaded(), msg("034", "First product image should load (no broken image)."));
        Assert.assertTrue(homePage.getFirstFeaturedProductPrice().startsWith("Rs"),
                msg("034", "First product price should start with 'Rs' but was '" + homePage.getFirstFeaturedProductPrice() + "'."));
        Assert.assertFalse(homePage.getFirstFeaturedProductName().isBlank(), msg("034", "First product should show a name."));

        homePage.hoverFirstFeaturedProduct();
        Assert.assertTrue(homePage.isFirstFeaturedProductAddToCartDisplayed(), msg("034", "'Add to cart' should show on hover."));
        Assert.assertTrue(homePage.isFirstFeaturedProductViewProductDisplayed(), msg("034", "'View Product' should be displayed."));
    }

    @Test(priority = 8, groups = {"epic6", "home", "ui"}, description = "EP6_TC035 Verify the home page banner slides rotate and can be navigated")
    public void ep6_tc035_verifyHomePageBannerSlidesRotateAndCanBeNavigated() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();

        Assert.assertEquals(homePage.getBannerSlideCount(), 3, msg("035", "Banner should have 3 slides."));
        Assert.assertTrue(homePage.doAllBannerSlidesShowHeadingAndButtons(),
                msg("035", "Every slide should show the 'AutomationExercise' heading and its buttons."));

        int startIndex = homePage.getActiveBannerSlideIndex();
        Assert.assertTrue(homePage.waitForBannerSlideToChangeFrom(startIndex),
                msg("035", "Banner should change slide automatically after a few seconds."));

        int beforeNext = homePage.getActiveBannerSlideIndex();
        homePage.clickNextBannerSlide();
        Assert.assertTrue(homePage.waitForBannerSlideToChangeFrom(beforeNext), msg("035", "The next control should change the slide."));

        int beforePrevious = homePage.getActiveBannerSlideIndex();
        homePage.clickPreviousBannerSlide();
        Assert.assertTrue(homePage.waitForBannerSlideToChangeFrom(beforePrevious), msg("035", "The previous control should change the slide."));
    }

    @Test(priority = 9, groups = {"epic6", "home", "ui"}, description = "EP6_TC036 Verify the SUBSCRIPTION section contains an email field and submit control")
    public void ep6_tc036_verifySubscriptionSectionContainsEmailFieldAndSubmitControl() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();
        homePage.scrollToBottom();
        homePage.scrollToSubscription();

        Assert.assertTrue(homePage.getSubscriptionHeadingText().toLowerCase().contains("subscription"),
                msg("036", "'SUBSCRIPTION' heading should be shown."));
        Assert.assertFalse(homePage.getSubscriptionDescriptionText().isBlank(), msg("036", "Subscription descriptive text should be shown."));
        Assert.assertTrue(homePage.isSubscriptionEmailInputDisplayed(), msg("036", "Subscription email input should be displayed."));
        Assert.assertTrue(homePage.isSubscriptionSubmitButtonDisplayed(), msg("036", "Subscription submit button should be displayed."));
        Assert.assertTrue(homePage.areSubscriptionControlsAligned(), msg("036", "Email input and submit button should be aligned."));
    }

    @Test(priority = 10, groups = {"epic6", "home", "integration"}, description = "EP6_TC051 Verify View Product on a Features Items card opens the product detail page")
    public void ep6_tc051_verifyViewProductOnFeaturesItemsCardOpensProductDetailPage() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();
        homePage.clickViewProductOnFirstFeaturedProduct();

        Assert.assertTrue(homePage.isProductDetailsPageOpened(),
                msg("051", "URL should contain /product_details/ but was " + driver.getCurrentUrl()));
        Assert.assertFalse(homePage.getProductDetailsName().isBlank(), msg("051", "Product name should be displayed."));
        Assert.assertFalse(homePage.getProductDetailsPrice().isBlank(), msg("051", "Product price should be displayed."));
        String information = homePage.getProductDetailsInformationText();
        for (String label : List.of("Category:", "Availability:", "Condition:", "Brand:")) {
            Assert.assertTrue(information.contains(label), msg("051", "Product details should show '" + label + "' but showed: " + information));
        }
    }

    @Test(priority = 11, groups = {"epic6", "home", "ui"}, description = "EP6_TC052 Verify the browser tab title of the home page")
    public void ep6_tc052_verifyBrowserTabTitleOfHomePage() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();

        Assert.assertFalse(homePage.getPageTitle().isBlank(), msg("052", "Tab title should not be blank."));
        Assert.assertTrue(homePage.getPageTitle().contains("Automation Exercise"),
                msg("052", "Tab title should contain 'Automation Exercise' but was '" + homePage.getPageTitle() + "'."));
    }

    @Test(priority = 12, groups = {"epic6", "home", "ui"}, description = "EP6_TC053 Verify the footer is displayed with copyright text")
    public void ep6_tc053_verifyFooterIsDisplayedWithCopyrightText() {
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();
        homePage.scrollToBottom();

        Assert.assertTrue(homePage.isFooterDisplayed(), msg("053", "Footer should be displayed."));
        Assert.assertTrue(homePage.getFooterCopyrightText().toLowerCase().contains("copyright"),
                msg("053", "Footer should show copyright text but showed '" + homePage.getFooterCopyrightText() + "'."));
        Assert.assertTrue(homePage.isFooterBelowSubscription(), msg("053", "Footer should sit below the 'SUBSCRIPTION' section."));
        Assert.assertTrue(homePage.isFooterTextFullyVisible(), msg("053", "Footer text should not be cut off."));
    }
}
