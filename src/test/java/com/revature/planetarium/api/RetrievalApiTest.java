package com.revature.planetarium.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.revature.planetarium.entities.Planet;

import io.restassured.http.ContentType;

/*
 * KAN-85: API integration tests (Rest Assured) for the retrieval endpoints
 *   GET /planetarium/user/{ownerId}/planet
 *   GET /planetarium/user/{userId}/moon
 * run against the RUNNING app at http://localhost:8080 (--environment test).
 *
 * Seed data after POST /reset: Batman (id 1) owns Earth (planetId 1) with moon
 * Luna (moonId 1); Superman (id 2) owns Mars with moon Titan.
 * Note: a moon's "ownerId" in the JSON is its PLANET id.
 *
 * The two KAN-61 tests at the bottom are EXPECTED TO FAIL until the known SR2
 * defect is fixed. Do not disable them: they are the evidence for KAN-61.
 */
@DisplayName("KAN-85 Retrieval API integration tests")
class RetrievalApiTest extends ApiTestBase {

    private static final String LOGIN_PAGE_TITLE = "<title>Planetarium Login</title>";
    private static final String LOGIN_FORM = "id=\"loginForm\"";

    // GET /planetarium/user/{ownerId}/planet

    @Test
    @DisplayName("GET /user/1/planet as Batman returns 200 and his one planet, Earth")
    void getPlanets_ownUser_returnsEarth() {
        // Arrange: Batman's session from ApiTestBase

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
        .when()
            .get("/planetarium/user/{ownerId}/planet", 1)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("$", hasSize(1))
            .body("[0].planetId", equalTo(1))
            .body("[0].planetName", equalTo("Earth"))
            .body("[0].ownerId", equalTo(1))
            .body("[0].imageData", notNullValue());
    }

    @Test
    @DisplayName("GET /user/1/planet as Batman deserializes to exactly one Planet object, Earth")
    void getPlanets_ownUser_bodyMapsToPlanetObjects() {
        // Arrange: Batman's session from ApiTestBase

        // Act
        Planet[] planets =
            given()
                .cookie(SESSION_COOKIE, batmanSession)
            .when()
                .get("/planetarium/user/{ownerId}/planet", 1)
            .then()
                .statusCode(200)
                .extract()
                .as(Planet[].class);

        // Assert
        assertEquals(1, planets.length);
        Planet earth = planets[0];
        assertEquals(1, earth.getPlanetId());
        assertEquals("Earth", earth.getPlanetName());
        assertEquals(1, earth.getOwnerId());
        assertNotNull(earth.getImageData(), "Expected Earth to have image data");
    }

    @Test
    @DisplayName("GET /user/1/planet without a session (SR3) returns 401 and the login page")
    void getPlanets_noSession_returns401AndLoginPage() {
        // Arrange: no cookie

        // Act
        String body =
            given()
            .when()
                .get("/planetarium/user/{ownerId}/planet", 1)
            .then()
                .statusCode(401)
                .extract()
                .asString();

        // Assert
        assertTrue(body.contains(LOGIN_PAGE_TITLE), "Expected the login page HTML");
        assertTrue(body.contains(LOGIN_FORM), "Expected the login form");
        assertFalse(body.contains("Earth"), "Planet data must not be returned without a session");
    }

    // GET /planetarium/user/{userId}/moon

    @Test
    @DisplayName("GET /user/1/moon as Batman returns 200 and his one moon, Luna (ownerId = planet 1)")
    void getMoons_ownUser_returnsLuna() {
        // Arrange: Batman's session from ApiTestBase

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
        .when()
            .get("/planetarium/user/{userId}/moon", 1)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("$", hasSize(1))
            .body("[0].moonName", equalTo("Luna"))
            .body("[0].ownerId", equalTo(1));
    }

    @Test
    @DisplayName("GET /user/1/moon without a session (SR3) returns 401 and the login page")
    void getMoons_noSession_returns401AndLoginPage() {
        // Arrange: no cookie

        // Act
        String body =
            given()
            .when()
                .get("/planetarium/user/{userId}/moon", 1)
            .then()
                .statusCode(401)
                .extract()
                .asString();

        // Assert
        assertTrue(body.contains(LOGIN_PAGE_TITLE), "Expected the login page HTML");
        assertTrue(body.contains(LOGIN_FORM), "Expected the login form");
        assertFalse(body.contains("Luna"), "Moon data must not be returned without a session");
    }

    // SR2 cross-user checks: KAN-61 (known SR2 defect), EXPECTED TO FAIL.
    // Batman must not be able to read Superman's planets or moons.

    @Test
    @DisplayName("KAN-61 (known SR2 defect): Batman is refused Superman's planets (GET /user/2/planet)")
    void getPlanets_otherUser_isRefused() {
        // Arrange: logged in as Batman (id 1), asking for user 2's planets

        // Act
        String body =
            given()
                .cookie(SESSION_COOKIE, batmanSession)
            .when()
                .get("/planetarium/user/{ownerId}/planet", 2)
            .then()
                .statusCode(anyOf(is(401), is(403)))
                .extract()
                .asString();

        // Assert
        assertFalse(body.contains("Mars"), "Superman's planet Mars must not be returned to Batman");
    }

    @Test
    @DisplayName("KAN-61 (known SR2 defect): Batman is refused Superman's moons (GET /user/2/moon)")
    void getMoons_otherUser_isRefused() {
        // Arrange: logged in as Batman (id 1), asking for user 2's moons

        // Act
        String body =
            given()
                .cookie(SESSION_COOKIE, batmanSession)
            .when()
                .get("/planetarium/user/{userId}/moon", 2)
            .then()
                .statusCode(anyOf(is(401), is(403)))
                .extract()
                .asString();

        // Assert
        assertFalse(body.contains("Titan"), "Superman's moon Titan must not be returned to Batman");
    }
}
