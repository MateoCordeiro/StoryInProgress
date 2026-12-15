package com.revature.planetarium.api;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import com.revature.planetarium.entities.User;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;

/**
 * Base class for API integration tests against the RUNNING Planetarium app.
 *
 * Before all tests: points Rest Assured at http://localhost:8080 and fails fast
 * if the app isn't reachable. Before each test: POST /reset to restore the seed
 * data, then logs in as Batman and keeps his JSESSIONID in {@link #batmanSession}.
 */
public abstract class ApiTestBase {

    protected static final String BASE_URI = "http://localhost:8080";
    protected static final String SESSION_COOKIE = "JSESSIONID";

    protected static final String BATMAN_USERNAME = "Batman";
    protected static final String BATMAN_PASSWORD = "Iamthenight1939";
    protected static final String SUPERMAN_USERNAME = "Superman";
    protected static final String SUPERMAN_PASSWORD = "Iamop1938";

    /** Batman's JSESSIONID, refreshed before every test. */
    protected String batmanSession;

    @BeforeAll
    static void configureRestAssured() {
        RestAssured.baseURI = BASE_URI;
        assertAppIsReachable();
    }

    @BeforeEach
    void resetAndLogInAsBatman() {
        given()
        .when()
            .post("/reset")
        .then()
            .statusCode(200);

        batmanSession = loginAndGetCookie(BATMAN_USERNAME, BATMAN_PASSWORD);
    }

    /**
     * Logs in with the given credentials and returns the JSESSIONID cookie value.
     */
    protected String loginAndGetCookie(String username, String password) {
        User credentials = new User();
        credentials.setUsername(username);
        credentials.setPassword(password);

        String session =
            given()
                .contentType(ContentType.JSON)
                .body(credentials)
            .when()
                .post("/login")
            .then()
                .statusCode(200)
                .extract()
                .cookie(SESSION_COOKIE);

        assertNotNull(session, "POST /login did not set a " + SESSION_COOKIE + " cookie for " + username);
        return session;
    }

    private static void assertAppIsReachable() {
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(BASE_URI + "/").toURL().openConnection();
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            connection.getResponseCode();
            connection.disconnect();
        } catch (IOException e) {
            fail("Planetarium is not reachable at " + BASE_URI
                    + ". Start the Planetarium with --environment test on port 8080. (" + e.getMessage() + ")");
        }
    }
}
