package com.icici.imobile.stepdefinitions;

import com.icici.imobile.context.ScenarioContext;
import com.icici.imobile.core.config.ConfigManager;
import com.icici.imobile.core.utils.TestDataReader;
import com.icici.imobile.pages.common.OtpPage;
import com.icici.imobile.pages.dashboard.DashboardPage;
import com.icici.imobile.pages.transactions.FundsTransferPage;
import com.icici.imobile.pages.transactions.FundsTransferPage.TransferType;
import com.icici.imobile.testdata.Beneficiary;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;

@Log4j2
public class FundsTransferSteps {

    private final ScenarioContext context;
    private final ConfigManager config = ConfigManager.getInstance();

    private FundsTransferPage ftPage;
    private OtpPage otpPage;

    public FundsTransferSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("I navigate to Funds Transfer")
    public void openFundsTransfer() {
        ftPage = new DashboardPage().navigateToFundsTransfer();
        Assert.assertTrue(ftPage.isDisplayed(), "Funds Transfer screen not displayed");
    }

    @And("I select transfer type {string}")
    public void selectTransferType(String type) {
        TransferType t = TransferType.valueOf(type.toUpperCase().replace(" ", "_"));
        ftPage.selectTransferType(t);
    }

    @And("I select beneficiary {string}")
    public void selectBeneficiary(String alias) {
        Beneficiary b = TestDataReader.getBeneficiary(alias);
        ftPage.selectBeneficiary(b.getName());
        context.put("beneficiary", b);
    }

    @And("I enter transfer amount {string}")
    public void enterAmount(String amount) {
        ftPage.enterAmount(amount);
        context.put("transferAmount", amount);
    }

    @And("I enter transfer remarks {string}")
    public void enterRemarks(String remarks) {
        ftPage.enterRemarks(remarks);
    }

    @And("I confirm the transfer")
    public void confirmTransfer() {
        otpPage = ftPage.clickContinue().clickConfirm();
        Assert.assertTrue(otpPage.isDisplayed(), "OTP screen not displayed");
    }

    @And("I submit OTP from configuration")
    public void submitOtpFromConfig() {
        String otp = config.get("otp.static.value", "123456");
        otpPage.enterOtp(otp).clickSubmit();
    }

    @Then("the transfer should complete successfully")
    public void transferShouldComplete() {
        Assert.assertTrue(ftPage.isSuccessDisplayed(), "Funds transfer success not displayed");
        String txnRef = ftPage.getTransactionReference();
        Assert.assertNotNull(txnRef, "Transaction reference is null");
        log.info("Transfer successful, reference: {}", txnRef);
        context.setCurrentTransactionRef(txnRef);
    }

    @Then("I should see a transfer error containing {string}")
    public void transferErrorContains(String partial) {
        String err = ftPage.getErrorMessage();
        Assert.assertTrue(err.toLowerCase().contains(partial.toLowerCase()),
                "Expected '" + partial + "' in error, actual: " + err);
    }
}
