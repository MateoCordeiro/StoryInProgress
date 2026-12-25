package com.revature.planetarium.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.exceptions.MoonFail;
import com.revature.planetarium.repository.moon.MoonDao;
import com.revature.planetarium.service.moon.MoonService;
import com.revature.planetarium.service.moon.MoonServiceImp;

/*
 * KAN-78: Service-layer unit tests for MoonService.selectByPlanet.
 * MoonDao is mocked with Mockito, so no database is used.
 * Stubs return only realistic DAO results (an ArrayList, or an SQLException).
 *
 * Note: Moon.getOwnerId() holds the moon's PLANET id, not a user id.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KAN-78 MoonService.selectByPlanet unit tests")
class MoonServiceTest {

    @Mock
    private MoonDao moonDao;

    private MoonService moonService;

    @BeforeEach
    void setUp() {
        moonService = new MoonServiceImp(moonDao);
    }

    @Test
    @DisplayName("selectByPlanet: planet 1 returns exactly the moon the DAO found (Luna)")
    void selectByPlanet_planetWithMoon_returnsDaoMoons() throws SQLException {
        // Arrange
        Moon luna = new Moon(1, "Luna", 1);
        List<Moon> daoResult = new ArrayList<>(List.of(luna));
        when(moonDao.readMoonsByPlanet(1)).thenReturn(daoResult);

        // Act
        List<Moon> result = moonService.selectByPlanet(1);

        // Assert
        assertEquals(1, result.size());
        assertEquals(luna, result.get(0));
    }

    @Test
    @DisplayName("selectByPlanet: returns an ArrayList")
    void selectByPlanet_returnsArrayList() throws SQLException {
        // Arrange
        when(moonDao.readMoonsByPlanet(1)).thenReturn(new ArrayList<>(List.of(new Moon(1, "Luna", 1))));

        // Act
        List<Moon> result = moonService.selectByPlanet(1);

        // Assert
        assertInstanceOf(ArrayList.class, result);
    }

    @Test
    @DisplayName("selectByPlanet (MOR4): asks the DAO for the given planet id only, never another")
    void selectByPlanet_passesSamePlanetIdToDao() throws SQLException {
        // Arrange
        int planetId = 1;
        when(moonDao.readMoonsByPlanet(planetId)).thenReturn(new ArrayList<>(List.of(new Moon(1, "Luna", 1))));

        // Act
        moonService.selectByPlanet(planetId);

        // Assert
        verify(moonDao, times(1)).readMoonsByPlanet(planetId);
        verify(moonDao, times(1)).readMoonsByPlanet(anyInt());
    }

    @Test
    @DisplayName("selectByPlanet: planet with no moons returns an empty list, not null")
    void selectByPlanet_planetWithoutMoons_returnsEmptyList() throws SQLException {
        // Arrange
        when(moonDao.readMoonsByPlanet(3)).thenReturn(new ArrayList<>());

        // Act
        List<Moon> result = moonService.selectByPlanet(3);

        // Assert
        assertNotNull(result, "Expected an empty list, not null");
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("selectByPlanet: DAO SQLException becomes MoonFail carrying the SQLException's message")
    void selectByPlanet_daoThrows_throwsMoonFail() throws SQLException {
        // Arrange
        when(moonDao.readMoonsByPlanet(1)).thenThrow(new SQLException("db down"));

        // Act
        MoonFail thrown = assertThrows(MoonFail.class, () -> moonService.selectByPlanet(1));

        // Assert
        assertEquals("db down", thrown.getMessage());
    }
    //Call for the given  moon deletion gives the proper sqlException?
    @Test
    @DisplayName("deleteMoon: DAO SQLException becomes MoonFail saying moon delete failed")
    void deleteMoon_daoThrows_throwsMoonfail() throws SQLException{
        when(moonDao.deleteMoon("Luna")).thenThrow(new SQLException(""));//mocks for luna as an error there to test for moon fail

        MoonFail thrown=assertThrows(MoonFail.class,()->moonService.deleteMoon("Luna"));

        assertEquals("Moon delete failed, please try again",thrown.getMessage());//this is the message for the SQL exception
    }
    //check for how the deletion works with the service
    @Test
    @DisplayName("deleteMoon:Moonfail returned saying it failed to delete moon")
    void deleteMoon_daoThrows_moonFail() throws SQLException{
        when(moonDao.deleteMoon("Luna")).thenReturn(false);
        MoonFail thrown=assertThrows(MoonFail.class,()->moonService.deleteMoon("Luna"));
        assertEquals("Could not delete the moon", thrown.getMessage());
    }
    @Test
    @DisplayName("deleteMoon:works succesfully")
    void deleteMoon_moonDAO_okay()throws SQLException{
        when(moonDao.deleteMoon("Luna")).thenReturn(true);
        assertTrue(moonService.deleteMoon("Luna"),"MoonService did not reutrn true when DAO delete was true");
    }
}
