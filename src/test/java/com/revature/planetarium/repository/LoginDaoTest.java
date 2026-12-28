package com.revature.planetarium.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.Optional;

import com.revature.planetarium.repository.user.UserDao;
import com.revature.planetarium.repository.user.UserDaoImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.revature.planetarium.entities.User;

/**
 * KAN-74: Integration tests for UserDao.findUserByUsername().
 * Verifies successful user retrieval and empty Optional results
 * for usernames that do not exist using the real SQLite test database.
 * The database is reset before each test.
 */
class LoginDaoTest extends RepositoryTestBase {

    private UserDao userDao;

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImp();
    }

    @Test
    @DisplayName("Find Batman by username")
    void findBatmanByUsername() throws SQLException {

        // Arrange
        String username = "Batman";

        // Act
        Optional<User> result = userDao.findUserByUsername(username);

        // Assert
        assertTrue(result.isPresent());

        User user = result.get();
        assertEquals(1, user.getId());
        assertEquals("Batman", user.getUsername());
        assertEquals("Iamthenight1939", user.getPassword());
    }

    @Test
    @DisplayName("Find Superman by username")
    void findSupermanByUsername() throws SQLException {

        // Arrange
        String username = "Superman";

        // Act
        Optional<User> result = userDao.findUserByUsername(username);

        // Assert
        assertTrue(result.isPresent());

        User user = result.get();
        assertEquals(2, user.getId());
        assertEquals("Superman", user.getUsername());
        assertEquals("Iamop1938", user.getPassword());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "WonderWoman",
            "batman",
            "BATMAN",
            ""
    })
    @DisplayName("Return empty Optional when username does not exist")
    void findUserByInvalidUsername(String username) throws SQLException {

        // Act
        Optional<User> result = userDao.findUserByUsername(username);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Return empty Optional when username contains SQL injection")
    void findUserWithSqlInjection() throws SQLException {

        // Arrange
        String username = "' OR '1'='1";

        // Act
        Optional<User> result = userDao.findUserByUsername(username);

        // Assert
        assertTrue(result.isEmpty());
    }


}