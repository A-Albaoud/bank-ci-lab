package com.trainingbank.ui.tests;

import com.trainingbank.ui.pages.TransferPage;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Feature("Funds transfer")
public class TransferTest extends BaseTest {

    @Test(description = "UI-04 Valid transfer updates both balances")
    public void validTransfer() {
        TransferPage page = loginPage().loginAs("customer1", "1234");
        String message = page.transfer("ACC-001", "ACC-002", "1000");
        Assert.assertTrue(message.startsWith("Transfer complete. Reference TRX-"), message);
        Assert.assertEquals(page.balanceOf("ACC-001"), "4000.00");
        Assert.assertEquals(page.balanceOf("ACC-002"), "2000.00");
    }

    @DataProvider
    public Object[][] rejected() {
        return new Object[][]{
                {"ACC-001", "ACC-002", "5000.01", "Insufficient funds"},
                {"ACC-001", "ACC-002", "0", "Amount must be greater than zero"},
                {"ACC-001", "ACC-001", "10", "Choose two different accounts"},
                {"ACC-001", "ACC-002", "20000.01", "Amount is above the SAR 20,000 transfer limit"},
        };
    }

    @Test(dataProvider = "rejected", description = "UI-05 Invalid transfer shows the reason and moves no money")
    public void rejectedTransfer(String from, String to, String amount, String expected) {
        TransferPage page = loginPage().loginAs("customer1", "1234");
        Assert.assertEquals(page.transfer(from, to, amount), expected);
        Assert.assertEquals(page.balanceOf("ACC-001"), "5000.00");
    }
}
