package com.revature.planetarium.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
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

import com.revature.planetarium.entities.Moon;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

/*
 * KAN-91: API integration tests (Rest Assured) for
 *   POST /planetarium/planet/{planetId}/moon
 * run against the RUNNING app at http://localhost:8080 (--environment test).
 *
 * Seed data after POST /reset: Batman (id 1) owns Earth (planet id 1) with moon
 * Luna; Superman (id 2) owns Mars (planet id 2) with moon Titan. Requests are
 * sent as Batman unless a test says otherwise.
 * Note: a moon's "ownerId" in the JSON is its PLANET id.
 * Success is 201. Failure is 400 with a plain-text message.
 *
 * Tests marked "Expected defect" are EXPECTED TO FAIL until the defect is
 * fixed. Do not disable them or change their expectations.
 */
@DisplayName("KAN-91 Create moon API integration tests")
class MoonCreateApiTest extends ApiTestBase {

    private static final String CREATE_PATH = "/planetarium/planet/{planetId}/moon";
    private static final String VALID_NAME = "Phobos";
    private static final int EARTH_ID = 1;
    private static final int MARS_ID = 2;

    private static final String INVALID_NAME = "Invalid moon name";
    private static final String INVALID_PLANET = "Invalid planet identifier";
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
    @DisplayName("POST a valid moon without an image returns 201, and the moon is in Batman's moon list")
    void createMoon_validWithoutImage_returns201AndIsListed() {
        // Arrange
        Map<String, Object> moon = moonBody(VALID_NAME, EARTH_ID);

        // Act
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(moon)
        .when()
            .post(CREATE_PATH, EARTH_ID)
        .then()
            .statusCode(201);

        // Assert
        List<String> names = moonNamesOfUser(1, batmanSession);
        assertTrue(names.contains(VALID_NAME), "Expected " + VALID_NAME + " in Batman's moons, got " + names);
    }

    @Test
    @DisplayName("POST a valid moon with a PNG image returns 201")
    void createMoon_pngImage_returns201() {
        // Arrange
        Map<String, Object> moon = moonBodyWithImage(PNG_IMAGE);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(moon)
        .when()
            .post(CREATE_PATH, EARTH_ID)
        .then()
            .statusCode(201);
    }

    @Test
    @DisplayName("POST a valid moon with a JPEG image returns 201")
    void createMoon_jpegImage_returns201() {
        // Arrange
        Map<String, Object> moon = moonBodyWithImage(JPEG_IMAGE);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(moon)
        .when()
            .post(CREATE_PATH, EARTH_ID)
        .then()
            .statusCode(201);
    }

    // Negative tests: name (the CSV test also covers the valid=true rows)

    @ParameterizedTest(name = "{2}: \"{0}\" valid={1}")
    @CsvFileSource(resources = "/test-data/moon-names.csv", numLinesToSkip = 1, emptyValue = "")
    @DisplayName("POST accepts or refuses each name in moon-names.csv")
    void createMoon_nameFromCsv_matchesExpectedResult(String name, boolean valid, String reason) {
        // Arrange
        Map<String, Object> moon = moonBody(name, EARTH_ID);

        // Act
        Response response =
            given()
                .cookie(SESSION_COOKIE, batmanSession)
                .contentType(ContentType.JSON)
                .body(moon)
            .when()
                .post(CREATE_PATH, EARTH_ID);

        // Assert
        assertEquals(valid ? 201 : 400, response.statusCode());
        if (!valid) {
            assertEquals(INVALID_NAME, response.asString());
        }
    }

    @Test
    @DisplayName("KAN-98: POST with no moonName field returns 400 Invalid moon name")
    void createMoon_missingName_returns400() {
        // Expected defect KAN-98: the missing name is not handled as "Invalid moon name".
        // Arrange
        Map<String, Object> noName = Map.of("ownerId", EARTH_ID);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(noName)
        .when()
            .post(CREATE_PATH, EARTH_ID)
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_NAME));
    }

    // Negative tests: image

    @Test
    @DisplayName("POST with a GIF image returns 400 Invalid file type")
    void createMoon_gifImage_returns400() {
        // Arrange
        Map<String, Object> moon = moonBodyWithImage(GIF_IMAGE);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(moon)
        .when()
            .post(CREATE_PATH, EARTH_ID)
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_FILE_TYPE));
    }

    @Test
    @DisplayName("KAN-97: POST with a truncated image (FF D8) returns 400 Invalid file type")
    void createMoon_truncatedImage_returns400() {
        // Expected defect KAN-97: the image check reads past the end of short image data.
        // Arrange
        Map<String, Object> moon = moonBodyWithImage(TRUNCATED_IMAGE);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(moon)
        .when()
            .post(CREATE_PATH, EARTH_ID)
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_FILE_TYPE));
    }

    // Negative tests: planet

    @Test
    @DisplayName("KAN-96/KAN-99: POST to nonexistent planet 99 returns 400 Invalid planet identifier")
    void createMoon_nonexistentPlanet_returns400() {
        // Expected defect KAN-96/KAN-99: the spec's "Invalid planet identifier" is never returned.
        // Arrange
        Map<String, Object> moon = moonBody(VALID_NAME, 99);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(moon)
        .when()
            .post(CREATE_PATH, 99)
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_PLANET));
    }

    @Test
    @DisplayName("KAN-100: POST with URL planet 1 but body ownerId 2 returns 400 Invalid planet identifier and adds no moon to Mars")
    void createMoon_planetMismatch_returns400() {
        // Expected defect KAN-100: the app ignores the planet id in the URL and uses only the body's ownerId.
        // Arrange
        Map<String, Object> moon = moonBody(VALID_NAME, MARS_ID);

        // Act
        Response response =
            given()
                .cookie(SESSION_COOKIE, batmanSession)
                .contentType(ContentType.JSON)
                .body(moon)
            .when()
                .post(CREATE_PATH, EARTH_ID);

        // Assert: Mars is Superman's only planet, so his moon list shows whether the moon landed there
        String supermanSession = loginAndGetCookie(SUPERMAN_USERNAME, SUPERMAN_PASSWORD);
        List<String> supermansMoons = moonNamesOfUser(2, supermanSession);
        assertAll(
            () -> assertEquals(400, response.statusCode()),
            () -> assertEquals(INVALID_PLANET, response.asString()),
            () -> assertFalse(supermansMoons.contains(VALID_NAME),
                    "Mars must not gain " + VALID_NAME + ", got " + supermansMoons));
    }

    // Negative tests: access

    @Test
    @DisplayName("POST without a session returns 401")
    void createMoon_noSession_returns401() {
        // Arrange: no cookie
        Map<String, Object> moon = moonBody(VALID_NAME, EARTH_ID);

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(moon)
        .when()
            .post(CREATE_PATH, EARTH_ID)
        .then()
            .statusCode(401);
    }

    @Test
    @DisplayName("KAN-64/KAN-96 (SR2): Batman is refused when creating a moon on Superman's planet Mars")
    void createMoon_otherUsersPlanet_isRefused() {
        // Expected defect KAN-64/KAN-96: the app never checks that the planet belongs to the logged-in user.
        // Arrange
        Map<String, Object> moon = moonBody(VALID_NAME, MARS_ID);

        // Act + Assert
        given()
            .cookie(SESSION_COOKIE, batmanSession)
            .contentType(ContentType.JSON)
            .body(moon)
        .when()
            .post(CREATE_PATH, MARS_ID)
        .then()
            .statusCode(anyOf(is(401), is(403)));
    }

    private static Map<String, Object> moonBody(String name, int planetId) {
        return Map.of("moonName", name, "ownerId", planetId);
    }

    private static Map<String, Object> moonBodyWithImage(String base64Image) {
        return Map.of("moonName", VALID_NAME, "ownerId", EARTH_ID, "imageData", base64Image);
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

    private static String base64(int... values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) values[i];
        }
        return Base64.getEncoder().encodeToString(bytes);
    }
}
