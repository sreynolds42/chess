package server;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.*;
import service.*;
import dataaccess.*;
import server.websocket.ConnectionManager;
import server.websocket.WebSocketHandler;

import java.util.Map;

public class Server {

    private final Javalin javalin;
    private final UserDAO userDAO = new SQLUserDAO();
    private final AuthDAO authDAO = new SQLAuthDAO();
    private final GameDAO gameDAO = new SQLGameDAO();

    private final UserService userService =
            new UserService(userDAO, authDAO, gameDAO);

    private final GameService gameService =
            new GameService(authDAO, gameDAO);

    private WebSocketHandler webSocketHandler;

    public Server() {

    }

    private void clear(Context ctx) {

    }

    private void register(Context ctx) {

    }

    private void login(Context ctx) {

    }

    private void logout(Context ctx) {

    }

    private void listGames(Context ctx) {

    }

    private void createGame(Context ctx) {

    }

    private void joinGame(Context ctx) {

    }

    private void handleException(Context ctx, Exception e) {

    }

    public int run(int javalinPort) {
        javalin.start(javalinPort);
        return javalin.port();
    }

    public void stop() {
        javalin.stop();
    }
}