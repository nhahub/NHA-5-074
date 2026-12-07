package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.HeaderNavigationPage;
import com.automationexercise.pages.ResponsiveLayoutPage;
import com.automationexercise.pages.TestCasesPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashSet;
import java.util.List;

/** Automated coverage for Epic 6 (Platform Navigation &amp; QA Resources), Test Cases Page module (US 54, US 55). */
public class TestCasesPageTest extends BaseTest {

    /** Scenario count observed on the live site on 17 Nov 2026; re-validate if the site changes. */
    private static final int EXPECTED_SCENARIO_COUNT = 26;
    private static final String INTRO_TEXT =
            "Below is the list of test Cases for you to practice the Automation. Click on the scenario for detailed Test Steps:";

    private static String msg(String id, String text) {
        return "[EP6_TC" + id + " | epic6 | testcases] " + text;
    }

    private static String withoutStepNumber(String step) {
        return step.replaceFirst("^\\d+\\.\\s*", "").trim();
    }

    @Test(priority = 1, groups = {"epic6", "testcases", "positive"}, description = "EP6_TC015 Verify the Test Cases header link opens the Test Cases page")
    public void ep6_tc015_verifyTestCasesHeaderLinkOpensTestCasesPage() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        header.openPage("/");
        testCasesPage.clickHeaderTestCasesLink();

        Assert.assertTrue(testCasesPage.isTestCasesPageOpened(), msg("015", "Test Cases page should open at /test_cases but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(testCasesPage.getPageHeadingText().toLowerCase().contains("test cases"),
                msg("015", "Page heading should be 'Test Cases' but was '" + testCasesPage.getPageHeadingText() + "'."));
        Assert.assertFalse(testCasesPage.getIntroText().isBlank(), msg("015", "Intro text should be displayed."));
        List<String> titles = testCasesPage.getScenarioTitles();
        Assert.assertFalse(titles.isEmpty(), msg("015", "A list of test scenarios should be displayed."));
        Assert.assertTrue(titles.get(0).startsWith("Test Case 1: Register User"),
                msg("015", "First scenario should be 'Test Case 1: Register User' but was '" + titles.get(0) + "'."));
    }

    @Test(priority = 2, groups = {"epic6", "testcases", "positive"}, description = "EP6_TC016 Verify the banner 'Test Cases' button opens the same page")
    public void ep6_tc016_verifyBannerTestCasesButtonOpensSamePage() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        header.openPage("/");
        testCasesPage.clickBannerTestCasesButton();

        Assert.assertTrue(testCasesPage.isTestCasesPageOpened(), msg("016", "Test Cases page should open at /test_cases but URL was " + driver.getCurrentUrl()));
        int bannerCount = testCasesPage.getScenarioCount();

        testCasesPage.openTestCasesPage();
        Assert.assertEquals(bannerCount, testCasesPage.getScenarioCount(), msg("016", "Banner button should open the same list as the direct page."));
        Assert.assertTrue(testCasesPage.getPageHeadingText().toLowerCase().contains("test cases"), msg("016", "Heading should be 'Test Cases'."));
    }

    @Test(priority = 3, groups = {"epic6", "testcases", "boundary"}, description = "EP6_TC017 Verify the Test Cases page lists all scenarios in order")
    public void ep6_tc017_verifyTestCasesPageListsAllScenariosInOrder() {
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        testCasesPage.openTestCasesPage();

        List<String> titles = testCasesPage.getScenarioTitles();
        Assert.assertEquals(titles.size(), EXPECTED_SCENARIO_COUNT, msg("017", "26 scenarios should be listed but found " + titles.size() + "."));
        Assert.assertEquals(new HashSet<>(titles).size(), titles.size(), msg("017", "Scenario titles should not contain duplicates."));
        for (int i = 0; i < titles.size(); i++) {
            Assert.assertTrue(titles.get(i).startsWith("Test Case " + (i + 1) + ":"),
                    msg("017", "Scenario " + (i + 1) + " should be numbered in sequence but was '" + titles.get(i) + "'."));
        }
        Assert.assertTrue(titles.get(0).startsWith("Test Case 1: Register User"), msg("017", "First scenario should be 'Test Case 1: Register User'."));
        Assert.assertTrue(titles.get(titles.size() - 1).startsWith("Test Case 26"), msg("017", "Last scenario should be 'Test Case 26'."));
    }

    @Test(priority = 4, groups = {"epic6", "testcases", "positive"}, description = "EP6_TC018 Verify selecting a test case displays its detailed steps")
    public void ep6_tc018_verifySelectingTestCaseDisplaysItsDetailedSteps() {
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        testCasesPage.openTestCasesPage();
        testCasesPage.openScenario(1);

        Assert.assertTrue(testCasesPage.isScenarioStepsDisplayed(1), msg("018", "Steps of Test Case 1 should be displayed."));
        List<String> steps = testCasesPage.getScenarioSteps(1);
        Assert.assertTrue(testCasesPage.areScenarioStepsNumbered(1), msg("018", "Steps should be a numbered list but were: " + steps));
        Assert.assertTrue(steps.get(0).contains("Launch browser"), msg("018", "First step should be 'Launch browser' but was '" + steps.get(0) + "'."));
        String lastStep = steps.get(steps.size() - 1);
        Assert.assertTrue(lastStep.contains("ACCOUNT DELETED!") && lastStep.contains("Continue"),
                msg("018", "Last step should verify 'ACCOUNT DELETED!' and click 'Continue' but was '" + lastStep + "'."));
    }

    @Test(priority = 5, groups = {"epic6", "testcases", "positive"}, description = "EP6_TC019 Verify each displayed step describes an action or an expected result")
    public void ep6_tc019_verifyEachDisplayedStepDescribesActionOrExpectedResult() {
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        testCasesPage.openTestCasesPage();

        for (int scenario : new int[]{1, 2}) {
            testCasesPage.openScenario(scenario);
            List<String> steps = testCasesPage.getScenarioSteps(scenario);
            Assert.assertFalse(steps.isEmpty(), msg("019", "Test Case " + scenario + " should show steps."));
            for (String step : steps) {
                String text = withoutStepNumber(step);
                Assert.assertFalse(text.isBlank(), msg("019", "Test Case " + scenario + " has an empty step: '" + step + "'."));
                Assert.assertFalse(text.endsWith("...") || text.endsWith("…"),
                        msg("019", "Test Case " + scenario + " has a truncated step: '" + step + "'."));
            }
        }
    }

    @Test(priority = 6, groups = {"epic6", "testcases", "boundary"}, description = "EP6_TC020 Verify first and last test cases open their steps")
    public void ep6_tc020_verifyFirstAndLastTestCasesOpenTheirSteps() {
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        testCasesPage.openTestCasesPage();
        int lastScenario = testCasesPage.getScenarioCount();

        testCasesPage.openScenario(1);
        Assert.assertTrue(testCasesPage.isScenarioStepsDisplayed(1), msg("020", "Steps of the first scenario should display."));
        Assert.assertFalse(testCasesPage.getScenarioSteps(1).isEmpty(), msg("020", "First scenario should have steps."));

        testCasesPage.openScenario(lastScenario);
        Assert.assertTrue(testCasesPage.isScenarioStepsDisplayed(lastScenario), msg("020", "Steps of the last scenario should display."));
        Assert.assertFalse(testCasesPage.getScenarioSteps(lastScenario).isEmpty(), msg("020", "Last scenario should have steps."));
    }

    @Test(priority = 7, groups = {"epic6", "testcases", "negative"}, description = "EP6_TC021 Verify opening another test case does not hide the page content")
    public void ep6_tc021_verifyOpeningAnotherTestCaseDoesNotHidePageContent() {
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        testCasesPage.openTestCasesPage();

        for (int scenario : new int[]{1, 2, 1}) {
            testCasesPage.openScenario(scenario);
            Assert.assertTrue(testCasesPage.isScenarioStepsDisplayed(scenario), msg("021", "Steps of Test Case " + scenario + " should display."));
            Assert.assertTrue(testCasesPage.isScenarioListStillUsable(), msg("021", "Scenario list should stay usable after opening Test Case " + scenario + "."));
            Assert.assertTrue(testCasesPage.getPageHeadingText().toLowerCase().contains("test cases"), msg("021", "Page layout should stay intact."));
        }
    }

    @Test(priority = 8, groups = {"epic6", "testcases", "ui"}, description = "EP6_TC043 Verify intro text and Feedback section on the Test Cases page")
    public void ep6_tc043_verifyIntroTextAndFeedbackSectionOnTestCasesPage() {
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        testCasesPage.openTestCasesPage();

        Assert.assertEquals(testCasesPage.getIntroText(), INTRO_TEXT, msg("043", "Intro text mismatch."));
        testCasesPage.scrollToEndOfScenarioList();
        Assert.assertTrue(testCasesPage.isFeedbackSectionDisplayed(), msg("043", "'Feedback for Us' section should be displayed."));
        Assert.assertTrue(testCasesPage.isFeedbackSectionAfterScenarioList(), msg("043", "'Feedback for Us' should appear after the list."));
    }

    @Test(priority = 9, groups = {"epic6", "testcases", "positive"}, description = "EP6_TC044 Verify Test Case 26 steps cover scroll-up without the arrow button")
    public void ep6_tc044_verifyTestCase26StepsCoverScrollUpWithoutArrowButton() {
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        testCasesPage.openTestCasesPage();

        String title = testCasesPage.getScenarioTitles().get(EXPECTED_SCENARIO_COUNT - 1);
        Assert.assertTrue(title.startsWith("Test Case 26") && title.contains("Verify Scroll Up without 'Arrow' button and Scroll Down functionality"),
                msg("044", "Scenario 26 title mismatch: '" + title + "'."));

        testCasesPage.openScenario(EXPECTED_SCENARIO_COUNT);
        List<String> steps = testCasesPage.getScenarioSteps(EXPECTED_SCENARIO_COUNT);
        Assert.assertEquals(steps.size(), 7, msg("044", "Test Case 26 should show 7 numbered steps but showed: " + steps));
        Assert.assertTrue(testCasesPage.areScenarioStepsNumbered(EXPECTED_SCENARIO_COUNT), msg("044", "Steps should be numbered."));
        Assert.assertTrue(steps.get(0).contains("Launch browser"), msg("044", "First step should be 'Launch browser'."));
        Assert.assertTrue(steps.get(6).contains("Full-Fledged practice website for Automation Engineers"),
                msg("044", "Last step should verify the 'Full-Fledged practice website for Automation Engineers' text but was '" + steps.get(6) + "'."));
    }

    @Test(priority = 10, groups = {"epic6", "testcases", "ui"}, description = "EP6_TC045 Verify the Test Cases page layout on a mobile viewport")
    public void ep6_tc045_verifyTestCasesPageLayoutOnMobileViewport() {
        ResponsiveLayoutPage responsive = new ResponsiveLayoutPage(driver);
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        responsive.setViewport(375, 812, true);
        testCasesPage.openTestCasesPage();

        Assert.assertTrue(testCasesPage.areScenarioTitlesWithinViewportWidth(), msg("045", "Scenario titles should wrap inside the 375 px viewport."));
        testCasesPage.openScenario(1);
        Assert.assertTrue(testCasesPage.isScenarioStepsDisplayed(1), msg("045", "Steps should be readable on mobile."));
        Assert.assertTrue(testCasesPage.isScenarioPanelWithinViewportWidth(1), msg("045", "Steps should wrap inside the viewport."));
        Assert.assertFalse(responsive.hasHorizontalScroll(), msg("045", "There should be no horizontal scrolling."));
    }

    @Test(priority = 11, groups = {"epic6", "testcases", "positive"}, description = "EP6_TC057 Verify the Test Cases link works from a non-home page")
    public void ep6_tc057_verifyTestCasesLinkWorksFromNonHomePage() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        header.openPage("/products");
        testCasesPage.clickHeaderTestCasesLink();

        Assert.assertTrue(testCasesPage.isTestCasesPageOpened(), msg("057", "Test Cases page should open at /test_cases but URL was " + driver.getCurrentUrl()));
        Assert.assertFalse(testCasesPage.getScenarioTitles().isEmpty(), msg("057", "The scenario list should be displayed."));
    }

    @Test(priority = 12, groups = {"epic6", "testcases", "ui"}, description = "EP6_TC058 Verify every scenario title follows the 'Test Case N: ...' pattern")
    public void ep6_tc058_verifyEveryScenarioTitleFollowsTestCaseNPattern() {
        TestCasesPage testCasesPage = new TestCasesPage(driver);
        testCasesPage.openTestCasesPage();

        List<String> titles = testCasesPage.getScenarioTitles();
        Assert.assertEquals(titles.size(), EXPECTED_SCENARIO_COUNT, msg("058", "26 scenario titles should be listed but found " + titles.size() + "."));
        Assert.assertEquals(new HashSet<>(titles).size(), titles.size(), msg("058", "No scenario title should be duplicated."));
        for (int i = 0; i < titles.size(); i++) {
            Assert.assertTrue(titles.get(i).matches("Test Case " + (i + 1) + ":\\s*\\S.*"),
                    msg("058", "Title " + (i + 1) + " should match 'Test Case " + (i + 1) + ": <name>' but was '" + titles.get(i) + "'."));
        }
    }
}
