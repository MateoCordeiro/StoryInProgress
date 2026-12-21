package com.revature.planetarium.api;

import com.revature.planetarium.entities.User;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.containsString;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import io.restassured.response.Response;
import static org.junit.jupiter.api.Assertions.assertFalse;
import io.restassured.response.Response;

@DisplayName("Login API integration tests")
class AuthenticationApiTest extends ApiTestBase {

    // POST /login

    @Test
    @DisplayName("POST /login with valid Batman credentials returns 200 and user information")
    void login_validBatmanCredentials_returns200() {

        // Arrange
        User credentials = new User();
        credentials.setUsername(BATMAN_USERNAME);
        credentials.setPassword(BATMAN_PASSWORD);

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("username", equalTo(BATMAN_USERNAME))
                .body("password", nullValue());
    }

    @Test
    @DisplayName("POST /login with valid Superman credentials returns 200 and user information")
    void login_validSupermanCredentials_returns200() {

        // Arrange
        User credentials = new User();
        credentials.setUsername(SUPERMAN_USERNAME);
        credentials.setPassword(SUPERMAN_PASSWORD);

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("username", equalTo(SUPERMAN_USERNAME))
                .body("password", nullValue());
    }

    @Test
    @DisplayName("POST /login with invalid username returns 400 and Invalid credentials")
    void login_invalidUsername_returns400() {

        // Arrange
        User credentials = new User();
        credentials.setUsername("UnknownUser");
        credentials.setPassword(BATMAN_PASSWORD);

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /login with invalid password returns 400 and Invalid credentials")
    void login_invalidPassword_returns400() {

        // Arrange
        User credentials = new User();
        credentials.setUsername(BATMAN_USERNAME);
        credentials.setPassword("WrongPassword");

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /login with invalid username and password returns 400")
    void login_invalidUsernameAndPassword_returns400() {

        // Arrange
        User credentials = new User();
        credentials.setUsername("UnknownUser");
        credentials.setPassword("WrongPassword");

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /login with empty username returns 400")
    void login_emptyUsername_returns400() {

        // Arrange
        User credentials = new User();
        credentials.setUsername("");
        credentials.setPassword(BATMAN_PASSWORD);

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /login with empty password returns 400")
    void login_emptyPassword_returns400() {

        // Arrange
        User credentials = new User();
        credentials.setUsername(BATMAN_USERNAME);
        credentials.setPassword("");

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /login with empty username and password returns 400")
    void login_emptyUsernameAndPassword_returns400() {

        // Arrange
        User credentials = new User();
        credentials.setUsername("");
        credentials.setPassword("");

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }


    // Session and Authentication

    private static final String LOGIN_PAGE_TITLE = "<title>Planetarium Login</title>";

    @Test
    @DisplayName("POST /login with valid credentials creates a JSESSIONID cookie")
    void login_validCredentials_createsSession() {

        // Arrange
        User credentials = new User();
        credentials.setUsername(BATMAN_USERNAME);
        credentials.setPassword(BATMAN_PASSWORD);

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(200)
                .cookie(SESSION_COOKIE, notNullValue());
    }

    @Test
    @DisplayName("GET protected endpoint without a session returns 401 and login page")
    void authentication_noSession_returns401() {

        // Act + Assert
        given()
        .when()
                .get("/planetarium/user/{ownerId}/planet", 1)
        .then()
                .statusCode(401)
                .contentType(ContentType.HTML)
                .body(containsString(LOGIN_PAGE_TITLE));
    }

    @Test
    @DisplayName("GET protected endpoint with valid session returns 200")
    void authentication_validSession_returns200() {

        // Act + Assert
        given()
                .cookie(SESSION_COOKIE, batmanSession)
        .when()
                .get("/planetarium/user/{ownerId}/planet", 1)
        .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("GET protected endpoint with invalid session returns 401")
    void authentication_invalidSession_returns401() {

        // Act + Assert
        given()
                .cookie(SESSION_COOKIE, "invalid-session-id")
        .when()
                .get("/planetarium/user/{ownerId}/planet", 1)
        .then()
                .statusCode(401)
                .contentType(ContentType.HTML)
                .body(containsString(LOGIN_PAGE_TITLE));
    }

    @Test
    @DisplayName("POST /logout with valid session returns 401 and Logged out")
    void logout_validSession_returns401() {

        // Act + Assert
        given()
                .cookie(SESSION_COOKIE, batmanSession)
        .when()
                .post("/logout")
        .then()
                .statusCode(401)
                .contentType(ContentType.JSON)
                .body(equalTo("Logged out"));
    }

    @Test
    @DisplayName("GET protected endpoint after logout returns 401")
    void authentication_afterLogout_returns401() {

        // Arrange: Use Batman's session from ApiTestBase
        given()
                .cookie(SESSION_COOKIE, batmanSession)
        .when()
                .post("/logout")
        .then()
                .statusCode(401)
                .body(equalTo("Logged out"));

        // Act + Assert: Attempt to reuse the invalidated session
        given()
                .cookie(SESSION_COOKIE, batmanSession)
        .when()
                .get("/planetarium/user/{ownerId}/planet", 1)
        .then()
                .statusCode(401)
                .body(containsString(LOGIN_PAGE_TITLE));
    }



    // Login Request Validation

    @Test
    @DisplayName("POST /login with missing username returns 400")
    void login_missingUsername_returns400() {

        // Arrange
        String credentials = """
            {
                "password": "Iamthenight1939"
            }
            """;

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /login with missing password returns 400")
    void login_missingPassword_returns400() {

        // Arrange
        String credentials = """
            {
                "username": "Batman"
            }
            """;

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /login with null username and password returns 400")
    void login_nullUsernameAndPassword_returns400() {

        // Arrange
        String credentials = """
            {
                "username": null,
                "password": null
            }
            """;

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /login with null username returns 400")
    void login_nullUsername_returns400() {

        // Arrange
        String credentials = """
            {
                "username": null,
                "password": "Iamthenight1939"
            }
            """;

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
         .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("POST /login with null password returns 400")
    void login_nullPassword_returns400() {

        // Arrange
        String credentials = """
            {
                "username": "Batman",
                "password": null
            }
            """;

        // Act + Assert
        given()
                .contentType(ContentType.JSON)
                .body(credentials)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .contentType(ContentType.TEXT)
                .body(equalTo("Invalid credentials"));
    }

    @Test
    @DisplayName("GET /planetarium without a session redirects to login")
    void authentication_noSession_accessPlanetarium_redirectsToLogin() {

        // Arrange

        // Act & Assert
        given()
                .when()
                .get("/planetarium")
                .then()
                .statusCode(401);
    }

    @Test
    @DisplayName("GET /planetarium with an invalid session redirects to login")
    void authentication_invalidSession_accessPlanetarium_redirectsToLogin() {

        // Arrange
        String invalidSession = "invalid-session-id";

        // Act & Assert
        given()
                .cookie(SESSION_COOKIE, invalidSession)
                .when()
                .get("/planetarium")
                .then()
                .statusCode(401);
    }


    @Test
    @DisplayName("GET /planetarium using an existing session after client disconnect")
    void authentication_existingSessionAfterDisconnect_accessPlanetarium() {

        // Arrange
        String existingSession = batmanSession;

        // Simulate a new client request using the existing session.
        // No logout or session reset occurs.

        // Act
        Response response =
                given()
                        .cookie(SESSION_COOKIE, existingSession)
                        .redirects().follow(false)
                        .when()
                        .get("/planetarium");

        // Assert / Diagnostic output
        System.out.println("Status: " + response.statusCode());
        System.out.println("Location: " + response.getHeader("Location"));
        System.out.println("Content-Type: " + response.getContentType());
        System.out.println("Response Body:");
        System.out.println(response.getBody().asString());

    }

    // Demonstrates bug found in previous testing, now available for regression testing
    // This bug is tied to KAN-85 (Login as Null user) in Jira
    // This test checks whether the application properly handles a previously authenticated session
    // when the client no longer has its user identity stored in sessionStorage (such as after closing
    // and reopening the browser). Although the server may still recognize the existing session cookie,
    // the application must not display the authenticated home page with a null user identity.
    // We are testing this to catch a session-management bug where /planetarium allows access without
    // properly validating the user's identity, potentially leaving the application in an invalid
    // authentication state.

    @Test
    @DisplayName("KAN-85 (known defect) GET /planetarium with missing user identity must not display null user")
    void authentication_missingUserIdentity_doesNotDisplayNullUser() {

        // Arrange
        String existingSession = batmanSession;

        // Act
        Response response =
                given()
                        .cookie(SESSION_COOKIE, existingSession)
                        .redirects().follow(false)
                        .when()
                        .get("/planetarium");

        // Assert
        response.then()
                .statusCode(not(equalTo(200)));

        assertFalse(response.getBody().asString()
                .contains("Welcome to the Home Page null"));
    }


}