package com.revature.planetarium.api;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.sessionId;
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

import com.revature.planetarium.service.moon.MoonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import com.revature.planetarium.entities.Moon;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class MoonDeleteApiTest extends ApiTestBase {
    //test case for both can delete your own moon and can try to delete someone else's moon
    //status always 204 for deletion???

    //info here for testing being able to delete multiple given items

    private static final String DELETE_PATH="/planetarium/moon/";

    private static final int BATMAN_ID = 1;
    private static final int SUPERMAN_ID = 2;

    private static final int EARTH_ID = 1;
    private static final int MARS_ID = 2;





    @Test
    @DisplayName("moon deleted from planetarium:Happy path")
    public void deleteMoon_happyPath(){
        //prior actions
        //rest assured response for delete method
        given()//specs
                .contentType(ContentType.JSON)
                //.body(moon)
                .cookie(SESSION_COOKIE,batmanSession)
                .when()//act


                .delete(DELETE_PATH+"Moon")

                .then()
                //.statusCode(204)
        ;//assert
        //make checks if there
        List<String> moonThere=moonNamesOfUser(BATMAN_ID,batmanSession);
        assertFalse(moonThere.contains("moon"),"Moon still present in the planetarium after attempting deletion");
    }

    @Test
    @DisplayName("attempts to delete moon owned by other person, should fail+reveal defect")
    public void deleteMoon_otherPersonsMoon(){
        //someone else tries to delete, then signed in man attempts to view, should intentionally fail
        String identifier="identifier:titan";
        Map<String,Object> titanMoon=moonBody("titan",MARS_ID);//find titan planet id
        //attempt to delete titan from batman
        given()
                .contentType(ContentType.JSON)
                //.body(titanMoon)
                .cookie(SESSION_COOKIE,batmanSession)

                .when()
                .delete(DELETE_PATH+"Titan")
                .then()
                //.statusCode(204)
        ;
        //make a delete request here with one of the
        //change users to superman??
        //superman tries to find given items
        String SupermanSession=loginAndGetCookie(SUPERMAN_USERNAME,SUPERMAN_PASSWORD);
        List<String> moonFound=moonNamesOfUser(SUPERMAN_ID,SupermanSession);
        assertTrue(moonFound.contains("titan"),"Superman list does not contain titan:Batman deleted superman's moon");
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

    private static Map<String, Object> moonBody(String name, int planetId) {
        return Map.of("moonName", name, "ownerId", planetId);
    }

}
