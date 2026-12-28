package com.revature.planetarium.repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.repository.moon.MoonDao;
import com.revature.planetarium.repository.moon.MoonDaoImp;

import static org.junit.jupiter.api.Assertions.*;

/*
 * KAN-77: Repository integration tests for MoonDao.readMoon and
 * MoonDao.readMoonsByPlanet, run against a real SQLite database
 * (target/planetarium-test.db) reset to the seed data before every test.
 *
 * Seed data: moons Luna (id 1, myPlanetId 1 = Earth) and
 *            Titan (id 2, myPlanetId 2 = Mars), both with images.
 *
 * Note: Moon.getOwnerId() holds the moon's PLANET id (read from the
 * myPlanetId column), not a user id.
 */
@DisplayName("KAN-77 MoonDao integration tests")
class MoonDaoTest extends RepositoryTestBase {

    private MoonDao moonDao;

    @BeforeEach
    void setUp() {
        moonDao = new MoonDaoImp();
    }

    // readMoon

    @Test
    @DisplayName("readMoon: existing name 'Luna' returns the seeded Luna moon")
    void readMoon_existingName_returnsMoon() throws SQLException {
        // Arrange
        String moonName = "Luna";

        // Act
        Optional<Moon> result = moonDao.readMoon(moonName);

        // Assert
        assertTrue(result.isPresent(), "Expected Luna to be found");
        Moon luna = result.get();
        assertEquals(1, luna.getMoonId());
        assertEquals("Luna", luna.getMoonName());
        assertEquals(1, luna.getOwnerId(), "Expected Luna's planet id to be 1 (Earth)");
        assertNotNull(luna.getImageData(), "Expected Luna to have image data");
    }

    @ParameterizedTest(name = "readMoon(\"{0}\") returns Optional.empty()")
    @ValueSource(strings = {"Phobos", "luna", "LUNA", ""})
    @DisplayName("readMoon: nonexistent, wrong-case or empty name returns Optional.empty()")
    void readMoon_unknownName_returnsEmpty(String moonName) throws SQLException {
        // Arrange: moonName supplied by @ValueSource (names are case-sensitive)

        // Act
        Optional<Moon> result = moonDao.readMoon(moonName);

        // Assert
        assertTrue(result.isEmpty(), "Expected no moon for name '" + moonName + "'");
    }

    // readMoonsByPlanet

    @Test
    @DisplayName("readMoonsByPlanet: planet 1 returns exactly one moon, Luna")
    void readMoonsByPlanet_planet1_returnsLunaOnly() throws SQLException {
        // Arrange
        int planetId = 1;

        // Act
        List<Moon> moons = moonDao.readMoonsByPlanet(planetId);

        // Assert
        assertEquals(1, moons.size());
        assertEquals("Luna", moons.get(0).getMoonName());
        assertEquals(1, moons.get(0).getOwnerId());
    }

    @Test
    @DisplayName("readMoonsByPlanet: planet 2 returns exactly one moon, Titan")
    void readMoonsByPlanet_planet2_returnsTitanOnly() throws SQLException {
        // Arrange
        int planetId = 2;

        // Act
        List<Moon> moons = moonDao.readMoonsByPlanet(planetId);

        // Assert
        assertEquals(1, moons.size());
        assertEquals("Titan", moons.get(0).getMoonName());
        assertEquals(2, moons.get(0).getOwnerId());
    }

    @Test
    @DisplayName("readMoonsByPlanet: returns an ArrayList")
    void readMoonsByPlanet_returnsArrayList() throws SQLException {
        // Arrange
        int planetId = 1;

        // Act
        List<Moon> moons = moonDao.readMoonsByPlanet(planetId);

        // Assert
        assertInstanceOf(ArrayList.class, moons);
    }

    @Test
    @DisplayName("readMoonsByPlanet (SR2 / MOR4): planet 1's list excludes Titan and holds only planet 1's moons")
    void readMoonsByPlanet_planet1_excludesOtherPlanetsMoons() throws SQLException {
        // Arrange
        int planetId = 1;

        // Act
        List<Moon> moons = moonDao.readMoonsByPlanet(planetId);

        // Assert
        assertFalse(moons.stream().anyMatch(m -> "Titan".equals(m.getMoonName())),
                "Planet 1's list must not contain Titan (orbits planet 2)");
        assertTrue(moons.stream().allMatch(m -> m.getOwnerId() == planetId),
                "Every moon returned must belong to planet 1");
    }

    @ParameterizedTest(name = "readMoonsByPlanet({0}) returns an empty list")
    @ValueSource(ints = {3, 0, -1})
    @DisplayName("readMoonsByPlanet: planet with no moons / nonexistent planet returns an empty list, not null")
    void readMoonsByPlanet_planetWithoutMoons_returnsEmptyList(int planetId) throws SQLException {
        // Arrange: planetId supplied by @ValueSource

        // Act
        List<Moon> moons = moonDao.readMoonsByPlanet(planetId);

        // Assert
        assertNotNull(moons, "Expected an empty list, not null");
        assertTrue(moons.isEmpty(), "Expected no moons for planet " + planetId);
    }


    //maybe delete the given default information?
    @Test
    @DisplayName("deleteMoon returns true, no Moon detected in list after")
    void deleteMoonRemovesMoonfromPlanetarium() throws SQLException {//implementations for deleting planet
        //act, catch in case of failure/sql exception
        boolean removeSolution=moonDao.deleteMoon("Luna");
        //maybe run a check to see if moon exists in the system after running deletion
        assertTrue(removeSolution,"Expected boolean true from deletion");
        //check if moon in planetarium
        Optional<Moon> isPresent=moonDao.readMoon("Luna");
        assertThrows(NoSuchElementException.class, isPresent::orElseThrow,"Moon is still present in the planetarium");
    }
    //delete that doesnt work?
    @Test
    @DisplayName("deleteMoon returns false where moon cannot be deleted")
    void deleteMoonFalse() throws SQLException{
        boolean removeSolution=moonDao.deleteMoon("Lunitari");
        assertFalse(removeSolution,"returned true on deletion despite not being present");
    }




}
