package com.icici.imobile.pages.onboarding;

import com.icici.imobile.pages.BasePage;
import lombok.extern.log4j.Log4j2;

/**
 * Splash screen — the first screen shown on app launch.
 */
@Log4j2
public class SplashPage extends BasePage {

    public SplashPage() {
        super("onboardingScreen");
    }

    public SplashPage waitForSplash() {
        wait.waitForVisible(locator("splashLogo"), 30);
        log.info("Splash screen displayed");
        return this;
    }

    public LanguageSelectionPage waitForSplashToDisappear() {
        wait.waitForInvisible(locator("splashLogo"), 30);
        return new LanguageSelectionPage();
    }

    @Override
    public boolean isDisplayed() {
        return element.isDisplayed(locator("splashLogo"));
    }
}
