package com.revature.planetarium.repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.repository.moon.MoonDaoImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.revature.planetarium.entities.Planet;
import com.revature.planetarium.repository.planet.PlanetDao;
import com.revature.planetarium.repository.planet.PlanetDaoImp;

import static org.junit.jupiter.api.Assertions.*;

/*
 * KAN-76: Repository integration tests for PlanetDao.readPlanet and
 * PlanetDao.readPlanetsByOwner, run against a real SQLite database
 * (target/planetarium-test.db) reset to the seed data before every test.
 *
 * Seed data: users Batman (id 1), Superman (id 2);
 *            planets Earth (id 1, ownerId 1), Mars (id 2, ownerId 2), both with images.
 */
@DisplayName("KAN-76 PlanetDao integration tests")
class PlanetDaoTest extends RepositoryTestBase {

    private PlanetDao planetDao;

    @BeforeEach
    void setUp() {
        planetDao = new PlanetDaoImp();
    }

    // readPlanet

    @Test
    @DisplayName("readPlanet: existing name 'Earth' returns the seeded Earth planet")
    void readPlanet_existingName_returnsPlanet() throws SQLException {
        // Arrange
        String planetName = "Earth";

        // Act
        Optional<Planet> result = planetDao.readPlanet(planetName);

        // Assert
        assertTrue(result.isPresent(), "Expected Earth to be found");
        Planet earth = result.get();
        assertEquals(1, earth.getPlanetId());
        assertEquals("Earth", earth.getPlanetName());
        assertEquals(1, earth.getOwnerId());
        assertNotNull(earth.getImageData(), "Expected Earth to have image data");
    }

    @ParameterizedTest(name = "readPlanet(\"{0}\") returns Optional.empty()")
    @ValueSource(strings = {"Krypton", "earth", "EARTH", ""})
    @DisplayName("readPlanet: nonexistent, wrong-case or empty name returns Optional.empty()")
    void readPlanet_unknownName_returnsEmpty(String planetName) throws SQLException {
        // Arrange: planetName supplied by @ValueSource (names are case-sensitive)

        // Act
        Optional<Planet> result = planetDao.readPlanet(planetName);

        // Assert
        assertTrue(result.isEmpty(), "Expected no planet for name '" + planetName + "'");
    }

    // readPlanetsByOwner

    @Test
    @DisplayName("readPlanetsByOwner: owner 1 returns exactly one planet, Earth")
    void readPlanetsByOwner_owner1_returnsEarthOnly() throws SQLException {
        // Arrange
        int ownerId = 1;

        // Act
        List<Planet> planets = planetDao.readPlanetsByOwner(ownerId);

        // Assert
        assertEquals(1, planets.size());
        assertEquals("Earth", planets.get(0).getPlanetName());
        assertEquals(1, planets.get(0).getOwnerId());
    }

    @Test
    @DisplayName("readPlanetsByOwner: owner 2 returns exactly one planet, Mars")
    void readPlanetsByOwner_owner2_returnsMarsOnly() throws SQLException {
        // Arrange
        int ownerId = 2;

        // Act
        List<Planet> planets = planetDao.readPlanetsByOwner(ownerId);

        // Assert
        assertEquals(1, planets.size());
        assertEquals("Mars", planets.get(0).getPlanetName());
        assertEquals(2, planets.get(0).getOwnerId());
    }

    @Test
    @DisplayName("readPlanetsByOwner: returns an ArrayList")
    void readPlanetsByOwner_returnsArrayList() throws SQLException {
        // Arrange
        int ownerId = 1;

        // Act
        List<Planet> planets = planetDao.readPlanetsByOwner(ownerId);

        // Assert
        assertInstanceOf(ArrayList.class, planets);
    }

    @Test
    @DisplayName("readPlanetsByOwner (SR2): owner 1's list excludes Mars and holds only owner 1's planets")
    void readPlanetsByOwner_owner1_excludesOtherOwnersPlanets() throws SQLException {
        // Arrange
        int ownerId = 1;

        // Act
        List<Planet> planets = planetDao.readPlanetsByOwner(ownerId);

        // Assert
        assertFalse(planets.stream().anyMatch(p -> "Mars".equals(p.getPlanetName())),
                "Owner 1's list must not contain Mars (owned by user 2)");
        assertTrue(planets.stream().allMatch(p -> p.getOwnerId() == ownerId),
                "Every planet returned must belong to owner 1");
    }

    @ParameterizedTest(name = "readPlanetsByOwner({0}) returns an empty list")
    @ValueSource(ints = {3, 0, -1})
    @DisplayName("readPlanetsByOwner: owner with no planets / nonexistent owner returns an empty list, not null")
    void readPlanetsByOwner_ownerWithoutPlanets_returnsEmptyList(int ownerId) throws SQLException {
        // Arrange: ownerId supplied by @ValueSource

        // Act
        List<Planet> planets = planetDao.readPlanetsByOwner(ownerId);

        // Assert
        assertNotNull(planets, "Expected an empty list, not null");
        assertTrue(planets.isEmpty(), "Expected no planets for owner " + ownerId);
    }

    @Test()
    @DisplayName("deletePlanet:delete a planet and have it not seen here")
    void deletePlanetRemovesPlanetFromSystem() throws SQLException{//use test scenario for given item?

        boolean planetGone=planetDao.deletePlanet("Earth");//decide if testing for presets?
        assertTrue(planetGone,"Expected planet deleted");
    }


    @ParameterizedTest()
    @ValueSource(strings={"Planet1","Planet2","Planet3"})
    @DisplayName("deletePlanet: planet to be deleted not found within DAO")
    void deletePlanetNotFound(String name) throws SQLException{
        //check for if it was there at all
        try{
            boolean didDelete=planetDao.deletePlanet(name);
        assertFalse(didDelete,"didnt delete the given object");
        //maybe fail instead if getting here?
        }
        catch(SQLException e){
            Optional<Planet> itemInQuestion=planetDao.readPlanet(name);
            assertNull(itemInQuestion,"Planet was found in the planetarium, delete failed for a different reason");
        }
    }


    @Test()
    @DisplayName("deletePlanet:planet to be deleted still in DAO after successful deletion attempt")
    void deletePlanetStillThere()throws SQLException{
        boolean deletedCheck=planetDao.deletePlanet("Earth");
        assertTrue(deletedCheck,"unable to delete for some reason");
        Optional<Planet> itemToCheck=planetDao.readPlanet("Earth");
        assertThrows(NoSuchElementException.class,itemToCheck::orElseThrow,"Item was present in the given DAO after a successful delete attempt");
    }

    //test to check for Moons after deleting a given planet???
    @Test()
    @DisplayName("deletePlanet:planet being deleted also ensures that the moons associated with the planet are deleted")
    void checkMoonsDeleted()throws SQLException{
        //get info about planet first
        Optional<Planet> retrieved_Item=planetDao.readPlanet("Earth");
        assertTrue(retrieved_Item.isPresent(),"No item with given name retrieved");
        int planet=retrieved_Item.orElseThrow().getPlanetId();
        boolean deletedCheck=planetDao.deletePlanet("Earth");
        assertTrue(deletedCheck,"Did not delete planet properly");
        //check here for given List
        MoonDaoImp moonDao=new MoonDaoImp();//for checking moons
       List<Moon> moonsExist=moonDao.readMoonsByPlanet(planet);
       assertTrue(moonsExist.isEmpty(),"Moons still exist in the planetarium after planet deleted them");
    }

    //seperate Test to check whether or not the moons were deleted?
}
