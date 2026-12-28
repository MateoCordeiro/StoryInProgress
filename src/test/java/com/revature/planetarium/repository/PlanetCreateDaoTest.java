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

import com.revature.planetarium.entities.Planet;
import com.revature.planetarium.repository.planet.PlanetDao;
import com.revature.planetarium.repository.planet.PlanetDaoImp;

/*
 * KAN-79: Repository integration tests for PlanetDao.createPlanet, run against a
 * real SQLite database (target/planetarium-test.db) reset to the seed data
 * before every test.
 *
 * Seed data: users Batman (id 1), Superman (id 2);
 * planets Earth (id 1, ownerId 1), Mars (id 2, ownerId 2).
 *
 * planets table constraints (setup-reset.sql):
 *   name unique, not null, 1-30 chars, only [a-zA-Z0-9_ -]
 *   ownerId not null, must be an existing users.id
 *   image optional
 *
 * Every negative case breaks exactly one rule; the other fields stay valid.
 */
@DisplayName("KAN-79 PlanetDao.createPlanet integration tests")
class PlanetCreateDaoTest extends RepositoryTestBase {

    private static final String VALID_NAME = "Krypton";
    private static final int OWNER_ID = 1;
    private static final String IMAGE_BASE64 = Base64.getEncoder().encodeToString(new byte[] {1, 2, 3, 4, 5});

    private PlanetDao planetDao;

    @BeforeEach
    void setUp() {
        planetDao = new PlanetDaoImp();
    }

    private static Planet newPlanet(String name, int ownerId) {
        Planet planet = new Planet();
        planet.setPlanetName(name);
        planet.setOwnerId(ownerId);
        return planet;
    }

    // Positive tests

    @Test
    @DisplayName("createPlanet: valid new planet without an image returns the planet with a new id (> 2), same name and ownerId")
    void createPlanet_validWithoutImage_returnsPlanetWithNewId() throws SQLException {
        // Arrange
        Planet planet = newPlanet(VALID_NAME, OWNER_ID);

        // Act
        Optional<Planet> result = planetDao.createPlanet(planet);

        // Assert
        assertTrue(result.isPresent(), "Expected the created planet to be returned");
        Planet created = result.get();
        assertTrue(created.getPlanetId() > 2, "Expected a new id after the seed planets, got " + created.getPlanetId());
        assertEquals(VALID_NAME, created.getPlanetName());
        assertEquals(OWNER_ID, created.getOwnerId());
    }

    @Test
    @DisplayName("createPlanet: planet without an image is persisted, and readPlanet finds it with a null image")
    void createPlanet_validWithoutImage_isPersisted() throws SQLException {
        // Arrange
        int createdId = planetDao.createPlanet(newPlanet(VALID_NAME, OWNER_ID)).orElseThrow().getPlanetId();

        // Act
        Optional<Planet> found = planetDao.readPlanet(VALID_NAME);

        // Assert
        assertTrue(found.isPresent(), "Expected the new planet to be found in the database");
        assertEquals(createdId, found.get().getPlanetId());
        assertEquals(VALID_NAME, found.get().getPlanetName());
        assertEquals(OWNER_ID, found.get().getOwnerId());
        assertNull(found.get().getImageData(), "Expected no image data");
    }

    @Test
    @DisplayName("createPlanet: planet with an image is persisted, and readPlanet returns the same image data")
    void createPlanet_validWithImage_persistsImage() throws SQLException {
        // Arrange
        Planet planet = newPlanet(VALID_NAME, OWNER_ID);
        planet.setImageData(IMAGE_BASE64);

        // Act
        Optional<Planet> result = planetDao.createPlanet(planet);

        // Assert
        assertTrue(result.isPresent(), "Expected the created planet to be returned");
        Planet found = planetDao.readPlanet(VALID_NAME).orElseThrow();
        assertEquals(IMAGE_BASE64, found.getImageData());
    }

    @ParameterizedTest(name = "{1}: createPlanet(\"{0}\") succeeds")
    @CsvSource({
        "K, name 1 char (min)",
        "Abcdefghijklmnopqrstuvwxyz1234, name 30 chars (max)",
        "New Earth_2-b, name with space and _ and -",
        "1234567890, name all digits"
    })
    @DisplayName("createPlanet: boundary-length names and every allowed kind of character are accepted")
    void createPlanet_boundaryAndAllowedCharacters_succeeds(String name, String description) throws SQLException {
        // Arrange
        Planet planet = newPlanet(name, OWNER_ID);

        // Act
        Optional<Planet> result = planetDao.createPlanet(planet);

        // Assert
        assertTrue(result.isPresent(), "Expected planet to be created for " + description);
        assertTrue(result.get().getPlanetId() > 2, "Expected a new id after the seed planets");
        assertEquals(name, result.get().getPlanetName());
    }

    // Negative tests

    @Test
    @DisplayName("createPlanet: duplicate name 'Earth' throws SQLException (UNIQUE constraint)")
    void createPlanet_duplicateName_throws() {
        // Arrange
        Planet planet = newPlanet("Earth", OWNER_ID);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> planetDao.createPlanet(planet));

        // Assert
        assertTrue(ex.getMessage().contains("UNIQUE constraint failed"),
                "Unexpected message: " + ex.getMessage());
    }

    @ParameterizedTest(name = "createPlanet(\"{0}\") throws: name {1}")
    @CsvSource({
        "'',                              0 chars",
        "Abcdefghijklmnopqrstuvwxyz12345, 31 chars"
    })
    @DisplayName("createPlanet: empty name or name longer than 30 chars throws SQLException (name_length_check)")
    void createPlanet_nameBadLength_throws(String name, String description) {
        // Arrange
        Planet planet = newPlanet(name, OWNER_ID);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> planetDao.createPlanet(planet));

        // Assert
        assertTrue(ex.getMessage().contains("name_length_check"),
                "Unexpected message: " + ex.getMessage());
    }

    @ParameterizedTest(name = "createPlanet(\"{0}\") throws")
    @ValueSource(strings = {"Pl@net", "Moon!", "Tab\tName"})
    @DisplayName("createPlanet: name containing '@', '!' or a tab throws SQLException (name_character_check)")
    void createPlanet_nameBadCharacters_throws(String name) {
        // Arrange
        Planet planet = newPlanet(name, OWNER_ID);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> planetDao.createPlanet(planet));

        // Assert
        assertTrue(ex.getMessage().contains("name_character_check"),
                "Unexpected message: " + ex.getMessage());
    }

    @Test
    @DisplayName("createPlanet: null name throws SQLException (NOT NULL constraint)")
    void createPlanet_nullName_throws() {
        // Arrange
        Planet planet = newPlanet(null, OWNER_ID);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> planetDao.createPlanet(planet));

        // Assert
        assertTrue(ex.getMessage().contains("NOT NULL constraint failed"),
                "Unexpected message: " + ex.getMessage());
    }

    @Test
    @DisplayName("createPlanet: ownerId 99 (no such user) throws SQLException (FOREIGN KEY constraint)")
    void createPlanet_nonexistentOwner_throws() {
        // Arrange
        Planet planet = newPlanet(VALID_NAME, 99);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> planetDao.createPlanet(planet));

        // Assert
        assertTrue(ex.getMessage().contains("FOREIGN KEY constraint failed"),
                "Unexpected message: " + ex.getMessage());
    }
}
