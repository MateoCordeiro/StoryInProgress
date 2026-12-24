package com.revature.planetarium.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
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
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.exceptions.MoonFail;
import com.revature.planetarium.repository.moon.MoonDao;
import com.revature.planetarium.service.moon.MoonService;
import com.revature.planetarium.service.moon.MoonServiceImp;

/*
 * KAN-81: Service-layer unit tests for MoonService.createMoon.
 * MoonDao is mocked with Mockito, so no database is used.
 * Input moons have id 0 (Service Layer Testing Requirements).
 * Moon.ownerId holds the moon's PLANET id. Seed planets: Earth (1), Mars (2).
 *
 * Note: the service checks name length, name characters, image type, duplicate
 * name (readMoon), then calls createMoon. Unlike planets, the image is checked
 * before the DAO is used. Each test stubs only the DAO calls it reaches (strict
 * stubs), except the planet id tests, which use lenient stubs.
 *
 * Tests marked "Expected defect" are EXPECTED TO FAIL until the service is
 * fixed. Do not disable them or change their expectations.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KAN-81 MoonService.createMoon unit tests")
class MoonCreateServiceTest {

    private static final String VALID_NAME = "Phobos";
    private static final int PLANET_ID = 2;

    private static final String INVALID_NAME = "Invalid moon name";
    private static final String INVALID_PLANET = "Invalid planet identifier";
    private static final String INVALID_FILE_TYPE = "Invalid file type";
    private static final String CREATE_FAILED = "Failed to create moon";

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
    private MoonDao moonDao;

    private MoonService moonService;

    @BeforeEach
    void setUp() {
        moonService = new MoonServiceImp(moonDao);
    }

    private static String base64(int... values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) values[i];
        }
        return Base64.getEncoder().encodeToString(bytes);
    }

    // Moon.ownerId holds the planet id
    private static Moon inputMoon(String name, int planetId) {
        return new Moon(0, name, planetId);
    }

    private static Moon inputMoonWithImage(String base64Image) {
        Moon moon = inputMoon(VALID_NAME, PLANET_ID);
        moon.setImageData(base64Image);
        return moon;
    }

    // Positive tests

    @Test
    @DisplayName("createMoon: valid moon without an image returns true and calls the DAO once")
    void createMoon_validWithoutImage_returnsTrue() throws SQLException {
        // Arrange
        Moon moon = inputMoon(VALID_NAME, PLANET_ID);
        when(moonDao.readMoon(VALID_NAME)).thenReturn(Optional.empty());
        when(moonDao.createMoon(moon)).thenReturn(Optional.of(new Moon(3, VALID_NAME, PLANET_ID)));

        // Act
        boolean result = moonService.createMoon(moon);

        // Assert
        assertTrue(result);
        verify(moonDao, times(1)).createMoon(moon);
    }

    @Test
    @DisplayName("createMoon: valid moon with a PNG image returns true and calls the DAO once")
    void createMoon_pngImage_returnsTrue() throws SQLException {
        // Arrange
        Moon moon = inputMoonWithImage(PNG_IMAGE);
        when(moonDao.readMoon(VALID_NAME)).thenReturn(Optional.empty());
        when(moonDao.createMoon(moon)).thenReturn(Optional.of(new Moon(3, VALID_NAME, PLANET_ID)));

        // Act
        boolean result = moonService.createMoon(moon);

        // Assert
        assertTrue(result);
        verify(moonDao, times(1)).createMoon(moon);
    }

    @Test
    @DisplayName("createMoon: valid moon with a JPEG image returns true and calls the DAO once")
    void createMoon_jpegImage_returnsTrue() throws SQLException {
        // Arrange
        Moon moon = inputMoonWithImage(JPEG_IMAGE);
        when(moonDao.readMoon(VALID_NAME)).thenReturn(Optional.empty());
        when(moonDao.createMoon(moon)).thenReturn(Optional.of(new Moon(3, VALID_NAME, PLANET_ID)));

        // Act
        boolean result = moonService.createMoon(moon);

        // Assert
        assertTrue(result);
        verify(moonDao, times(1)).createMoon(moon);
    }

    @ParameterizedTest(name = "{1}: createMoon(\"{0}\") succeeds")
    @CsvSource({
        "K, name 1 char (min)",
        "Abcdefghijklmnopqrstuvwxyz1234, name 30 chars (max)",
        "New Luna_2-b, name with space and _ and -",
        "1234567890, name all digits"
    })
    @DisplayName("createMoon: boundary-length and allowed-character names return true and call the DAO once")
    void createMoon_boundaryValidName_returnsTrue(String name, String description) throws SQLException {
        // Arrange
        Moon moon = inputMoon(name, PLANET_ID);
        when(moonDao.readMoon(name)).thenReturn(Optional.empty());
        when(moonDao.createMoon(moon)).thenReturn(Optional.of(new Moon(3, name, PLANET_ID)));

        // Act
        boolean result = moonService.createMoon(moon);

        // Assert
        assertTrue(result, "Expected success for " + description);
        verify(moonDao, times(1)).createMoon(moon);
    }

    // Negative tests: "Invalid moon name"

    @ParameterizedTest(name = "createMoon(\"{0}\") throws 'Invalid moon name': {1}")
    @CsvSource(emptyValue = "", value = {
        "'', empty",
        "Abcdefghijklmnopqrstuvwxyz12345, 31 chars",
        "Mo@n, contains @",
        "Moon!, contains !"
    })
    @DisplayName("createMoon: name with bad length or characters throws MoonFail 'Invalid moon name' and never calls createMoon")
    void createMoon_invalidName_throwsInvalidName(String name, String description) throws SQLException {
        // Arrange
        Moon moon = inputMoon(name, PLANET_ID);

        // Act
        MoonFail ex = assertThrows(MoonFail.class, () -> moonService.createMoon(moon));

        // Assert
        assertEquals(INVALID_NAME, ex.getMessage());
        verify(moonDao, never()).createMoon(any());
    }

    @Test
    @DisplayName("createMoon: name already taken throws MoonFail 'Invalid moon name' and never calls createMoon")
    void createMoon_duplicateName_throwsInvalidName() throws SQLException {
        // Arrange
        Moon moon = inputMoon("Luna", PLANET_ID);
        when(moonDao.readMoon("Luna")).thenReturn(Optional.of(new Moon(1, "Luna", 1)));

        // Act
        MoonFail ex = assertThrows(MoonFail.class, () -> moonService.createMoon(moon));

        // Assert
        assertEquals(INVALID_NAME, ex.getMessage());
        verify(moonDao, never()).createMoon(any());
    }

    @Test
    @DisplayName("createMoon: null name throws MoonFail 'Invalid moon name' and never calls createMoon")
    void createMoon_nullName_throwsInvalidName() throws SQLException {
        // Expected defect: null name throws NullPointerException instead of MoonFail
        // Arrange
        Moon moon = inputMoon(null, PLANET_ID);

        // Act
        MoonFail ex = assertThrows(MoonFail.class, () -> moonService.createMoon(moon));

        // Assert
        assertEquals(INVALID_NAME, ex.getMessage());
        verify(moonDao, never()).createMoon(any());
    }

    // Negative tests: "Invalid file type"

    @Test
    @DisplayName("createMoon: GIF image throws MoonFail 'Invalid file type' and never calls createMoon")
    void createMoon_gifImage_throwsInvalidFileType() throws SQLException {
        // Arrange
        Moon moon = inputMoonWithImage(GIF_IMAGE);

        // Act
        MoonFail ex = assertThrows(MoonFail.class, () -> moonService.createMoon(moon));

        // Assert
        assertEquals(INVALID_FILE_TYPE, ex.getMessage());
        verify(moonDao, never()).createMoon(any());
    }

    private static Stream<Arguments> truncatedImages() {
        return Stream.of(
                Arguments.of("2-byte partial JPEG header (FF D8)", PARTIAL_JPEG_IMAGE),
                Arguments.of("4-byte partial PNG header (89 50 4E 47)", PARTIAL_PNG_IMAGE),
                Arguments.of("empty image (0 bytes)", EMPTY_IMAGE));
    }

    @ParameterizedTest(name = "{0} throws 'Invalid file type'")
    @MethodSource("truncatedImages")
    @DisplayName("createMoon: truncated image throws MoonFail 'Invalid file type' and never calls createMoon")
    void createMoon_truncatedImage_throwsInvalidFileType(String description, String base64Image) throws SQLException {
        // Expected defect: checkMagicNumber reads past the end of short image data and throws
        // ArrayIndexOutOfBoundsException instead of MoonFail.
        // Arrange
        Moon moon = inputMoonWithImage(base64Image);

        // Act
        MoonFail ex = assertThrows(MoonFail.class, () -> moonService.createMoon(moon));

        // Assert
        assertEquals(INVALID_FILE_TYPE, ex.getMessage());
        verify(moonDao, never()).createMoon(any());
    }

    // Negative tests: "Invalid planet identifier"

    @ParameterizedTest(name = "createMoon(planet id {0}) throws 'Invalid planet identifier'")
    @ValueSource(ints = {0, -1})
    @DisplayName("createMoon: planet id 0 or negative throws MoonFail 'Invalid planet identifier' and never calls createMoon")
    void createMoon_invalidPlanetId_throwsInvalidPlanet(int planetId) throws SQLException {
        // Expected defect: createMoon never validates the planet id; the spec's
        // 'Invalid planet identifier' is never thrown.
        // Arrange: lenient stubs that would let the call succeed, so the test fails on the assertion
        Moon moon = inputMoon(VALID_NAME, planetId);
        lenient().when(moonDao.readMoon(VALID_NAME)).thenReturn(Optional.empty());
        lenient().when(moonDao.createMoon(moon)).thenReturn(Optional.of(new Moon(3, VALID_NAME, planetId)));

        // Act
        MoonFail ex = assertThrows(MoonFail.class, () -> moonService.createMoon(moon));

        // Assert
        assertEquals(INVALID_PLANET, ex.getMessage());
        verify(moonDao, never()).createMoon(any());
    }

    // DAO errors

    @Test
    @DisplayName("createMoon: DAO createMoon returns Optional.empty() -> MoonFail 'Failed to create moon'")
    void createMoon_daoReturnsEmpty_throwsCreateFailed() throws SQLException {
        // Arrange
        Moon moon = inputMoon(VALID_NAME, PLANET_ID);
        when(moonDao.readMoon(VALID_NAME)).thenReturn(Optional.empty());
        when(moonDao.createMoon(moon)).thenReturn(Optional.empty());

        // Act
        MoonFail ex = assertThrows(MoonFail.class, () -> moonService.createMoon(moon));

        // Assert
        assertEquals(CREATE_FAILED, ex.getMessage());
    }

    @ParameterizedTest(name = "planet id {0}: DAO throws \"{1}\" -> \"{2}\"")
    @CsvSource({
        "99, FOREIGN KEY constraint failed, Invalid planet identifier",
        "2, CHECK constraint failed: name_length_check, Invalid moon name",
        "2, CHECK constraint failed: name_character_check, Invalid moon name",
        "2, UNIQUE constraint failed: moons.name, Invalid moon name"
    })
    @DisplayName("createMoon: DAO constraint SQLException is mapped to the matching MoonFail message")
    void createMoon_daoConstraintError_mapsToMoonFail(int planetId, String sqlMessage, String expectedMessage) throws SQLException {
        // Expected defect: SQLException mapped to a message the spec doesn't define
        // Arrange
        Moon moon = inputMoon(VALID_NAME, planetId);
        when(moonDao.readMoon(VALID_NAME)).thenReturn(Optional.empty());
        when(moonDao.createMoon(moon)).thenThrow(new SQLException(sqlMessage));

        // Act
        MoonFail ex = assertThrows(MoonFail.class, () -> moonService.createMoon(moon));

        // Assert
        assertEquals(expectedMessage, ex.getMessage());
    }

    @Test
    @DisplayName("createMoon: readMoon throws SQLException('db down') -> MoonFail and never calls createMoon")
    void createMoon_readMoonThrows_throwsMoonFail() throws SQLException {
        // Arrange
        Moon moon = inputMoon(VALID_NAME, PLANET_ID);
        when(moonDao.readMoon(VALID_NAME)).thenThrow(new SQLException("db down"));

        // Act + Assert
        assertThrows(MoonFail.class, () -> moonService.createMoon(moon));
        verify(moonDao, never()).createMoon(any());
    }
}
