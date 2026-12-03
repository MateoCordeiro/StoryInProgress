package com.revature.pom;

import org.openqa.selenium.Alert;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static com.revature.TestRunner.BASE_URL;

// US1: page object for the account creation page (/register)
public class RegistrationPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(id = "usernameInput")
    private WebElement usernameInput;

    @FindBy(id = "passwordInput")
    private WebElement passwordInput;

    @FindBy(css = "input[type='submit'][value='Create']")
    private WebElement createButton;

    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        PageFactory.initElements(driver, this);
    }

    public void open() {
        driver.get(BASE_URL + "/register");
        wait.until(ExpectedConditions.titleIs("Account Creation"));
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public void enterUsername(String username) {
        usernameInput.clear();
        usernameInput.sendKeys(username);
    }

    public void enterPassword(String password) {
        passwordInput.clear();
        passwordInput.sendKeys(password);
    }

    public void clickCreate() {
        createButton.click();
    }

    public void createAccount(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickCreate();
    }

    // The type attribute decides whether the browser masks what was typed (SR1)
    public String getPasswordFieldType() {
        return passwordInput.getAttribute("type");
    }

    // The page answers with browser alerts. Waits for one, reads its text and accepts it.
    // Returns null if no alert shows up within the given time.
    public String acceptAlert(Duration timeout) {
        try {
            Alert alert = new WebDriverWait(driver, timeout).until(ExpectedConditions.alertIsPresent());
            String text = alert.getText();
            alert.accept();
            return text;
        } catch (TimeoutException e) {
            return null;
        }
    }

    // After the success alert the page sends the browser to the login page
    public void waitForLoginPage() {
        wait.until(ExpectedConditions.titleIs("Planetarium Login"));
    }
}
