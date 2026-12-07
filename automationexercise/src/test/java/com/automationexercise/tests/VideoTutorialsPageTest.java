package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.VideoTutorialsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Automated coverage for Epic 6 (Platform Navigation &amp; QA Resources), Video Tutorials module (US 58). */
public class VideoTutorialsPageTest extends BaseTest {

    private static final String CHANNEL_URL = "https://www.youtube.com/c/AutomationExercise";

    private static String msg(String id, String text) {
        return "[EP6_TC" + id + " | epic6 | videotutorials] " + text;
    }

    @Test(priority = 1, groups = {"epic6", "videotutorials", "positive"}, description = "EP6_TC022 Verify the Video Tutorials link redirects to the YouTube channel")
    public void ep6_tc022_verifyVideoTutorialsLinkRedirectsToYouTubeChannel() {
        VideoTutorialsPage videoTutorialsPage = new VideoTutorialsPage(driver);
        videoTutorialsPage.openPage("/");

        Assert.assertTrue(videoTutorialsPage.isVideoTutorialsLinkDisplayed(), msg("022", "'Video Tutorials' link should be displayed."));
        videoTutorialsPage.clickVideoTutorialsLink();

        Assert.assertTrue(videoTutorialsPage.isYouTubeOpened(), msg("022", "YouTube should open but URL was " + videoTutorialsPage.getCurrentUrl()));
        Assert.assertTrue(videoTutorialsPage.getCurrentUrl().toLowerCase().contains("automationexercise"),
                msg("022", "The Automation Exercise channel should open but URL was " + videoTutorialsPage.getCurrentUrl()));
    }

    @Test(priority = 2, groups = {"epic6", "videotutorials", "positive"}, description = "EP6_TC023 Verify the Video Tutorials link works from a non-home page")
    public void ep6_tc023_verifyVideoTutorialsLinkWorksFromNonHomePage() {
        VideoTutorialsPage videoTutorialsPage = new VideoTutorialsPage(driver);
        videoTutorialsPage.openPage("/view_cart");

        Assert.assertTrue(videoTutorialsPage.isVideoTutorialsLinkDisplayed(), msg("023", "'Video Tutorials' link should be displayed on the cart page."));
        videoTutorialsPage.clickVideoTutorialsLink();

        Assert.assertTrue(videoTutorialsPage.isYouTubeOpened(), msg("023", "YouTube should open but URL was " + videoTutorialsPage.getCurrentUrl()));
        Assert.assertTrue(videoTutorialsPage.getCurrentUrl().toLowerCase().contains("automationexercise"),
                msg("023", "The Automation Exercise channel should open but URL was " + videoTutorialsPage.getCurrentUrl()));
    }

    @Test(priority = 3, groups = {"epic6", "videotutorials", "security"}, description = "EP6_TC046 Verify the Video Tutorials link points to the official HTTPS YouTube channel")
    public void ep6_tc046_verifyVideoTutorialsLinkPointsToOfficialHttpsYouTubeChannel() {
        VideoTutorialsPage videoTutorialsPage = new VideoTutorialsPage(driver);

        for (String path : new String[]{"/", "/products"}) {
            videoTutorialsPage.openPage(path);
            String href = videoTutorialsPage.getVideoTutorialsLinkHref();
            String normalizedHref = href.endsWith("/") ? href.substring(0, href.length() - 1) : href;

            Assert.assertTrue(href.startsWith("https://"), msg("046", "Link on " + path + " should use HTTPS but was '" + href + "'."));
            Assert.assertEquals(normalizedHref, CHANNEL_URL, msg("046", "Link on " + path + " should point to the official channel."));
        }
    }
}
