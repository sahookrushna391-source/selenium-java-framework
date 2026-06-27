package com.orangehrm.framework.pages;

import com.orangehrm.framework.base.BasePage;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import static org.assertj.core.api.Assertions.assertThat;

public class AddEmployeePage extends BasePage {

    private static final Logger log = LogManager.getLogger(AddEmployeePage.class);

    @FindBy(css = "input[placeholder='First Name']")
    private WebElement firstNameInput;

    @FindBy(css = "input[placeholder='Middle Name']")
    private WebElement middleNameInput;

    @FindBy(css = "input[placeholder='Last Name']")
    private WebElement lastNameInput;

    @FindBy(css = ".oxd-input.oxd-input--active:not([placeholder])")
    private WebElement employeeIdInput;

    @FindBy(css = "button[type='submit']")
    private WebElement saveButton;

    @FindBy(css = ".oxd-switch-input")
    private WebElement createLoginToggle;

    @FindBy(css = "input[autocomplete='off'][placeholder]")
    private WebElement usernameInput;

    @FindBy(css = ".oxd-page-header h6")
    private WebElement pageHeader;

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify Add Employee page is loaded")
    public AddEmployeePage expectPageLoaded() {
        wait.untilUrlContains("addEmployee");
        log.info("Add Employee page loaded");
        return this;
    }

    @Step("Fill first name: {firstName}")
    public AddEmployeePage enterFirstName(String firstName) {
        clearAndType(firstNameInput, firstName);
        return this;
    }

    @Step("Fill middle name: {middleName}")
    public AddEmployeePage enterMiddleName(String middleName) {
        clearAndType(middleNameInput, middleName);
        return this;
    }

    @Step("Fill last name: {lastName}")
    public AddEmployeePage enterLastName(String lastName) {
        clearAndType(lastNameInput, lastName);
        return this;
    }

    @Step("Fill employee details — firstName: {firstName}, lastName: {lastName}")
    public AddEmployeePage fillEmployeeDetails(String firstName, String middleName, String lastName) {
        enterFirstName(firstName);
        if (middleName != null && !middleName.isEmpty()) enterMiddleName(middleName);
        enterLastName(lastName);
        log.info("Filled employee details: {} {}", firstName, lastName);
        return this;
    }

    @Step("Get auto-generated Employee ID")
    public String getEmployeeId() {
        return employeeIdInput.getAttribute("value");
    }

    @Step("Set custom Employee ID: {id}")
    public AddEmployeePage setEmployeeId(String id) {
        clearAndType(employeeIdInput, id);
        return this;
    }

    @Step("Save new employee")
    public PersonalDetailsPage save() {
        click(saveButton);
        wait.untilUrlContains("viewPersonalDetails");
        log.info("Employee saved successfully");
        return new PersonalDetailsPage(driver);
    }

    @Step("Submit form expecting a validation error (stays on same page)")
    public AddEmployeePage submitExpectingError() {
        click(saveButton);
        return this;
    }

    @Step("Verify error shown for required field")
    public AddEmployeePage expectRequiredFieldError() {
        WebElement error = wait.untilVisible(By.cssSelector(".oxd-input-field-error-message"));
        assertThat(error.getText()).contains("Required");
        return this;
    }
}
