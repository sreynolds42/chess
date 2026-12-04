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

    private void errorCatcher(WsMessageContext ctx, String message) {
        ServerMessage error = new ServerMessage(ServerMessage.ServerMessageType.ERROR);
        error.setError(message);
        connections.send(ctx, error);
    }

    @Override
    public void handleMessage(WsMessageContext ctx) {
        try {
            UserGameCommand action = new Gson().fromJson(ctx.message(), UserGameCommand.class);
            AuthData auth = authDAO.getAuth(action.getAuthToken());
            GameData game = gameDAO.getGame(action.getGameID());

            if (auth == null) {
                errorCatcher(ctx, "Error: Authentication error ");
                return;
            }
            if (game == null) {
                errorCatcher(ctx, "Error: Game not found ");
                return;
            }

            if (action.getCommandType() == UserGameCommand.CommandType.CONNECT) {
                connect(ctx, auth, game);
            } else if (action.getCommandType() == UserGameCommand.CommandType.MAKE_MOVE) {
                makeMove(ctx, auth, game, action.getMove());
            } else if (action.getCommandType() == UserGameCommand.CommandType.LEAVE) {
                leave(ctx, auth, game);
            } else if (action.getCommandType() == UserGameCommand.CommandType.RESIGN) {
                resign(ctx, auth, game);
            }
        } catch (Exception error) {
            errorCatcher(ctx, "Error: " + error.getMessage());
        }
    }

    // actions
    private void connect(WsMessageContext ctx, AuthData auth, GameData game){
        //FIX THIS ONE
        connections.add(ctx, auth.username(), game.gameID());

        ServerMessage loadGame = new ServerMessage(ServerMessage.ServerMessageType.LOAD_GAME);
        loadGame.setGame(game.game());
        connections.send(ctx, loadGame);

        String role = "observer";
        if(auth.username().equals(game.whiteUsername())){
            role = "WHITE";
        }
        else if(auth.username().equals(game.blackUsername())){
            role = "BLACK";
        }

        ServerMessage notification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
        notification.setMsg(String.format("%s joined the game as %s", auth.username(), role));
        connections.broadcastAll(game.gameID(), ctx, notification);
    }
    private void makeMove(WsMessageContext ctx, AuthData auth, GameData game, ChessMove move){
        if(resignedGames.contains(game.gameID())){
            errorCatcher(ctx, "Error: Game already ended");
            return;
        }
    }
    private void leave(WsMessageContext ctx, AuthData auth, GameData game){
        if(auth.username().equals(game.whiteUsername())){
            try {
                gameDAO.updateGame(new GameData(game.gameID(), null, game.blackUsername(), game.gameName(), game.game()));
            } catch (DataAccessException error) {
                throw new RuntimeException("Error: Leave failed");
            }
        }
        else if(auth.username().equals(game.blackUsername())){
            try {
                gameDAO.updateGame(new GameData(game.gameID(), game.whiteUsername(), null, game.gameName(), game.game()));
            } catch (DataAccessException error) {
                throw new RuntimeException("Error: Leave failed");
            }
        }

        connections.remove(ctx);
        ServerMessage notification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
        notification.setMsg(String.format("%s left the game", auth.username()));
        connections.broadcastAll(game.gameID(), ctx, notification);
    }

    private void resign(WsMessageContext ctx, AuthData auth, GameData game) {
        if (auth.username().equals(game.whiteUsername())) {
            if (resignedGames.contains(game.gameID())) {
                errorCatcher(ctx, "Error: game already ended");
                return;
            }
            resignedGames.add(game.gameID());
            ServerMessage notification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
            notification.setMsg(String.format("%s resigned the game", auth.username()));
            connections.broadcastAll(game.gameID(), null, notification);
        } else if (auth.username().equals(game.blackUsername())) {
            if (resignedGames.contains(game.gameID())) {
                errorCatcher(ctx, "Error: game already ended");
                return;
            }
            resignedGames.add(game.gameID());
            ServerMessage notification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
            notification.setMsg(String.format("%s resigned the game", auth.username()));
            connections.broadcastAll(game.gameID(), null, notification);
        } else {
            errorCatcher(ctx, "Error: only players can resign");
        }
    }
}
