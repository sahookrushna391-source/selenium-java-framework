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

public class AddCandidatePage extends BasePage {

    private static final Logger log = LogManager.getLogger(AddCandidatePage.class);

    @FindBy(css = "input[placeholder='First Name']")
    private WebElement firstNameInput;

    @FindBy(css = "input[placeholder='Middle Name']")
    private WebElement middleNameInput;

    @FindBy(css = "input[placeholder='Last Name']")
    private WebElement lastNameInput;

    @FindBy(css = "input[placeholder='Type for hints...']")
    private WebElement jobTitleInput;

    @FindBy(css = "input[type='email']")
    private WebElement emailInput;

    @FindBy(css = "input[placeholder='Contact Number']")
    private WebElement contactNumberInput;

    @FindBy(css = "button[type='submit']")
    private WebElement saveButton;

    @FindBy(css = ".oxd-toast-content--success")
    private WebElement successToast;

    public AddCandidatePage(WebDriver driver) {
        super(driver);
    }

    @Step("Fill candidate name: {firstName} {lastName}")
    public AddCandidatePage fillCandidateName(String firstName, String lastName) {
        clearAndType(firstNameInput, firstName);
        clearAndType(lastNameInput, lastName);
        return this;
    }

    @Step("Fill candidate email: {email}")
    public AddCandidatePage fillEmail(String email) {
        clearAndType(emailInput, email);
        return this;
    }

    @Step("Fill contact number: {contactNumber}")
    public AddCandidatePage fillContactNumber(String contactNumber) {
        clearAndType(contactNumberInput, contactNumber);
        return this;
    }

    @Step("Save candidate")
    public RecruitmentPage saveCandidate() {
        click(saveButton);
        log.info("Candidate saved");
        return new RecruitmentPage(driver);
    }

    @Step("Submit form expecting a validation error (stays on same page)")
    public AddCandidatePage submitExpectingError() {
        click(saveButton);
        return this;
    }

    @Step("Verify required field validation error is shown")
    public AddCandidatePage expectRequiredFieldError() {
        WebElement error = wait.untilVisible(By.cssSelector(".oxd-input-field-error-message"));
        assertThat(error.getText()).contains("Required");
        return this;
    }
}
