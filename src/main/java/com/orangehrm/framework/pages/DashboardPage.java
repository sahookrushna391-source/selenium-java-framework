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

public class DashboardPage extends BasePage {

    private static final Logger log = LogManager.getLogger(DashboardPage.class);

    @FindBy(css = ".oxd-topbar-header-breadcrumb h6")
    private WebElement pageHeader;

    @FindBy(css = ".oxd-userdropdown-tab")
    private WebElement userDropdown;

    @FindBy(css = ".oxd-userdropdown-name")
    private WebElement loggedInUsername;

    @FindBy(linkText = "Logout")
    private WebElement logoutLink;

    @FindBy(css = ".oxd-main-menu-item")
    private List<WebElement> menuItems;

    @FindBy(css = ".dash-heading")
    private List<WebElement> widgetHeadings;

    @FindBy(css = "canvas")
    private List<WebElement> charts;

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify dashboard is loaded")
    public DashboardPage expectDashboardLoaded() {
        wait.untilUrlContains("dashboard");
        assertThat(isDisplayed(pageHeader))
                .as("Dashboard header should be visible")
                .isTrue();
        log.info("Dashboard loaded successfully");
        return this;
    }

    @Step("Get logged-in username")
    public String getLoggedInUsername() {
        click(userDropdown);
        return getText(loggedInUsername);
    }

    @Step("Logout from application")
    public LoginPage logout() {
        click(userDropdown);
        wait.untilClickable(By.linkText("Logout")).click();
        log.info("User logged out");
        return new LoginPage(driver);
    }

    @Step("Navigate to PIM (Employee Management) module")
    public PimPage navigateToPim() {
        driver.findElement(By.xpath("//span[text()='PIM']")).click();
        log.info("Navigated to PIM module");
        return new PimPage(driver);
    }

    @Step("Navigate to Leave module")
    public LeavePage navigateToLeave() {
        driver.findElement(By.xpath("//span[text()='Leave']")).click();
        log.info("Navigated to Leave module");
        return new LeavePage(driver);
    }

    @Step("Navigate to Recruitment module")
    public RecruitmentPage navigateToRecruitment() {
        driver.findElement(By.xpath("//span[text()='Recruitment']")).click();
        log.info("Navigated to Recruitment module");
        return new RecruitmentPage(driver);
    }

    @Step("Get all sidebar menu items")
    public List<String> getMenuItems() {
        return waitForListElements(By.cssSelector(".oxd-main-menu-item"))
                .stream()
                .map(WebElement::getText)
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    @Step("Get all dashboard widget headings")
    public List<String> getWidgetHeadings() {
        return widgetHeadings.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }
}
