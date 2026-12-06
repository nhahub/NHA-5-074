package com.automationexercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

/** The Contact Us page plus the footer subscription box that every page shares. */
public class ContactUsPage {

    private final WebDriver driver;

    private final By headerContactLink = By.cssSelector(".navbar-nav a[href='/contact_us']");
    private final By getInTouchHeading = By.xpath("//h2[normalize-space()='Get In Touch']");
    private final By feedbackHeading = By.xpath("//h2[normalize-space()='Feedback For Us']");
    private final By nameField = By.cssSelector("input[data-qa='name']");
    private final By emailField = By.cssSelector("input[data-qa='email']");
    private final By subjectField = By.cssSelector("input[data-qa='subject']");
    private final By messageField = By.cssSelector("textarea[data-qa='message']");
    private final By uploadField = By.cssSelector("input[name='upload_file']");
    private final By submitButton = By.cssSelector("[data-qa='submit-button']");
    private final By successAlert = By.cssSelector(".status.alert.alert-success");
    private final By invalidEmailField = By.cssSelector("input[data-qa='email']:invalid");
    private final By homeNavLink = By.cssSelector(".navbar-nav a[href='/']");
    private final By homeButtonAfterSuccess = By.cssSelector("#form-section a.btn-success");
    private final By subscribeEmailField = By.id("susbscribe_email");
    private final By subscribeButton = By.id("subscribe");
    private final By subscribeSuccess = By.cssSelector("#success-subscribe .alert-success");

    public ContactUsPage(WebDriver driver) {
        this.driver = driver;
    }

    public void open(String url) { driver.get(url); }

    public void clickHeaderContactLink() { driver.findElement(headerContactLink).click(); }

    public boolean headingVisible() { return driver.findElement(getInTouchHeading).isDisplayed(); }

    public boolean formComplete() { return driver.findElement(nameField).isDisplayed() && driver.findElement(emailField).isDisplayed() && driver.findElement(subjectField).isDisplayed() && driver.findElement(messageField).isDisplayed() && driver.findElement(uploadField).isDisplayed() && driver.findElement(submitButton).isDisplayed(); }

    public boolean feedbackVisible() { return driver.findElement(feedbackHeading).isDisplayed(); }

    public void fillName(String value) { driver.findElement(nameField).sendKeys(value); }

    public void fillEmail(String value) { driver.findElement(emailField).sendKeys(value); }

    public void fillSubject(String value) { driver.findElement(subjectField).sendKeys(value); }

    public void fillMessage(String value) { driver.findElement(messageField).sendKeys(value); }

    public void upload(String path) { driver.findElement(uploadField).sendKeys(path); }

    public String uploadedFileName() { return driver.findElement(uploadField).getAttribute("value"); }

    public boolean emailInvalid() { return !driver.findElements(invalidEmailField).isEmpty(); }

    public boolean submit() { driver.findElement(submitButton).click(); return acceptDialog(); }

    public boolean submitAndCancel() { driver.findElement(submitButton).click(); return dismissDialog(); }

    public boolean acceptDialog() { pause(); try { driver.switchTo().alert().accept(); return true; } catch (NoAlertPresentException e) { return false; } }

    public boolean dismissDialog() { pause(); try { driver.switchTo().alert().dismiss(); return true; } catch (NoAlertPresentException e) { return false; } }

    public String successText() { pause(); try { return driver.findElement(successAlert).isDisplayed() ? driver.findElement(successAlert).getText() : ""; } catch (NoSuchElementException e) { return ""; } }

    public boolean formStillShown() { return !driver.findElements(nameField).isEmpty() && driver.findElement(nameField).isDisplayed(); }

    private void pause() { try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }

    public String currentUrl() { return driver.getCurrentUrl(); }

    public void clickHomeNavLink() { driver.findElement(homeNavLink).click(); }

    public void clickHomeButtonAfterSuccess() { driver.findElement(homeButtonAfterSuccess).click(); }

    public boolean subscriptionVisible() { return driver.findElement(subscribeEmailField).isDisplayed(); }

    public void subscribe(String email) { driver.findElement(subscribeEmailField).sendKeys(email); driver.findElement(subscribeButton).click(); }

    public String subscribeResult() { pause(); try { return driver.findElement(subscribeSuccess).getText(); } catch (NoSuchElementException e) { return ""; } }

    public String focusedFieldName() { return String.valueOf(driver.switchTo().activeElement().getAttribute("name")); }

    public void pressTab() { new Actions(driver).sendKeys(Keys.TAB).perform(); }

    public void pressEnter() { new Actions(driver).sendKeys(Keys.ENTER).perform(); }
}
