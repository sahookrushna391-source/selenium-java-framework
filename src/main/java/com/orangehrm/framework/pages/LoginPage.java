package com.orangehrm.framework.pages;

import com.orangehrm.framework.base.BasePage;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginPage extends BasePage {

    private static final Logger log = LogManager.getLogger(LoginPage.class);

    @FindBy(name = "username")
    private WebElement usernameInput;

    @FindBy(name = "password")
    private WebElement passwordInput;

    @FindBy(css = "button[type='submit']")
    private WebElement loginButton;

    @FindBy(css = ".oxd-alert-content-text")
    private WebElement errorMessage;

    @FindBy(css = ".oxd-text--h5")
    private WebElement loginTitle;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open login page")
    public LoginPage open() {
        navigateTo("/web/index.php/auth/login");
        log.info("Login page opened");
        return this;
    }

    @Step("Login with username: {username}")
    public DashboardPage loginAs(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        log.info("Login submitted for user: {}", username);
        return new DashboardPage(driver);
    }

    @Step("Login as Admin")
    public DashboardPage loginAsAdmin() {
        return loginAs(config.adminUsername(), config.adminPassword());
    }

    @Step("Attempt login with invalid credentials")
    public LoginPage loginWithInvalidCredentials(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        return this;
    }

    @Step("Verify error message is displayed")
    public LoginPage expectErrorMessage(String expectedMessage) {
        assertThat(getText(errorMessage))
                .as("Login error message")
                .contains(expectedMessage);
        return this;
    }

    @Step("Verify login page is displayed")
    public LoginPage expectLoginPageVisible() {
        assertThat(isDisplayed(loginButton))
                .as("Login button should be visible")
                .isTrue();
        return this;
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }
}
