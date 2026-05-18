package com.icici.imobile.core.driver;

import com.icici.imobile.core.config.ConfigManager;
import com.icici.imobile.core.enums.Platform;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.options.XCUITestOptions;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.MutableCapabilities;

import java.io.File;
import java.time.Duration;

/**
 * Builds platform-specific Appium capabilities (UiAutomator2 / XCUITest)
 * by reading values from {@link ConfigManager}. Cleanly separates
 * "what we want to test" from "how we connect a driver".
 */
@Log4j2
public final class CapabilityBuilder {

    private final ConfigManager config = ConfigManager.getInstance();

    public MutableCapabilities build() {
        Platform platform = config.getPlatform();
        log.info("Building capabilities for platform: {}", platform);

        if (platform.isAndroid()) {
            return buildAndroid();
        }
        return buildIOS();
    }

    /* -------------------- Android ---------------------------------------- */
    private UiAutomator2Options buildAndroid() {
        UiAutomator2Options opts = new UiAutomator2Options()
                .setPlatformName(config.get("platformName", "Android"))
                .setAutomationName(config.get("automationName", "UiAutomator2"))
                .setDeviceName(config.get("deviceName"))
                .setPlatformVersion(config.get("platformVersion"))
                .setNewCommandTimeout(Duration.ofSeconds(config.getInt("newCommandTimeout", 300)))
                .setNoReset(config.getBoolean("noReset", false))
                .setFullReset(config.getBoolean("fullReset", false))
                .setAutoGrantPermissions(config.getBoolean("autoGrantPermissions", true))
                .setLanguage(config.get("language", "en"))
                .setLocale(config.get("locale", "IN"));

        // UDID is optional (skip if running on cloud)
        String udid = config.get("udid", "");
        if (!udid.isBlank()) {
            opts.setUdid(udid);
        }

        // App vs already-installed app
        if (config.isCloudExecution() && !config.get("cloud.app", "").isBlank()) {
            opts.setApp(config.get("cloud.app"));
        } else {
            applyAppOrPackage(opts);
        }

        opts.setCapability("disableWindowAnimation",
                config.getBoolean("disableWindowAnimation", true));
        opts.setCapability("ignoreHiddenApiPolicyError",
                config.getBoolean("ignoreHiddenApiPolicyError", true));

        applyCloudCapabilities(opts);

        log.debug("Android capabilities → {}", opts.asMap());
        return opts;
    }

    private void applyAppOrPackage(UiAutomator2Options opts) {
        String appPath = config.get("appPath", "");
        File apk = new File(appPath);
        if (!appPath.isBlank() && apk.exists()) {
            opts.setApp(apk.getAbsolutePath());
            log.info("Using APK: {}", apk.getAbsolutePath());
        } else {
            opts.setAppPackage(config.get("appPackage"));
            opts.setAppActivity(config.get("appActivity"));
            log.info("Using already-installed app: {} / {}",
                    config.get("appPackage"), config.get("appActivity"));
        }
    }

    /* -------------------- iOS ------------------------------------------- */
    private XCUITestOptions buildIOS() {
        XCUITestOptions opts = new XCUITestOptions()
                .setPlatformName(config.get("platformName", "iOS"))
                .setAutomationName(config.get("automationName", "XCUITest"))
                .setDeviceName(config.get("deviceName"))
                .setPlatformVersion(config.get("platformVersion"))
                .setNewCommandTimeout(Duration.ofSeconds(config.getInt("newCommandTimeout", 300)))
                .setNoReset(config.getBoolean("noReset", false))
                .setFullReset(config.getBoolean("fullReset", false))
                .setLanguage(config.get("language", "en"))
                .setLocale(config.get("locale", "en_IN"));

        String udid = config.get("udid", "");
        if (!udid.isBlank()) {
            opts.setUdid(udid);
        }

        if (config.isCloudExecution() && !config.get("cloud.app", "").isBlank()) {
            opts.setApp(config.get("cloud.app"));
        } else {
            String appPath = config.get("appPath", "");
            File appFile = new File(appPath);
            if (!appPath.isBlank() && appFile.exists()) {
                opts.setApp(appFile.getAbsolutePath());
                log.info("Using iOS app: {}", appFile.getAbsolutePath());
            } else {
                opts.setBundleId(config.get("bundleId"));
                log.info("Using already-installed bundleId: {}", config.get("bundleId"));
            }
        }

        opts.setCapability("wdaLaunchTimeout",       config.getLong("wdaLaunchTimeout", 120_000));
        opts.setCapability("wdaConnectionTimeout",   config.getLong("wdaConnectionTimeout", 120_000));
        opts.setCapability("usePrebuiltWDA",         config.getBoolean("usePrebuiltWDA", true));
        opts.setCapability("shouldTerminateApp",     config.getBoolean("shouldTerminateApp", true));

        applyCloudCapabilities(opts);

        log.debug("iOS capabilities → {}", opts.asMap());
        return opts;
    }

    /* -------------------- Cloud (BrowserStack / SauceLabs etc.) --------- */
    private void applyCloudCapabilities(MutableCapabilities opts) {
        if (!config.isCloudExecution()) return;

        String project = config.get("cloud.project", "ICICI-iMobile");
        String build   = config.get("cloud.build",   "Local-Build");

        switch (config.getExecutionMode()) {
            case BROWSERSTACK -> {
                MutableCapabilities bs = new MutableCapabilities();
                bs.setCapability("userName",        config.get("cloud.username", ""));
                bs.setCapability("accessKey",       config.get("cloud.accessKey", ""));
                bs.setCapability("projectName",     project);
                bs.setCapability("buildName",       build);
                bs.setCapability("sessionName",     "iMobile-" + System.currentTimeMillis());
                bs.setCapability("debug",           true);
                bs.setCapability("networkLogs",     true);
                opts.setCapability("bstack:options", bs);
            }
            case SAUCELABS -> {
                MutableCapabilities sauce = new MutableCapabilities();
                sauce.setCapability("username",   config.get("cloud.username", ""));
                sauce.setCapability("accessKey",  config.get("cloud.accessKey", ""));
                sauce.setCapability("name",       "iMobile-" + System.currentTimeMillis());
                sauce.setCapability("build",      build);
                opts.setCapability("sauce:options", sauce);
            }
            default -> log.debug("No cloud-specific capabilities for: {}", config.getExecutionMode());
        }
    }
}
