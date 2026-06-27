package com.orangehrm.framework.base;

import com.orangehrm.framework.config.ConfigManager;
import com.orangehrm.framework.config.ConfigReader;
import com.orangehrm.framework.listeners.ExtentReportManager;
import com.orangehrm.framework.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.ByteArrayInputStream;

// Listener is registered via testng XML only — do NOT add @Listeners here to avoid double-firing
public abstract class BaseTest {

    protected WebDriver driver;
    private static final Logger log = LogManager.getLogger(BaseTest.class);
    protected static final ConfigReader config = ConfigManager.getInstance();

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        ExtentReportManager.initReport();
        log.info("========== Test Suite Started ==========");
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional String browser) {
        String targetBrowser = (browser != null) ? browser : config.browser();
        DriverManager.initDriver(targetBrowser);
        driver = DriverManager.getDriver();
        log.info("Test setup complete — browser: {}", targetBrowser);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && config.screenshotOnFailure()) {
            byte[] screenshot = ScreenshotUtils.captureAsBytes(driver);
            if (screenshot != null) {
                Allure.addAttachment("Failure Screenshot", new ByteArrayInputStream(screenshot));
                ScreenshotUtils.saveToFile(driver, result.getName());
            }
        }
        DriverManager.quitDriver();
        log.info("Test teardown complete — result: {}", getStatus(result));
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTearDown() {
        ExtentReportManager.flushReport();
        log.info("========== Test Suite Completed ==========");
    }

    private String getStatus(ITestResult result) {
        return switch (result.getStatus()) {
            case ITestResult.SUCCESS -> "PASSED";
            case ITestResult.FAILURE -> "FAILED";
            case ITestResult.SKIP -> "SKIPPED";
            default -> "UNKNOWN";
        };
    }
}
