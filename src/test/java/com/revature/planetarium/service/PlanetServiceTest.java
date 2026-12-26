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

import com.revature.planetarium.entities.Planet;
import com.revature.planetarium.exceptions.PlanetFail;
import com.revature.planetarium.repository.planet.PlanetDao;
import com.revature.planetarium.service.planet.PlanetService;
import com.revature.planetarium.service.planet.PlanetServiceImp;

/*
 * KAN-78: Service-layer unit tests for PlanetService.selectByOwner.
 * PlanetDao is mocked with Mockito, so no database is used.
 * Stubs return only realistic DAO results (an ArrayList, or an SQLException).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KAN-78 PlanetService.selectByOwner unit tests")
class PlanetServiceTest {

    @Mock
    private PlanetDao planetDao;

    private PlanetService planetService;

    @BeforeEach
    void setUp() {
        planetService = new PlanetServiceImp(planetDao);
    }

    @Test
    @DisplayName("selectByOwner: owner 1 returns exactly the planet the DAO found (Earth)")
    void selectByOwner_ownerWithPlanet_returnsDaoPlanets() throws SQLException {
        // Arrange
        Planet earth = new Planet(1, "Earth", 1);
        List<Planet> daoResult = new ArrayList<>(List.of(earth));
        when(planetDao.readPlanetsByOwner(1)).thenReturn(daoResult);

        // Act
        List<Planet> result = planetService.selectByOwner(1);

        // Assert
        assertEquals(1, result.size());
        assertEquals(earth, result.get(0));
    }

    @Test
    @DisplayName("selectByOwner: returns an ArrayList")
    void selectByOwner_returnsArrayList() throws SQLException {
        // Arrange
        when(planetDao.readPlanetsByOwner(1)).thenReturn(new ArrayList<>(List.of(new Planet(1, "Earth", 1))));

        // Act
        List<Planet> result = planetService.selectByOwner(1);

        // Assert
        assertInstanceOf(ArrayList.class, result);
    }

    @Test
    @DisplayName("selectByOwner (SR2): asks the DAO for the given owner id only, never another")
    void selectByOwner_passesSameOwnerIdToDao() throws SQLException {
        // Arrange
        int ownerId = 1;
        when(planetDao.readPlanetsByOwner(ownerId)).thenReturn(new ArrayList<>(List.of(new Planet(1, "Earth", 1))));

        // Act
        planetService.selectByOwner(ownerId);

        // Assert
        verify(planetDao, times(1)).readPlanetsByOwner(ownerId);
        verify(planetDao, times(1)).readPlanetsByOwner(anyInt());
    }

    @Test
    @DisplayName("selectByOwner: owner with no planets returns an empty list, not null")
    void selectByOwner_ownerWithoutPlanets_returnsEmptyList() throws SQLException {
        // Arrange
        when(planetDao.readPlanetsByOwner(3)).thenReturn(new ArrayList<>());

        // Act
        List<Planet> result = planetService.selectByOwner(3);

        // Assert
        assertNotNull(result, "Expected an empty list, not null");
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("selectByOwner: DAO SQLException becomes PlanetFail with a friendly message")
    void selectByOwner_daoThrows_throwsPlanetFail() throws SQLException {
        // Arrange
        when(planetDao.readPlanetsByOwner(1)).thenThrow(new SQLException("database is locked"));

        // Act
        PlanetFail thrown = assertThrows(PlanetFail.class, () -> planetService.selectByOwner(1));

        // Assert
        assertEquals("There was an error trying to find your planets", thrown.getMessage());
    }
    @Test
    @DisplayName("deletePlanet: DAO deletes properly:Happy path for test")
    void deletePlanet_daoSuccessful() throws SQLException{
        //mock the process for deleting planet, planetDao.deletePlanet,planet
        when(planetDao.deletePlanet("Earth")).thenReturn(true);//this is for the deletePlanet action to be true
        ArrayList<Planet> dummyItems=new ArrayList<>();
        Planet itemTester=new Planet(1,"Earth",1);
        dummyItems.add(itemTester);
        when(planetDao.readPlanetsByOwner(1)).thenReturn(dummyItems);
        boolean value=planetService.deletePlanet(1,"Earth");
        assertTrue(value,"Did not complete happy path for service deletion");
    }

    @Test
    @DisplayName("deletePlanet:ThrowsSQLException")
    void deletePlanet_ThrowsSQLException() throws SQLException{
        when(planetDao.readPlanetsByOwner(2)).thenThrow(new SQLException("error in reading table"));

        PlanetFail thrown=assertThrows(PlanetFail.class,()->planetService.deletePlanet(2,"Earth"));

        assertEquals("Planet delete failed",thrown.getMessage());
    }

    @Test
    @DisplayName("deletePlanet: Reutrns Invalid Planet Name when nothing in user id")
    void deletePlanet_Invalid_When_NothingOwnedByUser() throws SQLException{
        when(planetDao.readPlanetsByOwner(2)).thenReturn(new ArrayList<>());//should be empty
        PlanetFail thrown=assertThrows(PlanetFail.class,()->planetService.deletePlanet(2,"Luna"));
        assertEquals("Invalid planet name",thrown.getMessage());
    }

    @Test
    @DisplayName("deletePlanet:Returns PlanetFail if planet unowned")
    void deletePlanet_unownedPlanet_throws_PlanetFail() throws SQLException{
        when(planetDao.deletePlanet("Earth")).thenReturn(false);//this is for the deletePlanet action to be true
        ArrayList<Planet> dummyItems=new ArrayList<>();
        Planet itemTester=new Planet(1,"Earth",1);
        dummyItems.add(itemTester);
        when(planetDao.readPlanetsByOwner(1)).thenReturn(dummyItems);
        PlanetFail thrown=assertThrows(PlanetFail.class,()->planetService.deletePlanet(2,"Mars"));
        assertEquals("Invalid planet name",thrown.getMessage());
    }
}
