package com.icici.imobile.core.utils;

import com.icici.imobile.core.driver.DriverManager;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Captures screenshots into <code>test-output/screenshots/</code> with timestamped filenames.
 */
@Log4j2
public final class ScreenshotUtil {

    private static final String DIR = "test-output/screenshots/";
    private static final SimpleDateFormat FMT = new SimpleDateFormat("yyyyMMdd-HHmmss-SSS");

    private ScreenshotUtil() { }

    /** @return absolute path to the saved screenshot, or null on failure. */
    public static String capture(String name) {
        try {
            new File(DIR).mkdirs();
            File src = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.FILE);
            String safe = name.replaceAll("[^A-Za-z0-9_-]", "_");
            String filename = DIR + safe + "_" + FMT.format(new Date()) + ".png";
            File dest = new File(filename);
            FileUtils.copyFile(src, dest);
            log.info("Screenshot saved: {}", filename);
            return dest.getAbsolutePath();
        } catch (IOException e) {
            log.error("Screenshot capture failed: {}", e.getMessage());
            return null;
        }
    }

    public static byte[] captureAsBytes() {
        try {
            return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Screenshot bytes capture failed: {}", e.getMessage());
            return new byte[0];
        }
    }
}
