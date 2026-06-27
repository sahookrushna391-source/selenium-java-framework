package com.orangehrm.framework.utils;

import com.orangehrm.framework.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {}

    public static byte[] captureAsBytes(WebDriver driver) {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            log.error("Failed to capture screenshot as bytes", e);
            return null;
        }
    }

    public static String saveToFile(WebDriver driver, String testName) {
        try {
            String dir = ConfigReader.getInstance().screenshotDir();
            String timestamp = LocalDateTime.now().format(FORMATTER);
            String fileName = sanitize(testName) + "_" + timestamp + ".png";
            Path path = Paths.get(dir, fileName);
            Files.createDirectories(path.getParent());

            byte[] screenshot = captureAsBytes(driver);
            if (screenshot != null) {
                Files.write(path, screenshot);
                log.info("Screenshot saved: {}", path.toAbsolutePath());
                return path.toString();
            }
        } catch (IOException e) {
            log.error("Failed to save screenshot for test: {}", testName, e);
        }
        return null;
    }

    private static String sanitize(String name) {
        return name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }
}
