package com.icici.imobile.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestNG runner for the SMOKE suite.
 *
 * <p>Run via Maven:
 * <pre>mvn clean test -Pandroid,smoke</pre>
 *
 * <p>Override at runtime:
 * <pre>mvn clean test -Dplatform=ios -Denv=uat -Dcucumber.filter.tags=&quot;@smoke&quot;</pre>
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue     = {
                "com.icici.imobile.hooks",
                "com.icici.imobile.stepdefinitions"
        },
        tags     = "@smoke",
        plugin   = {
                "pretty",
                "html:test-output/cucumber-html-reports/smoke",
                "json:test-output/cucumber-json/smoke.json",
                "junit:test-output/cucumber-junit/smoke.xml",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true,
        publish    = false
)
public class SmokeTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
