package com.icici.imobile.core.actions;

import com.icici.imobile.core.config.ConfigManager;
import com.icici.imobile.core.driver.DriverManager;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Wait helpers wrapping Selenium's WebDriverWait / FluentWait
 * with sensible defaults from {@link ConfigManager}.
 */
@Log4j2
public class WaitActions {

    private final ConfigManager config = ConfigManager.getInstance();

    private WebDriverWait wait(int timeoutSeconds) {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(timeoutSeconds));
    }

    public WebElement waitForVisible(By locator) {
        return waitForVisible(locator, config.getInt("explicit.wait", 30));
    }

    public WebElement waitForVisible(By locator, int seconds) {
        log.debug("Waiting [{}s] for visible: {}", seconds, locator);
        return wait(seconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickable(By locator) {
        return waitForClickable(locator, config.getInt("explicit.wait", 30));
    }

    public WebElement waitForClickable(By locator, int seconds) {
        return wait(seconds).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public boolean waitForInvisible(By locator, int seconds) {
        try {
            return wait(seconds).until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isPresent(By locator, int seconds) {
        try {
            wait(seconds).until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Fluent wait that ignores transient exceptions while polling. */
    public WebElement fluentWait(By locator, int seconds) {
        long polling = config.getLong("fluent.wait.polling", 500);
        return new FluentWait<>(DriverManager.getDriver())
                .withTimeout(Duration.ofSeconds(seconds))
                .pollingEvery(Duration.ofMillis(polling))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(d -> d.findElement(locator));
    }
}
