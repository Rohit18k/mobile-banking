package com.icici.imobile.core.actions;

import com.icici.imobile.core.driver.DriverManager;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Common element interactions, all logging-friendly and resilient.
 */
@Log4j2
public class ElementActions {

    private final WaitActions waiter = new WaitActions();

    /* ----------------------------- Click ------------------------------- */
    public void click(By locator) {
        log.info("Click: {}", locator);
        waiter.waitForClickable(locator).click();
    }

    public void clickIfPresent(By locator, int timeoutSeconds) {
        if (waiter.isPresent(locator, timeoutSeconds)) {
            click(locator);
        }
    }

    /* ----------------------------- Input ------------------------------- */
    public void type(By locator, String text) {
        log.info("Type '{}' into {}", maskIfSensitive(locator, text), locator);
        WebElement el = waiter.waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    public void typeWithoutClear(By locator, String text) {
        WebElement el = waiter.waitForVisible(locator);
        el.sendKeys(text);
    }

    /* ----------------------------- Read -------------------------------- */
    public String getText(By locator) {
        return waiter.waitForVisible(locator).getText();
    }

    public String getAttribute(By locator, String attribute) {
        return waiter.waitForVisible(locator).getAttribute(attribute);
    }

    public boolean isDisplayed(By locator) {
        try {
            return waiter.waitForVisible(locator, 5).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isEnabled(By locator) {
        return waiter.waitForVisible(locator).isEnabled();
    }

    public int count(By locator) {
        return DriverManager.getDriver().findElements(locator).size();
    }

    public List<WebElement> findAll(By locator) {
        return DriverManager.getDriver().findElements(locator);
    }

    /* --------------------------- security ------------------------------ */
    /** Masks values for fields that look sensitive (mpin, password, otp, cvv etc.). */
    private String maskIfSensitive(By locator, String value) {
        String l = locator.toString().toLowerCase();
        if (l.contains("password") || l.contains("mpin") || l.contains("pin")
                || l.contains("otp") || l.contains("cvv") || l.contains("secret")) {
            return "***" + (value == null ? "" : "(" + value.length() + ")");
        }
        return value;
    }
}
