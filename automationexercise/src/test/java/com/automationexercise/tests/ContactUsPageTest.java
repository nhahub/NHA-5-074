package com.automationexercise.tests;


import java.io.File;
import java.io.FileOutputStream;
import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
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
    private File files;

    private String assertionPrefix() {
        for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
            java.util.regex.Matcher matcher = java.util.regex.Pattern
                    .compile("ep([1-9][0-9]*)_tc([0-9]+)")
                    .matcher(frame.getMethodName());
            if (matcher.find()) {
                return "[EP" + matcher.group(1) + "_TC" + String.format("%03d", Integer.parseInt(matcher.group(2)))
                        + " | epic" + matcher.group(1) + " | contactus] ";
            }
        }
        return "[EP5 | epic5 | contactus] ";
    }

    private void assertTrue(boolean condition, String message) {
        Assert.assertTrue(condition, assertionPrefix() + message);
    }

    private void assertFalse(boolean condition, String message) {
        Assert.assertFalse(condition, assertionPrefix() + message);
    }

    private void assertEquals(String actual, String expected, String message) {
        Assert.assertEquals(actual, expected, assertionPrefix() + message);
    }

    @BeforeClass
    public void createUploadFiles() throws Exception {
        files = new File("uploads");
        files.mkdirs();
        writeFile("sample.png", "png".getBytes());
        writeFile("sample.jpg", "jpg".getBytes());
        writeFile("document.pdf", "%PDF-1.4".getBytes());
        writeFile("notes.txt", "notes".getBytes());
        writeFile("empty.txt", new byte[0]);
        writeFile("large.png", new byte[11 * 1024 * 1024]);
        writeFile("test.exe", new byte[]{'M', 'Z'});
        writeFile("fake_image.png", new byte[]{'M', 'Z', 0, 0});
    }

    private void writeFile(String name, byte[] data) throws Exception {
        File file = new File(files, name);
        file.createNewFile();
        FileOutputStream out = new FileOutputStream(file);
        out.write(data);
        out.close();
    }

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

    // ---------- sheet "Test Cases" ----------

    @Test(description = "EP5_TC318 Access Contact Us Page from Header")
    public void ep5_tc318_headerLinkOpensContactUs() {
        page.open(home);
        page.clickHeaderContactLink();
        assertTrue(page.headingVisible(), "GET IN TOUCH heading");
    }

    @Test(description = "EP5_TC319 Verify Contact Form Elements Are Available")
    public void ep5_tc319_formShowsAllFields() {
        page.open(contact);
        assertTrue(page.formComplete(), "name, email, subject, message, file, submit");
    }

    @Test(description = "EP5_TC321 Submit Support Inquiry with Valid Data & Confirm Alert Message (OK)")
    public void ep5_tc321_submitShowsConfirmDialog() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        assertTrue(page.submit(), "confirm dialog appears");
    }

    @Test(description = "EP5_TC322 Verify Success Message After Submitting Support Inquiry")
    public void ep5_tc322_submitShowsSuccessMessage() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.submit();
        assertTrue(page.successText().contains(success), "success message");
    }

    @Test(description = "EP5_TC323 Cancel Support Inquiry Submission via Alert")
    public void ep5_tc323_cancelDialogKeepsForm() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        assertTrue(page.submitAndCancel(), "dialog shown");
        assertTrue(page.successText().isEmpty(), "no success after cancel");
        assertTrue(page.formStillShown(), "form stays filled");
    }

    @Test(description = "EP5_TC324 Submit Inquiry with Long Text and Special Characters in Message")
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
        assertFalse(page.submit(), "message with special characters is refused");
    }

    @Test(description = "EP5_TC326 Attach Valid File to Contact Form")
    public void ep5_tc326_uploadedFileNameShown() {
        page.open(contact);
        page.upload(new File(files, "sample.png").getAbsolutePath());
        assertTrue(page.uploadedFileName().contains("sample.png"), "file name shown");
    }

    @Test(description = "EP5_TC327 Submit Contact Form with Attached File")
    public void ep5_tc327_submitWithAttachment() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.upload(new File(files, "sample.png").getAbsolutePath());
        page.submit();
        assertTrue(page.successText().contains(success), "success with attachment");
    }

    @Test(description = "EP5_TC328 Attach Different File Formats (png, jpg, pdf, txt)")
    public void ep5_tc328_allowedFileTypesAccepted() {
        for (String file : new String[]{"sample.png", "sample.jpg", "document.pdf", "notes.txt"}) {
            page.open(contact);
            page.fillName("Test User");
            page.fillEmail("test@example.com");
            page.fillSubject("Support Inquiry");
            page.fillMessage("Need help with my account.");
            page.upload(new File(files, file).getAbsolutePath());
            assertTrue(page.submit(), "dialog for " + file);
            assertTrue(page.successText().contains(success), "success for " + file);
        }
    }

    @Test(description = "EP5_TC329 Attach Large File")
    public void ep5_tc329_oversizedFileRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.upload(new File(files, "large.png").getAbsolutePath());
        assertFalse(page.submit(), "oversized file is refused");
    }

    @Test(description = "EP5_TC330 Submit Contact Form Without Attachment")
    public void ep5_tc330_submitWithoutAttachment() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.submit();
        assertTrue(page.successText().contains(success), "success without attachment");
    }

    @Test(description = "EP5_TC331 Attach Unsupported File Type (.exe)")
    public void ep5_tc331_exeFileRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.upload(new File(files, "test.exe").getAbsolutePath());
        assertFalse(page.submit(), ".exe file is refused");
    }

    @Test(description = "EP5_TC332 Submit Contact Form with Blank Email Field")
    public void ep5_tc332_blankEmailBlocksSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "blank email blocks submit");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC333 Submit Contact Form with Blank Name Field")
    public void ep5_tc333_blankNameBlocksSubmit() {
        page.open(contact);
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "blank name blocks submit");
    }

    @Test(description = "EP5_TC334 Submit Contact Form with Blank Subject Field")
    public void ep5_tc334_blankSubjectBlocksSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "blank subject blocks submit");
    }

    @Test(description = "EP5_TC335 Submit Contact Form with Blank Message Field")
    public void ep5_tc335_blankMessageBlocksSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        assertFalse(page.submit(), "blank message blocks submit");
    }

    @Test(description = "EP5_TC336 Submit Contact Form with Invalid Email Format")
    public void ep5_tc336_malformedEmailBlocksSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test.@gmail");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "malformed email blocks submit");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC337 Submit Contact Form with All Fields Blank")
    public void ep5_tc337_allBlankBlocksSubmit() {
        page.open(contact);
        assertFalse(page.submit(), "all blank blocks submit");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC352 Return Home After Contacting Support")
    public void ep5_tc352_homeLinkLeavesContactPage() {
        page.open(contact);
        page.clickHomeNavLink();
        assertFalse(page.currentUrl().contains("contact_us"), "back on the home page");
    }

    @Test(description = "EP5_TC353 Return Home After Successful Submission")
    public void ep5_tc353_homeButtonAfterSubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.submit();
        page.clickHomeButtonAfterSuccess();
        assertFalse(page.currentUrl().contains("contact_us"), "home page after submit");
    }

    @Test(description = "EP5_TC354 Verify Subscription Section in Home Footer")
    public void ep5_tc354_subscriptionBoxOnHome() {
        page.open(home);
        assertTrue(page.subscriptionVisible(), "SUBSCRIPTION box in footer");
    }

    @Test(description = "EP5_TC355 Subscribe to Newsletter from Home Footer")
    public void ep5_tc355_subscribeFromHome() {
        page.open(home);
        page.subscribe("subscriber_home@example.com");
        assertTrue(page.subscribeResult().contains(subscribed), "subscribed from home footer");
    }

    @Test(description = "EP5_TC356 Subscribe Twice with the Same Registered Email")
    public void ep5_tc356_duplicateSubscriptionRefused() {
        page.open(home);
        page.subscribe("subscriber_twice@example.com");
        assertTrue(page.subscribeResult().contains(subscribed), "first subscribe");
        page.open(home);
        page.subscribe("subscriber_twice@example.com");
        assertFalse(page.subscribeResult().contains(subscribed), "duplicate email refused");
    }

    @Test(description = "EP5_TC358 Verify Subscription Section in Cart Page Footer")
    public void ep5_tc358_subscriptionBoxOnCart() {
        page.open(home + "/view_cart");
        assertTrue(page.subscriptionVisible(), "SUBSCRIPTION box in cart footer");
    }

    @Test(description = "EP5_TC359 Subscribe to Newsletter from Cart Page Footer")
    public void ep5_tc359_subscribeFromCart() {
        page.open(home + "/view_cart");
        page.subscribe("subscriber_cart@example.com");
        assertTrue(page.subscribeResult().contains(subscribed), "subscribed from cart footer");
    }

    @Test(description = "EP5_TC360 Submit Subscription Box with Blank Email")
    public void ep5_tc360_blankSubscriptionEmailRefused() {
        page.open(contact);
        page.subscribe("");
        assertTrue(page.subscribeResult().isEmpty(), "blank email refused");
    }

    @Test(description = "EP5_TC361 Submit Subscription Box with Invalid Email Format")
    public void ep5_tc361_malformedSubscriptionEmailRefused() {
        page.open(contact);
        page.subscribe("invalid-subscription-email");
        assertTrue(page.subscribeResult().isEmpty(), "malformed email refused");
    }

    @Test(description = "EP5_TC357 Subscribe to Newsletter from Contact Us Page Footer")
    public void ep5_tc357_subscribeFromContactPage() {
        page.open(contact);
        page.subscribe("subscriber_contact@example.com");
        assertTrue(page.subscribeResult().contains(subscribed), "subscribed from contact footer");
    }

    @Test(description = "EP5_TC362 Submit Subscription Box with Invalid Email on Contact Us Page")
    public void ep5_tc362_malformedSubscriptionEmailRefusedOnContactPage() {
        page.open(contact);
        page.subscribe("invalid-subscription-email");
        assertTrue(page.subscribeResult().isEmpty(), "malformed email refused on contact page");
    }

    @Test(description = "EP5_TC338 Submit Contact Form with Email Missing the '@' Symbol")
    public void ep5_tc338_emailWithoutAtRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("testexample.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "email without @ refused");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC339 Submit Contact Form with Email Missing the Domain")
    public void ep5_tc339_emailWithoutDomainRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("testuser@");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "email without domain refused");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC340 Submit Contact Form with Two '@' Symbols in Email")
    public void ep5_tc340_doubleAtRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "double @ refused");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC341 Submit Contact Form with Digits and Symbols in Name")
    public void ep5_tc341_digitsAndSymbolsInNameRefused() {
        page.open(contact);
        page.fillName("Test 123 @#$%");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "digits and symbols in name refused");
    }

    @Test(description = "EP5_TC342 Submit Contact Form with Minimum Name Length (1 Character)")
    public void ep5_tc342_oneCharacterNameAccepted() {
        page.open(contact);
        page.fillName("A");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        page.submit();
        assertTrue(page.successText().contains(success), "1-character name accepted");
    }

    @Test(description = "EP5_TC343 Submit Contact Form with Name at Maximum Length (255 Characters)")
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
        assertTrue(page.successText().contains(success), "255-character name accepted");
    }

    @Test(description = "EP5_TC344 Submit Contact Form with Name Beyond Maximum Length (1000 Characters)")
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
        assertFalse(page.submit(), "1000-character name refused or flagged");
    }

    @Test(description = "EP5_TC345 Submit Contact Form with Subject at Maximum Length (255 Characters)")
    public void ep5_tc345_longSubjectAccepted() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        StringBuilder text4 = new StringBuilder();
        for (int i = 0; i < 255; i++) {
            text4.append("S");
        }
        page.fillSubject(text4.toString());
        page.fillMessage("Hello.");
        page.submit();
        assertTrue(page.successText().contains(success), "255-character subject accepted");
    }

    @Test(description = "EP5_TC346 Submit Contact Form with Minimum Message Length (1 Character)")
    public void ep5_tc346_oneCharacterMessageAccepted() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("?");
        page.submit();
        assertTrue(page.successText().contains(success), "1-character message accepted");
    }

    @Test(description = "EP5_TC347 Submit Contact Form with Message at Maximum Length (5000 Characters)")
    public void ep5_tc347_longMessageAccepted() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        StringBuilder text5 = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            text5.append("M");
        }
        page.fillMessage(text5.toString());
        page.submit();
        assertTrue(page.successText().contains(success), "5000-character message accepted");
    }

    @Test(description = "EP5_TC348 Submit Contact Form with Message Beyond Maximum Length (10000 Characters)")
    public void ep5_tc348_tooLongMessageRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        StringBuilder text6 = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            text6.append("M");
        }
        page.fillMessage(text6.toString());
        assertFalse(page.submit(), "10000-character message refused or flagged");
    }

    @Test(description = "EP5_TC349 Submit Contact Form with a Whitespace-Only Message")
    public void ep5_tc349_whitespaceOnlyMessageRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        StringBuilder text7 = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            text7.append(" ");
        }
        page.fillMessage(text7.toString());
        assertFalse(page.submit(), "whitespace-only message treated as empty");
    }

    @Test(description = "EP5_TC350 Submit Contact Form with a Whitespace-Only Name")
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
        assertFalse(page.submit(), "whitespace-only name treated as empty");
    }

    @Test(description = "EP5_TC351 Submit Contact Form with Email at Maximum Length (254 Characters)")
    public void ep5_tc351_longestEmailAccepted() {
        page.open(contact);
        page.fillName("Test User");
        StringBuilder email = new StringBuilder();
        for (int i = 0; i < 64; i++) { email.append("a"); }
        email.append("@");
        for (int i = 0; i < 63; i++) { email.append("b"); }
        email.append(".");
        for (int i = 0; i < 63; i++) { email.append("c"); }
        email.append(".");
        for (int i = 0; i < 57; i++) { email.append("d"); }
        email.append(".com");
        page.fillEmail(email.toString());
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        page.submit();
        assertTrue(page.successText().contains(success), "254-character email accepted");
    }

    @Test(description = "EP5_TC325 Submit Contact Form with Arabic and Unicode Text")
    public void ep5_tc325_arabicTextAccepted() {
        page.open(contact);
        page.fillName("بركات احد");
        page.fillEmail("test@example.com");
        page.fillSubject("استفسار عن الطلب");
        page.fillMessage("مرحبا، لدي سؤال عن طلبي رقم 12345.");
        page.submit();
        assertTrue(page.successText().contains(success), "Arabic text accepted");
    }

    // ---------- sheet "Extra Test Cases" ----------

    @Test(description = "EP5_TC429 Submit Contact Form with Plus-Tag Email on a Subdomain")
    public void ep5_tc429_plusTagSubdomainEmailAccepted() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test+support@mail.example.co.uk");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        page.submit();
        assertTrue(page.successText().contains(success), "plus-tag subdomain email accepted");
    }

    @Test(description = "EP5_TC430 Submit Contact Form with Uppercase Letters in Email")
    public void ep5_tc430_uppercaseEmailAccepted() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("TEST@EXAMPLE.COM");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        page.submit();
        assertTrue(page.successText().contains(success), "uppercase email accepted");
    }

    @Test(description = "EP5_TC431 Submit Contact Form with a Multi-Line Message")
    public void ep5_tc431_multiLineMessageAccepted() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Line 1\nLine 2\nLine 3");
        page.submit();
        assertTrue(page.successText().contains(success), "multi-line message accepted");
    }

    @Test(description = "EP5_TC432 Submit Contact Form Using Keyboard Only")
    public void ep5_tc432_keyboardOnlySubmit() {
        page.open(contact);
        page.fillName("Test User");
        page.pressTab();
        assertEquals(page.focusedFieldName(), "email", "tab to email");
        page.fillEmail("test@example.com");
        page.pressTab();
        assertEquals(page.focusedFieldName(), "subject", "tab to subject");
        page.fillSubject("Inquiry");
        page.pressTab();
        assertEquals(page.focusedFieldName(), "message", "tab to message");
        page.fillMessage("Keyboard test.");
        page.pressTab();
        assertEquals(page.focusedFieldName(), "upload_file", "tab to file upload");
        page.pressTab();
        assertEquals(page.focusedFieldName(), "submit", "tab to submit");
        page.pressEnter();
        assertTrue(page.acceptDialog(), "keyboard submit");
        assertTrue(page.successText().contains(success), "success from keyboard only");
    }

    @Test(description = "EP5_TC433 Submit Contact Form with a Space Inside the Email")
    public void ep5_tc433_spaceInsideEmailRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test user@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "space inside email refused");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC434 Submit Contact Form with Email Missing the Top-Level Domain")
    public void ep5_tc434_emailWithoutTldRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "email without TLD refused");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC435 Submit Contact Form with Email Starting the Domain with a Dot")
    public void ep5_tc435_domainStartingWithDotRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "domain starting with a dot refused");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC436 Submit Contact Form with a Whitespace-Only Subject")
    public void ep5_tc436_whitespaceOnlySubjectRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        StringBuilder text9 = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            text9.append(" ");
        }
        page.fillSubject(text9.toString());
        page.fillMessage("Hello, I need help.");
        assertFalse(page.submit(), "whitespace-only subject treated as empty");
    }

    @Test(description = "EP5_TC437 Submit Contact Form with a Whitespace-Only Email")
    public void ep5_tc437_whitespaceOnlyEmailRefused() {
        page.open(contact);
        page.fillName("Test User");
        StringBuilder text10 = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            text10.append(" ");
        }
        page.fillEmail(text10.toString());
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I need help.");
        assertFalse(page.submit(), "whitespace-only email refused");
        assertTrue(page.emailInvalid(), "email field is flagged");
    }

    @Test(description = "EP5_TC438 Submit Contact Form with Subject Beyond Maximum Length (1000 Characters)")
    public void ep5_tc438_tooLongSubjectRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        StringBuilder text11 = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            text11.append("S");
        }
        page.fillSubject(text11.toString());
        page.fillMessage("Hello, I need help.");
        assertFalse(page.submit(), "1000-character subject refused or flagged");
    }

    @Test(description = "EP5_TC439 Submit Contact Form with Email Beyond Maximum Length (255+ Characters)")
    public void ep5_tc439_tooLongEmailRefused() {
        page.open(contact);
        page.fillName("Test User");
        StringBuilder text12 = new StringBuilder();
        for (int i = 0; i < 245; i++) {
            text12.append("a");
        }
        page.fillEmail(text12.toString() + "@example.com");
        page.fillSubject("Inquiry");
        page.fillMessage("Hello, I have a question.");
        assertFalse(page.submit(), "email over 254 characters refused");
    }

    @Test(description = "EP5_TC440 Submit Contact Form with Leading and Trailing Spaces in Fields")
    public void ep5_tc440_paddedValuesAccepted() {
        page.open(contact);
        page.fillName("  Test User  ");
        page.fillEmail("  test@example.com  ");
        page.fillSubject("  Inquiry  ");
        page.fillMessage("  Hello, I need help.  ");
        page.submit();
        assertTrue(page.successText().contains(success), "padded values accepted");
    }

    @Test(description = "EP5_TC441 Submit Contact Form with HTML/Script Tags in Message")
    public void ep5_tc441_htmlTagsTreatedAsText() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Tag test");
        page.fillMessage("<script>alert('xss')</script><b>bold</b>");
        page.submit();
        assertTrue(page.successText().contains(success), "tags treated as text");
    }

    @Test(description = "EP5_TC442 Submit Contact Form with SQL Injection Text")
    public void ep5_tc442_sqlTextTreatedAsText() {
        page.open(contact);
        page.fillName("' OR '1'='1");
        page.fillEmail("test@example.com");
        page.fillSubject("'; DROP TABLE users;--");
        page.fillMessage("Hello, I need help.");
        page.submit();
        assertTrue(page.successText().contains(success), "SQL text handled as plain text");
    }

    @Test(description = "EP5_TC443 Submit Contact Form with Emojis in Message")
    public void ep5_tc443_emojiAccepted() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Emoji");
        page.fillMessage("Thanks for the help 🙂👍");
        page.submit();
        assertTrue(page.successText().contains(success), "emoji accepted");
    }

    @Test(description = "EP5_TC447 Replace the Selected File Before Submitting")
    public void ep5_tc447_secondFileReplacesFirst() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.upload(new File(files, "sample.png").getAbsolutePath());
        page.upload(new File(files, "document.pdf").getAbsolutePath());
        assertTrue(page.uploadedFileName().contains("document.pdf"), "second file replaces the first");
        page.submit();
        assertTrue(page.successText().contains(success), "success with one file");
    }

    @Test(description = "EP5_TC448 Attach an Empty (0 KB) File")
    public void ep5_tc448_emptyFileHandled() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.upload(new File(files, "empty.txt").getAbsolutePath());
        page.submit();
        assertTrue(page.successText().contains(success), "empty file handled without error");
    }

    @Test(description = "EP5_TC450 Attach an Executable Renamed as an Image")
    public void ep5_tc450_exeRenamedAsImageRefused() {
        page.open(contact);
        page.fillName("Test User");
        page.fillEmail("test@example.com");
        page.fillSubject("Support Inquiry");
        page.fillMessage("Need help with my account.");
        page.upload(new File(files, "fake_image.png").getAbsolutePath());
        assertFalse(page.submit(), "executable renamed as image refused");
    }

    @Test(description = "EP5_TC451 Open Contact Us Page Directly by URL")
    public void ep5_tc451_directUrlShowsForm() {
        page.open(contact);
        assertTrue(page.headingVisible(), "GET IN TOUCH heading");
        assertTrue(page.formComplete(), "form visible from the direct URL");
    }
}
