package com.revature.planetarium.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.revature.planetarium.entities.User;
import com.revature.planetarium.repository.user.UserDao;
import com.revature.planetarium.repository.user.UserDaoImp;

/*
 * KAN-72: Repository integration tests for UserDao.createUser, run against a
 * real SQLite database (target/planetarium-test.db) reset to the seed data
 * before every test.
 *
 * Seed data: users Batman (id 1), Superman (id 2).
 *
 * users table constraints (setup-reset.sql):
 *   username unique, 5-30 chars, starts with a letter, only [a-zA-Z0-9_-]
 *   password 5-30 chars, at least one lowercase, uppercase and digit,
 *            starts with a letter, only [a-zA-Z0-9_-]
 *
 * Every negative case breaks exactly one rule; the other field stays valid.
 */
@DisplayName("KAN-72 UserDao.createUser integration tests")
class UserDaoTest extends RepositoryTestBase {

    private static final String VALID_USERNAME = "Wonder_Woman";
    private static final String VALID_PASSWORD = "Diana1941";

    private UserDao userDao;

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImp();
    }

    private static User newUser(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        return user;
    }

    // Positive tests

    @Test
    @DisplayName("createUser: valid new user returns the user with a new id (not 1 or 2) and the same username")
    void createUser_validUser_returnsUserWithNewId() throws SQLException {
        // Arrange
        User user = newUser(VALID_USERNAME, VALID_PASSWORD);

        // Act
        Optional<User> result = userDao.createUser(user);

        // Assert
        assertTrue(result.isPresent(), "Expected the created user to be returned");
        User created = result.get();
        assertTrue(created.getId() > 0, "Expected a positive generated id, got " + created.getId());
        assertNotEquals(1, created.getId(), "New user must not reuse Batman's id");
        assertNotEquals(2, created.getId(), "New user must not reuse Superman's id");
        assertEquals(VALID_USERNAME, created.getUsername());
    }

    @Test
    @DisplayName("createUser: created user is persisted and can be found with findUserByUsername")
    void createUser_validUser_isPersisted() throws SQLException {
        // Arrange
        int createdId = userDao.createUser(newUser(VALID_USERNAME, VALID_PASSWORD)).orElseThrow().getId();

        // Act
        Optional<User> found = userDao.findUserByUsername(VALID_USERNAME);

        // Assert
        assertTrue(found.isPresent(), "Expected the new user to be found in the database");
        assertEquals(createdId, found.get().getId());
        assertEquals(VALID_USERNAME, found.get().getUsername());
        assertEquals(VALID_PASSWORD, found.get().getPassword());
    }

    @ParameterizedTest(name = "{2}: createUser(\"{0}\", \"{1}\") succeeds")
    @CsvSource({
        "Diana, Diana1941, username 5 chars (min)",
        "Abcdefghijklmnopqrstuvwxyz1234, Diana1941, username 30 chars (max)",
        "Wonder_Woman, Ab1cd, password 5 chars (min)",
        "Wonder_Woman, Abcdefghijklmnopqrstuvwxyz1234, password 30 chars (max)"
    })
    @DisplayName("createUser: boundary-length username and password are accepted")
    void createUser_boundaryLengths_succeeds(String username, String password, String description) throws SQLException {
        // Arrange
        User user = newUser(username, password);

        // Act
        Optional<User> result = userDao.createUser(user);

        // Assert
        assertTrue(result.isPresent(), "Expected user to be created for " + description);
        assertTrue(result.get().getId() > 2, "Expected a new id after the seed users");
        assertEquals(username, result.get().getUsername());
    }

    // Negative tests

    @Test
    @DisplayName("createUser: duplicate username 'Batman' throws SQLException (UNIQUE constraint)")
    void createUser_duplicateUsername_throws() {
        // Arrange
        User user = newUser("Batman", VALID_PASSWORD);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> userDao.createUser(user));

        // Assert
        assertTrue(ex.getMessage().contains("UNIQUE constraint failed: users.username"),
                "Unexpected message: " + ex.getMessage());
    }

    @ParameterizedTest(name = "createUser(\"{0}\") throws: username {1}")
    @CsvSource({
        "Dian,                            4 chars",
        "Abcdefghijklmnopqrstuvwxyz12345, 31 chars"
    })
    @DisplayName("createUser: username shorter than 5 or longer than 30 chars throws SQLException (username_length_check)")
    void createUser_usernameBadLength_throws(String username, String description) {
        // Arrange
        User user = newUser(username, VALID_PASSWORD);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> userDao.createUser(user));

        // Assert
        assertTrue(ex.getMessage().contains("username_length_check"),
                "Unexpected message: " + ex.getMessage());
    }

    @ParameterizedTest(name = "createUser(\"{0}\") throws")
    @ValueSource(strings = {"1Diana", "_Diana", "Dia!na", "Dia na"})
    @DisplayName("createUser: username starting with a digit/underscore or containing '!' or a space throws SQLException (username_character_check)")
    void createUser_usernameBadCharacters_throws(String username) {
        // Arrange
        User user = newUser(username, VALID_PASSWORD);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> userDao.createUser(user));

        // Assert
        assertTrue(ex.getMessage().contains("username_character_check"),
                "Unexpected message: " + ex.getMessage());
    }

    @ParameterizedTest(name = "createUser(password \"{0}\") throws: password {1}")
    @CsvSource({
        "Ab1c, 4 chars",
        "Abcdefghijklmnopqrstuvwxyz12345, 31 chars"
    })
    @DisplayName("createUser: password shorter than 5 or longer than 30 chars throws SQLException (password_length_check)")
    void createUser_passwordBadLength_throws(String password, String description) {
        // Arrange
        User user = newUser(VALID_USERNAME, password);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> userDao.createUser(user));

        // Assert
        assertTrue(ex.getMessage().contains("password_length_check"),
                "Unexpected message: " + ex.getMessage());
    }

    @ParameterizedTest(name = "createUser(password \"{0}\") throws: {1}")
    @CsvSource({
        "DIANA1941, missing lowercase",
        "diana1941, missing uppercase",
        "DianaPrince, missing digit",
        "1Diana941, starts with a digit",
        "Diana!1941, contains '!'"
    })
    @DisplayName("createUser: password breaking a character rule throws SQLException (password_character_check)")
    void createUser_passwordBadCharacters_throws(String password, String description) {
        // Arrange
        User user = newUser(VALID_USERNAME, password);

        // Act
        SQLException ex = assertThrows(SQLException.class, () -> userDao.createUser(user));

        // Assert
        assertTrue(ex.getMessage().contains("password_character_check"),
                "Unexpected message: " + ex.getMessage());
    }
}
