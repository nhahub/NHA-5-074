package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.HeaderNavigationPage;
import com.automationexercise.pages.HomePage;
import com.automationexercise.pages.LogInPage;
import com.automationexercise.pages.SignUpPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

/** Automated coverage for Epic 6 (Platform Navigation &amp; QA Resources), Header Navigation module (US 52, US 53). */
public class HeaderNavigationPageTest extends BaseTest {

    private static final String VALID_USERNAME = "Test";
    private static final String VALID_EMAIL = "tc_header_" + System.currentTimeMillis() + "@gmail.com";
    private static final String VALID_PASSWORD = "Test";
    private static final List<String> GUEST_HEADER_LINKS = List.of(
            "Home", "Products", "Cart", "Signup / Login", "Test Cases", "API Testing", "Video Tutorials", "Contact us");
    private static final List<String> MAIN_PAGE_PATHS = List.of(
            "/products", "/view_cart", "/login", "/contact_us", "/test_cases", "/api_list");

    private static String msg(String id, String text) {
        return "[EP6_TC" + id + " | epic6 | header] " + text;
    }

    @BeforeClass(alwaysRun = true)
    public void ensureTestAccountExists() {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080", BLOCK_ADS);
        WebDriver setupDriver = new EdgeDriver(options);
        try {
            setupDriver.get(BASE_URL);
            SignUpPage signUpPage = new SignUpPage(setupDriver);
            signUpPage.openSignupLoginPage();
            signUpPage.startSignup(VALID_USERNAME, VALID_EMAIL);
            if (!signUpPage.isEnterAccountInfoHeaderVisible()) {
                String signupError = signUpPage.getEmailAlreadyExistError();
                if (!"Email Address already exist!".equals(signupError)) {
                    throw new IllegalStateException(
                            "Unable to prepare header test account; signup error was '" + signupError
                                    + "' at URL " + setupDriver.getCurrentUrl()
                    );
                }
                return;
            }

            signUpPage.fillAccountInformation(true, VALID_PASSWORD, "15", "May", "1992");
            signUpPage.fillAddressInformation(
                    "John", "Doe", "QA Co", "123 Main St", "Apt 4",
                    "United States", "California", "Los Angeles", "90001", "+12135550199"
            );
            signUpPage.clickCreateAccount();
            if (!signUpPage.isAccountCreatedVisible()) {
                throw new IllegalStateException(
                        "Unable to create header test account at URL " + setupDriver.getCurrentUrl()
                );
            }
        } finally {
            setupDriver.quit();
        }
    }

    private LogInPage loginAsRegisteredUser() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);
        Assert.assertTrue(loginPage.isLoggedInAsVisible(VALID_USERNAME),
                "Test setup failed: registered user could not log in at URL " + driver.getCurrentUrl());
        return loginPage;
    }

    private void assertLoggedInHeader(HeaderNavigationPage header, String tcId, String where) {
        Assert.assertTrue(header.isLoggedInAsDisplayed(), msg(tcId, "'Logged in as' should be displayed on " + where + "."));
        Assert.assertTrue(header.isHeaderLinkDisplayed("Logout"), msg(tcId, "'Logout' should be displayed on " + where + "."));
        Assert.assertTrue(header.isHeaderLinkDisplayed("Delete Account"), msg(tcId, "'Delete Account' should be displayed on " + where + "."));
    }

    private void assertHomeContentDisplayed(HomePage homePage, String tcId) {
        Assert.assertTrue(homePage.isHomePageUrl(), msg(tcId, "Home page URL expected but was " + driver.getCurrentUrl()));
        Assert.assertEquals(homePage.getBannerHeadingText().replace(" ", "").toLowerCase(), "automationexercise",
                msg(tcId, "Home banner should be displayed."));
        Assert.assertTrue(homePage.isCategorySidebarDisplayed(), msg(tcId, "'Category' sidebar should be displayed."));
        Assert.assertTrue(homePage.isBrandsSidebarDisplayed(), msg(tcId, "'Brands' sidebar should be displayed."));
        Assert.assertTrue(homePage.isFeaturesItemsDisplayed(), msg(tcId, "'Features Items' should be displayed."));
    }

    @Test(priority = 1, groups = {"epic6", "header", "positive"}, description = "EP6_TC006 Verify all standard header links are present for a logged-out user")
    public void ep6_tc006_verifyAllStandardHeaderLinksArePresentForLoggedOutUser() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        header.openPage("/");

        Assert.assertEquals(header.getHeaderLinkTexts(), GUEST_HEADER_LINKS, msg("006", "Header should show the 8 standard links in order."));
        Assert.assertTrue(header.areHeaderLinksClickable(GUEST_HEADER_LINKS), msg("006", "All header links should be clickable."));
        Assert.assertFalse(header.isHeaderLinkDisplayed("Logout"), msg("006", "'Logout' should not be shown to a guest."));
        Assert.assertFalse(header.isHeaderLinkDisplayed("Delete Account"), msg("006", "'Delete Account' should not be shown to a guest."));
        Assert.assertFalse(header.isLoggedInAsDisplayed(), msg("006", "'Logged in as' should not be shown to a guest."));
    }

    @Test(priority = 2, groups = {"epic6", "header", "positive"}, description = "EP6_TC007 Verify header shows Logout, Delete Account and username when logged in")
    public void ep6_tc007_verifyHeaderShowsLogoutDeleteAccountAndUsernameWhenLoggedIn() {
        LogInPage loginPage = loginAsRegisteredUser();
        HeaderNavigationPage header = new HeaderNavigationPage(driver);

        Assert.assertTrue(loginPage.isLoggedInAsVisible(VALID_USERNAME), msg("007", "'Logged in as " + VALID_USERNAME + "' should be displayed."));
        Assert.assertTrue(loginPage.isLogoutAndDeleteVisible(), msg("007", "'Logout' and 'Delete Account' should be displayed."));
        Assert.assertFalse(header.isHeaderLinkDisplayed("Signup / Login"), msg("007", "'Signup / Login' should no longer be displayed."));
    }

    @Test(priority = 3, groups = {"epic6", "header", "positive"}, description = "EP6_TC008 Verify header is displayed with the same links on every main page")
    public void ep6_tc008_verifyHeaderIsDisplayedWithSameLinksOnEveryMainPage() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);

        for (String path : MAIN_PAGE_PATHS) {
            header.openPage(path);
            Assert.assertEquals(header.getHeaderLinkTexts(), GUEST_HEADER_LINKS,
                    msg("008", "Header links on " + path + " should match the standard 8 links."));
            Assert.assertTrue(header.areHeaderLinksClickable(GUEST_HEADER_LINKS),
                    msg("008", "All header links on " + path + " should be clickable."));
        }
    }

    @Test(priority = 4, groups = {"epic6", "header", "integration"}, description = "EP6_TC009 Verify header reverts to guest links after Logout")
    public void ep6_tc009_verifyHeaderRevertsToGuestLinksAfterLogout() {
        LogInPage loginPage = loginAsRegisteredUser();
        HeaderNavigationPage header = new HeaderNavigationPage(driver);

        loginPage.logout();

        Assert.assertTrue(loginPage.isOnLoginPage(), msg("009", "User should be redirected to the 'Signup / Login' page."));
        Assert.assertTrue(header.isHeaderLinkDisplayed("Signup / Login"), msg("009", "'Signup / Login' should be displayed again."));
        Assert.assertFalse(header.isHeaderLinkDisplayed("Logout"), msg("009", "'Logout' should be removed."));
        Assert.assertFalse(header.isHeaderLinkDisplayed("Delete Account"), msg("009", "'Delete Account' should be removed."));
        Assert.assertFalse(header.isLoggedInAsDisplayed(), msg("009", "'Logged in as' should be removed."));
    }

    @Test(priority = 5, groups = {"epic6", "header", "negative"}, description = "EP6_TC010 Verify logged-in header does not display the 'Signup / Login' link")
    public void ep6_tc010_verifyLoggedInHeaderDoesNotDisplaySignupLoginLink() {
        loginAsRegisteredUser();
        HeaderNavigationPage header = new HeaderNavigationPage(driver);

        for (String path : List.of("/", "/products", "/view_cart")) {
            header.openPage(path);
            Assert.assertFalse(header.isHeaderLinkDisplayed("Signup / Login"),
                    msg("010", "'Signup / Login' should not be displayed on " + path + " while logged in."));
            Assert.assertTrue(header.isHeaderLinkDisplayed("Logout"),
                    msg("010", "User should still be logged in on " + path + "."));
        }
    }

    @Test(priority = 6, groups = {"epic6", "header", "positive"}, description = "EP6_TC011 Verify navigating from Home to Products, Cart and Contact us in turn")
    public void ep6_tc011_verifyNavigatingFromHomeToProductsCartAndContactUsInTurn() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        header.openPage("/");

        header.clickHeaderLink("Products");
        Assert.assertTrue(header.isProductsPageDisplayed(), msg("011", "'ALL PRODUCTS' page (/products) should open but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(header.isHeaderLinkDisplayed("Products"), msg("011", "Header should remain displayed on Products."));

        header.clickHeaderLink("Cart");
        Assert.assertTrue(header.isCartPageDisplayed(), msg("011", "Cart page (/view_cart) should open but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(header.isHeaderLinkDisplayed("Cart"), msg("011", "Header should remain displayed on Cart."));

        header.clickHeaderLink("Contact us");
        Assert.assertTrue(header.isContactUsPageDisplayed(), msg("011", "'GET IN TOUCH' page (/contact_us) should open but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(header.isHeaderLinkDisplayed("Contact us"), msg("011", "Header should remain displayed on Contact us."));
    }

    @Test(priority = 7, groups = {"epic6", "header", "positive"}, description = "EP6_TC012 Verify the Home link returns to the home page from any other page")
    public void ep6_tc012_verifyHomeLinkReturnsToHomePageFromAnyOtherPage() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        HomePage homePage = new HomePage(driver);

        for (String path : List.of("/products", "/view_cart", "/contact_us")) {
            header.openPage(path);
            header.clickHeaderLink("Home");
            assertHomeContentDisplayed(homePage, "012");
        }
    }

    @Test(priority = 8, groups = {"epic6", "header", "integration"}, description = "EP6_TC013 Verify browser Back and Forward buttons work after header navigation")
    public void ep6_tc013_verifyBrowserBackAndForwardButtonsWorkAfterHeaderNavigation() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        header.openPage("/");
        header.clickHeaderLink("Products");
        Assert.assertTrue(header.waitForPath("/products"), msg("013", "Products should open first."));
        header.clickHeaderLink("Cart");
        Assert.assertTrue(header.waitForPath("/view_cart"), msg("013", "Cart should open second."));

        header.goBack();
        Assert.assertTrue(header.waitForPath("/products"), msg("013", "Back should return to Products but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(header.isProductsPageDisplayed(), msg("013", "Products should render correctly after Back."));

        header.goBack();
        Assert.assertTrue(header.waitForPath("/"), msg("013", "Back again should return to Home but URL was " + driver.getCurrentUrl()));
        Assert.assertEquals(header.getHeaderLinkTexts(), GUEST_HEADER_LINKS, msg("013", "Home should render with the header after Back."));

        header.goForward();
        Assert.assertTrue(header.waitForPath("/products"), msg("013", "Forward should return to Products but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(header.isProductsPageDisplayed(), msg("013", "Products should render correctly after Forward."));
    }

    @Test(priority = 9, groups = {"epic6", "header", "negative"}, description = "EP6_TC014 Verify clicking the link of the page already open does not break the page")
    public void ep6_tc014_verifyClickingLinkOfPageAlreadyOpenDoesNotBreakPage() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        HomePage homePage = new HomePage(driver);

        header.openPage("/products");
        header.clickHeaderLink("Products");
        Assert.assertTrue(header.isProductsPageDisplayed(), msg("014", "Products page should stay intact after clicking 'Products' again."));
        Assert.assertEquals(header.getHeaderLinkTexts(), GUEST_HEADER_LINKS, msg("014", "Header should not be duplicated or missing on Products."));

        header.openPage("/");
        header.clickHeaderLink("Home");
        assertHomeContentDisplayed(homePage, "014");
        Assert.assertEquals(header.getHeaderLinkTexts(), GUEST_HEADER_LINKS, msg("014", "Header should not be duplicated or missing on Home."));
    }

    @Test(priority = 10, groups = {"epic6", "header", "ui"}, description = "EP6_TC037 Verify header links are reachable by keyboard Tab key")
    public void ep6_tc037_verifyHeaderLinksAreReachableByKeyboardTabKey() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        header.openPage("/");

        List<String> focusOrder = header.tabThroughHeaderLinks(60);
        Assert.assertEquals(focusOrder, GUEST_HEADER_LINKS, msg("037", "Tab should move focus through the header links in order."));

        header.openPage("/");
        Assert.assertTrue(header.tabToHeaderLink("Products", 60), msg("037", "'Products' should receive keyboard focus."));
        header.pressEnterOnFocusedHeaderLink();
        Assert.assertTrue(header.isProductsPageDisplayed(), msg("037", "Enter on 'Products' should open the products page but URL was " + driver.getCurrentUrl()));
    }

    @Test(priority = 11, groups = {"epic6", "header", "integration"}, description = "EP6_TC038 Verify logged-in header persists after page refresh")
    public void ep6_tc038_verifyLoggedInHeaderPersistsAfterPageRefresh() {
        loginAsRegisteredUser();
        HeaderNavigationPage header = new HeaderNavigationPage(driver);

        header.refreshPage();
        assertLoggedInHeader(header, "038", "Home after refresh");

        header.openPage("/products");
        header.refreshPage();
        assertLoggedInHeader(header, "038", "Products after refresh");
    }

    @Test(priority = 12, groups = {"epic6", "header", "positive"}, description = "EP6_TC039 Verify the Contact us page opens from the header")
    public void ep6_tc039_verifyContactUsPageOpensFromHeader() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        header.openPage("/");
        header.clickHeaderLink("Contact us");

        Assert.assertTrue(header.isContactUsPageDisplayed(), msg("039", "Contact Us page should open with 'Get In Touch' but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(header.isFeedbackSectionDisplayed(), msg("039", "'Feedback For Us' section should be displayed."));
    }

    @Test(priority = 13, groups = {"epic6", "header", "positive"}, description = "EP6_TC040 Verify the Cart page opens from the header for a guest")
    public void ep6_tc040_verifyCartPageOpensFromHeaderForGuest() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        header.openPage("/");
        header.clickHeaderLink("Cart");

        Assert.assertTrue(header.isCartPageDisplayed(), msg("040", "Cart page should open but URL was " + driver.getCurrentUrl()));
        Assert.assertTrue(header.isEmptyCartMessageDisplayed(), msg("040", "Empty-cart message should be displayed for a guest."));
        Assert.assertEquals(header.getHeaderLinkTexts(), GUEST_HEADER_LINKS, msg("040", "Header should be displayed on the cart page."));
    }

    @Test(priority = 14, groups = {"epic6", "header", "positive"}, description = "EP6_TC041 Verify main pages open when their URLs are typed directly")
    public void ep6_tc041_verifyMainPagesOpenWhenTheirUrlsAreTypedDirectly() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);

        header.openPage("/products");
        Assert.assertTrue(header.isProductsPageDisplayed(), msg("041", "/products should load fully."));
        Assert.assertEquals(header.getHeaderLinkTexts(), GUEST_HEADER_LINKS, msg("041", "/products should show the header."));

        header.openPage("/view_cart");
        Assert.assertTrue(header.isCartPageDisplayed(), msg("041", "/view_cart should load fully."));
        Assert.assertEquals(header.getHeaderLinkTexts(), GUEST_HEADER_LINKS, msg("041", "/view_cart should show the header."));

        header.openPage("/contact_us");
        Assert.assertTrue(header.isContactUsPageDisplayed(), msg("041", "/contact_us should load fully."));
        Assert.assertEquals(header.getHeaderLinkTexts(), GUEST_HEADER_LINKS, msg("041", "/contact_us should show the header."));
    }

    @Test(priority = 15, groups = {"epic6", "header", "negative"}, description = "EP6_TC042 Verify a non-existent URL does not expose a server error")
    public void ep6_tc042_verifyNonExistentUrlDoesNotExposeServerError() {
        String path = "/this-page-does-not-exist";
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        HomePage homePage = new HomePage(driver);

        int status = header.getHttpStatus(path);
        Assert.assertTrue(status < 500, msg("042", "A non-existent URL should not return a server error but returned HTTP " + status + "."));

        header.openNonExistentPage(path);
        Assert.assertFalse(header.isServerErrorDetailsExposed(), msg("042", "The error page should not expose stack traces or server details."));
        Assert.assertFalse(header.getVisiblePageText().isBlank(), msg("042", "A not-found/error message should be displayed."));

        header.returnToHomePage();
        assertHomeContentDisplayed(homePage, "042");
    }

    @Test(priority = 16, groups = {"epic6", "header", "positive"}, description = "EP6_TC054 Verify the site logo returns to the home page from another page")
    public void ep6_tc054_verifySiteLogoReturnsToHomePageFromAnotherPage() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        HomePage homePage = new HomePage(driver);
        header.openPage("/products");

        Assert.assertTrue(header.isSiteLogoDisplayed(), msg("054", "Site logo should be displayed."));
        header.clickSiteLogo();
        assertHomeContentDisplayed(homePage, "054");
    }

    @Test(priority = 17, groups = {"epic6", "header", "positive"}, description = "EP6_TC055 Verify Signup / Login link opens the login and signup page")
    public void ep6_tc055_verifySignupLoginLinkOpensLoginAndSignupPage() {
        HeaderNavigationPage header = new HeaderNavigationPage(driver);
        header.openPage("/");
        header.clickHeaderLink("Signup / Login");

        Assert.assertTrue(header.isLoginAndSignupPageDisplayed(),
                msg("055", "'Login to your account' and 'New User Signup!' should be displayed but URL was " + driver.getCurrentUrl()));
    }

    @Test(priority = 18, groups = {"epic6", "header", "integration"}, description = "EP6_TC056 Verify the logged-in session is kept while navigating between pages")
    public void ep6_tc056_verifyLoggedInSessionIsKeptWhileNavigatingBetweenPages() {
        LogInPage loginPage = loginAsRegisteredUser();
        HeaderNavigationPage header = new HeaderNavigationPage(driver);

        for (String linkText : List.of("Products", "Cart", "Contact us", "Home")) {
            header.clickHeaderLink(linkText);
            Assert.assertTrue(loginPage.isLoggedInAsVisible(VALID_USERNAME),
                    msg("056", "'Logged in as " + VALID_USERNAME + "' should remain after opening '" + linkText + "'."));
            assertLoggedInHeader(header, "056", "'" + linkText + "'");
        }
    }
}
