package com.orangehrm.tests;

import com.orangehrm.framework.base.BaseTest;
import com.orangehrm.framework.pages.*;
import com.orangehrm.framework.utils.FakerUtils;
import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("Employee Management")
@Feature("PIM Module")
public class EmployeeTest extends BaseTest {

    private PimPage pimPage;

    @BeforeMethod
    public void navigateToPim() {
        pimPage = new LoginPage(driver).open()
                .loginAsAdmin()
                .navigateToPim();
        pimPage.expectPageLoaded();
    }

    @Test(description = "PIM page should load and display employee list",
          groups = {"smoke", "regression"})
    @Story("Employee List")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldLoadPimPageWithEmployeeList() {
        int count = pimPage.getEmployeeCount();
        Assertions.assertThat(count)
                .as("Employee list should not be empty")
                .isGreaterThan(0);
    }

    @Test(description = "Should successfully add a new employee",
          groups = {"regression"})
    @Story("Add Employee")
    @Severity(SeverityLevel.BLOCKER)
    public void shouldAddNewEmployeeSuccessfully() {
        String firstName = FakerUtils.firstName();
        String lastName = FakerUtils.lastName();

        PersonalDetailsPage detailsPage = pimPage
                .clickAddEmployee()
                .expectPageLoaded()
                .fillEmployeeDetails(firstName, null, lastName)
                .save();

        detailsPage.expectPageLoaded()
                   .expectEmployeeName(firstName, lastName);
    }

    @Test(description = "Should search for an employee by first and last name",
          groups = {"regression"})
    @Story("Search Employee")
    @Severity(SeverityLevel.NORMAL)
    public void shouldSearchEmployeeByName() {
        String firstName = FakerUtils.firstName();
        String lastName = FakerUtils.lastName();

        pimPage.clickAddEmployee()
               .fillEmployeeDetails(firstName, null, lastName)
               .save()
               .expectPageLoaded();

        driver.navigate().back();
        pimPage.expectPageLoaded()
               .searchEmployee(firstName, lastName)
               .expectEmployeeInResults(firstName, lastName);
    }

    @Test(description = "Should show no records when searching with a non-existent name",
          groups = {"regression"})
    @Story("Search Employee")
    @Severity(SeverityLevel.NORMAL)
    public void shouldShowNoRecordsForNonExistentEmployee() {
        pimPage.searchEmployee("ZZZNONEXISTENT", "ZZZZUNKNOWN")
               .expectNoRecordsFound();
    }

    @Test(description = "Should validate required fields on Add Employee form",
          groups = {"regression"})
    @Story("Add Employee")
    @Severity(SeverityLevel.NORMAL)
    public void shouldValidateRequiredFieldsOnAddEmployee() {
        pimPage.clickAddEmployee()
               .expectPageLoaded()
               .submitExpectingError()
               .expectRequiredFieldError();
    }

    @Test(description = "Auto-generated Employee ID should not be blank",
          groups = {"regression"})
    @Story("Add Employee")
    @Severity(SeverityLevel.MINOR)
    public void shouldAutoGenerateEmployeeId() {
        String employeeId = pimPage.clickAddEmployee()
                                   .expectPageLoaded()
                                   .getEmployeeId();

        Assertions.assertThat(employeeId)
                .as("Auto-generated employee ID should not be blank")
                .isNotBlank();
    }
}
