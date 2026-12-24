package com.trainingbank.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TransferPage {
    private static final By NAME = By.id("customer-name");
    private static final By FROM = By.id("from-account");
    private static final By TO = By.id("to-account");
    private static final By AMOUNT = By.id("amount");
    private static final By TRANSFER = By.id("transfer-button");
    private static final By MESSAGE = By.id("transfer-message");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public TransferPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(NAME));
    }

    public String customerName() {
        return driver.findElement(NAME).getText();
    }

    /** Fills in the form, submits it and returns the message shown to the customer. */
    public String transfer(String from, String to, String amount) {
        new Select(driver.findElement(FROM)).selectByVisibleText(from);
        new Select(driver.findElement(TO)).selectByVisibleText(to);
        WebElement field = driver.findElement(AMOUNT);
        field.clear();
        field.sendKeys(amount);
        driver.findElement(TRANSFER).click();
        wait.until(d -> !d.findElement(MESSAGE).getText().isBlank());
        return driver.findElement(MESSAGE).getText();
    }

    public String balanceOf(String account) {
        return driver.findElement(By.cssSelector("#row-" + account + " .balance")).getText();
    }

    public String ibanOf(String account) {
        return driver.findElement(By.cssSelector("#row-" + account + " .iban")).getText();
    }
}
