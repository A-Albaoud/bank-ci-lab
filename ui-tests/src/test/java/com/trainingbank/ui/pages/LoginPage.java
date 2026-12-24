package com.trainingbank.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private static final By USERNAME = By.id("username");
    private static final By PIN = By.id("pin");
    private static final By LOGIN = By.id("login-button");
    private static final By ERROR = By.id("login-error");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
        return this;
    }

    public void submit(String username, String pin) {
        driver.findElement(USERNAME).sendKeys(username);
        driver.findElement(PIN).sendKeys(pin);
        driver.findElement(LOGIN).click();
    }

    public TransferPage loginAs(String username, String pin) {
        submit(username, pin);
        return new TransferPage(driver);
    }

    public String errorText() {
        wait.until(d -> !d.findElement(ERROR).getText().isBlank());
        return driver.findElement(ERROR).getText();
    }
}
