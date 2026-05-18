package com.icici.imobile.pages;

import com.icici.imobile.core.actions.AppActions;
import com.icici.imobile.core.actions.ElementActions;
import com.icici.imobile.core.actions.GestureActions;
import com.icici.imobile.core.actions.WaitActions;
import com.icici.imobile.core.config.ConfigManager;
import com.icici.imobile.core.driver.DriverManager;
import com.icici.imobile.core.locators.LocatorRepository;
import io.appium.java_client.AppiumDriver;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Foundation for every page object.
 *
 * <p>Subclasses get:
 * <ul>
 *   <li>{@link #driver} - the active Appium driver</li>
 *   <li>{@link #element}, {@link #wait}, {@link #gesture}, {@link #app} action helpers</li>
 *   <li>{@link #locator(String)} to load locators from the page's JSON file</li>
 * </ul>
 *
 * <p>Each subclass declares its locator file via the constructor.
 */
@Log4j2
public abstract class BasePage {

    protected final AppiumDriver driver;
    protected final ConfigManager config;
    protected final ElementActions element;
    protected final WaitActions wait;
    protected final GestureActions gesture;
    protected final AppActions app;

    private final String pageName;

    protected BasePage(String pageName) {
        this.pageName = pageName;
        this.driver = DriverManager.getDriver();
        this.config = ConfigManager.getInstance();
        this.element = new ElementActions();
        this.wait = new WaitActions();
        this.gesture = new GestureActions();
        this.app = new AppActions();
        log.debug("Initialised page object: {}", getClass().getSimpleName());
    }

    /** Resolves a locator from <code>locators/&lt;pageName&gt;.json</code>. */
    protected By locator(String elementName) {
        return LocatorRepository.get(pageName, elementName);
    }

    /** Convenience: wait then return element. */
    protected WebElement find(String elementName) {
        return wait.waitForVisible(locator(elementName));
    }

    /** Subclasses must indicate "am I currently on this page?". */
    public abstract boolean isDisplayed();
}
