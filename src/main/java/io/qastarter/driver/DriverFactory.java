package io.qastarter.driver;

import io.qastarter.config.BrowserType;
import io.qastarter.config.Config;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.Map;

/**
 * Builds a fresh WebDriver for the configured browser, locally or on a remote grid.
 *
 * <p>Driver binaries are resolved by Selenium Manager (bundled with Selenium 4), so no
 * WebDriverManager dependency is needed. Set {@code browser.binary} to pin a specific browser build.
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver create() {
        BrowserType browser = Config.browser();
        MutableCapabilities options = optionsFor(browser);

        WebDriver driver = Config.gridUrl()
                .map(url -> remote(url, options))
                .orElseGet(() -> local(browser, options));

        // Implicit wait stays at zero on purpose: mixing implicit and explicit waits causes
        // unpredictable timeouts. All synchronisation goes through explicit waits in BasePage.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Config.pageLoadTimeout());
        LOG.info("Started {} (headless={}, grid={})", browser, Config.headless(), Config.gridUrl().orElse("none"));
        return driver;
    }

    private static MutableCapabilities optionsFor(BrowserType browser) {
        boolean headless = Config.headless();
        String size = Config.get("window.size");
        return switch (browser) {
            case CHROME -> {
                ChromeOptions o = new ChromeOptions();
                if (headless) {
                    o.addArguments("--headless=new");
                }
                o.addArguments("--window-size=" + size, "--disable-dev-shm-usage", "--no-sandbox",
                        "--disable-search-engine-choice-screen");
                // Stops Chrome's password-leak / save-password popups from blocking clicks.
                o.setExperimentalOption("prefs", Map.of(
                        "credentials_enable_service", false,
                        "profile.password_manager_enabled", false,
                        "profile.password_manager_leak_detection", false));
                o.addArguments("--incognito");
                Config.find("browser.binary").ifPresent(o::setBinary);
                yield o;
            }
            case FIREFOX -> {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) {
                    o.addArguments("-headless");
                }
                String[] wh = size.split(",");
                o.addArguments("--width=" + wh[0].trim(), "--height=" + wh[1].trim());
                Config.find("browser.binary").ifPresent(o::setBinary);
                yield o;
            }
            case EDGE -> {
                EdgeOptions o = new EdgeOptions();
                if (headless) {
                    o.addArguments("--headless=new");
                }
                o.addArguments("--window-size=" + size, "--disable-dev-shm-usage");
                Config.find("browser.binary").ifPresent(o::setBinary);
                yield o;
            }
        };
    }

    private static WebDriver local(BrowserType browser, MutableCapabilities options) {
        return switch (browser) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
        };
    }

    private static WebDriver remote(String gridUrl, MutableCapabilities options) {
        try {
            return new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException("Invalid grid.url: " + gridUrl, e);
        }
    }
}
