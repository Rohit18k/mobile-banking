package com.icici.imobile.core.driver;

import io.appium.java_client.AppiumDriver;
import lombok.extern.log4j.Log4j2;

/**
 * Thread-safe holder for the Appium driver instance.
 * Each thread (parallel test) gets its own driver via ThreadLocal.
 */
@Log4j2
public final class DriverManager {

    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() { }

    public static AppiumDriver getDriver() {
        AppiumDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "Driver is not initialised on thread " + Thread.currentThread().getName()
                  + ". Call DriverFactory.initDriver() first.");
        }
        return driver;
    }

    public static void setDriver(AppiumDriver driver) {
        DRIVER.set(driver);
        log.debug("Driver set on thread [{}]", Thread.currentThread().getName());
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void unload() {
        DRIVER.remove();
        log.debug("Driver removed from thread [{}]", Thread.currentThread().getName());
    }
}
