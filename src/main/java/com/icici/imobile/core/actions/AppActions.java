package com.icici.imobile.core.actions;

import com.icici.imobile.core.config.ConfigManager;
import com.icici.imobile.core.driver.DriverManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.ios.IOSDriver;
import lombok.extern.log4j.Log4j2;

import java.time.Duration;
import java.util.Map;

/**
 * App-lifecycle level actions: backgrounding, deeplinks, hide keyboard,
 * Android key events, etc.
 */
@Log4j2
public class AppActions {

    private final ConfigManager config = ConfigManager.getInstance();

    /* --------------------------- Background / foreground --------------- */
    public void runInBackground(Duration duration) {
        log.info("Backgrounding app for {}s", duration.toSeconds());
        DriverManager.getDriver().executeScript("mobile: backgroundApp",
                Map.of("seconds", duration.toSeconds()));
    }

    public void terminateApp() {
        AppiumDriver driver = DriverManager.getDriver();
        if (config.isAndroid()) {
            ((AndroidDriver) driver).terminateApp(config.get("appPackage"));
        } else {
            ((IOSDriver) driver).terminateApp(config.get("bundleId"));
        }
    }

    public void activateApp() {
        AppiumDriver driver = DriverManager.getDriver();
        if (config.isAndroid()) {
            ((AndroidDriver) driver).activateApp(config.get("appPackage"));
        } else {
            ((IOSDriver) driver).activateApp(config.get("bundleId"));
        }
    }

    /* --------------------------- Keyboard / Keys ---------------------- */
    public void hideKeyboard() {
        try {
            DriverManager.getDriver().executeScript("mobile: hideKeyboard");
        } catch (Exception e) {
            log.debug("Keyboard hide skipped: {}", e.getMessage());
        }
    }

    public void pressBack() {
        if (config.isAndroid()) {
            ((AndroidDriver) DriverManager.getDriver()).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            DriverManager.getDriver().navigate().back();
        }
    }

    public void pressHome() {
        if (config.isAndroid()) {
            ((AndroidDriver) DriverManager.getDriver()).pressKey(new KeyEvent(AndroidKey.HOME));
        } else {
            DriverManager.getDriver().executeScript("mobile: pressButton",
                    Map.of("name", "home"));
        }
    }

    /* --------------------------- Deeplinks ----------------------------- */
    public void openDeeplink(String path) {
        String fullUrl = config.get("deeplink.scheme") + config.get("deeplink.host") + path;
        log.info("Opening deeplink: {}", fullUrl);
        if (config.isAndroid()) {
            DriverManager.getDriver().executeScript("mobile: deepLink",
                    Map.of("url", fullUrl, "package", config.get("appPackage")));
        } else {
            DriverManager.getDriver().executeScript("mobile: deepLink",
                    Map.of("url", fullUrl, "bundleId", config.get("bundleId")));
        }
    }
}
