package com.revature.planetarium.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.Base64;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.repository.moon.MoonDao;
import com.revature.planetarium.repository.moon.MoonDaoImp;

/*
 * KAN-79: Repository integration tests for MoonDao.createMoon, run against a
 * real SQLite database (target/planetarium-test.db) reset to the seed data
 * before every test.
 *
 * Seed data: planets Earth (id 1), Mars (id 2);
 * moons Luna (id 1, planet 1), Titan (id 2, planet 2).
 *
 * moons table constraints (setup-reset.sql):
 *   name unique, not null, 1-30 chars, only [a-zA-Z0-9_ -]
 *   myPlanetId not null, must be an existing planets.id (Moon.ownerId in Java)
 *   image optional
 *
 * Every negative case breaks exactly one rule; the other fields stay valid.
 */
@DisplayName("KAN-79 MoonDao.createMoon integration tests")
class MoonCreateDaoTest extends RepositoryTestBase {

    private static final String VALID_NAME = "Phobos";
    private static final int PLANET_ID = 2;
    private static final String IMAGE_BASE64 = Base64.getEncoder().encodeToString(new byte[] {1, 2, 3, 4, 5});

    private MoonDao moonDao;

    @BeforeEach
    void setUp() {
        moonDao = new MoonDaoImp();
    }

    // Moon.ownerId holds the planet id (myPlanetId column)
    private static Moon newMoon(String name, int planetId) {
        Moon moon = new Moon();
        moon.setMoonName(name);
        moon.setOwnerId(planetId);
        return moon;
    }

    // Positive tests

    @Test
    @DisplayName("createMoon: valid new moon without an image returns the moon with a new id (> 2), same name and planet id")
    void createMoon_validWithoutImage_returnsMoonWithNewId() throws SQLException {
        // Arrange
        Moon moon = newMoon(VALID_NAME, PLANET_ID);

        // Act
        Optional<Moon> result = moonDao.createMoon(moon);

        // Assert
        assertTrue(result.isPresent(), "Expected the created moon to be returned");
        Moon created = result.get();
        assertTrue(created.getMoonId() > 2, "Expected a new id after the seed moons, got " + created.getMoonId());
        assertEquals(VALID_NAME, created.getMoonName());
        assertEquals(PLANET_ID, created.getOwnerId());
    }

    @Test
    @DisplayName("createMoon: moon without an image is persisted, and readMoon finds it with a null image")
    void createMoon_validWithoutImage_isPersisted() throws SQLException {
        // Arrange
        int createdId = moonDao.createMoon(newMoon(VALID_NAME, PLANET_ID)).orElseThrow().getMoonId();

        // Act
        Optional<Moon> found = moonDao.readMoon(VALID_NAME);

        // Assert
        assertTrue(found.isPresent(), "Expected the new moon to be found in the database");
        assertEquals(createdId, found.get().getMoonId());
        assertEquals(VALID_NAME, found.get().getMoonName());
        assertEquals(PLANET_ID, found.get().getOwnerId());
        assertNull(found.get().getImageData(), "Expected no image data");
    }

    @Test
    @DisplayName("createMoon: moon with an image is persisted, and readMoon returns the same image data")
    void createMoon_validWithImage_persistsImage() throws SQLException {
        // Arrange
        Moon moon = newMoon(VALID_NAME, PLANET_ID);
        moon.setImageData(IMAGE_BASE64);

        // Act
        Optional<Moon> result = moonDao.createMoon(moon);

        // Assert
        assertTrue(result.isPresent(), "Expected the created moon to be returned");
        Moon found = moonDao.readMoon(VALID_NAME).orElseThrow();
        assertEquals(IMAGE_BASE64, found.getImageData());
    }

    @ParameterizedTest(name = "{1}: createMoon(\"{0}\") succeeds")
    @CsvSource({
        "K, name 1 char (min)",
        "Abcdefghijklmnopqrstuvwxyz1234, name 30 chars (max)",
        "New Luna_2-b, name with space and _ and -",
        "1234567890, name all digits"
    })
    @DisplayName("createMoon: boundary-length names and every allowed kind of character are accepted")
    void createMoon_boundaryAndAllowedCharacters_succeeds(String name, String description) throws SQLException {
        // Arrange
        Moon moon = newMoon(name, PLANET_ID);

        // Act
        Optional<Moon> result = moonDao.createMoon(moon);

        // Assert
        assertTrue(result.isPresent(), "Expected moon to be created for " + description);
        assertTrue(result.get().getMoonId() > 2, "Expected a new id after the seed moons");
        assertEquals(name, result.get().getMoonName());
    }

    // Negative tests

    @Test
    @DisplayName("createMoon: duplicate name 'Luna' throws SQLException (UNIQUE constraint)")
    void createMoon_duplicateName_throws() {
        // Arrange
        Moon moon = newMoon("Luna", PLANET_ID);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> moonDao.createMoon(moon));

        // Assert
        assertTrue(ex.getMessage().contains("UNIQUE constraint failed"),
                "Unexpected message: " + ex.getMessage());
    }

    @ParameterizedTest(name = "createMoon(\"{0}\") throws: name {1}")
    @CsvSource({
        "'',                              0 chars",
        "Abcdefghijklmnopqrstuvwxyz12345, 31 chars"
    })
    @DisplayName("createMoon: empty name or name longer than 30 chars throws SQLException (name_length_check)")
    void createMoon_nameBadLength_throws(String name, String description) {
        // Arrange
        Moon moon = newMoon(name, PLANET_ID);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> moonDao.createMoon(moon));

        // Assert
        assertTrue(ex.getMessage().contains("name_length_check"),
                "Unexpected message: " + ex.getMessage());
    }

    @ParameterizedTest(name = "createMoon(\"{0}\") throws")
    @ValueSource(strings = {"Pl@net", "Moon!", "Tab\tName"})
    @DisplayName("createMoon: name containing '@', '!' or a tab throws SQLException (name_character_check)")
    void createMoon_nameBadCharacters_throws(String name) {
        // Arrange
        Moon moon = newMoon(name, PLANET_ID);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> moonDao.createMoon(moon));

        // Assert
        assertTrue(ex.getMessage().contains("name_character_check"),
                "Unexpected message: " + ex.getMessage());
    }

    @Test
    @DisplayName("createMoon: null name throws SQLException (NOT NULL constraint)")
    void createMoon_nullName_throws() {
        // Arrange
        Moon moon = newMoon(null, PLANET_ID);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> moonDao.createMoon(moon));

        // Assert
        assertTrue(ex.getMessage().contains("NOT NULL constraint failed"),
                "Unexpected message: " + ex.getMessage());
    }

    @Test
    @DisplayName("createMoon: planet id 99 (no such planet) throws SQLException (FOREIGN KEY constraint)")
    void createMoon_nonexistentPlanet_throws() {
        // Arrange
        Moon moon = newMoon(VALID_NAME, 99);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> moonDao.createMoon(moon));

        // Assert
        assertTrue(ex.getMessage().contains("FOREIGN KEY constraint failed"),
                "Unexpected message: " + ex.getMessage());
    }
}
