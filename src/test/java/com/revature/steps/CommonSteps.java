package com.revature.steps;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static com.revature.TestRunner.*;

// SHARED FILE: steps every feature file uses. Agree on these with the team so nobody writes a duplicate.
public class CommonSteps {

    // Runs before EVERY scenario: the browser is shared, so clear the session to start logged out
    @Before
    public void startLoggedOut() {
        logOutOfBrowser();
    }

    // Cookies can only be cleared for the site the browser is on, so open the app first, then drop the session cookie
    public static void logOutOfBrowser() {
        driver.get(BASE_URL);
        driver.manage().deleteAllCookies();
    }

    @Given("the Planetarium database has been reset")
    public void the_planetarium_database_has_been_reset() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + "/reset"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Database reset failed: HTTP " + response.statusCode());
        }
    }

    @Given("the user is logged in as {string} with password {string}")
    public void the_user_is_logged_in_as_with_password(String username, String password) {
        loginPage.open();
        loginPage.login(username, password);
    }
}
