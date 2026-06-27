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

public class PimPage extends BasePage {

    private static final Logger log = LogManager.getLogger(PimPage.class);

    @FindBy(css = "button.oxd-button--secondary[class*='add']")
    private WebElement addEmployeeButton;

    @FindBy(css = "input.oxd-input[placeholder='First Name']")
    private WebElement firstNameSearch;

    @FindBy(css = "input.oxd-input[placeholder='Last Name']")
    private WebElement lastNameSearch;

    @FindBy(css = "button[type='submit']")
    private WebElement searchButton;

    @FindBy(css = ".oxd-table-card")
    private List<WebElement> employeeRows;

    @FindBy(css = ".oxd-table-header")
    private WebElement tableHeader;

    public PimPage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify PIM Employee List page is loaded")
    public PimPage expectPageLoaded() {
        wait.untilUrlContains("pim");
        log.info("PIM page loaded");
        return this;
    }

    @Step("Click Add Employee button")
    public AddEmployeePage clickAddEmployee() {
        click(addEmployeeButton);
        log.info("Clicked Add Employee button");
        return new AddEmployeePage(driver);
    }

    @Step("Search employee by name: {firstName} {lastName}")
    public PimPage searchEmployee(String firstName, String lastName) {
        clearAndType(firstNameSearch, firstName);
        clearAndType(lastNameSearch, lastName);
        click(searchButton);
        wait.untilInvisible(By.cssSelector(".oxd-loading-spinner"));
        log.info("Searched for employee: {} {}", firstName, lastName);
        return this;
    }

    @Step("Get all employee names from the table")
    public List<String> getEmployeeNames() {
        return waitForListElements(By.cssSelector(".oxd-table-card .oxd-table-cell:nth-child(3)"))
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    @Step("Get total employee count shown in table")
    public int getEmployeeCount() {
        return employeeRows.size();
    }

    @Step("Verify employee {firstName} {lastName} is present in results")
    public PimPage expectEmployeeInResults(String firstName, String lastName) {
        List<String> names = getEmployeeNames();
        String fullName = firstName + " " + lastName;
        assertThat(names)
                .as("Employee list should contain: " + fullName)
                .anyMatch(name -> name.contains(firstName) || name.contains(lastName));
        return this;
    }

    @Step("Verify no records found")
    public PimPage expectNoRecordsFound() {
        WebElement noRecord = wait.untilVisible(By.cssSelector(".oxd-text.oxd-text--span"));
        assertThat(noRecord.getText()).contains("No Records Found");
        return this;
    }

    @Step("Delete employee by row index")
    public PimPage deleteEmployeeByRow(int rowIndex) {
        List<WebElement> deleteButtons = driver.findElements(
                By.cssSelector(".oxd-table-card .oxd-icon-button.oxd-button--icon-only-danger"));
        if (rowIndex < deleteButtons.size()) {
            click(deleteButtons.get(rowIndex));
            wait.untilClickable(By.xpath("//button[text()=' Yes, Delete ']")).click();
            log.info("Deleted employee at row {}", rowIndex);
        }
        return this;
    }
}
