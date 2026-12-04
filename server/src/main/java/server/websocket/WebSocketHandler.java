package server.websocket;

import com.google.gson.Gson;
import dataaccess.*;
import io.javalin.websocket.*;
import model.*;
import websocket.commands.UserGameCommand;
import websocket.messages.ServerMessage;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {

    private final ConnectionManager connections;
    private final AuthDAO authDAO;
    private final GameDAO gameDAO;
    private final Set<Integer> resignedGames = ConcurrentHashMap.newKeySet();

    public WebSocketHandler(ConnectionManager connections, AuthDAO authDAO, GameDAO gameDAO) {
        this.connections = connections;
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }


    // connection and closing
    @Override
    public void handleConnect(WsConnectContext ctx) {
        System.out.println("Websocket connected");
        ctx.enableAutomaticPings();
    }

    @Override
    public void handleClose(WsCloseContext ctx) {
        System.out.println("Websocket closed");
        connections.remove(ctx);
    }

    private ServerMessage errorCatcher(WsMessageContext ctx, String message) {
        ServerMessage error = new ServerMessage(ServerMessage.ServerMessageType.ERROR);
        error.setError(message);
        connections.send(ctx, error);
    }

    @Override
    public void handleMessage(WsMessageContext ctx) {
        UserGameCommand action = new Gson().fromJson(ctx.message(), UserGameCommand.class);
        AuthData auth = authDAO.getAuth(command.getAuthToken());
        GameData game = gameDAO.getGame(command.getGameID());

        if (auth == null){
            errorCatcher(ctx, "Error: Authentification error ");
        }
        if (game == null) {
            errorCatcher(ctx, "Error: Game not found ");
            return;
        }
        AuthData auth;
        GameData game;
        try {
            auth = authDAO.getAuth(command.getAuthToken());
            game = gameDAO.getGame(command.getGameID());
    }


    @Override
    public void handleClose(WsCloseContext ctx) {
        System.out.println("Websocket closed");
        leave(new SessionConnection(ctx.session));
    }

    /**
     * Used by both an explicit EXIT and a dropped socket. The name comes from the
     * recorded ENTER rather than the client, and nothing is announced for a
     * connection that never entered or has already left.
     */

}
