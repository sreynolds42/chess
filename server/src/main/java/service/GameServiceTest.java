package service;

import dataaccess.*;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameServiceTest {
    private AuthDAO authDAO;
    private GameDAO gameDAO;
    private GameService gameService;
    private String validAuthToken;

    @BeforeEach
    void setUp() throws DataAccessException {

    }

    @Test
    void listGamesSuccess() throws DataAccessException {

    }

    @Test
    void listGamesUnauthorized() {

    }

    @Test
    void createGameSuccess() throws DataAccessException {

    }

    @Test
    void createGameBadRequest() {

    }

    @Test
    void createGameUnauthorized() {

    }

    @Test
    void joinGameSuccess() throws DataAccessException {

    }

    @Test
    void joinGameAlreadyTaken() throws DataAccessException {

    }

    @Test
    void joinGameUnauthorized() throws DataAccessException {

    }

    @Test
    void joinGameBadRequest() throws DataAccessException {

    }
}