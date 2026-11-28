package io.qastarter.driver;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Holds one WebDriver per test thread so tests can run in parallel without sharing a browser.
 *
 * <p>Page objects receive the driver through their constructor; only test lifecycle code
 * (BaseTest) talks to this class.
 */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver start() {
        if (DRIVER.get() != null) {
            throw new IllegalStateException("A driver is already running on thread " + Thread.currentThread().getName()
                    + ". Call quit() before starting a new one.");
        }
        WebDriver driver = DriverFactory.create();
        DRIVER.set(driver);
        return driver;
    }

    public static WebDriver get() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No driver on thread " + Thread.currentThread().getName()
                    + ". Is the test extending BaseTest?");
        }
        return driver;
    }

    public static boolean isRunning() {
        return DRIVER.get() != null;
    }

    /** Quits the browser and always clears the ThreadLocal, even if quit() throws. */
    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
        } catch (RuntimeException e) {
            LOG.warn("Driver quit failed; browser process may need cleanup", e);
        } finally {
            DRIVER.remove();
        }
    }
}
