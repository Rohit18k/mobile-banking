package com.icici.imobile.pages.dashboard;

import com.icici.imobile.pages.BasePage;
import com.icici.imobile.pages.transactions.BillPayPage;
import com.icici.imobile.pages.transactions.FundsTransferPage;
import lombok.extern.log4j.Log4j2;

/**
 * Post-login dashboard / home screen.
 */
@Log4j2
public class DashboardPage extends BasePage {

    public DashboardPage() {
        super("dashboardScreen");
    }

    public boolean isLoaded() {
        return wait.isPresent(locator("dashboardTitle"), 30);
    }

    public String getWelcomeMessage() {
        return element.getText(locator("welcomeMessage"));
    }

    public String getAccountBalance() {
        return element.getText(locator("accountBalance"));
    }

    public String getAccountNumber() {
        return element.getText(locator("accountNumber"));
    }

    public FundsTransferPage navigateToFundsTransfer() {
        log.info("Navigating to Funds Transfer");
        element.click(locator("fundsTransferTile"));
        return new FundsTransferPage();
    }

    public BillPayPage navigateToBillPay() {
        log.info("Navigating to Bill Pay");
        element.click(locator("billPayTile"));
        return new BillPayPage();
    }

    public DashboardPage navigateToScanPay() {
        element.click(locator("scanPayTile"));
        return this;
    }

    public DashboardPage navigateToCards() {
        element.click(locator("cardsTile"));
        return this;
    }

    public void logout() {
        log.info("Logging out");
        gesture.scrollDown();
        element.click(locator("logoutButton"));
    }

    @Override
    public boolean isDisplayed() {
        return element.isDisplayed(locator("dashboardTitle"));
    }
}
