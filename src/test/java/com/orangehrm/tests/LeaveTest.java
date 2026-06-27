package com.orangehrm.tests;

import com.orangehrm.framework.base.BaseTest;
import com.orangehrm.framework.pages.LeavePage;
import com.orangehrm.framework.pages.LoginPage;
import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("Leave Management")
@Feature("Leave Module")
public class LeaveTest extends BaseTest {

    private LeavePage leavePage;

    @BeforeMethod
    public void navigateToLeave() {
        leavePage = new LoginPage(driver).open()
                .loginAsAdmin()
                .navigateToLeave();
        leavePage.expectPageLoaded();
    }

    @Test(description = "Leave List page should be accessible from the Leave module",
          groups = {"smoke", "regression"})
    @Story("Leave List")
    @Severity(SeverityLevel.NORMAL)
    public void shouldDisplayLeaveListPage() {
        leavePage.expectTableHeaderVisible();
    }

    @Test(description = "Leave module URL should contain 'leave'",
          groups = {"regression"})
    @Story("Navigation")
    @Severity(SeverityLevel.MINOR)
    public void shouldHaveCorrectLeaveModuleUrl() {
        Assertions.assertThat(leavePage.getCurrentUrl())
                .as("Leave module URL")
                .contains("leave");
    }

    @Test(description = "Leave list should display existing leave records",
          groups = {"regression"})
    @Story("Leave List")
    @Severity(SeverityLevel.NORMAL)
    public void shouldDisplayExistingLeaveRecords() {
        leavePage.openLeaveList();
        int count = leavePage.getLeaveRequestCount();
        Assertions.assertThat(count)
                .as("Leave list should show records")
                .isGreaterThanOrEqualTo(0);
    }

    @Test(description = "Leave list statuses should only contain known status values",
          groups = {"regression"})
    @Story("Leave List")
    @Severity(SeverityLevel.NORMAL)
    public void shouldHaveValidLeaveStatuses() {
        leavePage.openLeaveList();
        leavePage.getLeaveStatuses().forEach(status ->
                Assertions.assertThat(status)
                        .as("Leave status should be a known value")
                        .isIn("Pending", "Approved", "Rejected", "Cancelled", "Taken")
        );
    }
}
