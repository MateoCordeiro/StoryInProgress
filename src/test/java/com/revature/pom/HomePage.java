package com.revature.pom;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static com.revature.TestRunner.BASE_URL;

// SHARED FILE: US3 owns the viewing methods below. US4 (create) and US5 (delete) add their own methods here.
public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(id = "greeting")
    private WebElement greeting;

    @FindBy(id = "celestialTable")
    private WebElement celestialTable;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        PageFactory.initElements(driver, this);
    }

    public void open() {
        driver.get(BASE_URL + "/planetarium");
    }

    // ---------- US3: viewing ----------

    // Waits until the browser has landed on the home page (title "Home")
    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.titleIs("Home"));
    }

    public String getGreeting() {
        return greeting.getText();
    }

    // The table fills in AFTER the page loads (fetch calls), so keep checking until the row shows up or time runs out
    public boolean waitForRow(String type, String name) {
        try {
            wait.ignoring(StaleElementReferenceException.class)
                .until(d -> hasRow(type, name));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // Checks the table right now. Column 1 = type (planet/moon), column 3 = name
    public boolean hasRow(String type, String name) {
        List<WebElement> rows = celestialTable.findElements(By.tagName("tr"));
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 3
                    && cells.get(0).getText().equals(type)
                    && cells.get(2).getText().equals(name)) {
                return true;
            }
        }
        return false;
    }
}
