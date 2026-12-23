package com.revature.planetarium.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import io.restassured.http.ContentType;

/*
 * KAN-90: API integration tests (Rest Assured) for POST /register, run against
 * the RUNNING app at http://localhost:8080 (--environment test).
 *
 * Success is 201 with the message as the body, sent without JSON quotes.
 * Failure is 400 with a plain-text message. No session cookie is needed.
 * The username and password rows come from src/test/resources/test-data.
 */
@DisplayName("KAN-90 Register API integration tests")
class RegisterApiTest extends ApiTestBase {

    private static final String VALID_USERNAME = "Wonder_Woman";
    private static final String VALID_PASSWORD = "Diana1941";

    private static final String SUCCESS_BODY = "User created successfully";
    private static final String INVALID_USERNAME = "Invalid username";
    private static final String INVALID_PASSWORD = "Invalid password";

    // Positive tests

    @Test
    @DisplayName("POST /register with a valid new user returns 201 and the success message")
    void register_validUser_returns201AndSuccessMessage() {
        // Arrange
        Map<String, String> newUser = credentials(VALID_USERNAME, VALID_PASSWORD);

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(newUser)
        .when()
            .post("/register")
        .then()
            .statusCode(201)
            .contentType(ContentType.JSON)
            .body(equalTo(SUCCESS_BODY));
    }

    @Test
    @DisplayName("A newly registered user can log in and gets a session")
    void register_validUser_canLogIn() {
        // Arrange
        given()
            .contentType(ContentType.JSON)
            .body(credentials(VALID_USERNAME, VALID_PASSWORD))
        .when()
            .post("/register")
        .then()
            .statusCode(201);

        // Act
        String session = loginAndGetCookie(VALID_USERNAME, VALID_PASSWORD);

        // Assert
        assertNotNull(session, "Expected a session for the newly registered user");
    }

    @Test
    @DisplayName("SR1: the 201 response body does not contain the password")
    void register_validUser_doesNotReturnPassword() {
        // Arrange
        Map<String, String> newUser = credentials(VALID_USERNAME, VALID_PASSWORD);

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(newUser)
        .when()
            .post("/register")
        .then()
            .statusCode(201)
            .body(not(containsString(VALID_PASSWORD)));
    }

    // Negative tests (the CSV tests also cover the valid=true rows)

    @Test
    @DisplayName("POST /register with the taken username Batman returns 400 Invalid username")
    void register_duplicateUsername_returns400() {
        // Arrange: Batman is in the seed data
        Map<String, String> duplicate = credentials(BATMAN_USERNAME, VALID_PASSWORD);

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(duplicate)
        .when()
            .post("/register")
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_USERNAME));
    }

    @ParameterizedTest(name = "{2}: \"{0}\" valid={1}")
    @CsvFileSource(resources = "/test-data/usernames.csv", numLinesToSkip = 1, emptyValue = "")
    @DisplayName("POST /register accepts or refuses each username in usernames.csv")
    void register_usernameFromCsv_matchesExpectedResult(String username, boolean valid, String reason) {
        // Arrange
        Map<String, String> newUser = credentials(username, VALID_PASSWORD);
        int expectedStatus = valid ? 201 : 400;
        String expectedBody = valid ? SUCCESS_BODY : INVALID_USERNAME;

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(newUser)
        .when()
            .post("/register")
        .then()
            .statusCode(expectedStatus)
            .body(equalTo(expectedBody));
    }

    @ParameterizedTest(name = "{2}: \"{0}\" valid={1}")
    @CsvFileSource(resources = "/test-data/passwords.csv", numLinesToSkip = 1, emptyValue = "")
    @DisplayName("POST /register accepts or refuses each password in passwords.csv")
    void register_passwordFromCsv_matchesExpectedResult(String password, boolean valid, String reason) {
        // Arrange
        Map<String, String> newUser = credentials(VALID_USERNAME, password);
        int expectedStatus = valid ? 201 : 400;
        String expectedBody = valid ? SUCCESS_BODY : INVALID_PASSWORD;

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(newUser)
        .when()
            .post("/register")
        .then()
            .statusCode(expectedStatus)
            .body(equalTo(expectedBody));
    }

    @Test
    @DisplayName("POST /register with a password that starts with a digit returns 400 Invalid password")
    void register_passwordStartsWithDigit_returns400() {
        // Arrange
        // Service-layer defect from KAN-73; the DB constraint still blocks it at the API level.
        Map<String, String> newUser = credentials(VALID_USERNAME, "1Diana941");

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(newUser)
        .when()
            .post("/register")
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_PASSWORD));
    }

    @Test
    @DisplayName("POST /register with no password field returns 400 Invalid password")
    void register_missingPassword_returns400() {
        // Arrange
        Map<String, String> usernameOnly = Map.of("username", VALID_USERNAME);

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(usernameOnly)
        .when()
            .post("/register")
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_PASSWORD));
    }

    @Test
    @DisplayName("POST /register with no username field returns 400 Invalid username")
    void register_missingUsername_returns400() {
        // Arrange
        Map<String, String> passwordOnly = Map.of("password", VALID_PASSWORD);

        // Act + Assert
        given()
            .contentType(ContentType.JSON)
            .body(passwordOnly)
        .when()
            .post("/register")
        .then()
            .statusCode(400)
            .body(equalTo(INVALID_USERNAME));
    }

    private static Map<String, String> credentials(String username, String password) {
        return Map.of("username", username, "password", password);
    }
}
