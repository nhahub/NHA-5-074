package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.ScrollToTopPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/** Automated coverage for Epic 6 (Platform Navigation &amp; QA Resources), Scroll to Top module (US 59). */
public class ScrollToTopPageTest extends BaseTest {

    private static final int DESKTOP_WIDTH = 1366;
    private static final int DESKTOP_HEIGHT = 768;

    private static String msg(String id, String text) {
        return "[EP6_TC" + id + " | epic6 | scrolltotop] " + text;
    }

    private static boolean neverMovesDown(List<Long> positions) {
        for (int i = 1; i < positions.size(); i++) {
            if (positions.get(i) > positions.get(i - 1)) {
                return false;
            }
        }
        return true;
    }

    @Test(priority = 1, groups = {"epic6", "scrolltotop", "ui"}, description = "EP6_TC024 Verify the scroll-up arrow is not visible at the top of the home page")
    public void ep6_tc024_verifyScrollUpArrowIsNotVisibleAtTopOfHomePage() {
        ScrollToTopPage scrollPage = new ScrollToTopPage(driver);
        scrollPage.setDesktopViewport(DESKTOP_WIDTH, DESKTOP_HEIGHT);
        scrollPage.openPage("/");

        Assert.assertTrue(scrollPage.isScrolledToTop(), msg("024", "Page should be at the top."));
        Assert.assertTrue(scrollPage.isScrollUpArrowHidden(), msg("024", "No scroll-up arrow should be displayed at the top of the page."));
    }

    @Test(priority = 2, groups = {"epic6", "scrolltotop", "ui"}, description = "EP6_TC025 Verify the scroll-up arrow appears after scrolling down")
    public void ep6_tc025_verifyScrollUpArrowAppearsAfterScrollingDown() {
        ScrollToTopPage scrollPage = new ScrollToTopPage(driver);
        scrollPage.setDesktopViewport(DESKTOP_WIDTH, DESKTOP_HEIGHT);
        scrollPage.openPage("/");
        scrollPage.scrollToBottom();

        Assert.assertTrue(scrollPage.isScrollUpArrowVisible(), msg("025", "Scroll-up arrow should appear after scrolling down."));
        Assert.assertTrue(scrollPage.isScrollUpArrowInBottomRightCorner(), msg("025", "Scroll-up arrow should be at the bottom-right corner."));
    }

    @Test(priority = 3, groups = {"epic6", "scrolltotop", "positive"}, description = "EP6_TC026 Verify clicking the arrow scrolls smoothly back to the top")
    public void ep6_tc026_verifyClickingArrowScrollsSmoothlyBackToTop() {
        ScrollToTopPage scrollPage = new ScrollToTopPage(driver);
        scrollPage.setDesktopViewport(DESKTOP_WIDTH, DESKTOP_HEIGHT);
        scrollPage.openPage("/");
        scrollPage.scrollToBottom();
        Assert.assertTrue(scrollPage.isScrollUpArrowVisible(), msg("026", "Scroll-up arrow should be visible before the click."));

        List<Long> positions = scrollPage.clickScrollUpArrowAndCapturePositions();

        Assert.assertTrue(neverMovesDown(positions), msg("026", "The page should scroll steadily upward but positions were " + positions));
        Assert.assertTrue(scrollPage.waitUntilScrolledToTop(), msg("026", "The page should end at the top."));
        Assert.assertTrue(scrollPage.isHeaderMenuInViewport(), msg("026", "The header should be visible after scrolling to the top."));
        Assert.assertTrue(scrollPage.isScrollUpArrowHidden(), msg("026", "The arrow should be hidden again at the top."));
    }

    @Test(priority = 4, groups = {"epic6", "scrolltotop", "boundary"}, description = "EP6_TC027 Verify the arrow hides again when the user manually returns to the top")
    public void ep6_tc027_verifyArrowHidesAgainWhenUserManuallyReturnsToTop() {
        ScrollToTopPage scrollPage = new ScrollToTopPage(driver);
        scrollPage.setDesktopViewport(DESKTOP_WIDTH, DESKTOP_HEIGHT);
        scrollPage.openPage("/");
        scrollPage.scrollDownUntilArrowAppears();
        Assert.assertTrue(scrollPage.isScrollUpArrowVisible(), msg("027", "Scroll-up arrow should appear after scrolling down."));

        scrollPage.scrollToTopManually();

        Assert.assertTrue(scrollPage.isScrolledToTop(), msg("027", "Page should be back at the very top."));
        Assert.assertTrue(scrollPage.isScrollUpArrowHidden(), msg("027", "The arrow should disappear at the top of the page."));
    }

    @Test(priority = 5, groups = {"epic6", "scrolltotop", "positive"}, description = "EP6_TC047 Verify the scroll-up arrow works on a long page other than home")
    public void ep6_tc047_verifyScrollUpArrowWorksOnLongPageOtherThanHome() {
        ScrollToTopPage scrollPage = new ScrollToTopPage(driver);
        scrollPage.openPage("/products");
        Assert.assertTrue(scrollPage.isPageLongerThanViewport(), msg("047", "Products page should be longer than the viewport."));
        scrollPage.scrollToBottom();

        Assert.assertTrue(scrollPage.isScrollUpArrowVisible(), msg("047", "Arrow should be displayed after scrolling the Products page."));
        List<Long> positions = scrollPage.clickScrollUpArrowAndCapturePositions();
        Assert.assertTrue(neverMovesDown(positions), msg("047", "The page should scroll steadily upward but positions were " + positions));
        Assert.assertTrue(scrollPage.waitUntilScrolledToTop(), msg("047", "The Products page should return to the top."));
    }

    @Test(priority = 6, groups = {"epic6", "scrolltotop", "boundary"}, description = "EP6_TC048 Verify the scroll-up arrow keeps working across repeated scroll cycles")
    public void ep6_tc048_verifyScrollUpArrowKeepsWorkingAcrossRepeatedScrollCycles() {
        ScrollToTopPage scrollPage = new ScrollToTopPage(driver);
        scrollPage.openPage("/");

        for (int cycle = 1; cycle <= 5; cycle++) {
            scrollPage.scrollToBottom();
            Assert.assertTrue(scrollPage.isScrollUpArrowVisible(), msg("048", "Arrow should appear on cycle " + cycle + "."));
            Assert.assertTrue(scrollPage.getScrollUpArrowCount() <= 1, msg("048", "Only one arrow should exist on cycle " + cycle + "."));
            scrollPage.clickScrollUpArrow();
            Assert.assertTrue(scrollPage.waitUntilScrolledToTop(), msg("048", "Page should return to the top on cycle " + cycle + "."));
            Assert.assertTrue(scrollPage.isScrollUpArrowHidden(), msg("048", "Arrow should hide again on cycle " + cycle + "."));
        }
    }

    @Test(priority = 7, groups = {"epic6", "scrolltotop", "ui"}, description = "EP6_TC059 Verify the scroll-up arrow does not cover footer or subscription controls")
    public void ep6_tc059_verifyScrollUpArrowDoesNotCoverFooterOrSubscriptionControls() {
        ScrollToTopPage scrollPage = new ScrollToTopPage(driver);
        scrollPage.setDesktopViewport(DESKTOP_WIDTH, DESKTOP_HEIGHT);
        scrollPage.openPage("/");
        scrollPage.scrollToBottom();

        Assert.assertTrue(scrollPage.isScrollUpArrowVisible(), msg("059", "Arrow should be visible at the bottom of the page."));
        Assert.assertFalse(scrollPage.doesArrowOverlapSubscriptionControls(),
                msg("059", "The arrow should not hide the 'SUBSCRIPTION' input or button."));
    }
}
