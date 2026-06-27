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

public class RecruitmentPage extends BasePage {

    private static final Logger log = LogManager.getLogger(RecruitmentPage.class);

    @FindBy(css = "button.oxd-button--secondary[class*='add']")
    private WebElement addCandidateButton;

    @FindBy(css = ".oxd-table-card")
    private List<WebElement> candidateRows;

    @FindBy(css = "input[placeholder='Type for hints...']")
    private WebElement jobTitleSearch;

    @FindBy(css = "button[type='submit']")
    private WebElement searchButton;

    @FindBy(css = ".orangehrm-header-container h5")
    private WebElement pageHeading;

    public RecruitmentPage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify Recruitment page is loaded")
    public RecruitmentPage expectPageLoaded() {
        wait.untilUrlContains("recruitment");
        log.info("Recruitment page loaded");
        return this;
    }

    @Step("Click Add Candidate button")
    public AddCandidatePage clickAddCandidate() {
        click(addCandidateButton);
        log.info("Clicked Add Candidate");
        return new AddCandidatePage(driver);
    }

    @Step("Get count of candidates in the list")
    public int getCandidateCount() {
        return candidateRows.size();
    }

    @Step("Get all candidate names")
    public List<String> getCandidateNames() {
        return waitForListElements(By.cssSelector(".oxd-table-card .oxd-table-cell:nth-child(2)"))
                .stream()
                .map(WebElement::getText)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    @Step("Search candidates by job title: {jobTitle}")
    public RecruitmentPage searchByJobTitle(String jobTitle) {
        clearAndType(jobTitleSearch, jobTitle);
        click(searchButton);
        wait.untilInvisible(By.cssSelector(".oxd-loading-spinner"));
        log.info("Searched for job title: {}", jobTitle);
        return this;
    }

    @Step("Verify candidate {candidateName} appears in results")
    public RecruitmentPage expectCandidateInResults(String candidateName) {
        List<String> names = getCandidateNames();
        assertThat(names)
                .as("Candidate list should contain: " + candidateName)
                .anyMatch(n -> n.contains(candidateName));
        return this;
    }
}
