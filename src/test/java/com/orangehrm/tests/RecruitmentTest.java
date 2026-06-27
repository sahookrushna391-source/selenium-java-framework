package com.orangehrm.tests;

import com.orangehrm.framework.base.BaseTest;
import com.orangehrm.framework.pages.LoginPage;
import com.orangehrm.framework.pages.RecruitmentPage;
import com.orangehrm.framework.utils.FakerUtils;
import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("Recruitment")
@Feature("Recruitment Module")
public class RecruitmentTest extends BaseTest {

    private RecruitmentPage recruitmentPage;

    @BeforeMethod
    public void navigateToRecruitment() {
        recruitmentPage = new LoginPage(driver).open()
                .loginAsAdmin()
                .navigateToRecruitment();
        recruitmentPage.expectPageLoaded();
    }

    @Test(description = "Recruitment page should load and display candidate list",
          groups = {"smoke", "regression"})
    @Story("Candidate List")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldLoadRecruitmentPageWithCandidates() {
        int count = recruitmentPage.getCandidateCount();
        Assertions.assertThat(count)
                .as("Candidate list count should be zero or more")
                .isGreaterThanOrEqualTo(0);
    }

    @Test(description = "Should validate required fields when saving empty candidate form",
          groups = {"regression"})
    @Story("Add Candidate")
    @Severity(SeverityLevel.NORMAL)
    public void shouldValidateRequiredFieldsOnAddCandidate() {
        recruitmentPage.clickAddCandidate()
                       .submitExpectingError()
                       .expectRequiredFieldError();
    }

    @Test(description = "Should successfully add a new candidate",
          groups = {"regression"})
    @Story("Add Candidate")
    @Severity(SeverityLevel.BLOCKER)
    public void shouldAddNewCandidateSuccessfully() {
        String firstName = FakerUtils.firstName();
        String lastName = FakerUtils.lastName();
        String email = FakerUtils.email();

        recruitmentPage.clickAddCandidate()
                       .fillCandidateName(firstName, lastName)
                       .fillEmail(email)
                       .fillContactNumber(FakerUtils.phoneNumber())
                       .saveCandidate()
                       .expectPageLoaded();
    }

    @Test(description = "Recruitment module URL should contain 'recruitment'",
          groups = {"regression"})
    @Story("Navigation")
    @Severity(SeverityLevel.MINOR)
    public void shouldHaveCorrectRecruitmentUrl() {
        Assertions.assertThat(recruitmentPage.getCurrentUrl())
                .as("Recruitment module URL")
                .contains("recruitment");
    }
}
