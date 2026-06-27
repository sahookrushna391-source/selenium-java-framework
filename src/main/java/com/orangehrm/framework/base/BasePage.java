package com.orangehrm.framework.base;

import com.orangehrm.framework.config.ConfigManager;
import com.orangehrm.framework.config.ConfigReader;
import com.orangehrm.framework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils wait;
    protected final ConfigReader config;
    private static final Logger log = LogManager.getLogger(BasePage.class);

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.config = ConfigManager.getInstance();
        this.wait = new WaitUtils(driver, config.explicitWait());
        PageFactory.initElements(driver, this);
    }

    protected void click(WebElement element) {
        wait.untilClickable(element).click();
        log.debug("Clicked element: {}", element);
    }

    protected void type(WebElement element, String text) {
        wait.untilVisible(element).clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into element", text);
    }

    protected void selectByVisibleText(WebElement element, String text) {
        new Select(wait.untilVisible(element)).selectByVisibleText(text);
        log.debug("Selected '{}' from dropdown", text);
    }

    protected String getText(WebElement element) {
        return wait.untilVisible(element).getText().trim();
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected void navigateTo(String path) {
        String url = config.baseUrl() + path;
        driver.get(url);
        log.info("Navigated to: {}", url);
    }

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        log.debug("JS clicked element");
    }

    protected void clearAndType(WebElement element, String text) {
        WebElement el = wait.untilVisible(element);
        el.clear();
        el.sendKeys(text);
    }

    protected List<WebElement> waitForListElements(By locator) {
        return wait.untilAllVisible(locator);
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
