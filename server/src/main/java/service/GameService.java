package service;

import dataaccess.*;
import model.*;

public class GameService {
    private final AuthDAO authDAO;
    private final GameDAO gameDAO;

    public GameService(AuthDAO authDAO, GameDAO gameDAO) {
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }

    public ListGamesResult listGames(ListGamesRequest request) throws DataAccessException {

    }

    public CreateGameResult createGame(CreateGameRequest req) throws DataAccessException {

    }

    public void joinGame(JoinGameRequest req) throws DataAccessException {

    }
}