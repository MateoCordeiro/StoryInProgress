package com.revature.steps;

import com.revature.pom.RegistrationPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.Duration;

import static com.revature.TestRunner.driver;
import static org.junit.jupiter.api.Assertions.*;

// US1: step definitions for OpenAccount.feature
public class OpenAccountSteps {

    // Cucumber makes a new instance of this class for every scenario, after TestRunner has started the browser
    private final RegistrationPage registrationPage = new RegistrationPage(driver);

    @Given("the user is on the registration page")
    public void the_user_is_on_the_registration_page() {
        registrationPage.open();
    }

    // Creates an account through the page and confirms it worked, so a later step can try the same username
    @Given("an account exists with username {string} and password {string}")
    public void an_account_exists_with_username_and_password(String username, String password) {
        registrationPage.open();
        registrationPage.createAccount(username, password);
        assertEquals("Account created successfully", registrationPage.acceptAlert(Duration.ofSeconds(5)),
                "Setup failed: could not create account " + username);
        registrationPage.waitForLoginPage();
    }

    @When("the user creates an account with username {string} and password {string}")
    public void the_user_creates_an_account_with_username_and_password(String username, String password) {
        registrationPage.createAccount(username, password);
    }

    @When("the user types the password {string} on the registration page")
    public void the_user_types_the_password_on_the_registration_page(String password) {
        registrationPage.enterPassword(password);
    }

    @Then("the user should get the alert {string}")
    public void the_user_should_get_the_alert(String expected) {
        assertEquals(expected, registrationPage.acceptAlert(Duration.ofSeconds(5)));
    }

    @Then("the browser should go to the login page")
    public void the_browser_should_go_to_the_login_page() {
        registrationPage.waitForLoginPage();
    }

    @Then("the user should still be on the registration page")
    public void the_user_should_still_be_on_the_registration_page() {
        assertEquals("Account Creation", registrationPage.getTitle());
    }

    // On a duplicate username the server answers 400 and the page shows nothing, so the check is
    // that the success alert never appears
    @Then("the account should not be created")
    public void the_account_should_not_be_created() {
        String alert = registrationPage.acceptAlert(Duration.ofSeconds(3));
        assertNotEquals("Account created successfully", alert, "A duplicate username was accepted");
    }

    @Then("the registration password field should hide the password")
    public void the_registration_password_field_should_hide_the_password() {
        assertEquals("password", registrationPage.getPasswordFieldType());
    }
}
