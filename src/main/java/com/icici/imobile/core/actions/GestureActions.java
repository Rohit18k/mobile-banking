package com.icici.imobile.core.actions;

import com.icici.imobile.core.driver.DriverManager;
import io.appium.java_client.AppiumDriver;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.PointerInput;
import org.openqa.selenium.Sequence;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * Mobile-specific gestures using W3C Actions API
 * (works for both UiAutomator2 and XCUITest).
 */
@Log4j2
public class GestureActions {

    private static final Duration DEFAULT_DURATION = Duration.ofMillis(700);

    public enum Direction { UP, DOWN, LEFT, RIGHT }

    /* --------------------------- Tap ------------------------------------ */
    public void tap(WebElement element) {
        org.openqa.selenium.Point center = elementCenter(element);
        tap(center.getX(), center.getY());
    }

    public void tap(int x, int y) {
        AppiumDriver driver = DriverManager.getDriver();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, Duration.ofMillis(100)))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(tap));
        log.debug("Tap at ({}, {})", x, y);
    }

    public void longPress(WebElement element, Duration duration) {
        AppiumDriver driver = DriverManager.getDriver();
        org.openqa.selenium.Point c = elementCenter(element);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence press = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), c.getX(), c.getY()))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(new Pause(finger, duration))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(press));
    }

    public void doubleTap(WebElement element) {
        tap(element);
        try { Thread.sleep(120); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        tap(element);
    }

    /* --------------------------- Swipe / Scroll ------------------------- */
    public void swipe(Direction direction) {
        Dimension size = DriverManager.getDriver().manage().window().getSize();
        int startX, startY, endX, endY;
        switch (direction) {
            case UP -> {
                startX = size.width / 2; startY = (int) (size.height * 0.8);
                endX   = size.width / 2; endY   = (int) (size.height * 0.2);
            }
            case DOWN -> {
                startX = size.width / 2; startY = (int) (size.height * 0.2);
                endX   = size.width / 2; endY   = (int) (size.height * 0.8);
            }
            case LEFT -> {
                startX = (int) (size.width * 0.8); startY = size.height / 2;
                endX   = (int) (size.width * 0.2); endY   = size.height / 2;
            }
            case RIGHT -> {
                startX = (int) (size.width * 0.2); startY = size.height / 2;
                endX   = (int) (size.width * 0.8); endY   = size.height / 2;
            }
            default -> throw new IllegalArgumentException("Unknown direction: " + direction);
        }
        swipe(startX, startY, endX, endY, DEFAULT_DURATION);
    }

    public void swipe(int sx, int sy, int ex, int ey, Duration duration) {
        AppiumDriver driver = DriverManager.getDriver();
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), sx, sy))
                .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
                .addAction(finger.createPointerMove(duration, PointerInput.Origin.viewport(), ex, ey))
                .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
        log.debug("Swipe ({},{}) → ({},{}) in {}ms", sx, sy, ex, ey, duration.toMillis());
    }

    public void scrollUp()    { swipe(Direction.UP); }
    public void scrollDown()  { swipe(Direction.DOWN); }

    /* --------------------------- helpers -------------------------------- */
    private org.openqa.selenium.Point elementCenter(WebElement element) {
        org.openqa.selenium.Rectangle r = element.getRect();
        return new org.openqa.selenium.Point(r.getX() + r.getWidth() / 2, r.getY() + r.getHeight() / 2);
    }
}
