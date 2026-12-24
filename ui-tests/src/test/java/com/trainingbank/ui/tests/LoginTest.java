package com.trainingbank.ui.tests;

import com.trainingbank.ui.pages.TransferPage;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Feature("Login")
public class LoginTest extends BaseTest {

    @Test(description = "UI-01 Valid login opens the accounts page")
    public void validLogin() {
        TransferPage page = loginPage().loginAs("customer1", "1234");
        Assert.assertFalse(page.customerName().isBlank());
        Assert.assertEquals(page.balanceOf("ACC-001"), "5000.00");
    }

    @Test(description = "UI-02 Wrong PIN shows an error")
    public void wrongPin() {
        var page = loginPage();
        page.submit("customer1", "0000");
        Assert.assertEquals(page.errorText(), "Wrong username or PIN");
    }

    @Test(description = "UI-03 The IBAN on screen is masked")
    public void ibanIsMasked() {
        TransferPage page = loginPage().loginAs("customer1", "1234");
        Assert.assertTrue(page.ibanOf("ACC-001").matches("SA\\*{18}\\d{4}"), page.ibanOf("ACC-001"));
    }
}
