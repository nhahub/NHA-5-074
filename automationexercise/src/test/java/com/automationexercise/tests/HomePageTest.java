package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HomePageTest extends BaseTest {

    @Test(description = "EP6_TC379 Verify the browser tab title of the home page")
    public void ep6_tc379_verifyHomePageTitle() {
        HomePage homePage = new HomePage(driver);
        Assert.assertTrue(homePage.getPageTitle().contains("Automation Exercise"),"[EP6_TC379] home page failed to load");
    }
}