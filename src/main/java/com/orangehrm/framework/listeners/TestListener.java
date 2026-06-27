package com.orangehrm.framework.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.orangehrm.framework.base.DriverManager;
import com.orangehrm.framework.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        log.info("▶ Starting test: {}", testName);

        ExtentTest test = ExtentReportManager.createTest(testName, description);
        ExtentReportManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✔ PASSED: {}", result.getMethod().getMethodName());
        ExtentReportManager.getTest().log(Status.PASS, "Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.error("✘ FAILED: {} — {}", testName, result.getThrowable().getMessage());

        ExtentTest test = ExtentReportManager.getTest();
        test.log(Status.FAIL, result.getThrowable());

        String screenshotPath = ScreenshotUtils.saveToFile(DriverManager.getDriver(), testName);
        if (screenshotPath != null) {
            try {
                test.addScreenCaptureFromPath("../../" + screenshotPath, "Failure Screenshot");
            } catch (Exception e) {
                log.warn("Could not attach screenshot to Extent report", e);
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⚠ SKIPPED: {}", result.getMethod().getMethodName());
        ExtentReportManager.getTest().log(Status.SKIP, "Test skipped: " + result.getThrowable());
    }
}
