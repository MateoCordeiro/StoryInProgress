package com.revature.planetarium.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.Base64;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.revature.planetarium.entities.Planet;
import com.revature.planetarium.exceptions.PlanetFail;
import com.revature.planetarium.repository.planet.PlanetDao;
import com.revature.planetarium.service.planet.PlanetService;
import com.revature.planetarium.service.planet.PlanetServiceImp;

/*
 * KAN-80: Service-layer unit tests for PlanetService.createPlanet.
 * PlanetDao is mocked with Mockito, so no database is used.
 * Input planets have id 0 (Service Layer Testing Requirements).
 *
 * Note: the service checks name length, name characters, owner, duplicate name
 * (readPlanet), image type, then calls createPlanet. Each test stubs only the
 * DAO calls it reaches (strict stubs).
 *
 * Tests marked "Expected defect" are EXPECTED TO FAIL until the service is
 * fixed. Do not disable them or change their expectations.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KAN-80 PlanetService.createPlanet unit tests")
class PlanetCreateServiceTest {

    private static final String VALID_NAME = "Krypton";
    private static final int OWNER_ID = 1;

    private static final String INVALID_NAME = "Invalid planet name";
    private static final String INVALID_OWNER = "Invalid owner identifier";
    private static final String INVALID_FILE_TYPE = "Invalid file type";
    private static final String CREATE_FAILED = "Failed to create Planet";

    // 8-byte PNG header + 4 extra bytes
    private static final String PNG_IMAGE = base64(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3, 4);
    // FF D8 FF E0 + 4 extra bytes
    private static final String JPEG_IMAGE = base64(0xFF, 0xD8, 0xFF, 0xE0, 1, 2, 3, 4);
    // "GIF89a" + 2 extra bytes
    private static final String GIF_IMAGE = base64('G', 'I', 'F', '8', '9', 'a', 1, 2);
    // First 2 bytes of the JPEG header
    private static final String PARTIAL_JPEG_IMAGE = base64(0xFF, 0xD8);
    // First 4 bytes of the PNG header
    private static final String PARTIAL_PNG_IMAGE = base64(0x89, 0x50, 0x4E, 0x47);
    // Decodes to a 0-byte array, not null
    private static final String EMPTY_IMAGE = "";

    @Mock
    private PlanetDao planetDao;

    private PlanetService planetService;

    @BeforeEach
    void setUp() {
        planetService = new PlanetServiceImp(planetDao);
    }

    private static String base64(int... values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) values[i];
        }
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static Planet inputPlanet(String name, int ownerId) {
        return new Planet(0, name, ownerId);
    }

    private static Planet inputPlanetWithImage(String base64Image) {
        Planet planet = inputPlanet(VALID_NAME, OWNER_ID);
        planet.setImageData(base64Image);
        return planet;
    }

    // Positive tests

    @Test
    @DisplayName("createPlanet: valid planet without an image returns true and calls the DAO once")
    void createPlanet_validWithoutImage_returnsTrue() throws SQLException {
        // Arrange
        Planet planet = inputPlanet(VALID_NAME, OWNER_ID);
        when(planetDao.readPlanet(VALID_NAME)).thenReturn(Optional.empty());
        when(planetDao.createPlanet(planet)).thenReturn(Optional.of(new Planet(3, VALID_NAME, OWNER_ID)));

        // Act
        boolean result = planetService.createPlanet(OWNER_ID, planet);

        // Assert
        assertTrue(result);
        verify(planetDao, times(1)).createPlanet(planet);
    }

    @Test
    @DisplayName("createPlanet: valid planet with a PNG image returns true and calls the DAO once")
    void createPlanet_pngImage_returnsTrue() throws SQLException {
        // Arrange
        Planet planet = inputPlanetWithImage(PNG_IMAGE);
        when(planetDao.readPlanet(VALID_NAME)).thenReturn(Optional.empty());
        when(planetDao.createPlanet(planet)).thenReturn(Optional.of(new Planet(3, VALID_NAME, OWNER_ID)));

        // Act
        boolean result = planetService.createPlanet(OWNER_ID, planet);

        // Assert
        assertTrue(result);
        verify(planetDao, times(1)).createPlanet(planet);
    }

    @Test
    @DisplayName("createPlanet: valid planet with a JPEG image returns true and calls the DAO once")
    void createPlanet_jpegImage_returnsTrue() throws SQLException {
        // Arrange
        Planet planet = inputPlanetWithImage(JPEG_IMAGE);
        when(planetDao.readPlanet(VALID_NAME)).thenReturn(Optional.empty());
        when(planetDao.createPlanet(planet)).thenReturn(Optional.of(new Planet(3, VALID_NAME, OWNER_ID)));

        // Act
        boolean result = planetService.createPlanet(OWNER_ID, planet);

        // Assert
        assertTrue(result);
        verify(planetDao, times(1)).createPlanet(planet);
    }

    @ParameterizedTest(name = "{1}: createPlanet(\"{0}\") succeeds")
    @CsvSource({
        "K, name 1 char (min)",
        "Abcdefghijklmnopqrstuvwxyz1234, name 30 chars (max)",
        "New Earth_2-b, name with space and _ and -",
        "1234567890, name all digits"
    })
    @DisplayName("createPlanet: boundary-length and allowed-character names return true and call the DAO once")
    void createPlanet_boundaryValidName_returnsTrue(String name, String description) throws SQLException {
        // Arrange
        Planet planet = inputPlanet(name, OWNER_ID);
        when(planetDao.readPlanet(name)).thenReturn(Optional.empty());
        when(planetDao.createPlanet(planet)).thenReturn(Optional.of(new Planet(3, name, OWNER_ID)));

        // Act
        boolean result = planetService.createPlanet(OWNER_ID, planet);

        // Assert
        assertTrue(result, "Expected success for " + description);
        verify(planetDao, times(1)).createPlanet(planet);
    }

    // Negative tests: "Invalid planet name"

    @ParameterizedTest(name = "createPlanet(\"{0}\") throws 'Invalid planet name': {1}")
    @CsvSource(emptyValue = "", value = {
        "'', empty",
        "Abcdefghijklmnopqrstuvwxyz12345, 31 chars",
        "Pl@net, contains @",
        "Moon!, contains !"
    })
    @DisplayName("createPlanet: name with bad length or characters throws PlanetFail 'Invalid planet name' and never calls createPlanet")
    void createPlanet_invalidName_throwsInvalidName(String name, String description) throws SQLException {
        // Arrange
        Planet planet = inputPlanet(name, OWNER_ID);

        // Act
        PlanetFail ex = assertThrows(PlanetFail.class, () -> planetService.createPlanet(OWNER_ID, planet));

        // Assert
        assertEquals(INVALID_NAME, ex.getMessage());
        verify(planetDao, never()).createPlanet(any());
    }

    @Test
    @DisplayName("createPlanet: name already taken throws PlanetFail 'Invalid planet name' and never calls createPlanet")
    void createPlanet_duplicateName_throwsInvalidName() throws SQLException {
        // Arrange
        Planet planet = inputPlanet("Earth", OWNER_ID);
        when(planetDao.readPlanet("Earth")).thenReturn(Optional.of(new Planet(1, "Earth", 1)));

        // Act
        PlanetFail ex = assertThrows(PlanetFail.class, () -> planetService.createPlanet(OWNER_ID, planet));

        // Assert
        assertEquals(INVALID_NAME, ex.getMessage());
        verify(planetDao, never()).createPlanet(any());
    }

    @Test
    @DisplayName("createPlanet: null name throws PlanetFail 'Invalid planet name' and never calls createPlanet")
    void createPlanet_nullName_throwsInvalidName() throws SQLException {
        // Expected defect: null name throws NullPointerException instead of PlanetFail
        // Arrange
        Planet planet = inputPlanet(null, OWNER_ID);

        // Act
        PlanetFail ex = assertThrows(PlanetFail.class, () -> planetService.createPlanet(OWNER_ID, planet));

        // Assert
        assertEquals(INVALID_NAME, ex.getMessage());
        verify(planetDao, never()).createPlanet(any());
    }

    // Negative tests: "Invalid owner identifier"

    @ParameterizedTest(name = "createPlanet(userId {0}, ownerId {1}) throws 'Invalid owner identifier'")
    @CsvSource({
        "1, 2",
        "2, 1"
    })
    @DisplayName("createPlanet: userId different from ownerId throws PlanetFail 'Invalid owner identifier' and never calls createPlanet")
    void createPlanet_ownerMismatch_throwsInvalidOwner(int userId, int ownerId) throws SQLException {
        // Arrange
        Planet planet = inputPlanet(VALID_NAME, ownerId);

        // Act
        PlanetFail ex = assertThrows(PlanetFail.class, () -> planetService.createPlanet(userId, planet));

        // Assert
        assertEquals(INVALID_OWNER, ex.getMessage());
        verify(planetDao, never()).createPlanet(any());
    }

    // Negative tests: "Invalid file type"

    @Test
    @DisplayName("createPlanet: GIF image throws PlanetFail 'Invalid file type' and never calls createPlanet")
    void createPlanet_gifImage_throwsInvalidFileType() throws SQLException {
        // Arrange
        Planet planet = inputPlanetWithImage(GIF_IMAGE);
        when(planetDao.readPlanet(VALID_NAME)).thenReturn(Optional.empty());

        // Act
        PlanetFail ex = assertThrows(PlanetFail.class, () -> planetService.createPlanet(OWNER_ID, planet));

        // Assert
        assertEquals(INVALID_FILE_TYPE, ex.getMessage());
        verify(planetDao, never()).createPlanet(any());
    }

    private static Stream<Arguments> truncatedImages() {
        return Stream.of(
                Arguments.of("2-byte partial JPEG header (FF D8)", PARTIAL_JPEG_IMAGE),
                Arguments.of("4-byte partial PNG header (89 50 4E 47)", PARTIAL_PNG_IMAGE),
                Arguments.of("empty image (0 bytes)", EMPTY_IMAGE));
    }

    @ParameterizedTest(name = "{0} throws 'Invalid file type'")
    @MethodSource("truncatedImages")
    @DisplayName("createPlanet: truncated image throws PlanetFail 'Invalid file type' and never calls createPlanet")
    void createPlanet_truncatedImage_throwsInvalidFileType(String description, String base64Image) throws SQLException {
        // Expected defect: checkMagicNumber reads past the end of short image data and throws
        // ArrayIndexOutOfBoundsException instead of PlanetFail.
        // Arrange
        Planet planet = inputPlanetWithImage(base64Image);
        when(planetDao.readPlanet(VALID_NAME)).thenReturn(Optional.empty());

        // Act
        PlanetFail ex = assertThrows(PlanetFail.class, () -> planetService.createPlanet(OWNER_ID, planet));

        // Assert
        assertEquals(INVALID_FILE_TYPE, ex.getMessage());
        verify(planetDao, never()).createPlanet(any());
    }

    // DAO errors

    @Test
    @DisplayName("createPlanet: DAO createPlanet returns Optional.empty() -> PlanetFail 'Failed to create Planet'")
    void createPlanet_daoReturnsEmpty_throwsCreateFailed() throws SQLException {
        // Arrange
        Planet planet = inputPlanet(VALID_NAME, OWNER_ID);
        when(planetDao.readPlanet(VALID_NAME)).thenReturn(Optional.empty());
        when(planetDao.createPlanet(planet)).thenReturn(Optional.empty());

        // Act
        PlanetFail ex = assertThrows(PlanetFail.class, () -> planetService.createPlanet(OWNER_ID, planet));

        // Assert
        assertEquals(CREATE_FAILED, ex.getMessage());
    }

    @ParameterizedTest(name = "DAO throws \"{0}\" -> \"{1}\"")
    @CsvSource({
        "FOREIGN KEY constraint failed, Invalid owner identifier",
        "CHECK constraint failed: name_length_check, Invalid planet name",
        "CHECK constraint failed: name_character_check, Invalid planet name",
        "UNIQUE constraint failed: planets.name, Invalid planet name"
    })
    @DisplayName("createPlanet: DAO constraint SQLException is mapped to the matching PlanetFail message")
    void createPlanet_daoConstraintError_mapsToPlanetFail(String sqlMessage, String expectedMessage) throws SQLException {
        // Expected defect: SQLException mapped to a message the spec doesn't define
        // Arrange
        Planet planet = inputPlanet(VALID_NAME, OWNER_ID);
        when(planetDao.readPlanet(VALID_NAME)).thenReturn(Optional.empty());
        when(planetDao.createPlanet(planet)).thenThrow(new SQLException(sqlMessage));

        // Act
        PlanetFail ex = assertThrows(PlanetFail.class, () -> planetService.createPlanet(OWNER_ID, planet));

        // Assert
        assertEquals(expectedMessage, ex.getMessage());
    }

    @Test
    @DisplayName("createPlanet: readPlanet throws SQLException('db down') -> PlanetFail and never calls createPlanet")
    void createPlanet_readPlanetThrows_throwsPlanetFail() throws SQLException {
        // Arrange
        Planet planet = inputPlanet(VALID_NAME, OWNER_ID);
        when(planetDao.readPlanet(VALID_NAME)).thenThrow(new SQLException("db down"));

        // Act + Assert
        assertThrows(PlanetFail.class, () -> planetService.createPlanet(OWNER_ID, planet));
        verify(planetDao, never()).createPlanet(any());
    }
}
