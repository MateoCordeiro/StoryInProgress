package com.revature.planetarium.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.entities.Planet;

import io.restassured.response.Response;

/*
 * API integration tests (Rest Assured) for
 *   DELETE /planetarium/user/{ownerId}/planet/{identifier}
 * run against the RUNNING app at http://localhost:8080 (--environment test).
 *
 * Seed data after POST /reset: Batman (id 1) owns Earth with moon Luna;
 * Superman (id 2) owns Mars with moon Titan.
 */
public class PlanetDeleteApiTest extends ApiTestBase {

    private static final String DELETE_PLANET_PATH = "/planetarium/user/{ownerId}/planet/{identifier}";
    private static final String INVALID_NAME = "Invalid planet name";

    private static final int BATMAN_ID = 1;
    private static final int SUPERMAN_ID = 2;

    @Test
    @DisplayName("deletePlanet: Batman deletes his planet Earth, returns 204 and its moon Luna is deleted too (MOR5)")
    public void deletePlanet_deletesProperly() {
        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
        .when()
            .delete(DELETE_PLANET_PATH, BATMAN_ID, "Earth")
        .then()
            .statusCode(204);

        // Assert: the planet and its moon are both gone
        List<String> planets = planetNamesOfUser(BATMAN_ID, batmanSession);
        List<String> moons = moonNamesOfUser(BATMAN_ID, batmanSession);
        assertAll(
            () -> assertFalse(planets.contains("Earth"), "Earth still exists after deletion"),
            () -> assertFalse(moons.contains("Luna"), "Luna still exists after its planet was deleted (MOR5)"));
    }

    @Test
    @DisplayName("deletePlanet: Batman deletes Mars, which he does not own, returns 400 and Mars still exists")
    public void deletePlanet_badCredentials() {
        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
        .when()
            .delete(DELETE_PLANET_PATH, BATMAN_ID, "Mars")
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_NAME));

        // Assert: Superman still has Mars
        assertTrue(supermanPlanetNames().contains("Mars"), "Batman deleted Superman's planet Mars");
    }

    @Test
    @DisplayName("deletePlanet: Batman deletes Krypton, which does not exist, returns 400")
    public void deletePlanet_invalidPlanet() {
        given()
            .cookie(SESSION_COOKIE, batmanSession)
        .when()
            .delete(DELETE_PLANET_PATH, BATMAN_ID, "Krypton")
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_NAME));
    }

    // Expected defect KAN-103 (SR2): the API trusts the user id in the URL instead of the session, like KAN-61.
    @Test
    @DisplayName("KAN-103 deletePlanet (SR2): Batman is refused deleting Mars through Superman's URL (/user/2/planet/Mars)")
    public void deletePlanet_otherUserViaUrl_isRefused() {
        // Act: Batman's session, Superman's id in the URL
        Response response =
            given()
                .cookie(SESSION_COOKIE, batmanSession)
            .when()
                .delete(DELETE_PLANET_PATH, SUPERMAN_ID, "Mars");
        int status = response.statusCode();
        List<String> supermanPlanets = supermanPlanetNames();

        // Assert
        assertAll(
            () -> assertTrue(status == 401 || status == 403,
                    "Expected 401 or 403 but got " + status + " with body \"" + response.asString() + "\""),
            () -> assertTrue(supermanPlanets.contains("Mars"),
                    "Batman deleted Superman's planet Mars; Superman's planets: " + supermanPlanets));
    }

    @Test
    @DisplayName("deletePlanet (SR3): deleting Earth without a session returns 401")
    public void deletePlanet_noSession_returns401() {
        given()
        .when()
            .delete(DELETE_PLANET_PATH, BATMAN_ID, "Earth")
        .then()
            .statusCode(401);
    }

    private List<String> supermanPlanetNames() {
        String supermanSession = loginAndGetCookie(SUPERMAN_USERNAME, SUPERMAN_PASSWORD);
        return planetNamesOfUser(SUPERMAN_ID, supermanSession);
    }

    private static List<String> planetNamesOfUser(int userId, String session) {
        Planet[] planets =
            given()
                .cookie(SESSION_COOKIE, session)
            .when()
                .get("/planetarium/user/{ownerId}/planet", userId)
            .then()
                .statusCode(200)
                .extract()
                .as(Planet[].class);
        return Arrays.stream(planets).map(Planet::getPlanetName).toList();
    }

    private static List<String> moonNamesOfUser(int userId, String session) {
        Moon[] moons =
            given()
                .cookie(SESSION_COOKIE, session)
            .when()
                .get("/planetarium/user/{userId}/moon", userId)
            .then()
                .statusCode(200)
                .extract()
                .as(Moon[].class);
        return Arrays.stream(moons).map(Moon::getMoonName).toList();
    }
}
