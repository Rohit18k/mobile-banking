package com.icici.imobile.hooks;

import com.icici.imobile.context.ScenarioContext;
import com.icici.imobile.core.config.ConfigManager;
import com.icici.imobile.core.driver.DriverFactory;
import com.icici.imobile.core.driver.DriverManager;
import com.icici.imobile.core.utils.ScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import lombok.extern.log4j.Log4j2;

import java.io.ByteArrayInputStream;

/**
 * Cucumber hooks: start the driver before each scenario,
 * capture artefacts on failure, quit the driver after.
 */
@Log4j2
public class Hooks {

    private final ScenarioContext scenarioContext;

    public Hooks(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
    }

    @Before(order = 0)
    public void startScenario(Scenario scenario) {
        ConfigManager config = ConfigManager.getInstance();
        log.info("==================================================================");
        log.info("STARTING SCENARIO : {}", scenario.getName());
        log.info("PLATFORM          : {}", config.getPlatform());
        log.info("ENVIRONMENT       : {}", config.getEnvironment());
        log.info("EXECUTION MODE    : {}", config.getExecutionMode());
        log.info("==================================================================");

        scenarioContext.setScenarioName(scenario.getName());
        scenarioContext.setStartTime(System.currentTimeMillis());
    }

    @Before(order = 1)
    public void initDriver() {
        DriverFactory.initDriver();
    }

    @After(order = 1)
    public void captureArtifactsOnFailure(Scenario scenario) {
        if (!scenario.isFailed() || !DriverManager.hasDriver()) return;

        try {
            byte[] screenshot = ScreenshotUtil.captureAsBytes();
            scenario.attach(screenshot, "image/png", "Failure-Screenshot");
            Allure.addAttachment("Failure Screenshot", "image/png",
                    new ByteArrayInputStream(screenshot), ".png");

            String pageSource = DriverManager.getDriver().getPageSource();
            Allure.addAttachment("Page Source", "text/xml", pageSource, ".xml");
        } catch (Exception e) {
            log.warn("Failed to capture failure artifacts: {}", e.getMessage());
        }
    }

    @After(order = 0)
    public void endScenario(Scenario scenario) {
        long duration = System.currentTimeMillis() - scenarioContext.getStartTime();
        log.info("------------------------------------------------------------------");
        log.info("SCENARIO          : {}", scenario.getName());
        log.info("STATUS            : {}", scenario.getStatus());
        log.info("DURATION          : {} ms", duration);
        log.info("==================================================================");
        DriverFactory.quitDriver();
    }
}
