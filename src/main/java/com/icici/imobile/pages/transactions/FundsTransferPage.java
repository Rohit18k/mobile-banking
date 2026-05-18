package com.icici.imobile.pages.transactions;

import com.icici.imobile.pages.BasePage;
import com.icici.imobile.pages.common.OtpPage;
import lombok.extern.log4j.Log4j2;

/**
 * Funds Transfer screen — supports Within ICICI / Other Bank / UPI flows.
 */
@Log4j2
public class FundsTransferPage extends BasePage {

    public enum TransferType { WITHIN_ICICI, OTHER_BANK, UPI }

    public FundsTransferPage() {
        super("fundsTransferScreen");
    }

    public FundsTransferPage selectTransferType(TransferType type) {
        log.info("Selecting transfer type: {}", type);
        switch (type) {
            case WITHIN_ICICI -> element.click(locator("transferTypeWithinIcici"));
            case OTHER_BANK   -> element.click(locator("transferTypeOtherBank"));
            case UPI          -> element.click(locator("transferTypeUpi"));
        }
        return this;
    }

    public FundsTransferPage selectFromAccount(String accountAlias) {
        log.info("Selecting from-account: {}", accountAlias);
        element.click(locator("fromAccountDropdown"));
        // Account list selection would use a dynamic locator — handled by step defs
        return this;
    }

    public FundsTransferPage selectBeneficiary(String beneficiaryName) {
        log.info("Selecting beneficiary: {}", beneficiaryName);
        element.click(locator("beneficiaryDropdown"));
        return this;
    }

    public FundsTransferPage enterAmount(String amount) {
        log.info("Entering transfer amount: {}", amount);
        element.type(locator("amountField"), amount);
        return this;
    }

    public FundsTransferPage enterRemarks(String remarks) {
        element.type(locator("remarksField"), remarks);
        return this;
    }

    public FundsTransferPage clickContinue() {
        element.click(locator("continueButton"));
        return this;
    }

    public OtpPage clickConfirm() {
        log.info("Confirming transfer");
        element.click(locator("confirmButton"));
        return new OtpPage();
    }

    public boolean isSuccessDisplayed() {
        return element.isDisplayed(locator("successMessage"));
    }

    public String getTransactionReference() {
        return element.getText(locator("transactionReference"));
    }

    public String getErrorMessage() {
        return element.getText(locator("errorMessage"));
    }

    @Override
    public boolean isDisplayed() {
        return element.isDisplayed(locator("screenTitle"));
    }
}
