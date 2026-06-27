package com.orangehrm.tests;

import com.orangehrm.framework.base.BaseTest;
import com.orangehrm.framework.pages.DashboardPage;
import com.orangehrm.framework.pages.LoginPage;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("Authentication")
@Feature("Login")
public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void openLoginPage() {
        loginPage = new LoginPage(driver).open();
    }

    @Test(description = "Admin should login successfully with valid credentials",
          groups = {"smoke", "regression"})
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    public void shouldLoginSuccessfullyWithValidCredentials() {
        DashboardPage dashboard = loginPage.loginAsAdmin();
        dashboard.expectDashboardLoaded();
    }

    @Test(description = "Dashboard should show logged-in admin username",
          groups = {"regression"})
    @Story("Valid Login")
    @Severity(SeverityLevel.NORMAL)
    public void shouldShowCorrectUsernameOnDashboard() {
        DashboardPage dashboard = loginPage.loginAsAdmin();
        dashboard.expectDashboardLoaded();
        String username = dashboard.getLoggedInUsername();
        org.assertj.core.api.Assertions.assertThat(username)
                .as("Logged in username on dashboard")
                .isNotEmpty();
    }

    @Test(description = "Login should fail with invalid credentials",
          dataProvider = "invalidCredentials",
          groups = {"smoke", "regression"})
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldShowErrorForInvalidCredentials(String username, String password, String expectedError) {
        loginPage.loginWithInvalidCredentials(username, password)
                 .expectErrorMessage(expectedError);
    }

    @Test(description = "Login page should be accessible after logout",
          groups = {"regression"})
    @Story("Logout")
    @Severity(SeverityLevel.NORMAL)
    public void shouldRedirectToLoginAfterLogout() {
        loginPage.loginAsAdmin()
                 .expectDashboardLoaded()
                 .logout()
                 .expectLoginPageVisible();
    }

    @Test(description = "Empty credentials should show a required error",
          groups = {"regression"})
    @Story("Form Validation")
    @Severity(SeverityLevel.MINOR)
    public void shouldShowErrorForEmptyCredentials() {
        loginPage.loginWithInvalidCredentials("", "")
                 .expectErrorMessage("Required");
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
            {"Admin", "wrongpassword", "Invalid credentials"},
            {"unknownuser", "admin123", "Invalid credentials"},
            {"Admin", " ", "Invalid credentials"},
        };
    }
}
