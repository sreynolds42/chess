package service;

import dataaccess.*;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {
    private UserDAO userDAO;
    private AuthDAO authDAO;
    private GameDAO gameDAO;
    private UserService userService;

    @BeforeEach
    void setUp() throws DataAccessException {

    }

    @Test
    void registerSuccess() throws DataAccessException {

    }

    @Test
    void registerBadRequest() {

    }

    @Test
    void registerAlreadyTaken() throws DataAccessException {

    }

    @Test
    void loginSuccess() throws DataAccessException {

    }

    @Test
    void loginUnauthorized() {

    }

    @Test
    void logoutSuccess() throws DataAccessException {

    }

    @Test
    void logoutUnauthorized() {

    }

    @Test
    void clear() throws DataAccessException {

    }
}