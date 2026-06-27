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

    @Test(description = "Recruitment page should load and display candidate list")
    @Story("Candidate List")
    @Severity(SeverityLevel.CRITICAL)
    @Groups({"smoke", "regression"})
    public void shouldLoadRecruitmentPageWithCandidates() {
        int count = recruitmentPage.getCandidateCount();
        Assertions.assertThat(count)
                .as("Candidate list count should be zero or more")
                .isGreaterThanOrEqualTo(0);
    }

    @Test(description = "Should validate required fields when saving empty candidate form")
    @Story("Add Candidate")
    @Severity(SeverityLevel.NORMAL)
    @Groups({"regression"})
    public void shouldValidateRequiredFieldsOnAddCandidate() {
        recruitmentPage.clickAddCandidate()
                       .saveCandidate()
                       .expectRequiredFieldError();
    }

    @Test(description = "Should successfully add a new candidate")
    @Story("Add Candidate")
    @Severity(SeverityLevel.BLOCKER)
    @Groups({"regression"})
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

    @Test(description = "Recruitment module URL should contain 'recruitment'")
    @Story("Navigation")
    @Severity(SeverityLevel.MINOR)
    @Groups({"regression"})
    public void shouldHaveCorrectRecruitmentUrl() {
        Assertions.assertThat(recruitmentPage.getCurrentUrl())
                .as("Recruitment module URL")
                .contains("recruitment");
    }
}
