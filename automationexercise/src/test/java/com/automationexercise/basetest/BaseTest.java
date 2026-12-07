package com.automationexercise.basetest;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {

    protected WebDriver driver;
    protected static final String BASE_URL = "https://www.automationexercise.com/";
    public static final String BLOCK_ADS = "--host-resolver-rules="
            + "MAP *.googlesyndication.com ~NOTFOUND, "
            + "MAP *.doubleclick.net ~NOTFOUND, "
            + "MAP *.googleadservices.com ~NOTFOUND, "
            + "MAP adservice.google.com ~NOTFOUND, "
            + "MAP *.adtrafficquality.google ~NOTFOUND, "
            + "MAP fundingchoicesmessages.google.com ~NOTFOUND";

    public WebDriver getDriver() {
        return driver;
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--window-size=1920,1080", BLOCK_ADS);

        boolean isCi = "true".equalsIgnoreCase(System.getenv("CI"))
                || "true".equalsIgnoreCase(System.getProperty("headless"));

        if (isCi) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        } else {
            options.addArguments("--start-maximized");
        }

        driver = new EdgeDriver(options);
        driver.get(BASE_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}