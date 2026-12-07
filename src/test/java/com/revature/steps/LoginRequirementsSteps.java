
package com.revature.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static com.revature.TestRunner.*;

public class LoginRequirementsSteps {

    // Background
    @Given("the Planetarium application is available")
    public void planetariumApplicationIsAvailable() {
        loginPage.open();
    }

    // Scenario 1: Password masking
    @Given("the user is on the login page")
    public void userIsOnLoginPage() {
        loginPage.open();
    }

    @When("the user enters a password")
    public void userEntersPassword() {
        WebElement passwordField =
                driver.findElement(By.id("passwordInput"));

        passwordField.sendKeys("TestPassword123");
    }

    @Then("the password should be masked")
    public void passwordShouldBeMasked() {
        WebElement passwordField =
                driver.findElement(By.id("passwordInput"));

        Assertions.assertEquals(
                "password",
                passwordField.getAttribute("type"),
                "Password field should use password input type"
        );
    }

    // Scenario 2 and 5: Successful login
    // Login step is implemented in CommonSteps.java.

    @Then("the Planetarium home page should be displayed")
    public void planetariumHomePageShouldBeDisplayed() {
        homePage.waitUntilLoaded();

        Assertions.assertEquals(
                "Home",
                driver.getTitle(),
                "Expected the Planetarium home page to be displayed"
        );
    }

    // Scenario 3 and 6: Invalid login
    @When("the user attempts to log in with username {string} and password {string}")
    public void userAttemptsToLogIn(String username, String password) {
        loginPage.login(username, password);
    }

    @Then("the login should be rejected")
    public void loginShouldBeRejected() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));


        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();

        Assertions.assertEquals(
                "Invalid credentials",
                alertText,
                "Expected an invalid credentials alert"
        );

        alert.accept();

        Assertions.assertNotEquals(
                "Home",
                driver.getTitle(),
                "Invalid credentials should not grant access to the Planetarium home page"
        );
    }

    // Scenario 4: Unauthenticated access
    @When("the user attempts to access the Planetarium home page")
    public void userAttemptsToAccessPlanetariumHomePage() {
        driver.get(BASE_URL + "/planetarium");
    }

    // This test fails due to defect in program, or browser caching issue
    @Then("access should be denied")
    public void accessShouldBeDenied() {
        Assertions.assertNotEquals(
                "Home",
                driver.getTitle(),
                "Invalid credentials should not grant access to the Planetarium home page"
        );
    }

    @When("the user restarts the browser without logging out")
    public void userClosesBrowserAndStartsNewSession() {
        String originalTab = driver.getWindowHandle();

        // Open a new tab
        driver.switchTo().newWindow(WindowType.TAB);

        // Switch to the new tab
        String newTab = driver.getWindowHandle();

        // Close the original tab
        driver.switchTo().window(originalTab);
        driver.close();

        // Return focus to the new tab
        driver.switchTo().window(newTab);
    }

    @Then("the user should be redirected to the login page")
    public void userShouldBeRedirectedToLoginPage() {
        Assertions.assertEquals("Planetarium Login", driver.getTitle(),
                "Expected the login page, but was at: " + driver.getCurrentUrl());
    }

    // Scenario 5: Authenticated access
    @When("the user accesses the Planetarium home page")
    public void userAccessesPlanetariumHomePage() {
        homePage.open();
        homePage.waitUntilLoaded();
    }
}
