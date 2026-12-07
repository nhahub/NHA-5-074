package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.HeaderNavigationPage;
import com.automationexercise.pages.HomePage;
import com.automationexercise.pages.ResponsiveLayoutPage;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/** Automated coverage for Epic 6 (Platform Navigation &amp; QA Resources), Responsive Layout module (US 60). */
public class ResponsiveLayoutPageTest extends BaseTest {

    private static final List<String> NAVIGATION_LINKS = List.of(
            "Home", "Products", "Cart", "Signup / Login", "Test Cases", "API Testing", "Video Tutorials", "Contact us");

    private static String msg(String id, String text) {
        return "[EP6_TC" + id + " | epic6 | responsive] " + text;
    }

    @Test(priority = 1, groups = {"epic6", "responsive", "ui"}, description = "EP6_TC028 Verify a hamburger toggle replaces the navigation menu below 768 px")
    public void ep6_tc028_verifyHamburgerToggleReplacesNavigationMenuBelow768Px() {
        ResponsiveLayoutPage responsive = new ResponsiveLayoutPage(driver);
        responsive.setViewport(375, 812, true);
        responsive.openPage("/");

        Assert.assertTrue(responsive.getViewportWidth() < 768, msg("028", "Viewport emulation should be below 768 px but was " + responsive.getViewportWidth() + "."));
        Assert.assertTrue(responsive.isHamburgerToggleDisplayed(), msg("028", "Hamburger toggle should be displayed."));
        Assert.assertFalse(responsive.isFullNavigationMenuDisplayed(), msg("028", "Full navigation menu should be hidden."));
    }

    @Test(priority = 2, groups = {"epic6", "responsive", "boundary"}, description = "EP6_TC029 Verify the layout switch at the 768 px breakpoint")
    public void ep6_tc029_verifyLayoutSwitchAt768PxBreakpoint() {
        ResponsiveLayoutPage responsive = new ResponsiveLayoutPage(driver);

        responsive.setViewport(767, 900, false);
        responsive.openPage("/");
        Assert.assertTrue(responsive.isHamburgerToggleDisplayed(), msg("029", "At 767 px the hamburger toggle should be displayed."));
        Assert.assertFalse(responsive.isFullNavigationMenuDisplayed(), msg("029", "At 767 px the full menu should be hidden."));

        for (int width : new int[]{768, 1280}) {
            responsive.setViewport(width, 900, false);
            responsive.openPage("/");
            Assert.assertTrue(responsive.isFullNavigationMenuDisplayed(), msg("029", "At " + width + " px the full navigation menu should be displayed."));
            Assert.assertFalse(responsive.isHamburgerToggleDisplayed(), msg("029", "At " + width + " px the hamburger toggle should be hidden."));
        }
    }

    @Test(priority = 3, groups = {"epic6", "responsive", "positive"}, description = "EP6_TC030 Verify tapping the hamburger shows links and Products opens the products page")
    public void ep6_tc030_verifyTappingHamburgerShowsLinksAndProductsOpensProductsPage() {
        ResponsiveLayoutPage responsive = new ResponsiveLayoutPage(driver);
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        responsive.setViewport(375, 812, true);
        responsive.openPage("/");

        responsive.clickHamburgerToggle();
        Assert.assertTrue(responsive.waitForNavigationExpanded(), msg("030", "Navigation links should appear after tapping the hamburger."));
        Assert.assertEquals(responsive.getDisplayedNavigationLinkTexts(), NAVIGATION_LINKS, msg("030", "All 8 navigation links should be displayed."));

        responsive.tapNavigationLink("Products");
        Assert.assertTrue(header.isProductsPageDisplayed(), msg("030", "Tapping 'Products' should open the products page but URL was " + driver.getCurrentUrl()));
    }

    @Test(priority = 4, groups = {"epic6", "responsive", "negative"}, description = "EP6_TC031 Verify tapping the hamburger again collapses the navigation links")
    public void ep6_tc031_verifyTappingHamburgerAgainCollapsesNavigationLinks() {
        ResponsiveLayoutPage responsive = new ResponsiveLayoutPage(driver);
        responsive.setViewport(375, 812, true);
        responsive.openPage("/");

        responsive.clickHamburgerToggle();
        Assert.assertTrue(responsive.waitForNavigationExpanded(), msg("031", "Links should open on the first tap."));

        responsive.clickHamburgerToggle();
        Assert.assertTrue(responsive.waitForNavigationCollapsed(), msg("031", "Links should be hidden after the second tap."));
        Assert.assertFalse(responsive.hasHorizontalScroll(), msg("031", "Page content should fit without horizontal scrolling."));
    }

    @Test(priority = 5, groups = {"epic6", "responsive", "ui"}, description = "EP6_TC032 Verify the home page content fits a mobile viewport without horizontal scroll")
    public void ep6_tc032_verifyHomePageContentFitsMobileViewportWithoutHorizontalScroll() {
        ResponsiveLayoutPage responsive = new ResponsiveLayoutPage(driver);
        HomePage homePage = new HomePage(driver);
        responsive.setViewport(375, 812, true);
        responsive.openPage("/");

        responsive.scrollThroughWholePage();

        Assert.assertFalse(responsive.hasHorizontalScroll(), msg("032", "There should be no horizontal scrollbar."));
        Assert.assertEquals(homePage.getBannerHeadingText().replace(" ", "").toLowerCase(), "automationexercise", msg("032", "Banner should adapt to the narrow width."));
        Assert.assertTrue(homePage.isCategorySidebarDisplayed(), msg("032", "Category sidebar should be displayed."));
        Assert.assertTrue(homePage.isBrandsSidebarDisplayed(), msg("032", "Brands sidebar should be displayed."));
        Assert.assertTrue(homePage.isFeaturesItemsDisplayed(), msg("032", "Products should be displayed."));
        homePage.scrollToBottom();
        Assert.assertTrue(homePage.isFooterDisplayed(), msg("032", "Footer should be displayed."));
        Assert.assertTrue(homePage.isFooterTextFullyVisible(), msg("032", "Footer content should not be cut off."));
        Assert.assertFalse(responsive.hasHorizontalScroll(), msg("032", "There should be no horizontal scrollbar after scrolling to the footer."));
    }

    @Test(priority = 6, groups = {"epic6", "responsive", "ui"}, description = "EP6_TC049 Verify navigation toggle in mobile landscape orientation")
    public void ep6_tc049_verifyNavigationToggleInMobileLandscapeOrientation() {
        ResponsiveLayoutPage responsive = new ResponsiveLayoutPage(driver);
        responsive.setViewport(812, 375, true);
        responsive.openPage("/");

        if (responsive.isHamburgerToggleDisplayed()) {
            responsive.clickHamburgerToggle();
            Assert.assertTrue(responsive.waitForNavigationExpanded(), msg("049", "Links should be reachable through the toggle."));
        } else {
            Assert.assertTrue(responsive.isFullNavigationMenuDisplayed(),
                    msg("049", "Without a hamburger toggle the full menu should be displayed (width " + responsive.getViewportWidth() + " px)."));
        }
        Assert.assertEquals(responsive.getDisplayedNavigationLinkTexts(), NAVIGATION_LINKS, msg("049", "All navigation links should be reachable."));
        Assert.assertFalse(responsive.areNavigationLinksOverlapping(), msg("049", "Navigation links should not overlap."));
        Assert.assertFalse(responsive.hasHorizontalScroll(), msg("049", "There should be no horizontal scrolling."));
    }

    @Test(priority = 7, groups = {"epic6", "responsive", "ui"}, description = "EP6_TC050 Verify Cart and Contact us pages are usable on a mobile viewport")
    public void ep6_tc050_verifyCartAndContactUsPagesAreUsableOnMobileViewport() {
        ResponsiveLayoutPage responsive = new ResponsiveLayoutPage(driver);
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        responsive.setViewport(375, 812, true);
        responsive.openPage("/");

        responsive.clickHamburgerToggle();
        Assert.assertTrue(responsive.waitForNavigationExpanded(), msg("050", "Mobile menu should open."));
        responsive.tapNavigationLink("Cart");
        Assert.assertTrue(header.isCartPageDisplayed(), msg("050", "Cart should open from the mobile menu but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(responsive.isElementFittingViewportWidth(By.cssSelector("#cart_items")), msg("050", "Cart content should fit the viewport width."));
        Assert.assertFalse(responsive.hasHorizontalScroll(), msg("050", "Cart should not scroll horizontally."));

        responsive.clickHamburgerToggle();
        Assert.assertTrue(responsive.waitForNavigationExpanded(), msg("050", "Mobile menu should open on the Cart page."));
        responsive.tapNavigationLink("Contact us");
        Assert.assertTrue(header.isContactUsPageDisplayed(), msg("050", "Contact us should open from the mobile menu but URL was " + driver.getCurrentUrl()));
        Assert.assertFalse(responsive.hasHorizontalScroll(), msg("050", "Contact us should not scroll horizontally."));
    }

    @Test(priority = 8, groups = {"epic6", "responsive", "positive"}, description = "EP6_TC060 Verify Signup / Login opens from the mobile hamburger menu")
    public void ep6_tc060_verifySignupLoginOpensFromMobileHamburgerMenu() {
        ResponsiveLayoutPage responsive = new ResponsiveLayoutPage(driver);
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        responsive.setViewport(375, 812, true);
        responsive.openPage("/");

        responsive.clickHamburgerToggle();
        Assert.assertTrue(responsive.waitForNavigationExpanded(), msg("060", "Mobile menu should open."));
        responsive.tapNavigationLink("Signup / Login");

        Assert.assertTrue(header.isLoginAndSignupPageDisplayed(), msg("060", "Login and signup page should open but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(responsive.areLoginAndSignupFormsFittingViewport(), msg("060", "Login and signup forms should fit the screen width."));
        Assert.assertFalse(responsive.hasHorizontalScroll(), msg("060", "There should be no horizontal scrolling."));
    }
}
