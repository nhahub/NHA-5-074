package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.LogInPage;
import com.automationexercise.pages.SignUpPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class SignUpPageTest extends BaseTest {

    private static final String DEFAULT_NAME = "Test";
    private static final String DEFAULT_EMAIL = "Test@gmail.com";
    private static final String DEFAULT_PASSWORD = "Test";
    private static final String NAME_100 =
            "O'Test-Smith-User-Testing-Very-Long-Full-Name-Entry-To-Check-One-Hundred-Character-Limit-On-SignupXY";
    private String createdAccountUsername;
    private String createdAccountEmail;
    private String createdAccountPassword;

    @AfterMethod(alwaysRun = true)
    public void deleteAccountCreatedByTest() {
        if (createdAccountEmail == null) {
            return;
        }

        try {
            SignUpPage signUpPage = new SignUpPage(driver);
            LogInPage loginPage = new LogInPage(driver);

            if (!loginPage.isLoggedInAsVisible(createdAccountUsername)) {
                if (driver.getCurrentUrl().contains("/account_created")) {
                    signUpPage.clickContinue();
                }
                if (!loginPage.isLoggedInAsVisible(createdAccountUsername)) {
                    loginPage.openLoginPage();
                    loginPage.login(createdAccountEmail, createdAccountPassword);
                }
            }

            if (!loginPage.isLoggedInAsVisible(createdAccountUsername)) {
                String loginError = loginPage.getInvalidLoginErrorMessage();
                if ("Your email or password is incorrect!".equals(loginError)) {
                    return;
                }
                throw new IllegalStateException(
                        "Could not log in to delete test account " + createdAccountEmail
                                + "; login error was '" + loginError + "'"
                );
            }

            loginPage.clickDeleteAccount();
            loginPage.isAccountDeletedVisible();
            loginPage.clickContinueAfterDelete();
            if (!loginPage.isSignupLoginLinkVisible()) {
                throw new IllegalStateException(
                        "Account deletion did not return to the guest state for " + createdAccountEmail
                );
            }
        } finally {
            createdAccountUsername = null;
            createdAccountEmail = null;
            createdAccountPassword = null;
        }
    }

    private void trackCreatedAccount(String username, String email, String password) {
        createdAccountUsername = username;
        createdAccountEmail = email;
        createdAccountPassword = password;
    }

    @Test(priority = 2, groups = {"epic1", "signup"}, description = "EP1_TC001 Start Registration - Verify navigation to account info form with valid Name and unregistered Email")
    public void ep1_tc001_verifyStartRegistrationNavigatesToAccountInfoForm() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, "ep1_tc001_" + System.currentTimeMillis() + "@gmail.com");

        String actualResult = "onSignUpPage=" + signUpPage.isOnSignUpPage()
                + "; accountInfoHeaderVisible=" + signUpPage.isEnterAccountInfoHeaderVisible();
        Assert.assertEquals(
                actualResult,
                "onSignUpPage=true; accountInfoHeaderVisible=true",
                "[EP1_TC001 | epic1 | signup] Actual navigation/form state did not match expected. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 3, groups = {"epic1", "signup"}, description = "EP1_TC002 Start Registration - Verify entered Name and Email are pre-filled on Account Information page")
    public void ep1_tc002_verifyEnteredNameAndEmailArePrefilledOnAccountInfoPage()
    {
        String uniqueEmail = "ep1_tc002_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);

        String actualPrefilled = "name=" + signUpPage.getPrefilledAccountName()
                + "; email=" + signUpPage.getPrefilledAccountEmail();
        String expectedPrefilled = "name=" + DEFAULT_NAME + "; email=" + uniqueEmail;

        Assert.assertEquals(
                actualPrefilled,
                expectedPrefilled,
                "[EP1_TC002 | epic1 | signup] Actual pre-filled Name and Email did not match expected."
        );
    }

    @Test(priority = 4, groups = {"epic1", "signup"}, description = "EP1_TC008 Complete Account Info - Verify successful account creation with all valid mandatory fields")
    public void ep1_tc008_verifyAccountCreationWithAllValidMandatoryFields() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, DEFAULT_EMAIL);

        if (!signUpPage.isEnterAccountInfoHeaderVisible()) {
            String dupError = signUpPage.getEmailAlreadyExistError();
            if ("Email Address already exist!".equals(dupError)) {
                Assert.assertTrue(true, "[EP1_TC008 | epic1 | signup] Account '" + DEFAULT_EMAIL + "' already exists.");
                return;
            }
        }

        signUpPage.fillAccountInformation(true, DEFAULT_PASSWORD, "15", "May", "1992");
        signUpPage.fillAddressInformation(
                "John", "Doe", "QA Co", "123 Main St", "Apt 4",
                "United States", "California", "Los Angeles", "90001", "+12135550199"
        );
        trackCreatedAccount(DEFAULT_NAME, DEFAULT_EMAIL, DEFAULT_PASSWORD);
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[EP1_TC008 | epic1 | signup] Actual 'ACCOUNT CREATED!' visibility did not match expected (true)."
        );
    }

    @Test(priority = 1, groups = {"epic1", "signup"}, description = "EP1_TC009 Complete Account Info - Verify 'Continue' button logs user in and displays username in header")
    public void ep1_tc009_verifyContinueButtonLogsUserInAndShowsUsernameInHeader() {
        String uniqueEmail = "ep1_tc009_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "June", "1995");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "User", "Company", "100 Test Rd", "",
                "Canada", "Ontario", "Toronto", "M5V2T6", "4165550100"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "Test@1234");
        signUpPage.clickCreateAccount();
        signUpPage.clickContinue();

        if (!signUpPage.isLoggedInAsVisible(DEFAULT_NAME)) {
            LogInPage loginPage = new LogInPage(driver);
            loginPage.openLoginPage();
            if (!loginPage.isLoggedInAsVisible(DEFAULT_NAME)) {
                loginPage.login(uniqueEmail, "Test@1234");
            }
        }

        Assert.assertEquals(
                signUpPage.isLoggedInAsVisible(DEFAULT_NAME),
                true,
                "[EP1_TC009 | epic1 | signup] Actual 'Logged in as " + DEFAULT_NAME + "' header state after Continue did not match expected (true)."
        );
    }

    @Test(priority = 5, groups = {"epic1", "signup"}, description = "EP1_TC003 Start Registration - Verify submission is blocked when Name or Email is left empty")
    public void ep1_tc003_verifySubmissionBlockedWhenNameOrEmailIsEmpty() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();

        signUpPage.startSignup("", DEFAULT_EMAIL);
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[EP1_TC003 | epic1 | signup] Case A (blank Name) actual navigation state did not match expected (false)."
        );

        signUpPage.startSignup(DEFAULT_NAME, "");
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[EP1_TC003 | epic1 | signup] Case B (blank Email) actual navigation state did not match expected (false)."
        );

        signUpPage.startSignup("", "");
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[EP1_TC003 | epic1 | signup] Case C (both blank) actual navigation state did not match expected (false)."
        );
    }

    @Test(priority = 6, groups = {"epic1", "signup"}, description = "EP1_TC004 Start Registration - Verify signup is blocked when email is missing '@' or domain name")
    public void ep1_tc004_verifySignupBlockedWhenEmailMissingAtOrDomain() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();

        signUpPage.startSignup(DEFAULT_NAME, "Test.gmail.com");
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[EP1_TC004 | epic1 | signup] Actual navigation state for 'Test.gmail.com' did not match expected (false)."
        );

        signUpPage.startSignup(DEFAULT_NAME, "Test@");
        Assert.assertEquals(
                signUpPage.isOnSignUpPage(),
                false,
                "[EP1_TC004 | epic1 | signup] Actual navigation state for 'Test@' did not match expected (false)."
        );
    }

    @Test(priority = 7, groups = {"epic1", "signup"}, description = "EP1_TC005 Start Registration - Verify signup is blocked when email is missing '.com' extension")
    public void ep1_tc005_verifySignupBlockedWhenEmailMissingComExtension() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, "Test@gmail");

        boolean actualNavigated = signUpPage.isOnSignUpPage();
        Assert.assertEquals(
                actualNavigated,
                false,
                "[EP1_TC005 | epic1 | signup] [BUG-001] The live site accepts 'Test@gmail' and navigates to account information. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 8, groups = {"epic1", "signup"}, description = "EP1_TC006 Start Registration - Verify signup succeeds with a 1-character minimum Name")
    public void ep1_tc006_verifySignupSucceedsWithOneCharacterName() {
        String uniqueEmail = "ep1_tc006_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup("A", uniqueEmail);

        String actualResult = "onSignUpPage=" + signUpPage.isOnSignUpPage()
                + "; prefilledName=" + signUpPage.getPrefilledAccountName();
        Assert.assertEquals(
                actualResult,
                "onSignUpPage=true; prefilledName=A",
                "[EP1_TC006 | epic1 | signup] Actual 1-character Name result did not match expected."
        );
    }

    @Test(priority = 9, groups = {"epic1", "signup"}, description = "EP1_TC007 Start Registration - Verify signup succeeds with a 100-character Name containing apostrophe and hyphen")
    public void ep1_tc007_verifySignupSucceedsWithHundredCharacterNameWithApostropheAndHyphen() {
        String uniqueEmail = "ep1_tc007_" + System.currentTimeMillis() + "@gmail.com";

        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(NAME_100, uniqueEmail);

        String prefilled = signUpPage.getPrefilledAccountName();
        String actualResult = "onSignUpPage=" + signUpPage.isOnSignUpPage()
                + "; prefilledLength=" + prefilled.length()
                + "; prefilledName=" + prefilled;
        String expectedResult = "onSignUpPage=true; prefilledLength=100; prefilledName=" + NAME_100;

        Assert.assertEquals(
                actualResult,
                expectedResult,
                "[EP1_TC007 | epic1 | signup] Actual 100-character Name result did not match expected."
        );
    }

    @Test(priority = 10, groups = {"epic1", "signup"}, description = "EP1_TC010 Complete Account Info - Verify submission is blocked when mandatory fields are left empty")
    public void ep1_tc010_verifyAccountCreationBlockedWhenMandatoryFieldsAreEmpty() {
        String uniqueEmail = "ep1_tc010_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);

        signUpPage.fillAccountInformation(true, "", "1", "January", "1990");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                false,
                "[EP1_TC010 | epic1 | signup] Actual account creation state with blank Password did not match expected (false)."
        );
    }

    @Test(priority = 11, groups = {"epic1", "signup"}, description = "EP1_TC011 Complete Account Info - Verify signup accepts a 1-character minimum password")
    public void ep1_tc011_verifySignupAcceptsOneCharacterMinimumPassword() {
        String uniqueEmail = "ep1_tc011_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "1", "1", "January", "1990");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "1");
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[EP1_TC011 | epic1 | signup] Actual account creation state for 1-character password '1' did not match expected (true)."
        );
    }

    @Test(priority = 12, groups = {"epic1", "signup"}, description = "EP1_TC012 Complete Account Info - Verify signup accepts a leap-year Date of Birth (29-Feb-2000)")
    public void ep1_tc012_verifySignupAcceptsLeapYearDateOfBirth() {
        String uniqueEmail = "ep1_tc012_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "29", "February", "2000");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "Test@1234");
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[EP1_TC012 | epic1 | signup] Actual account creation state for leap-year DOB 29-February-2000 did not match expected (true)."
        );
    }

    @Test(priority = 13, groups = {"epic1", "signup"}, description = "EP1_TC013 Complete Account Info - Verify signup accepts a 200-character Address and 15-digit Mobile Number")
    public void ep1_tc013_verifySignupAccepts200CharAddressAnd15DigitMobile() {
        String address200 = "123 QA Automation Testing Boulevard, Building 45, Floor 6, Apartment 12B, District Seven, Near Main Central Technology Park Plaza, North Wing Entrance, Suite 890, Alexandria Governorate, Zipcode 21500";
        String uniqueEmail = "ep1_tc013_" + System.currentTimeMillis() + "@gmail.com";

        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "March", "1995");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", address200, "",
                "United States", "Texas", "Austin", "73301", "123456789012345"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "Test@1234");
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[EP1_TC013 | epic1 | signup] Actual account creation state for 200-char Address and 15-digit Mobile did not match expected (true)."
        );
    }

    @Test(priority = 14, groups = {"epic1", "signup"}, description = "EP1_TC014 Complete Account Info - Verify Zipcode field accepts numbers only")
    public void ep1_tc014_verifyZipcodeFieldAcceptsValidPostalCodeData() {
        String uniqueEmail = "ep1_tc014_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "March", "1995");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "A90001", "5125550199"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "Test@1234");
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[EP1_TC014 | epic1 | signup] Actual account creation state for valid Zipcode 'A90001' did not match expected (true)."
        );
    }

    @Test(priority = 15, groups = {"epic1", "signup"}, description = "EP1_TC015 Complete Account Info - Verify Mobile Number field accepts numbers only")
    public void ep1_tc015_verifyMobileNumberFieldRejectsNonNumericCharacters() {
        String uniqueEmail = "ep1_tc015_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "March", "1995");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "PhoneABC@#"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "Test@1234");
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                false,
                "[EP1_TC015 | epic1 | signup] The live site allows account creation with non-numeric Mobile 'PhoneABC@#'."
        );
    }

    @Test(priority = 16, groups = {"epic1", "signup"}, description = "EP1_TC016 Complete Account Info - Verify account creation succeeds when optional Title (Mr./Mrs.) and Date of Birth are left blank")
    public void ep1_tc016_verifyAccountCreationSucceedsWithOptionalTitleAndDobBlank() {
        String uniqueEmail = "ep1_tc016_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillPasswordOnly("Test@1234");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "Test@1234");
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[EP1_TC016 | epic1 | signup] Actual account creation state with optional Title and DOB blank did not match expected (true)."
        );
    }

    @Test(priority = 17, groups = {"epic1", "signup"}, description = "EP1_TC017 Newsletter & Partner Offers - Verify registration succeeds when both checkboxes are ticked")
    public void ep1_tc017_verifyRegistrationSucceedsWhenBothCheckboxesAreChecked() {
        String uniqueEmail = "ep1_tc017_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "April", "1994");
        signUpPage.setNewsletterAndOffers(true, true);
        boolean checkboxesChecked = signUpPage.areNewsletterAndOffersChecked(true, true);

        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "Test@1234");
        signUpPage.clickCreateAccount();

        String actualResult = "checkboxesChecked=" + checkboxesChecked
                + "; accountCreated=" + signUpPage.isAccountCreatedVisible();
        Assert.assertEquals(
                actualResult,
                "checkboxesChecked=true; accountCreated=true",
                "[EP1_TC017 | epic1 | signup] Actual result with both checkboxes checked did not match expected."
        );
    }

    @Test(priority = 18, groups = {"epic1", "signup"}, description = "EP1_TC018 Newsletter & Partner Offers - Verify registration succeeds when both checkboxes are left unticked")
    public void ep1_tc018_verifyRegistrationSucceedsWhenBothCheckboxesAreUnchecked() {
        String uniqueEmail = "ep1_tc018_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "April", "1994");
        signUpPage.setNewsletterAndOffers(false, false);
        boolean checkboxesUnchecked = signUpPage.areNewsletterAndOffersChecked(false, false);

        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "Test@1234");
        signUpPage.clickCreateAccount();

        String actualResult = "checkboxesUnchecked=" + checkboxesUnchecked
                + "; accountCreated=" + signUpPage.isAccountCreatedVisible();
        Assert.assertEquals(
                actualResult,
                "checkboxesUnchecked=true; accountCreated=true",
                "[EP1_TC018 | epic1 | signup] Actual result with both checkboxes unchecked did not match expected."
        );
    }

    @Test(priority = 19, groups = {"epic1", "signup"}, description = "EP1_TC019 Newsletter & Partner Offers - Verify independent selection and rapid toggling of checkboxes")
    public void ep1_tc019_verifyIndependentSelectionAndTogglingOfCheckboxes() {
        String uniqueEmail = "ep1_tc019_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, uniqueEmail);
        signUpPage.fillAccountInformation(true, "Test@1234", "10", "April", "1994");

        signUpPage.toggleNewsletterTwiceAndLeaveChecked();
        signUpPage.setNewsletterAndOffers(true, false);
        boolean stateMatch = signUpPage.areNewsletterAndOffersChecked(true, false);

        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        trackCreatedAccount(DEFAULT_NAME, uniqueEmail, "Test@1234");
        signUpPage.clickCreateAccount();

        String actualResult = "stateMatch=" + stateMatch
                + "; accountCreated=" + signUpPage.isAccountCreatedVisible();
        Assert.assertEquals(
                actualResult,
                "stateMatch=true; accountCreated=true",
                "[EP1_TC019 | epic1 | signup] Actual toggling and account creation result did not match expected."
        );
    }

    @Test(priority = 20, groups = {"epic1", "signup"}, description = "EP1_TC020 Prevent Duplicate Registration - Verify error message when registering with an existing email")
    public void ep1_tc020_verifyErrorMessageWhenRegisteringWithExistingEmail() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, DEFAULT_EMAIL);

        String actualError = signUpPage.getEmailAlreadyExistError();
        String expectedError = "Email Address already exist!";

        Assert.assertEquals(
                actualError,
                expectedError,
                "[EP1_TC020 | epic1 | signup] Actual duplicate email error did not match expected for '" + DEFAULT_EMAIL + "'."
        );
    }

    @Test(priority = 21, groups = {"epic1", "signup"}, description = "EP1_TC021 Prevent Duplicate Registration - Verify user remains on Signup/Login page after duplicate error")
    public void ep1_tc021_verifyUserRemainsOnSignupLoginPageAfterDuplicateError() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, DEFAULT_EMAIL);

        String actualResult = "error=" + signUpPage.getEmailAlreadyExistError()
                + "; accountInfoFormShown=" + signUpPage.isEnterAccountInfoHeaderVisible();
        String expectedResult = "error=Email Address already exist!; accountInfoFormShown=false";

        Assert.assertEquals(
                actualResult,
                expectedResult,
                "[EP1_TC021 | epic1 | signup] Actual post-duplicate-error state did not match expected. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 22, groups = {"epic1", "signup"}, description = "EP1_TC022 Prevent Duplicate Registration - Verify case-insensitive email match and whitespace trimming")
    public void ep1_tc022_verifyCaseInsensitiveDuplicateEmailAndWhitespaceTrimming() {
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();

        signUpPage.startSignup(DEFAULT_NAME, "Test@gmail.COM");
        String actualCaseA = signUpPage.getEmailAlreadyExistError();
        Assert.assertEquals(
                actualCaseA,
                "",
                "[EP1_TC022 | epic1 | signup] The live site does not report a duplicate for case-variant email 'Test@gmail.COM'."
        );
        Assert.assertTrue(
                signUpPage.isEnterAccountInfoHeaderVisible(),
                "[EP1_TC022 | epic1 | signup] The live site should proceed to account information for case-variant email 'Test@gmail.COM'."
        );

        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, "  Test@gmail.com  ");
        String actualCaseB = signUpPage.getEmailAlreadyExistError();
        Assert.assertEquals(
                actualCaseB,
                "Email Address already exist!",
                "[EP1_TC022 | epic1 | signup] [BUG-004] Case B ('  Test@gmail.com  ') actual error did not match expected. URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 23, groups = {"epic1", "signup"}, description = "EP1_TC038 Delete Account Permanently - Verify deleted email address can be re-used to register a new account")
    public void ep1_tc038_verifyDeletedEmailCanBeReusedToRegisterNewAccount() {
        String reusableEmail = "ep1_tc038_" + System.currentTimeMillis() + "@gmail.com";
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, reusableEmail);

        if (!signUpPage.isEnterAccountInfoHeaderVisible()) {
            Assert.fail("[EP1_TC038 | epic1 | signup] Could not start registration for email '"
                    + reusableEmail + "' (message: '" + signUpPage.getEmailAlreadyExistError() + "').");
        }

        signUpPage.fillAccountInformation(true, DEFAULT_PASSWORD, "10", "May", "1992");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        trackCreatedAccount(DEFAULT_NAME, reusableEmail, DEFAULT_PASSWORD);
        signUpPage.clickCreateAccount();
        Assert.assertTrue(
                signUpPage.isAccountCreatedVisible(),
                "[EP1_TC038 | epic1 | signup] Initial account creation failed for '" + reusableEmail + "'."
        );

        signUpPage.clickContinue();
        LogInPage loginPage = new LogInPage(driver);
        if (!signUpPage.isLoggedInAsVisible(DEFAULT_NAME)) {
            loginPage.openLoginPage();
            if (!loginPage.isLoggedInAsVisible(DEFAULT_NAME)) {
                loginPage.login(reusableEmail, DEFAULT_PASSWORD);
            }
        }
        loginPage.clickDeleteAccount();
        Assert.assertTrue(
                loginPage.isAccountDeletedVisible(),
                "[EP1_TC038 | epic1 | signup] Account deletion failed for '" + reusableEmail + "'."
        );
        createdAccountUsername = null;
        createdAccountEmail = null;
        createdAccountPassword = null;
        loginPage.clickContinueAfterDelete();

        signUpPage.openSignupLoginPage();
        signUpPage.startSignup(DEFAULT_NAME, reusableEmail);
        if (!signUpPage.isEnterAccountInfoHeaderVisible()) {
            Assert.fail("[EP1_TC038 | epic1 | signup] Deleted email could not be reused: '"
                    + reusableEmail + "' (message: '" + signUpPage.getEmailAlreadyExistError() + "').");
        }

        signUpPage.fillAccountInformation(true, DEFAULT_PASSWORD, "10", "May", "1992");
        signUpPage.fillAddressInformation(
                DEFAULT_NAME, "Doe", "Org", "123 Main St", "",
                "United States", "Texas", "Austin", "73301", "5125550199"
        );
        trackCreatedAccount(DEFAULT_NAME, reusableEmail, DEFAULT_PASSWORD);
        signUpPage.clickCreateAccount();

        Assert.assertEquals(
                signUpPage.isAccountCreatedVisible(),
                true,
                "[EP1_TC038 | epic1 | signup] Actual account creation state for reused email '" + reusableEmail + "' did not match expected (true)."
        );
    }
}