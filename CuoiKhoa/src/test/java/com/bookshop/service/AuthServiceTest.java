package com.bookshop.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class AuthServiceTest {

    @Test
    void login_returns_user_when_credentials_valid() {
        // Arrange
        AuthService authService = new AuthService();

        // Act
        var user = authService.login("user", "pass");

        // Assert
        assertThat(user.getUsername(), equalTo("user"));
    }

    @Test
    void login_throws_when_credentials_invalid() {
        // Arrange
        AuthService authService = new AuthService();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> authService.login("user", "wrong"));
    }

    // // Negative

    @Test
    void login_throws_when_username_null() {
        // Arrange
        AuthService authService = new AuthService();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> authService.login(null, "pass"));
    }

    @Test
    void login_throws_when_password_null() {
        // Arrange
        AuthService authService = new AuthService();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> authService.login("user", null));
    }

    @ParameterizedTest(name = "username=\"{0}\", password=\"{1}\" -> throws")
    @CsvSource({
            "'', pass",
            "'   ', pass",
            "user, ''",
            "user, '   '"
    })
    void login_throws_when_username_or_password_blank(String username, String password) {
        // Arrange
        AuthService authService = new AuthService();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> authService.login(username, password));
    }
}



