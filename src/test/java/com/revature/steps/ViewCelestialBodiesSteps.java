package com.revature.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.revature.TestRunner.*;
import static org.junit.jupiter.api.Assertions.*;

// US3 – Ticket 4: step definitions for ViewCelestialBodies.feature
public class ViewCelestialBodiesSteps {

    @When("the user is on the home page")
    public void the_user_is_on_the_home_page() {
        homePage.waitUntilLoaded();
    }

    @Then("the celestial table should show planet {string}")
    public void the_celestial_table_should_show_planet(String planet) {
        assertTrue(homePage.waitForRow("planet", planet), "Expected planet not shown: " + planet);
    }

    @Then("the celestial table should show moon {string}")
    public void the_celestial_table_should_show_moon(String moon) {
        assertTrue(homePage.waitForRow("moon", moon), "Expected moon not shown: " + moon);
    }

    // Safe to check right away: the "should show" steps already waited for the table to finish loading
    @Then("the celestial table should not show planet {string}")
    public void the_celestial_table_should_not_show_planet(String planet) {
        assertFalse(homePage.hasRow("planet", planet), "Another user's planet was shown: " + planet);
    }

    @Then("the celestial table should not show moon {string}")
    public void the_celestial_table_should_not_show_moon(String moon) {
        assertFalse(homePage.hasRow("moon", moon), "Another user's moon was shown: " + moon);
    }

    @Given("the user is not logged in")
    public void the_user_is_not_logged_in() {
        CommonSteps.logOutOfBrowser();
    }

    @When("the user navigates directly to the home page")
    public void the_user_navigates_directly_to_the_home_page() {
        homePage.open();
    }

    @Then("the user should see the login page")
    public void the_user_should_see_the_login_page() {
        assertEquals("Planetarium Login", driver.getTitle());
    }
}
