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

public class PersonalDetailsPage extends BasePage {

    private static final Logger log = LogManager.getLogger(PersonalDetailsPage.class);

    @FindBy(css = "input[placeholder='First Name']")
    private WebElement firstNameField;

    @FindBy(css = "input[placeholder='Last Name']")
    private WebElement lastNameField;

    @FindBy(css = ".oxd-input.oxd-input--active:nth-of-type(1)")
    private WebElement employeeIdField;

    @FindBy(css = "input[placeholder='Enter the driver license number']")
    private WebElement driverLicenseInput;

    @FindBy(css = "input[placeholder='yyyy-dd-mm']")
    private WebElement licenseExpiryInput;

    @FindBy(css = "button[type='submit'].oxd-button--secondary")
    private WebElement saveButton;

    @FindBy(css = ".oxd-toast-content--success")
    private WebElement successToast;

    public PersonalDetailsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify Personal Details page is loaded")
    public PersonalDetailsPage expectPageLoaded() {
        wait.untilUrlContains("viewPersonalDetails");
        log.info("Personal Details page loaded");
        return this;
    }

    @Step("Get displayed first name")
    public String getFirstName() {
        return firstNameField.getAttribute("value");
    }

    @Step("Get displayed last name")
    public String getLastName() {
        return lastNameField.getAttribute("value");
    }

    @Step("Update driver license: {license}")
    public PersonalDetailsPage updateDriverLicense(String license) {
        clearAndType(driverLicenseInput, license);
        return this;
    }

    @Step("Save personal details")
    public PersonalDetailsPage saveDetails() {
        click(saveButton);
        wait.untilVisible(By.cssSelector(".oxd-toast-content--success"));
        log.info("Personal details saved");
        return this;
    }

    @Step("Verify success toast is shown")
    public PersonalDetailsPage expectSuccessMessage() {
        assertThat(isDisplayed(successToast))
                .as("Success toast should be visible after save")
                .isTrue();
        return this;
    }

    @Step("Verify employee name is {firstName} {lastName}")
    public PersonalDetailsPage expectEmployeeName(String firstName, String lastName) {
        assertThat(getFirstName()).as("First name").isEqualToIgnoringCase(firstName);
        assertThat(getLastName()).as("Last name").isEqualToIgnoringCase(lastName);
        return this;
    }
}
