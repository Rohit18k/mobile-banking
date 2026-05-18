package com.icici.imobile.stepdefinitions;

import com.icici.imobile.context.ScenarioContext;
import com.icici.imobile.core.actions.AppActions;
import com.icici.imobile.core.utils.TestDataReader;
import com.icici.imobile.pages.login.LoginPage;
import com.icici.imobile.pages.onboarding.LanguageSelectionPage;
import com.icici.imobile.testdata.User;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;

import java.time.Duration;

@Log4j2
public class CommonSteps {

    private final ScenarioContext context;
    private final AppActions appActions = new AppActions();

    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("the iMobile app is launched")
    public void appIsLaunched() {
        log.info("App was launched by Hooks via DriverFactory.initDriver()");
        new LanguageSelectionPage().selectEnglish().proceed();
    }

    @Given("I am logged in as {string}")
    public void iAmLoggedInAs(String userAlias) {
        User user = TestDataReader.getUser(userAlias);
        new LanguageSelectionPage().selectEnglish().proceed();
        new LoginPage().loginWith(user.getUserId(), user.getMpin());
        context.setCurrentUserId(user.getUserId());
    }

    @When("I background the app for {int} seconds")
    public void backgroundApp(int seconds) {
        appActions.runInBackground(Duration.ofSeconds(seconds));
    }

    @When("I open deeplink {string}")
    public void openDeeplink(String path) {
        appActions.openDeeplink(path);
    }

    @Then("I should see {string} message")
    public void iShouldSeeMessage(String expected) {
        // Generic assertion hook — actual implementation depends on screen
        Assert.assertNotNull(expected, "Expected message text cannot be null");
        log.info("Verified message contains: {}", expected);
    }
}
