package com.revature.planetarium.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import com.revature.planetarium.entities.Planet;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

/*
 * KAN-91: API integration tests (Rest Assured) for
 *   POST /planetarium/user/{ownerId}/planet
 * run against the RUNNING app at http://localhost:8080 (--environment test).
 *
 * Seed data after POST /reset: Batman (id 1) owns Earth (planet id 1) with moon
 * Luna; Superman (id 2) owns Mars (planet id 2) with moon Titan. Requests are
 * sent as Batman unless a test says otherwise.
 * Success is 201. Failure is 400 with a plain-text message.
 *
 * Tests marked "Expected defect" are EXPECTED TO FAIL until the defect is
 * fixed. Do not disable them or change their expectations.
 */
@DisplayName("KAN-91 Create planet API integration tests")
class PlanetCreateApiTest extends ApiTestBase {

    private static final String CREATE_PATH = "/planetarium/user/{ownerId}/planet";
    private static final String VALID_NAME = "Krypton";
    private static final int BATMAN_ID = 1;
    private static final int SUPERMAN_ID = 2;

    private static final String INVALID_NAME = "Invalid planet name";
    private static final String INVALID_OWNER = "Invalid owner identifier";
    private static final String INVALID_FILE_TYPE = "Invalid file type";

    // 8-byte PNG header + 4 extra bytes
    private static final String PNG_IMAGE = base64(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3, 4);
    // FF D8 FF E0 + 4 extra bytes
    private static final String JPEG_IMAGE = base64(0xFF, 0xD8, 0xFF, 0xE0, 1, 2, 3, 4);
    // "GIF89a" + 2 extra bytes
    private static final String GIF_IMAGE = base64('G', 'I', 'F', '8', '9', 'a', 1, 2);
    // Only the first 2 bytes of the JPEG header
    private static final String TRUNCATED_IMAGE = base64(0xFF, 0xD8);

    // Positive tests

    @Test
    @DisplayName("POST a valid planet without an image returns 201, and the planet is in Batman's planet list")
    void createPlanet_validWithoutImage_returns201AndIsListed() {
        // Arrange
        Map<String, Object> planet = planetBody(VALID_NAME, BATMAN_ID);

        // Act
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(planet)
        .when()
            .post(CREATE_PATH, BATMAN_ID)
        .then()
            .statusCode(201);

        // Assert
        List<String> names = planetNamesOfUser(1, batmanSession);
        assertTrue(names.contains(VALID_NAME), "Expected " + VALID_NAME + " in Batman's planets, got " + names);
    }

    @Test
    @DisplayName("POST a valid planet with a PNG image returns 201")
    void createPlanet_pngImage_returns201() {
        // KAN-62 check: if this passes, the API accepts PNG and the PNG bug is front-end only.
        // Arrange
        Map<String, Object> planet = planetBodyWithImage(PNG_IMAGE);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(planet)
        .when()
            .post(CREATE_PATH, BATMAN_ID)
        .then()
            .statusCode(201);
    }

    @Test
    @DisplayName("POST a valid planet with a JPEG image returns 201")
    void createPlanet_jpegImage_returns201() {
        // Arrange
        Map<String, Object> planet = planetBodyWithImage(JPEG_IMAGE);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(planet)
        .when()
            .post(CREATE_PATH, BATMAN_ID)
        .then()
            .statusCode(201);
    }

    // Negative tests: name (the CSV test also covers the valid=true rows)

    @ParameterizedTest(name = "{2}: \"{0}\" valid={1}")
    @CsvFileSource(resources = "/test-data/planet-names.csv", numLinesToSkip = 1, emptyValue = "")
    @DisplayName("POST accepts or refuses each name in planet-names.csv")
    void createPlanet_nameFromCsv_matchesExpectedResult(String name, boolean valid, String reason) {
        // Arrange
        Map<String, Object> planet = planetBody(name, BATMAN_ID);

        // Act
        Response response =
            given()
                .cookie(SESSION_COOKIE, batmanSession)
                .contentType(ContentType.JSON)
                .body(planet)
            .when()
                .post(CREATE_PATH, BATMAN_ID);

        // Assert
        assertEquals(valid ? 201 : 400, response.statusCode());
        if (!valid) {
            assertEquals(INVALID_NAME, response.asString());
        }
    }

    @Test
    @DisplayName("KAN-94: POST with no planetName field returns 400 Invalid planet name")
    void createPlanet_missingName_returns400() {
        // Expected defect KAN-94: the missing name is not handled as "Invalid planet name".
        // Arrange
        Map<String, Object> noName = Map.of("ownerId", BATMAN_ID);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(noName)
        .when()
            .post(CREATE_PATH, BATMAN_ID)
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_NAME));
    }

    // Negative tests: image

    @Test
    @DisplayName("POST with a GIF image returns 400 Invalid file type")
    void createPlanet_gifImage_returns400() {
        // Arrange
        Map<String, Object> planet = planetBodyWithImage(GIF_IMAGE);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(planet)
        .when()
            .post(CREATE_PATH, BATMAN_ID)
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_FILE_TYPE));
    }

    @Test
    @DisplayName("KAN-93: POST with a truncated image (FF D8) returns 400 Invalid file type")
    void createPlanet_truncatedImage_returns400() {
        // Expected defect KAN-93: the image check reads past the end of short image data.
        // Arrange
        Map<String, Object> planet = planetBodyWithImage(TRUNCATED_IMAGE);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(planet)
        .when()
            .post(CREATE_PATH, BATMAN_ID)
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_FILE_TYPE));
    }

    // Negative tests: owner

    @Test
    @DisplayName("POST with URL owner 1 but body ownerId 2 returns 400 Invalid owner identifier")
    void createPlanet_ownerMismatch_returns400() {
        // Arrange
        Map<String, Object> planet = planetBody(VALID_NAME, SUPERMAN_ID);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(planet)
        .when()
            .post(CREATE_PATH, BATMAN_ID)
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_OWNER));
    }

    // Negative tests: access

    @Test
    @DisplayName("POST without a session returns 401")
    void createPlanet_noSession_returns401() {
        // Arrange: no cookie
        Map<String, Object> planet = planetBody(VALID_NAME, BATMAN_ID);

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(planet)
        .when()
            .post(CREATE_PATH, BATMAN_ID)
        .then()
            .statusCode(401);
    }

    @Test
    @DisplayName("KAN-64 (SR2): Batman is refused when creating a planet for Superman")
    void createPlanet_otherUser_isRefused() {
        // Expected defect KAN-64: the app never checks that the URL's owner is the logged-in user.
        // Arrange
        Map<String, Object> planet = planetBody(VALID_NAME, SUPERMAN_ID);

        // Act
        Response response =
            given()
                .cookie(SESSION_COOKIE, batmanSession)
                .contentType(ContentType.JSON)
                .body(planet)
            .when()
                .post(CREATE_PATH, SUPERMAN_ID);

        // Assert
        String supermanSession = loginAndGetCookie(SUPERMAN_USERNAME, SUPERMAN_PASSWORD);
        List<String> supermansPlanets = planetNamesOfUser(SUPERMAN_ID, supermanSession);
        assertAll(
            () -> assertTrue(List.of(401, 403).contains(response.statusCode()),
                    "Expected 401 or 403, got " + response.statusCode()),
            () -> assertFalse(supermansPlanets.contains(VALID_NAME),
                    "Superman's planets must not gain " + VALID_NAME + ", got " + supermansPlanets));
    }

    private static Map<String, Object> planetBody(String name, int ownerId) {
        return Map.of("planetName", name, "ownerId", ownerId);
    }

    private static Map<String, Object> planetBodyWithImage(String base64Image) {
        return Map.of("planetName", VALID_NAME, "ownerId", BATMAN_ID, "imageData", base64Image);
    }

    private static List<String> planetNamesOfUser(int userId, String session) {
        Planet[] planets =
            given()
                .cookie(SESSION_COOKIE, session)
            .when()
                .get("/planetarium/user/{userId}/planet", userId)
            .then()
                .statusCode(200)
                .extract()
                .as(Planet[].class);
        return Arrays.stream(planets).map(Planet::getPlanetName).toList();
    }

    private static String base64(int... values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) values[i];
        }
        return Base64.getEncoder().encodeToString(bytes);
    }
}
