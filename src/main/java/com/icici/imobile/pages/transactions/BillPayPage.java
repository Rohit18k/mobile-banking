package com.icici.imobile.pages.transactions;

import com.icici.imobile.pages.BasePage;
import com.icici.imobile.pages.common.OtpPage;
import lombok.extern.log4j.Log4j2;

/**
 * Bill Pay screen — supports utility bill categories (Electricity, Mobile, etc.).
 */
@Log4j2
public class BillPayPage extends BasePage {

    public enum BillCategory { ELECTRICITY, MOBILE_POSTPAID }

    public BillPayPage() {
        super("billPayScreen");
    }

    public BillPayPage selectCategory(BillCategory category) {
        log.info("Selecting bill category: {}", category);
        switch (category) {
            case ELECTRICITY     -> element.click(locator("billerCategoryElectricity"));
            case MOBILE_POSTPAID -> element.click(locator("billerCategoryMobile"));
        }
        return this;
    }

    public BillPayPage enterConsumerNumber(String consumerNumber) {
        log.info("Entering consumer number");
        element.type(locator("consumerNumberField"), consumerNumber);
        return this;
    }

    public BillPayPage clickFetchBill() {
        element.click(locator("fetchBillButton"));
        return this;
    }

    public String getBillAmount() {
        return element.getText(locator("billAmount"));
    }

    public OtpPage clickPay() {
        log.info("Clicking Pay");
        element.click(locator("payButton"));
        return new OtpPage();
    }

    public boolean isSuccessDisplayed() {
        return element.isDisplayed(locator("successMessage"));
    }

    @Override
    public boolean isDisplayed() {
        return element.isDisplayed(locator("screenTitle"));
    }
}
