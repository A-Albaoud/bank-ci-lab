package com.trainingbank.ui.tests;

import com.trainingbank.ui.pages.LoginPage;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/** Opens a browser and resets the balances before each test; takes a screenshot and closes it after. */
public abstract class BaseTest {
    protected static final String BASE_URL = System.getProperty("base.url", "http://localhost:8080");
    private static final String SELENIUM_URL = System.getProperty("selenium.url", "");
    /** Where THIS machine reaches the app. Inside Docker the browser uses http://bank-app:8080 instead. */
    private static final String RESET_URL = "http://localhost:8080/api/test/reset";

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void openBrowser() throws Exception {
        HttpRequest reset = HttpRequest.newBuilder(URI.create(RESET_URL))
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        HttpClient.newHttpClient().send(reset, HttpResponse.BodyHandlers.discarding());

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,1100", "--no-sandbox");
        driver = SELENIUM_URL.isBlank()
                ? new ChromeDriver(options)
                : new RemoteWebDriver(URI.create(SELENIUM_URL).toURL(), options);
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver == null) {
            return;
        }
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Final screen", "image/png", new ByteArrayInputStream(png), ".png");
        } finally {
            driver.quit();
            driver = null;
        }
    }

    protected LoginPage loginPage() {
        return new LoginPage(driver).open(BASE_URL);
    }
}
