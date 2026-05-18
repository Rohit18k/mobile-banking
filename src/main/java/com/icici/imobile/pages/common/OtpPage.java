package com.icici.imobile.pages.common;

import com.icici.imobile.pages.BasePage;
import lombok.extern.log4j.Log4j2;

/**
 * Reusable OTP screen for any flow that triggers an OTP challenge.
 */
@Log4j2
public class OtpPage extends BasePage {

    public OtpPage() {
        super("otpScreen");
    }

    /**
     * Enters OTP. Tries digit-by-digit entry first (modern UI),
     * falls back to a single field if not present.
     */
    public OtpPage enterOtp(String otp) {
        log.info("Entering OTP (length={})", otp == null ? 0 : otp.length());
        if (element.isDisplayed(locator("otpField1")) && otp != null && otp.length() == 6) {
            for (int i = 0; i < 6; i++) {
                element.type(locator("otpField" + (i + 1)), String.valueOf(otp.charAt(i)));
            }
        } else {
            element.type(locator("otpField"), otp);
        }
        return this;
    }

    public OtpPage clickSubmit() {
        element.click(locator("submitButton"));
        return this;
    }

    public OtpPage clickResendOtp() {
        element.click(locator("resendOtpLink"));
        return this;
    }

    public String getErrorMessage() {
        return element.getText(locator("errorMessage"));
    }

    @Override
    public boolean isDisplayed() {
        return element.isDisplayed(locator("otpField"))
            || element.isDisplayed(locator("otpField1"));
    }
}
