package com.icici.imobile.core.driver;

import com.icici.imobile.core.config.ConfigManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.MutableCapabilities;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

/**
 * Factory that creates and tears down platform-specific Appium drivers
 * based on the active configuration.
 */
@Log4j2
public final class DriverFactory {

    private DriverFactory() { }

    /** Initialises the driver for the current thread. */
    public static AppiumDriver initDriver() {
        if (DriverManager.hasDriver()) {
            log.warn("Driver already exists on thread {} - reusing",
                    Thread.currentThread().getName());
            return DriverManager.getDriver();
        }

        ConfigManager config = ConfigManager.getInstance();
        URL serverUrl = buildServerUrl(config);
        MutableCapabilities caps = new CapabilityBuilder().build();

        AppiumDriver driver;
        try {
            if (config.isAndroid()) {
                log.info("Creating AndroidDriver → {}", serverUrl);
                driver = new AndroidDriver(serverUrl, caps);
            } else {
                log.info("Creating IOSDriver → {}", serverUrl);
                driver = new IOSDriver(serverUrl, caps);
            }

            int implicitWait = config.getInt("implicit.wait", 10);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));

            DriverManager.setDriver(driver);
            log.info("Driver initialised for {} / {} (sessionId={})",
                    config.getPlatform(), config.getEnvironment(),
                    driver.getSessionId());
            return driver;
        } catch (Exception e) {
            log.error("Failed to initialise driver: {}", e.getMessage(), e);
            throw new RuntimeException("Driver initialisation failed", e);
        }
    }

    /** Quits the driver for the current thread (safe to call multiple times). */
    public static void quitDriver() {
        if (!DriverManager.hasDriver()) {
            log.debug("No driver to quit on thread {}", Thread.currentThread().getName());
            return;
        }
        try {
            AppiumDriver driver = DriverManager.getDriver();
            log.info("Quitting driver (sessionId={})", driver.getSessionId());
            driver.quit();
        } catch (Exception e) {
            log.warn("Error while quitting driver: {}", e.getMessage());
        } finally {
            DriverManager.unload();
        }
    }

    private static URL buildServerUrl(ConfigManager config) {
        String url = switch (config.getExecutionMode()) {
            case BROWSERSTACK ->
                    "https://" + config.get("cloud.username", "")
                            + ":" + config.get("cloud.accessKey", "")
                            + "@hub-cloud.browserstack.com/wd/hub";
            case SAUCELABS ->
                    "https://" + config.get("cloud.username", "")
                            + ":" + config.get("cloud.accessKey", "")
                            + "@ondemand.saucelabs.com:443/wd/hub";
            default ->
                    config.get("appium.server.url", "http://127.0.0.1:4723");
        };
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium server URL: " + url, e);
        }
    }
}
