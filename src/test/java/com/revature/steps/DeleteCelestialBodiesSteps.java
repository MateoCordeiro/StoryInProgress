package com.revature.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.revature.TestRunner.homePage;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// US5: step definitions for DeleteCelestialBodies.feature
// Logging in, resetting the database and checking the table reuse the steps in CommonSteps and ViewCelestialBodiesSteps.
public class DeleteCelestialBodiesSteps {
    private String deletionAlert;
    // Adds a body to delete later. A new moon orbits   the seed planet Earth.
    @Given("the user has added a {word} named {string}")
    public void the_user_has_added_a_body(String type, String name) {
        switch (type) {
            case "planet" -> homePage.createPlanet(name, null);
            case "moon" -> homePage.createMoon(name, homePage.getPlanetId("Earth"), null);
            default -> throw new IllegalArgumentException("Unknown body type: " + type);
        }
        assertTrue(homePage.waitForRow(type, name), "Setup failed, " + type + " was not added: " + name);
    }

    @Given("the user has added a moon named {string} orbiting {string}")
    public void the_user_has_added_a_moon_orbiting(String moon, String planet) {
        homePage.createMoon(moon, homePage.getPlanetId(planet), null);
        assertTrue(homePage.waitForRow("moon", moon), "Setup failed, moon was not added: " + moon);
    }

    @When("the user deletes the {word} named {string}")
    public void the_user_deletes_the_body(String type, String name) {
        homePage.deleteBody(type, name);
    }

    @Then("the {word} {string} should be removed from the celestial table")
    public void the_body_should_be_removed(String type, String name) {
        assertTrue(homePage.waitForRowToDisappear(type, name), type + " was not deleted: " + name);
    }

    @Then("the deletion should be refused with the alert {string}")
    public void the_deletion_should_be_refused(String expectedAlert) {
        assertEquals(expectedAlert, homePage.readAndAcceptAlert(), "The deletion was not refused");
    }

    // Reads and closes any alert right away, so the scenario can log out and check the owner's table
    @When("the user checks for a deletion alert")
    public void the_user_checks_for_a_deletion_alert() {
        deletionAlert = homePage.readAndAcceptAlert();
    }

    @Then("the user should have seen the deletion alert {string}")
    public void the_user_should_have_seen_the_deletion_alert(String expectedAlert) {
        assertEquals(expectedAlert, deletionAlert, "No refusal alert was shown for the delete");
    }
}
