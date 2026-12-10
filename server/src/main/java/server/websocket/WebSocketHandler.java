
package server.websocket;

import chess.ChessMove;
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
    private final Gson gson = ConnectionManager.createGson();
    private final Set<Integer> resignedGames = ConcurrentHashMap.newKeySet();

    public WebSocketHandler(ConnectionManager connections, AuthDAO authDAO, GameDAO gameDAO) {
        this.connections = connections;
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }


    // connection and closing
    @Override
    public void handleConnect(WsConnectContext ctx) {

    }

    @Override
    public void handleClose(WsCloseContext ctx) {

    }

    private void errorCatcher(WsMessageContext ctx, String message) {

    }

    private boolean isGameOver(chess.ChessGame game, int gameID) {

    }

    @Override
    public void handleMessage(WsMessageContext ctx) {

    }

    // actions
    private void connect(WsMessageContext ctx, AuthData auth, GameData game) {

    }

    private void makeMove(WsMessageContext ctx, AuthData auth, GameData game, ChessMove move) {


    }

    private void leave(WsMessageContext ctx, AuthData auth, GameData game) {


    }

    private void resign(WsMessageContext ctx, AuthData auth, GameData game) {

    }

    // so that games arent saved as resigned
    public void clearResignedGames() {
        resignedGames.clear();
    }
}