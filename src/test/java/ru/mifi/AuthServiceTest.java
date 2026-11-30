package ru.mifi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mifi.model.User;
import ru.mifi.repository.InMemoryUserRepository;
import ru.mifi.service.AuthService;

import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {
    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(new InMemoryUserRepository());
    }

    @Test
    void testSuccessfulRegistrationAndLogin() {
        authService.register("ivan", "12345");
        User loggedInUser = authService.login("ivan", "12345");
        
        assertNotNull(loggedInUser);
        assertEquals("ivan", loggedInUser.getLogin());
    }

    @Test
    void testLoginWithWrongPasswordThrowsException() {
        authService.register("ivan", "12345");
        
        Exception exception = assertThrows(SecurityException.class, () -> {
            authService.login("ivan", "wrong_password");
        });
        assertTrue(exception.getMessage().contains("Неверный пароль"));
    }
}