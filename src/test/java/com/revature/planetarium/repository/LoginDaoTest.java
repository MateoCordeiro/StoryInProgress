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
    @DisplayName("Create a user and return the generated ID")
    void createUserSuccessfully() throws SQLException {

        // Arrange
        User newUser = new User();
        newUser.setUsername("TestUser");
        newUser.setPassword("TestPassword123");

        // Act
        Optional<User> result = userDao.createUser(newUser);

        // Assert
        assertTrue(result.isPresent());

        User createdUser = result.get();
        assertTrue(createdUser.getId() > 0);
        assertEquals("TestUser", createdUser.getUsername());
        assertEquals("TestPassword123", createdUser.getPassword());

        // Verify the created user can be retrieved from the database
        Optional<User> retrievedUser =
                userDao.findUserByUsername("TestUser");

        assertTrue(retrievedUser.isPresent());
        assertEquals(createdUser.getId(), retrievedUser.get().getId());
    }
    @Test
    @DisplayName("Throw SQLException when creating a user with an existing username")
    void createUserWithDuplicateUsername() throws SQLException {

        // Arrange
        User duplicateUser = new User();
        duplicateUser.setUsername("Batman");
        duplicateUser.setPassword("ValidPassword123");

        // Act & Assert
        assertThrows(SQLException.class, () -> userDao.createUser(duplicateUser));
    }

    @Test
    @DisplayName("Throw SQLException when creating a user with a null username")
    void createUserWithNullUsername() throws SQLException {

        // Arrange
        User invalidUser = new User();
        invalidUser.setUsername(null);
        invalidUser.setPassword("ValidPassword123");

        // Act & Assert
        assertThrows(SQLException.class, () -> userDao.createUser(invalidUser));
    }

    @Test
    @DisplayName("Throw SQLException when creating a user with a null password")
    void createUserWithNullPassword() throws SQLException {

        // Arrange
        User invalidUser = new User();
        invalidUser.setUsername("ValidUser");
        invalidUser.setPassword(null);

        // Act & Assert
        assertThrows(SQLException.class, () -> userDao.createUser(invalidUser));
    }
    @ParameterizedTest
    @ValueSource(strings = {
            "Ab12",                         // Too short
            "ThisUsernameIsWayTooLong1234567", // Too long (max is 30, this is 31)
            "1Batman",                     // Cannot start with a number
            "Bat man",                     // Contains a space
            "Batman!"                      // Contains an invalid character
    })
    @DisplayName("Throw SQLException when username violates database constraints")
    void createUserWithInvalidUsername(String username) throws SQLException {

        // Arrange
        User invalidUser = new User();
        invalidUser.setUsername(username);
        invalidUser.setPassword("ValidPassword123");

        // Act & Assert
        assertThrows(SQLException.class, () -> userDao.createUser(invalidUser));
    }
    @ParameterizedTest
    @ValueSource(strings = {
            "Ab12",                         // Too short
            "ThisUsernameIsWayTooLong1234567", // Too long (max is 30, this is 31)
            "password123",                 // Missing uppercase
            "PASSWORD123",                 // Missing lowercase
            "Password",                    // Missing number
            "Password123!"                 // Contains an invalid character
    })
    @DisplayName("Throw SQLException when password violates database constraints")
    void createUserWithInvalidPassword(String password) throws SQLException {

        // Arrange
        User invalidUser = new User();
        invalidUser.setUsername("ValidUser");
        invalidUser.setPassword(password);

        // Act & Assert
        assertThrows(SQLException.class, () -> userDao.createUser(invalidUser));
    }
}