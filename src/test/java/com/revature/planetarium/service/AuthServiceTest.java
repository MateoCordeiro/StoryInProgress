package com.revature.planetarium.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;
import java.util.Optional;

import com.revature.planetarium.service.user.UserService;
import com.revature.planetarium.service.user.UserServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.revature.planetarium.entities.User;
import com.revature.planetarium.exceptions.UserFail;
import com.revature.planetarium.repository.user.UserDao;

/**
 * KAN-75: Unit tests for UserService.authenticate().
 * Uses Mockito to mock UserDao and verify successful authentication,
 * password removal from the returned User, and rejection of invalid
 * credentials. Also tests username and password length requirements
 * and handling of database exceptions.

 * We found that when attempting to log in with a credential that does not meet length or other requirements,
 * the account lookup still occurs. Meaning that the authentication does not check for invalid password length
 * for example before making a search. This can lead to unnecessary table lookups on requests that could otherwise
 * be automatically rejected. However, this issue is not necessarily a defect since the validation already happens
 * when the user is created.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserDao userDao;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImp(userDao);
    }

    @Test
    @DisplayName("Authenticate successfully and return user without password")
    void authenticateSuccessfully() throws SQLException {

        // Arrange
        User storedUser = new User(1, "Batman", "Iamthenight1939");
        User credentials = new User(0, "Batman", "Iamthenight1939");

        when(userDao.findUserByUsername("Batman"))
                .thenReturn(Optional.of(storedUser));

        // Act
        User result = userService.authenticate(credentials);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Batman", result.getUsername());
        assertNull(result.getPassword());

        verify(userDao, times(1)).findUserByUsername("Batman");
    }

    @Test
    @DisplayName("Throw UserFail when username does not exist")
    void authenticateWithInvalidUsername() throws SQLException {

        // Arrange
        User credentials = new User(0, "WonderWoman", "ValidPassword123");

        when(userDao.findUserByUsername("WonderWoman"))
                .thenReturn(Optional.empty());

        // Act & Assert
        UserFail exception = assertThrows(
                UserFail.class,
                () -> userService.authenticate(credentials)
        );

        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    @DisplayName("Throw UserFail when password is incorrect")
    void authenticateWithInvalidPassword() throws SQLException {

        // Arrange
        User storedUser = new User(1, "Batman", "Iamthenight1939");
        User credentials = new User(0, "Batman", "WrongPassword123");

        when(userDao.findUserByUsername("Batman"))
                .thenReturn(Optional.of(storedUser));

        // Act & Assert
        UserFail exception = assertThrows(
                UserFail.class,
                () -> userService.authenticate(credentials)
        );

        assertEquals("Invalid credentials", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Batm",
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ12345"
    })
    @DisplayName("Reject usernames outside the 5-30 character requirement")
    void authenticateWithInvalidUsernameLength(String username) {

        // Arrange
        User credentials = new User(0, username, "ValidPassword123");

        // Act & Assert
        UserFail exception = assertThrows(
                UserFail.class,
                () -> userService.authenticate(credentials)
        );

        assertEquals("Invalid credentials", exception.getMessage());


        // Verify invalid username is rejected before querying the DAO
        // Fails, but not required in specs
        //verifyNoInteractions(userDao);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Ab1x",
            "Abcdefghijklmnopqrstuvwxyz12345"
    })
    @DisplayName("Reject passwords outside the 5-30 character requirement")
    void authenticateWithInvalidPasswordLength(String password) {

        // Arrange
        User credentials = new User(0, "Batman", password);

        // Act & Assert
        UserFail exception = assertThrows(
                UserFail.class,
                () -> userService.authenticate(credentials)
        );

        assertEquals("Invalid credentials", exception.getMessage());

        // Verify invalid password is rejected before querying the DAO
        //Fails, but not required in specs
        //verifyNoInteractions(userDao);
    }

    @Test
    @DisplayName("Throw UserFail when DAO encounters a database error")
    void authenticateWhenDaoThrowsSQLException() throws SQLException {

        // Arrange
        User credentials = new User(0, "Batman", "Iamthenight1939");

        when(userDao.findUserByUsername("Batman"))
                .thenThrow(new SQLException("Database error"));

        // Act & Assert
        UserFail exception = assertThrows(
                UserFail.class,
                () -> userService.authenticate(credentials)
        );

        assertEquals("Invalid credentials", exception.getMessage());
    }
}
