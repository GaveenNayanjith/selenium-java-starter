package io.qastarter.reporting;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Captures failure evidence (screenshot, URL, page source) and attaches it to the Allure report.
 * Screenshots are also written to {@code target/screenshots} so CI can archive them even
 * without Allure.
 */
public final class Evidence {

    private static final Logger LOG = LoggerFactory.getLogger(Evidence.class);
    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");

    private Evidence() {
    }

    public static void captureFailure(WebDriver driver, String testName) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), "png");
            Files.createDirectories(SCREENSHOT_DIR);
            Path file = SCREENSHOT_DIR.resolve(safe(testName) + ".png");
            Files.write(file, png);
            LOG.info("Failure screenshot saved to {}", file.toAbsolutePath());

            Allure.addAttachment("URL at failure", "text/plain", driver.getCurrentUrl());
            Allure.addAttachment("Page source", "text/html",
                    new ByteArrayInputStream(driver.getPageSource().getBytes(StandardCharsets.UTF_8)), "html");
        } catch (IOException | RuntimeException e) {
            // Evidence capture must never hide the original test failure.
            LOG.warn("Could not capture failure evidence for {}", testName, e);
        }
    }

    private static String safe(String name) {
        return name.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
