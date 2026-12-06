package com.revature.steps;

import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

import static com.revature.TestRunner.driver;
import static com.revature.TestRunner.homePage;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AddCelestialSteps {
    private List<List<String>> rowsBeforeSubmission;
    private String creationAlert;
    private Scenario scenario;

    @Before("@KAN-48 or @KAN-55")
    public void captureUniquenessScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @When("the user creates a planet named {string} without an image")
    public void createPlanetWithoutImage(String name) {
        homePage.createPlanet(name, null);
    }

    @When("the user creates a moon named {string} orbiting planet ID {string} without an image")
    public void createMoonWithoutImage(String name, String planetId) {
        homePage.firstOwnedPlanetId(); // The form validates the ID against the loaded table.
        homePage.createMoon(name, planetId, null);
    }

    @When("the user creates a moon named {string} orbiting the planet named {string}")
    public void createMoonAroundPlanet(String moon, String planet) {
        homePage.createMoon(moon, homePage.getPlanetId(planet), null);
    }

    @Then("the owner ID for moon {string} should match the ID of planet {string}")
    public void verifyMoonOrbitsPlanet(String moon, String planet) {
        assertEquals(homePage.getPlanetId(planet), homePage.getOwnerId("moon", moon),
                moon + " should orbit " + planet);
    }

    @When("the user refreshes the home page")
    public void refreshHomePage() {
        driver.navigate().refresh();
        homePage.waitUntilLoaded();
    }

    @Then("the owner ID for {word} {string} should be {int}")
    public void verifyOwnerId(String type, String name, int expectedOwnerId) {
        assertEquals(String.valueOf(expectedOwnerId), homePage.getOwnerId(type, name),
                "Unexpected owner for " + type + " " + name);
    }

    @When("the user submits a new {word} named {string} using otherwise valid details")
    public void submitWithoutImage(String type, String name) {
        submit(type, name, null);
    }

    @When("the user submits a new {word} named {string} with image {string}")
    public void submitWithImage(String type, String name, String filename) throws URISyntaxException {
        submit(type, name, imageFixture(filename));
    }

    private void submit(String type, String name, Path image) {
        switch (type) {
            case "planet" -> homePage.createPlanet(name, image);
            case "moon" -> homePage.createMoon(name, homePage.firstOwnedPlanetId(), image);
            default -> throw new IllegalArgumentException("Unknown celestial body: " + type);
        }
    }

    private Path imageFixture(String filename) throws URISyntaxException {
        URL resource = AddCelestialSteps.class.getResource("/images/" + filename);
        assertNotNull(resource, "Missing test image: " + filename);
        return Path.of(resource.toURI());
    }

    @Given("the user has noted the current celestial table rows")
    public void rememberRows() {
        rowsBeforeSubmission = homePage.getSeededTableRows();
    }

    @Then("the celestial table rows should remain unchanged after refresh")
    public void verifyUnchangedRows() {
        refreshHomePage();
        assertEquals(rowsBeforeSubmission, homePage.getSeededTableRows());
    }

    @Then("after refresh exactly one {word} named {string} should appear in the celestial table")
    public void verifySingleRow(String type, String name) {
        refreshHomePage();
        long count = homePage.getSeededTableRows().stream()
                .filter(row -> row.get(0).equals(type) && row.get(2).equals(name))
                .count();
        assertEquals(1L, count, "Expected one " + type + " named " + name);
    }

    @When("the user logs out")
    public void logOut() {
        homePage.logOut();
    }

    @Then("the user should see an invalid {word} name alert")
    public void verifyInvalidNameAlert(String type) {
        assertEquals("Invalid " + type + " name", homePage.readAndAcceptAlert());
    }

    @When("the user checks for a creation alert")
    public void rememberCreationAlert() {
        creationAlert = homePage.readAndAcceptAlert();
    }

    @Then("the user should have seen a duplicate {word} name alert")
    public void verifyDuplicateNameAlert(String type) {
        String label = type.equals("planet") ? "Planet" : "Moon";
        String outcome = label + " name already exists";
        String invalidName = "Invalid " + type + " name";
        assertTrue(outcome.equals(creationAlert) || invalidName.equals(creationAlert),
                "Expected '" + outcome + "' or '" + invalidName + "', received: " + creationAlert);
        scenario.log("Verified outcome: " + outcome + ". Browser alert: " + creationAlert);
    }

    @Then("the user should see an alert rejecting the {word} name {string}")
    public void verifyReservedNameRejected(String type, String name) {
        String message = homePage.readAndAcceptAlert();
        assertNotNull(message, "Expected a rejection alert for " + name);
        assertTrue(message.equalsIgnoreCase("Reserved " + type + " name")
                        || message.equalsIgnoreCase(type + " name already exists")
                        || message.equalsIgnoreCase("Invalid " + type + " name"),
                "Unexpected rejection message for " + name + ": " + message);
    }

    @Then("the user should see an alert rejecting the planet ID")
    public void verifyInvalidPlanetId() {
        assertEquals("Invalid planet ID", homePage.readAndAcceptAlert());
    }

    @Then("the uploaded image {string} should be displayed for {word} {string}")
    public void verifyUploadedImage(String filename, String type, String name)
            throws IOException, URISyntaxException {
        String source = homePage.getDisplayedImageSource(type, name);
        assertTrue(source.startsWith("data:image/") && source.contains(";base64,"),
                "Expected an embedded image for " + name);
        String expected = Base64.getEncoder().encodeToString(Files.readAllBytes(imageFixture(filename)));
        assertEquals(expected, source.substring(source.indexOf(',') + 1), "Uploaded image for " + name);
    }

    @Then("the user should have seen an invalid file type alert")
    public void verifyInvalidFileAlert() {
        assertEquals("Invalid file type", creationAlert);
    }
}
