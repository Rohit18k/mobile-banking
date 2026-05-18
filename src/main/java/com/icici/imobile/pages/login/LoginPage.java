package com.icici.imobile.pages.login;

import com.icici.imobile.pages.BasePage;
import com.icici.imobile.pages.dashboard.DashboardPage;
import lombok.extern.log4j.Log4j2;

/**
 * iMobile login screen (User ID + MPIN, or biometric).
 */
@Log4j2
public class LoginPage extends BasePage {

    public LoginPage() {
        super("loginScreen");
    }

    public LoginPage enterUserId(String userId) {
        log.info("Entering User ID: {}", userId);
        element.type(locator("userIdField"), userId);
        return this;
    }

    public LoginPage enterMpin(String mpin) {
        log.info("Entering MPIN");
        element.type(locator("mpinField"), mpin);
        return this;
    }

    public DashboardPage clickLogin() {
        log.info("Clicking Login");
        element.click(locator("loginButton"));
        return new DashboardPage();
    }

    public LoginPage clickLoginExpectingFailure() {
        log.info("Clicking Login (expecting failure)");
        element.click(locator("loginButton"));
        return this;
    }

    public DashboardPage loginWith(String userId, String mpin) {
        return enterUserId(userId).enterMpin(mpin).clickLogin();
    }

    public DashboardPage loginWithBiometric() {
        log.info("Performing biometric login");
        element.click(locator("biometricLoginButton"));
        // Biometric simulation handled by AppActions / Appium fingerprint command in tests
        return new DashboardPage();
    }

    public ForgotMpinPage clickForgotMpin() {
        element.click(locator("forgotMpinLink"));
        return new ForgotMpinPage();
    }

    public String getErrorMessage() {
        return element.getText(locator("errorMessage"));
    }

    public boolean isErrorDisplayed() {
        return element.isDisplayed(locator("errorMessage"));
    }

    @Override
    public boolean isDisplayed() {
        return element.isDisplayed(locator("userIdField"))
            && element.isDisplayed(locator("mpinField"));
    }
}
