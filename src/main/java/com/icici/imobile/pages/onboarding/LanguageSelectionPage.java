package com.icici.imobile.pages.onboarding;

import com.icici.imobile.pages.BasePage;
import com.icici.imobile.pages.login.LoginPage;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class LanguageSelectionPage extends BasePage {

    public LanguageSelectionPage() {
        super("onboardingScreen");
    }

    public LanguageSelectionPage selectEnglish() {
        log.info("Selecting language: English");
        element.clickIfPresent(locator("languageEnglish"), 5);
        return this;
    }

    public LanguageSelectionPage selectHindi() {
        log.info("Selecting language: Hindi");
        element.clickIfPresent(locator("languageHindi"), 5);
        return this;
    }

    public LoginPage proceed() {
        element.clickIfPresent(locator("proceedButton"), 5);
        return new LoginPage();
    }

    @Override
    public boolean isDisplayed() {
        return element.isDisplayed(locator("languageEnglish"))
            || element.isDisplayed(locator("languageHindi"));
    }
}
