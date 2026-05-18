package com.icici.imobile.stepdefinitions;

import com.icici.imobile.context.ScenarioContext;
import com.icici.imobile.core.utils.TestDataReader;
import com.icici.imobile.pages.dashboard.DashboardPage;
import com.icici.imobile.pages.login.LoginPage;
import com.icici.imobile.pages.onboarding.LanguageSelectionPage;
import com.icici.imobile.testdata.User;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;

@Log4j2
public class LoginSteps {

    private final ScenarioContext context;

    private LoginPage loginPage;
    private DashboardPage dashboardPage;

    public LoginSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("I am on the iMobile login screen")
    public void onLoginScreen() {
        loginPage = new LanguageSelectionPage().selectEnglish().proceed();
        Assert.assertTrue(loginPage.isDisplayed(), "Login screen not displayed");
    }

    @When("I log in as {string}")
    public void logInAs(String userAlias) {
        User u = TestDataReader.getUser(userAlias);
        log.info("Logging in as alias='{}', userId='{}'", userAlias, u.getUserId());
        dashboardPage = loginPage.loginWith(u.getUserId(), u.getMpin());
        context.setCurrentUserId(u.getUserId());
    }

    @When("I attempt login with user {string} and mpin {string}")
    public void attemptLogin(String userId, String mpin) {
        loginPage.enterUserId(userId).enterMpin(mpin).clickLoginExpectingFailure();
    }

    @Then("I should land on the dashboard screen")
    public void onDashboard() {
        Assert.assertTrue(dashboardPage.isLoaded(), "Dashboard did not load");
    }

    @Then("the dashboard should welcome user {string}")
    public void welcomeMessageContains(String partial) {
        String welcome = dashboardPage.getWelcomeMessage();
        log.info("Welcome message on screen: '{}'", welcome);
        Assert.assertTrue(welcome.toLowerCase().contains(partial.toLowerCase()),
                "Welcome message did not contain '" + partial + "', actual: " + welcome);
    }

    @Then("I should see a login error containing {string}")
    public void loginErrorContains(String partial) {
        Assert.assertTrue(loginPage.isErrorDisplayed(), "No error displayed on login screen");
        String actual = loginPage.getErrorMessage();
        Assert.assertTrue(actual.toLowerCase().contains(partial.toLowerCase()),
                "Expected error to contain '" + partial + "', got: " + actual);
    }

    @And("I logout from the dashboard")
    public void logout() {
        dashboardPage.logout();
    }
}
