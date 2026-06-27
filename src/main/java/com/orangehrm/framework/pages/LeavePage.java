package com.orangehrm.framework.pages;

import com.orangehrm.framework.base.BasePage;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class LeavePage extends BasePage {

    private static final Logger log = LogManager.getLogger(LeavePage.class);

    @FindBy(css = ".oxd-topbar-body-nav-tab:first-child")
    private WebElement leaveListTab;

    @FindBy(css = "button.oxd-button--secondary[class*='add']")
    private WebElement assignLeaveButton;

    @FindBy(css = ".oxd-table-card")
    private List<WebElement> leaveRows;

    @FindBy(css = ".oxd-select-text-input")
    private List<WebElement> dropdowns;

    @FindBy(css = "button[type='submit']")
    private WebElement searchButton;

    @FindBy(css = ".oxd-table-header")
    private WebElement tableHeader;

    public LeavePage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify Leave List page is loaded")
    public LeavePage expectPageLoaded() {
        wait.untilUrlContains("leave");
        log.info("Leave page loaded");
        return this;
    }

    @Step("Click on Leave List tab")
    public LeavePage openLeaveList() {
        click(leaveListTab);
        wait.untilInvisible(By.cssSelector(".oxd-loading-spinner"));
        return this;
    }

    @Step("Get count of leave requests in the table")
    public int getLeaveRequestCount() {
        return leaveRows.size();
    }

    @Step("Get all leave request statuses")
    public List<String> getLeaveStatuses() {
        return waitForListElements(By.cssSelector(".oxd-table-card .oxd-table-cell:nth-child(5)"))
                .stream()
                .map(WebElement::getText)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    @Step("Verify Leave table header is visible")
    public LeavePage expectTableHeaderVisible() {
        assertThat(isDisplayed(tableHeader))
                .as("Leave table header should be visible")
                .isTrue();
        return this;
    }

    @Step("Search leave by date from: {fromDate} to: {toDate}")
    public LeavePage searchByDateRange(String fromDate, String toDate) {
        List<WebElement> dateInputs = driver.findElements(By.cssSelector("input.oxd-input[placeholder]"));
        if (dateInputs.size() >= 2) {
            clearAndType(dateInputs.get(0), fromDate);
            clearAndType(dateInputs.get(1), toDate);
            click(searchButton);
            wait.untilInvisible(By.cssSelector(".oxd-loading-spinner"));
        }
        log.info("Searched leaves from {} to {}", fromDate, toDate);
        return this;
    }

    @Step("Navigate to Leave Entitlements")
    public LeavePage openEntitlements() {
        driver.findElement(By.xpath("//a[contains(@href,'entitlements')]")).click();
        return this;
    }
}
