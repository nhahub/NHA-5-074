package com.automationexercise.tests;

import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.Assert;
import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.ContactUsPage;

public class ContactUsPageTest {

    private final String home = "https://automationexercise.com";
    private final String contact = home + "/contact_us";
    private final String success = "Success! Your details have been submitted successfully.";
    private final String subscribed = "You have been successfully subscribed!";

    private WebDriver driver;
    private ContactUsPage page;


    @BeforeMethod
    public void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1280,900", BaseTest.BLOCK_ADS);
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        page = new ContactUsPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        driver.quit();
    }

    @Test(priority = 1, groups = {"epic5", "contactus"}, description = "EP5_TC318 Access Contact Us Page from Header")
    public void ep5_tc318_headerLinkOpensContactUs() {
        page.open(home);
        page.clickHeaderContactLink();
        Assert.assertTrue(page.headingVisible(), "[EP5_TC318] GET IN TOUCH heading");
    }

    @Test(priority = 2, groups = {"epic5", "contactus"}, description = "EP5_TC319 Verify Contact Form Elements Are Available")
    public void ep5_tc319_formShowsAllFields() {
        page.open(contact);
        Assert.assertTrue(page.formComplete(), "[EP5_TC319] name, email, subject, message, file, submit");
    }

    @Test(priority = 3, groups = {"epic5", "contactus"}, description = "EP5_TC321 Submit Support Inquiry with Valid Data & Confirm Alert Message (OK)")
    public void ep5_tc321_submitShowsConfirmDialog() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        Assert.assertTrue(page.submit(), "[EP5_TC321] confirm dialog appears");
    }

    @Test(priority = 4, groups = {"epic5", "contactus"}, description = "EP5_TC322 Verify Success Message After Submitting Support Inquiry")
    public void ep5_tc322_submitShowsSuccessMessage() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.submit();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC322] success message");
    }

    @Test(priority = 5, groups = {"epic5", "contactus"}, description = "EP5_TC323 Cancel Support Inquiry Submission via Alert")
    public void ep5_tc323_cancelDialogKeepsForm() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        Assert.assertTrue(page.submitAndCancel(), "[EP5_TC323] dialog shown");
        Assert.assertTrue(page.successText().isEmpty(), "[EP5_TC323] no success after cancel");
    }

    @Test(priority = 6, groups = {"epic5", "contactus"}, description = "EP5_TC324 Submit Inquiry with Long Text and Special Characters in Message")
    public void ep5_tc324_specialCharactersInMessageRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Special Chars");
        StringBuilder text1 = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            text1.append("This is a long message with special characters !@#$%^&*()<>\"' and more text. ");
        }
        page.fillMessage(text1.toString());
        Assert.assertFalse(page.submit(), "[EP5_TC324] message with special characters is refused");
    }

    @Test(priority = 7, groups = {"epic5", "contactus"}, description = "EP5_TC330 Submit Contact Form Without Attachment")
    public void ep5_tc330_submitWithoutAttachment() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.submit();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC330] success without attachment");
    }

    @Test(priority = 8, groups = {"epic5", "contactus"}, description = "EP5_TC332 Submit Contact Form with Blank Email Field")
    public void ep5_tc332_blankEmailBlocksSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertTrue(page.emailInvalid(), "[EP5_TC332] email field is flagged");
    }

    @Test(priority = 9, groups = {"epic5", "contactus"}, description = "EP5_TC333 Submit Contact Form with Blank Name Field")
    public void ep5_tc333_blankNameBlocksSubmit() {
        page.open(contact);
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertFalse(page.submit(), "[EP5_TC333] blank name blocks submit");
    }

    @Test(priority = 10, groups = {"epic5", "contactus"}, description = "EP5_TC334 Submit Contact Form with Blank Subject Field")
    public void ep5_tc334_blankSubjectBlocksSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillMessage("Hello, I have a question.");
        Assert.assertFalse(page.submit(), "[EP5_TC334] blank subject blocks submit");
    }

    @Test(priority = 11, groups = {"epic5", "contactus"}, description = "EP5_TC335 Submit Contact Form with Blank Message Field")
    public void ep5_tc335_blankMessageBlocksSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        Assert.assertFalse(page.submit(), "[EP5_TC335] blank message blocks submit");
    }

    @Test(priority = 12, groups = {"epic5", "contactus"}, description = "EP5_TC336 Submit Contact Form with Invalid Email Format")
    public void ep5_tc336_malformedEmailBlocksSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test.@gmail");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertTrue(page.emailInvalid(), "[EP5_TC336] email field is flagged");
    }

    @Test(priority = 13, groups = {"epic5", "contactus"}, description = "EP5_TC337 Submit Contact Form with All Fields Blank")
    public void ep5_tc337_allBlankBlocksSubmit() {
        page.open(contact);
        Assert.assertFalse(page.submit(), "[EP5_TC337] all blank blocks submit");
        Assert.assertTrue(page.emailInvalid(), "[EP5_TC337] email field is flagged");
    }

    @Test(priority = 14, groups = {"epic5", "contactus"}, description = "EP5_TC352 Return Home After Contacting Support")
    public void ep5_tc352_homeLinkLeavesContactPage() {
        page.open(contact);
        page.clickHomeNavLink();
        Assert.assertFalse(page.currentUrl().contains("contact_us"), "[EP5_TC352] back on the home page");
    }

    @Test(priority = 15, groups = {"epic5", "contactus"}, description = "EP5_TC353 Return Home After Successful Submission")
    public void ep5_tc353_homeButtonAfterSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.submit();
        page.clickHomeButtonAfterSuccess();
        Assert.assertFalse(page.currentUrl().contains("contact_us"), "[EP5_TC353] home page after submit");
    }

    @Test(priority = 16, groups = {"epic5", "contactus"}, description = "EP5_TC354 Verify Subscription Section in Home Footer")
    public void ep5_tc354_subscriptionBoxOnHome() {
        page.open(home);
        Assert.assertTrue(page.subscriptionVisible(), "[EP5_TC354] SUBSCRIPTION box in footer");
    }

    @Test(priority = 17, groups = {"epic5", "contactus"}, description = "EP5_TC355 Subscribe to Newsletter from Home Footer")
    public void ep5_tc355_subscribeFromHome() {
        page.open(home);
        page.subscribe("subscriber_home@example.com");
        Assert.assertTrue(page.subscribeResult().contains(subscribed), "[EP5_TC355] subscribed from home footer");
    }

    @Test(priority = 18, groups = {"epic5", "contactus"}, description = "EP5_TC356 Subscribe Twice with the Same Registered Email")
    public void ep5_tc356_duplicateSubscriptionRefused() {
        page.open(home);
        page.subscribe("subscriber_twice@example.com");
        Assert.assertTrue(page.subscribeResult().contains(subscribed), "[EP5_TC356] first subscribe");
        page.open(home);
        page.subscribe("subscriber_twice@example.com");
        Assert.assertFalse(page.subscribeResult().contains(subscribed), "[EP5_TC356] duplicate email refused");
    }

    @Test(priority = 19, groups = {"epic5", "contactus"}, description = "EP5_TC361 Submit Subscription Box with Invalid Email Format")
    public void ep5_tc361_malformedSubscriptionEmailRefused() {
        page.open(contact);
        page.subscribe("invalid-subscription-email");
        Assert.assertTrue(page.subscribeResult().isEmpty(), "[EP5_TC361] malformed email refused");
    }

    @Test(priority = 20, groups = {"epic5", "contactus"}, description = "EP5_TC357 Subscribe to Newsletter from Contact Us Page Footer")
    public void ep5_tc357_subscribeFromContactPage() {
        page.open(contact);
        page.subscribe("subscriber_contact@example.com");
        Assert.assertTrue(page.subscribeResult().contains(subscribed), "[EP5_TC357] subscribed from contact footer");
    }

    @Test(priority = 21, groups = {"epic5", "contactus"}, description = "EP5_TC338 Submit Contact Form with Email Missing the '@' Symbol")
    public void ep5_tc338_emailWithoutAtRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("testexample.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertFalse(page.submit(), "[EP5_TC338] email without @ refused");
    }

    @Test(priority = 22, groups = {"epic5", "contactus"}, description = "EP5_TC339 Submit Contact Form with Email Missing the Domain")
    public void ep5_tc339_emailWithoutDomainRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("testuser@");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertTrue(page.emailInvalid(), "[EP5_TC339] email field is flagged");
    }

    @Test(priority = 23, groups = {"epic5", "contactus"}, description = "EP5_TC340 Submit Contact Form with Two '@' Symbols in Email")
    public void ep5_tc340_doubleAtRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertTrue(page.emailInvalid(), "[EP5_TC340] email field is flagged");
    }

    @Test(priority = 24, groups = {"epic5", "contactus"}, description = "EP5_TC341 Submit Contact Form with Digits and Symbols in Name")
    public void ep5_tc341_digitsAndSymbolsInNameRefused() {
        page.open(contact);
        page.fillName("Test 123 @#$%");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertFalse(page.submit(), "[EP5_TC341] digits and symbols in name refused");
    }

    @Test(priority = 25, groups = {"epic5", "contactus"}, description = "EP5_TC343 Submit Contact Form with Name at Maximum Length (255 Characters)")
    public void ep5_tc343_longNameAccepted() {
        page.open(contact);
        StringBuilder text2 = new StringBuilder();
        for (int i = 0; i < 255; i++) {
            text2.append("A");
        }
        page.fillName(text2.toString());
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        page.submit();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC343] 255-character name accepted");
    }

    @Test(priority = 26, groups = {"epic5", "contactus"}, description = "EP5_TC344 Submit Contact Form with Name Beyond Maximum Length (1000 Characters)")
    public void ep5_tc344_tooLongNameRefused() {
        page.open(contact);
        StringBuilder text3 = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            text3.append("A");
        }
        page.fillName(text3.toString());
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello.");
        Assert.assertFalse(page.submit(), "[EP5_TC344] 1000-character name refused or flagged");
    }

    @Test(priority = 27, groups = {"epic5", "contactus"}, description = "EP5_TC350 Submit Contact Form with a Whitespace-Only Name")
    public void ep5_tc350_whitespaceOnlyNameRefused() {
        page.open(contact);
        StringBuilder text8 = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            text8.append(" ");
        }
        page.fillName(text8.toString());
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertFalse(page.submit(), "[EP5_TC350] whitespace-only name treated as empty");
    }

    @Test(priority = 28, groups = {"epic5", "contactus"}, description = "EP5_TC325 Submit Contact Form with Arabic and Unicode Text")
    public void ep5_tc325_arabicTextAccepted() {
        page.open(contact);
        page.fillName("بركات احمد");
        page.fillEmail("test@example.com");
        page.fillSubject("استفسار عن الطلب");
        page.fillMessage("مرحبا، لدي سؤال عن طلبي رقم 12345.");
        page.submit();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC325] Arabic text accepted");
    }

    @Test(priority = 29, groups = {"epic5", "contactus"}, description = "EP5_TC429 Submit Contact Form with Plus-Tag Email on a Subdomain")
    public void ep5_tc429_plusTagSubdomainEmailAccepted() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test+support@mail.example.co.uk");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        page.submit();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC429] plus-tag subdomain email accepted");
    }

    @Test(priority = 30, groups = {"epic5", "contactus"}, description = "EP5_TC431 Submit Contact Form with a Multi-Line Message")
    public void ep5_tc431_multiLineMessageAccepted() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Line 1\nLine 2\nLine 3");
        page.submit();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC431] multi-line message accepted");
    }

    @Test(priority = 31, groups = {"epic5", "contactus"}, description = "EP5_TC432 Submit Contact Form Using Keyboard Only")
    public void ep5_tc432_keyboardOnlySubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.pressTab();
        Assert.assertEquals(page.focusedFieldName(), "email", "[EP5_TC432] tab to email");
        page.fillEmail("test@example.com");
        page.pressTab();
        Assert.assertEquals(page.focusedFieldName(), "subject", "[EP5_TC432] tab to subject");
        page.fillSubject("Inquiry");
        page.pressTab();
        Assert.assertEquals(page.focusedFieldName(), "message", "[EP5_TC432] tab to message");
        page.fillMessage("Keyboard test.");
        page.pressTab();
        Assert.assertEquals(page.focusedFieldName(), "upload_file", "[EP5_TC432] tab to file upload");
        page.pressTab();
        Assert.assertEquals(page.focusedFieldName(), "submit", "[EP5_TC432] tab to submit");
        page.pressEnter();
        page.acceptDialog();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC432] success from keyboard only");
    }

    @Test(priority = 32, groups = {"epic5", "contactus"}, description = "EP5_TC433 Submit Contact Form with a Space Inside the Email")
    public void ep5_tc433_spaceInsideEmailRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test user@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertTrue(page.emailInvalid(), "[EP5_TC433] email field is flagged");
    }

    @Test(priority = 33, groups = {"epic5", "contactus"}, description = "EP5_TC434 Submit Contact Form with Email Missing the Top-Level Domain")
    public void ep5_tc434_emailWithoutTldRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertTrue(page.emailInvalid(), "[EP5_TC434] email field is flagged");
    }

    @Test(priority = 34, groups = {"epic5", "contactus"}, description = "EP5_TC435 Submit Contact Form with Email Starting the Domain with a Dot")
    public void ep5_tc435_domainStartingWithDotRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        Assert.assertTrue(page.emailInvalid(), "[EP5_TC435] email field is flagged");
    }

    @Test(priority = 35, groups = {"epic5", "contactus"}, description = "EP5_TC440 Submit Contact Form with Leading and Trailing Spaces in Fields")
    public void ep5_tc440_paddedValuesAccepted() {
        page.open(contact);
        page.fillName("  Test User  ");
        page.fillEmail("  test@example.com  ");
        page.fillSubject("  Inquiry  ");
        page.fillMessage("  Hello, I need help.  ");
        page.submit();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC440] padded values accepted");
    }

    @Test(priority = 36, groups = {"epic5", "contactus"}, description = "EP5_TC441 Submit Contact Form with HTML/Script Tags in Message")
    public void ep5_tc441_htmlTagsTreatedAsText() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Tag test");
        page.fillMessage("<script>alert('xss')</script><b>bold</b>");
        page.submit();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC441] tags treated as text");
    }

    @Test(priority = 37, groups = {"epic5", "contactus"}, description = "EP5_TC442 Submit Contact Form with SQL Injection Text")
    public void ep5_tc442_sqlTextTreatedAsText() {
        page.open(contact);
        page.fillName("' OR '1'='1");
        page.fillEmail("test@example.com");
        page.fillSubject("'; DROP TABLE users;--");
        page.fillMessage("Hello, I need help.");
        page.submit();
        Assert.assertTrue(page.successText().contains(success), "[EP5_TC442] SQL text handled as plain text");
    }

    @Test(priority = 38, groups = {"epic5", "contactus"}, description = "EP5_TC451 Open Contact Us Page Directly by URL")
    public void ep5_tc451_directUrlShowsForm() {
        page.open(contact);
        Assert.assertTrue(page.headingVisible(), "[EP5_TC451] GET IN TOUCH heading");
    }
}