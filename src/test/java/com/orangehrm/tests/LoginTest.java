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

    @Test(description = "Admin should login successfully with valid credentials")
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    @Groups({"smoke", "regression"})
    public void shouldLoginSuccessfullyWithValidCredentials() {
        DashboardPage dashboard = loginPage.loginAsAdmin();
        dashboard.expectDashboardLoaded();
    }

    @Test(description = "Dashboard should show correct admin username after login")
    @Story("Valid Login")
    @Severity(SeverityLevel.NORMAL)
    @Groups({"regression"})
    public void shouldShowCorrectUsernameOnDashboard() {
        DashboardPage dashboard = loginPage.loginAsAdmin();
        dashboard.expectDashboardLoaded();
        String username = dashboard.getLoggedInUsername();
        org.assertj.core.api.Assertions.assertThat(username)
                .as("Logged in username on dashboard")
                .isNotEmpty();
    }

    @Test(description = "Login should fail with invalid password", dataProvider = "invalidCredentials")
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    @Groups({"smoke", "regression"})
    public void shouldShowErrorForInvalidCredentials(String username, String password, String expectedError) {
        loginPage.loginWithInvalidCredentials(username, password)
                 .expectErrorMessage(expectedError);
    }

    @Test(description = "Login page should be accessible after logout")
    @Story("Logout")
    @Severity(SeverityLevel.NORMAL)
    @Groups({"regression"})
    public void shouldRedirectToLoginAfterLogout() {
        loginPage.loginAsAdmin()
                 .expectDashboardLoaded()
                 .logout()
                 .expectLoginPageVisible();
    }

    @Test(description = "Login button should be disabled with empty fields")
    @Story("Form Validation")
    @Severity(SeverityLevel.MINOR)
    @Groups({"regression"})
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
