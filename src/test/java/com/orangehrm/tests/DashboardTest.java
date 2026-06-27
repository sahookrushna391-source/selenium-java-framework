package com.orangehrm.tests;

import com.orangehrm.framework.base.BaseTest;
import com.orangehrm.framework.pages.DashboardPage;
import com.orangehrm.framework.pages.LoginPage;
import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

@Epic("Dashboard")
@Feature("Dashboard Navigation")
public class DashboardTest extends BaseTest {

    private DashboardPage dashboardPage;

    @BeforeMethod
    public void login() {
        dashboardPage = new LoginPage(driver).open().loginAsAdmin();
        dashboardPage.expectDashboardLoaded();
    }

    @Test(description = "Dashboard should display all main navigation menu items")
    @Story("Navigation Menu")
    @Severity(SeverityLevel.CRITICAL)
    @Groups({"smoke", "regression"})
    public void shouldDisplayAllMainMenuItems() {
        List<String> menuItems = dashboardPage.getMenuItems();
        Assertions.assertThat(menuItems)
                .as("Main navigation menu items")
                .isNotEmpty()
                .contains("Admin", "PIM", "Leave", "Time", "Recruitment");
    }

    @Test(description = "Dashboard should display widget headings")
    @Story("Dashboard Widgets")
    @Severity(SeverityLevel.NORMAL)
    @Groups({"regression"})
    public void shouldDisplayDashboardWidgets() {
        List<String> widgets = dashboardPage.getWidgetHeadings();
        Assertions.assertThat(widgets)
                .as("Dashboard should have at least one widget")
                .isNotEmpty();
    }

    @Test(description = "Dashboard URL should contain 'dashboard' after login")
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    @Groups({"smoke", "regression"})
    public void shouldHaveCorrectUrlAfterLogin() {
        Assertions.assertThat(dashboardPage.getCurrentUrl())
                .as("Dashboard URL")
                .contains("dashboard");
    }

    @Test(description = "Clicking PIM from dashboard should navigate to PIM module")
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    @Groups({"regression"})
    public void shouldNavigateToPimModuleFromDashboard() {
        dashboardPage.navigateToPim().expectPageLoaded();
        Assertions.assertThat(dashboardPage.getCurrentUrl())
                .contains("pim");
    }

    @Test(description = "Clicking Leave from dashboard should navigate to Leave module")
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    @Groups({"regression"})
    public void shouldNavigateToLeaveModuleFromDashboard() {
        dashboardPage.navigateToLeave().expectPageLoaded();
        Assertions.assertThat(dashboardPage.getCurrentUrl())
                .contains("leave");
    }

    @Test(description = "Clicking Recruitment from dashboard should navigate to Recruitment module")
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    @Groups({"regression"})
    public void shouldNavigateToRecruitmentModuleFromDashboard() {
        dashboardPage.navigateToRecruitment().expectPageLoaded();
        Assertions.assertThat(dashboardPage.getCurrentUrl())
                .contains("recruitment");
    }
}
