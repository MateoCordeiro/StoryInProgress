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
public class PlanetDeleteApiTest extends ApiTestBase {
//test case for deleting planet, both owned and unowned
    private static final String DELETE_PLANET_PATH="/planetarium/user/{UserId}/planet";
    //credential variable?

    @Test()
    @DisplayName("deletePlanet:deletes the planet with correct credentials:Happy Path")
    public void deletePlanet_deletesProperly(){

    }

    @Test()
    @DisplayName("deletePlanet:User attempts to delete planet they dont own")
    public void deletePlanet_badCredentials(){

    }

    @Test()
    @DisplayName("deletePlanet:User attempts to delete planet that doesnt exist")
    public void deletePlanet_invalidPlanet(){

    }
}
