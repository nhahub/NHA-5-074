package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.LogInPage;
import com.automationexercise.pages.SignUpPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Set;

public class LogInPageTest extends BaseTest {

    private static final String SITE_ORIGIN = "https://www.automationexercise.com";
    private static final String VALID_USERNAME = "Test";
    private static final String VALID_EMAIL = "tc_login_" + System.currentTimeMillis() + "@gmail.com";
    private static final String VALID_PASSWORD = "Test";
    private boolean testAccountCreated;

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
                            "Unable to prepare login test account; signup error was '" + signupError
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
            testAccountCreated = true;
            signUpPage.clickCreateAccount();
            if (!signUpPage.isAccountCreatedVisible()) {
                throw new IllegalStateException(
                        "Unable to create login test account at URL " + setupDriver.getCurrentUrl()
                );
            }
        } finally {
            setupDriver.quit();
        }
    }

    @AfterClass(alwaysRun = true)
    public void deleteTestAccount() {
        if (!testAccountCreated) {
            return;
        }

        EdgeOptions options = new EdgeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080", BLOCK_ADS);
        WebDriver cleanupDriver = new EdgeDriver(options);
        try {
            cleanupDriver.get(BASE_URL);
            LogInPage loginPage = new LogInPage(cleanupDriver);
            loginPage.openLoginPage();
            loginPage.login(VALID_EMAIL, VALID_PASSWORD);

            if (!loginPage.isLoggedInAsVisible(VALID_USERNAME)) {
                String loginError = loginPage.getInvalidLoginErrorMessage();
                if (!"Your email or password is incorrect!".equals(loginError)) {
                    throw new IllegalStateException(
                            "Unable to verify cleanup state for login test account " + VALID_EMAIL
                                    + "; login error was '" + loginError + "'"
                    );
                }
                return;
            }

            loginPage.clickDeleteAccount();
            loginPage.isAccountDeletedVisible();
            loginPage.clickContinueAfterDelete();
            if (!loginPage.isSignupLoginLinkVisible()) {
                throw new IllegalStateException(
                        "Account deletion did not return to the guest state for " + VALID_EMAIL
                );
            }
        } finally {
            cleanupDriver.quit();
            testAccountCreated = false;
        }
    }

    @Test(priority = 1, groups = {"epic1", "login"}, description = "EP1_TC023 Log In with Valid Credentials - Verify registered user can log in and header updates")
    public void ep1_tc023_verifyLoginWithValidCredentialsAndHeaderUpdate() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);

        String expectedResult = "Logged in as " + VALID_USERNAME
                + ": true | Logout & Delete visible: true | Signup/Login hidden: true";
        String actualResult = String.format(
                "Logged in as %s: %s | Logout & Delete visible: %s | Signup/Login hidden: %s",
                VALID_USERNAME,
                loginPage.isLoggedInAsVisible(VALID_USERNAME),
                loginPage.isLogoutAndDeleteVisible(),
                !loginPage.isSignupLoginLinkVisible()
        );

        Assert.assertEquals(
                actualResult,
                expectedResult,
                "[EP1_TC023 | epic1 | login] Actual login header state did not match expected (" + expectedResult + ") on URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 2, groups = {"epic1", "login"}, description = "EP1_TC024 Log In - Verify login is case-sensitive and rejects mismatched email or password casing")
    public void ep1_tc024_verifyLoginIsCaseSensitiveForEmailAndPassword() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();

        String actualInputType = loginPage.getPasswordInputType();
        Assert.assertEquals(
                actualInputType,
                "password",
                "[EP1_TC024 | epic1 | login] Password field input type mismatch."
        );

        loginPage.enterLoginEmail("Test@gmail.COM");
        loginPage.enterLoginPassword(VALID_PASSWORD);
        loginPage.submitLoginWithEnter();
        String actualUppercaseEmailResult = loginPage.getInvalidLoginErrorMessage();
        String expectedError = "Your email or password is incorrect!";

        Assert.assertEquals(
                actualUppercaseEmailResult,
                expectedError,
                "[EP1_TC024 | epic1 | login] Actual error for uppercase email 'Test@gmail.COM' did not match expected."
        );

        loginPage.login(VALID_EMAIL, VALID_PASSWORD.toLowerCase());
        String actualLowercasePasswordResult = loginPage.getInvalidLoginErrorMessage();

        Assert.assertEquals(
                actualLowercasePasswordResult,
                expectedError,
                "[EP1_TC024 | epic1 | login] Actual error for mismatched password casing did not match expected."
        );
    }

    @Test(priority = 3, groups = {"epic1", "login"}, description = "EP1_TC025 Reject Invalid Login - Verify error message for registered email with wrong password")
    public void ep1_tc025_verifyErrorForRegisteredEmailWithWrongPassword() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, "WrongPassword999");

        String expectedError = "Your email or password is incorrect!";
        String actualError = loginPage.getInvalidLoginErrorMessage();
        Assert.assertEquals(
                actualError,
                expectedError,
                "[EP1_TC025 | epic1 | login] Actual error message for wrong password did not match expected."
        );

        boolean actualLoggedIn = loginPage.isLoggedInAsVisible(VALID_USERNAME);
        Assert.assertEquals(
                actualLoggedIn,
                false,
                "[EP1_TC025 | epic1 | login] Expected logged-in state to be false after wrong password, but user appeared logged in."
        );
    }

    @Test(priority = 4, groups = {"epic1", "login"}, description = "EP1_TC026 Reject Invalid Login - Verify identical generic error message for unregistered email")
    public void ep1_tc026_verifyIdenticalErrorForUnregisteredEmail() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login("unregistered.user999@gmail.com", "AnyPassword123");

        String expectedError = "Your email or password is incorrect!";
        String actualError = loginPage.getInvalidLoginErrorMessage();
        Assert.assertEquals(
                actualError,
                expectedError,
                "[EP1_TC026 | epic1 | login] Actual error message for unregistered email did not match expected generic error."
        );

        boolean actualLoggedIn = loginPage.isLoggedInAsVisible(VALID_USERNAME);
        Assert.assertEquals(
                actualLoggedIn,
                false,
                "[EP1_TC026 | epic1 | login] Expected logged-in state to be false for unregistered email."
        );
    }

    @Test(priority = 5, groups = {"epic1", "login"}, description = "EP1_TC027 Reject Invalid Login - Verify SQL injection strings are safely rejected")
    public void ep1_tc027_verifySqlInjectionStringsAreSafelyRejected() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login("' OR '1'='1@gmail.com", "' OR '1'='1");

        String lowerSource = driver.getPageSource().toLowerCase();
        boolean hasDbError = lowerSource.contains("sql syntax")
                || lowerSource.contains("database error")
                || lowerSource.contains("sqlexception");

        String actualResult = "dbErrorExposed=" + hasDbError + "; loggedIn=" + loginPage.isLoggedInAsVisible(VALID_USERNAME);
        String expectedResult = "dbErrorExposed=false; loggedIn=false";

        Assert.assertEquals(
                actualResult,
                expectedResult,
                "[EP1_TC027 | epic1 | login] Actual SQL injection security outcome did not match expected."
        );
    }

    @Test(priority = 6, groups = {"epic1", "login"}, description = "EP1_TC028 Validate Empty Login Fields - Verify blank Email and Password fields trigger required prompt")
    public void ep1_tc028_verifyBlankEmailAndPasswordBlocksLogin() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login("", "");

        String actualResult = "stayedOnLogin=" + loginPage.isOnLoginPage() + "; loggedIn=" + loginPage.isLoggedInAsVisible(VALID_USERNAME);
        String expectedResult = "stayedOnLogin=true; loggedIn=false";

        Assert.assertEquals(
                actualResult,
                expectedResult,
                "[EP1_TC028 | epic1 | login] Actual blank-credentials behavior did not match expected. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 7, groups = {"epic1", "login"}, description = "EP1_TC029 Validate Empty Login Fields - Verify valid Email with blank Password blocks submission")
    public void ep1_tc029_verifyValidEmailWithBlankPasswordBlocksLogin() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, "");

        String actualResult = "stayedOnLogin=" + loginPage.isOnLoginPage() + "; loggedIn=" + loginPage.isLoggedInAsVisible(VALID_USERNAME);
        String expectedResult = "stayedOnLogin=true; loggedIn=false";

        Assert.assertEquals(
                actualResult,
                expectedResult,
                "[EP1_TC029 | epic1 | login] Actual blank-password behavior did not match expected. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 8, groups = {"epic1", "login"}, description = "EP1_TC030 Validate Empty Login Fields - Verify blank Email with filled Password and whitespace-only inputs")
    public void ep1_tc030_verifyBlankEmailWithPasswordAndWhitespaceInputsAreRejected() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();

        loginPage.login("", VALID_PASSWORD);
        String actualCaseA = "stayedOnLogin=" + loginPage.isOnLoginPage() + "; loggedIn=" + loginPage.isLoggedInAsVisible(VALID_USERNAME);
        Assert.assertEquals(
                actualCaseA,
                "stayedOnLogin=true; loggedIn=false",
                "[EP1_TC030 | epic1 | login] Case A (blank email + password) actual result did not match expected."
        );

        loginPage.login("     ", "     ");
        String actualCaseB = "stayedOnLogin=" + loginPage.isOnLoginPage() + "; loggedIn=" + loginPage.isLoggedInAsVisible(VALID_USERNAME);
        Assert.assertEquals(
                actualCaseB,
                "stayedOnLogin=true; loggedIn=false",
                "[EP1_TC030 | epic1 | login] Case B (whitespace-only inputs) actual result did not match expected."
        );
    }

    @Test(priority = 9, groups = {"epic1", "login"}, description = "EP1_TC031 Keep Session Active - Verify 'Logged in as [username]' persists across Products, Cart, and Contact us")
    public void ep1_tc031_verifyLoggedInStatePersistsAcrossHeaderNavigation() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);

        String[] routes = {"/products", "/view_cart", "/contact_us"};
        for (String route : routes) {
            driver.get(SITE_ORIGIN + route);
            String actualResult = "loggedIn=" + loginPage.isLoggedInAsVisible(VALID_USERNAME)
                    + "; logoutAndDeleteVisible=" + loginPage.isLogoutAndDeleteVisible();
            String expectedResult = "loggedIn=true; logoutAndDeleteVisible=true";

            Assert.assertEquals(
                    actualResult,
                    expectedResult,
                    "[EP1_TC031 | epic1 | login] Actual session header on route '" + route + "' did not match expected."
            );
        }
    }

    @Test(priority = 10, groups = {"epic1", "login"}, description = "EP1_TC032 Keep Session Active - Verify login session remains intact after browser page reload")
    public void ep1_tc032_verifySessionRemainsIntactAfterPageReload() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);
        driver.navigate().refresh();

        boolean actualLoggedIn = loginPage.isLoggedInAsVisible(VALID_USERNAME);
        Assert.assertEquals(
                actualLoggedIn,
                true,
                "[EP1_TC032 | epic1 | login] Actual logged-in state after page reload did not match expected (true)."
        );
    }

    @Test(priority = 11, groups = {"epic1", "login"}, description = "EP1_TC033 Keep Session Active - Verify active session is shared across a newly opened browser tab")
    public void ep1_tc033_verifyActiveSessionIsSharedAcrossNewBrowserTab() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);

        String originalTab = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(SITE_ORIGIN + "/products");

        boolean actualLoggedInInNewTab = loginPage.isLoggedInAsVisible(VALID_USERNAME);
        driver.close();
        driver.switchTo().window(originalTab);

        Assert.assertEquals(
                actualLoggedInInNewTab,
                true,
                "[EP1_TC033 | epic1 | login] Actual session state in new browser tab did not match expected (true)."
        );
    }

    @Test(priority = 12, groups = {"epic1", "login"}, description = "EP1_TC034 Log Out Securely - Verify clicking 'Logout' redirects to Signup/Login and resets header")
    public void ep1_tc034_verifyLogoutRedirectsToLoginAndResetsHeader() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);
        loginPage.logout();

        String actualResult = "onLogin=" + loginPage.isOnLoginPage()
                + "; signupLoginVisible=" + loginPage.isSignupLoginLinkVisible()
                + "; loggedIn=" + loginPage.isLoggedInAsVisible(VALID_USERNAME);
        String expectedResult = "onLogin=true; signupLoginVisible=true; loggedIn=false";

        Assert.assertEquals(
                actualResult,
                expectedResult,
                "[EP1_TC034 | epic1 | login] Actual post-logout state did not match expected. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 13, groups = {"epic1", "login"}, description = "EP1_TC035 Log Out Securely - Verify browser Back button and second tab cannot resume logged-out session")
    public void ep1_tc035_verifyBackButtonAndSecondTabCannotResumeLoggedOutSession() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);

        String firstTab = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(SITE_ORIGIN + "/products");
        String secondTab = driver.getWindowHandle();

        driver.switchTo().window(firstTab);
        loginPage.logout();
        driver.navigate().back();
        driver.navigate().refresh();

        String actualTab1Result = "signupLoginVisible=" + loginPage.isSignupLoginLinkVisible()
                + "; loggedIn=" + loginPage.isLoggedInAsVisible(VALID_USERNAME);
        Assert.assertEquals(
                actualTab1Result,
                "signupLoginVisible=true; loggedIn=false",
                "[EP1_TC035 | epic1 | login] Actual Tab 1 state after Back + refresh did not match expected."
        );

        driver.switchTo().window(secondTab);
        driver.navigate().refresh();
        String actualTab2Result = "signupLoginVisible=" + loginPage.isSignupLoginLinkVisible()
                + "; loggedIn=" + loginPage.isLoggedInAsVisible(VALID_USERNAME);

        Set<String> handles = driver.getWindowHandles();
        if (handles.size() > 1) {
            driver.close();
            driver.switchTo().window(firstTab);
        }

        Assert.assertEquals(
                actualTab2Result,
                "signupLoginVisible=true; loggedIn=false",
                "[EP1_TC035 | epic1 | login] Actual Tab 2 state after refresh did not match expected."
        );
    }

    @Test(priority = 14, groups = {"epic1", "login"}, description = "EP1_TC036 Delete Account Permanently - Verify 'Delete Account' displays 'ACCOUNT DELETED!' and returns to Home as guest")
    public void ep1_tc036_verifyDeleteAccountShowsConfirmationAndReturnsToHomeAsGuest() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);
        loginPage.clickDeleteAccount();

        boolean actualDeletedHeader = loginPage.isAccountDeletedVisible();
        Assert.assertEquals(
                actualDeletedHeader,
                true,
                "[EP1_TC036 | epic1 | login] Actual 'ACCOUNT DELETED!' visibility did not match expected (true)."
        );

        loginPage.clickContinueAfterDelete();
        boolean actualGuestHeader = loginPage.isSignupLoginLinkVisible();
        Assert.assertEquals(
                actualGuestHeader,
                true,
                "[EP1_TC036 | epic1 | login] Actual guest header ('Signup / Login') after Continue did not match expected (true)."
        );
    }

    @Test(priority = 15, dependsOnMethods = "ep1_tc036_verifyDeleteAccountShowsConfirmationAndReturnsToHomeAsGuest", groups = {"epic1", "login"}, description = "EP1_TC037 Delete Account Permanently - Verify deleted account credentials can no longer log in")
    public void ep1_tc037_verifyDeletedAccountCredentialsCanNoLongerLogIn() {
        LogInPage loginPage = new LogInPage(driver);
        loginPage.openLoginPage();
        loginPage.login(VALID_EMAIL, VALID_PASSWORD);

        String errorMsg = loginPage.getInvalidLoginErrorMessage();
        String actualResult = "error=" + errorMsg;
        String expectedResult = "error=Your email or password is incorrect!";
        Assert.assertEquals(actualResult, expectedResult, "[EP1_TC037 | epic1 | login] Mismatch: " + errorMsg);
    }
}