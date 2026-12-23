package com.revature.planetarium.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.revature.planetarium.entities.User;
import com.revature.planetarium.exceptions.UserFail;
import com.revature.planetarium.repository.user.UserDao;
import com.revature.planetarium.service.user.UserService;
import com.revature.planetarium.service.user.UserServiceImp;

/*
 * KAN-73: Service-layer unit tests for UserService.createUser.
 * UserDao is mocked with Mockito, so no database is used.
 * Input users have id 0 (Service Layer Testing Requirements).
 *
 * Note: the service calls findUserByUsername for any non-null username before
 * it checks the username's length or characters, so every case with a non-null
 * username stubs that call (strict stubs).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KAN-73 UserService.createUser unit tests")
class UserServiceTest {

    private static final String VALID_USERNAME = "Wonder_Woman";
    private static final String VALID_PASSWORD = "Diana1941";
    private static final String SUCCESS = "User created successfully";
    private static final String INVALID_USERNAME = "Invalid username";
    private static final String INVALID_PASSWORD = "Invalid password";
    private static final String CREATE_FAILED = "Failed to create user, please try again";

    @Mock
    private UserDao userDao;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImp(userDao);
    }

    private static User inputUser(String username, String password) {
        return new User(0, username, password);
    }

    // Positive tests

    @Test
    @DisplayName("createUser: valid new user returns 'User created successfully' and calls the DAO once")
    void createUser_validUser_returnsSuccess() throws SQLException {
        // Arrange
        User user = inputUser(VALID_USERNAME, VALID_PASSWORD);
        when(userDao.findUserByUsername(VALID_USERNAME)).thenReturn(Optional.empty());
        when(userDao.createUser(user)).thenReturn(Optional.of(new User(3, VALID_USERNAME, VALID_PASSWORD)));

        // Act
        String result = userService.createUser(user);

        // Assert
        assertEquals(SUCCESS, result);
        verify(userDao, times(1)).createUser(user);
    }

    @ParameterizedTest(name = "{2}: createUser(\"{0}\", \"{1}\") succeeds")
    @CsvSource({
        "Diana, Diana1941, username 5 chars (min)",
        "Abcdefghijklmnopqrstuvwxyz1234, Diana1941, username 30 chars (max)",
        "Wonder_Woman, Ab1cd, password 5 chars (min)",
        "Wonder_Woman, Abcdefghijklmnopqrstuvwxyz1234, password 30 chars (max)",
        "Wonder_Woman, Diana_19-41, password with _ and -"
    })
    @DisplayName("createUser: boundary-valid username and password return 'User created successfully'")
    void createUser_boundaryValid_returnsSuccess(String username, String password, String description) throws SQLException {
        // Arrange
        User user = inputUser(username, password);
        when(userDao.findUserByUsername(username)).thenReturn(Optional.empty());
        when(userDao.createUser(user)).thenReturn(Optional.of(new User(3, username, password)));

        // Act
        String result = userService.createUser(user);

        // Assert
        assertEquals(SUCCESS, result, "Expected success for " + description);
    }

    // Negative tests: "Invalid username"

    @Test
    @DisplayName("createUser: null username throws UserFail 'Invalid username' and never calls createUser")
    void createUser_nullUsername_throwsInvalidUsername() throws SQLException {
        // Arrange
        User user = inputUser(null, VALID_PASSWORD);

        // Act
        UserFail ex = assertThrows(UserFail.class, () -> userService.createUser(user));

        // Assert
        assertEquals(INVALID_USERNAME, ex.getMessage());
        verify(userDao, never()).createUser(any());
    }

    @Test
    @DisplayName("createUser: username already taken throws UserFail 'Invalid username' and never calls createUser")
    void createUser_usernameTaken_throwsInvalidUsername() throws SQLException {
        // Arrange
        User user = inputUser("Batman", VALID_PASSWORD);
        when(userDao.findUserByUsername("Batman"))
                .thenReturn(Optional.of(new User(1, "Batman", "Iamthenight1939")));

        // Act
        UserFail ex = assertThrows(UserFail.class, () -> userService.createUser(user));

        // Assert
        assertEquals(INVALID_USERNAME, ex.getMessage());
        verify(userDao, never()).createUser(any());
    }

    @ParameterizedTest(name = "createUser(\"{0}\") throws 'Invalid username': {1}")
    @CsvSource(emptyValue = "", value = {
        "Dian, 4 chars",
        "Abcdefghijklmnopqrstuvwxyz12345, 31 chars",
        "'', empty",
        "1Diana, starts with a digit",
        "_Diana, starts with _",
        "Dia!na, contains !",
        "'Dia na', contains a space"
    })
    @DisplayName("createUser: username with bad length or characters throws UserFail 'Invalid username' and never calls createUser")
    void createUser_invalidUsername_throwsInvalidUsername(String username, String description) throws SQLException {
        // Arrange
        User user = inputUser(username, VALID_PASSWORD);
        when(userDao.findUserByUsername(username)).thenReturn(Optional.empty());

        // Act
        UserFail ex = assertThrows(UserFail.class, () -> userService.createUser(user));

        // Assert
        assertEquals(INVALID_USERNAME, ex.getMessage());
        verify(userDao, never()).createUser(any());
    }

    // Negative tests: "Invalid password"

    @Test
    @DisplayName("createUser: null password throws UserFail 'Invalid password' and never calls createUser")
    void createUser_nullPassword_throwsInvalidPassword() throws SQLException {
        // Arrange
        User user = inputUser(VALID_USERNAME, null);
        when(userDao.findUserByUsername(VALID_USERNAME)).thenReturn(Optional.empty());

        // Act
        UserFail ex = assertThrows(UserFail.class, () -> userService.createUser(user));

        // Assert
        assertEquals(INVALID_PASSWORD, ex.getMessage());
        verify(userDao, never()).createUser(any());
    }

    @ParameterizedTest(name = "createUser(password \"{0}\") throws 'Invalid password': {1}")
    @CsvSource(emptyValue = "", value = {
        "Ab1c, 4 chars",
        "Abcdefghijklmnopqrstuvwxyz12345, 31 chars",
        "'', empty",
        "DIANA1941, missing lowercase",
        "diana1941, missing uppercase",
        "DianaPrince, missing digit",
        "Diana!1941, contains !"
    })
    @DisplayName("createUser: password with bad length or characters throws UserFail 'Invalid password' and never calls createUser")
    void createUser_invalidPassword_throwsInvalidPassword(String password, String description) throws SQLException {
        // Arrange
        User user = inputUser(VALID_USERNAME, password);
        when(userDao.findUserByUsername(VALID_USERNAME)).thenReturn(Optional.empty());

        // Act
        UserFail ex = assertThrows(UserFail.class, () -> userService.createUser(user));

        // Assert
        assertEquals(INVALID_PASSWORD, ex.getMessage());
        verify(userDao, never()).createUser(any());
    }

    @Test
    @DisplayName("createUser: password starting with a digit '1Diana941' throws UserFail 'Invalid password' (SRS: must start with a letter)")
    void createUser_passwordStartsWithDigit_throwsInvalidPassword() throws SQLException {
        // Expected defect: service does not check that the password starts with a letter.
        // Arrange: stub the DAO so that a call would succeed
        User user = inputUser(VALID_USERNAME, "1Diana941");
        when(userDao.findUserByUsername(VALID_USERNAME)).thenReturn(Optional.empty());
        when(userDao.createUser(user)).thenReturn(Optional.of(new User(3, VALID_USERNAME, "1Diana941")));

        // Act
        UserFail ex = assertThrows(UserFail.class, () -> userService.createUser(user));

        // Assert
        assertEquals(INVALID_PASSWORD, ex.getMessage());
        verify(userDao, never()).createUser(any());
    }

    // DAO errors

    @ParameterizedTest(name = "DAO throws \"{0}\" -> \"{1}\"")
    @CsvSource({
        "CHECK constraint failed: username_length_check, Invalid username",
        "CHECK constraint failed: password_character_check, Invalid password"
    })
    @DisplayName("createUser: DAO constraint SQLException is mapped to the matching UserFail message")
    void createUser_daoConstraintError_mapsToUserFail(String sqlMessage, String expectedMessage) throws SQLException {
        // Arrange
        User user = inputUser(VALID_USERNAME, VALID_PASSWORD);
        when(userDao.findUserByUsername(VALID_USERNAME)).thenReturn(Optional.empty());
        when(userDao.createUser(user)).thenThrow(new SQLException(sqlMessage));

        // Act
        UserFail ex = assertThrows(UserFail.class, () -> userService.createUser(user));

        // Assert
        assertEquals(expectedMessage, ex.getMessage());
    }

    @Test
    @DisplayName("createUser: DAO createUser returns Optional.empty() -> UserFail 'Failed to create user, please try again'")
    void createUser_daoReturnsEmpty_throwsCreateFailed() throws SQLException {
        // Arrange
        User user = inputUser(VALID_USERNAME, VALID_PASSWORD);
        when(userDao.findUserByUsername(VALID_USERNAME)).thenReturn(Optional.empty());
        when(userDao.createUser(user)).thenReturn(Optional.empty());

        // Act
        UserFail ex = assertThrows(UserFail.class, () -> userService.createUser(user));

        // Assert
        assertEquals(CREATE_FAILED, ex.getMessage());
    }

    @Test
    @DisplayName("createUser: findUserByUsername throws SQLException('db down') -> UserFail 'Failed to create user, please try again'")
    void createUser_findUserThrows_throwsCreateFailed() throws SQLException {
        // Arrange
        User user = inputUser(VALID_USERNAME, VALID_PASSWORD);
        when(userDao.findUserByUsername(VALID_USERNAME)).thenThrow(new SQLException("db down"));

        // Act
        UserFail ex = assertThrows(UserFail.class, () -> userService.createUser(user));

        // Assert
        assertEquals(CREATE_FAILED, ex.getMessage());
        verify(userDao, never()).createUser(any());
    }
}
