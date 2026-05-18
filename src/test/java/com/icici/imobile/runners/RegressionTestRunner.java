package com.icici.imobile.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/** TestNG runner for the FULL REGRESSION suite. */
@CucumberOptions(
        features = "src/test/resources/features",
        glue     = {
                "com.icici.imobile.hooks",
                "com.icici.imobile.stepdefinitions"
        },
        tags     = "@regression and not @wip",
        plugin   = {
                "pretty",
                "html:test-output/cucumber-html-reports/regression",
                "json:test-output/cucumber-json/regression.json",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true,
        publish    = false
)
public class RegressionTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
