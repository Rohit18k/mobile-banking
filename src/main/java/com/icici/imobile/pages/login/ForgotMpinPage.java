package com.icici.imobile.pages.login;

import com.icici.imobile.pages.BasePage;

/**
 * Stub page representing the Forgot MPIN flow.
 * Real implementation would extend with debit-card / OTP recovery steps.
 */
public class ForgotMpinPage extends BasePage {

    public ForgotMpinPage() {
        super("loginScreen");
    }

    @Override
    public boolean isDisplayed() {
        return true;
    }
}
