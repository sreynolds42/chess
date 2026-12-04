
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

    private boolean isGameOver(chess.ChessGame game, int gameID) {
        return resignedGames.contains(gameID)
                || game.isInCheckmate(chess.ChessGame.TeamColor.WHITE)
                || game.isInCheckmate(chess.ChessGame.TeamColor.BLACK)
                || game.isInStalemate(chess.ChessGame.TeamColor.WHITE)
                || game.isInStalemate(chess.ChessGame.TeamColor.BLACK);
    }

    @Override
    public void handleMessage(WsMessageContext ctx) {
        System.out.println("WEBSOCKET MESSAGE RECEIVED: " + ctx.message());

        try {
            UserGameCommand action = gson.fromJson(ctx.message(), UserGameCommand.class);

            System.out.println("COMMAND TYPE: " + action.getCommandType());
            System.out.println("GAME ID: " + action.getGameID());
            System.out.println("MOVE: " + action.getMove());

            if (action.getMove() != null) {
                System.out.println("START: " + action.getMove().getStartPosition());
                System.out.println("END: " + action.getMove().getEndPosition());
            }

            AuthData auth = authDAO.getAuth(action.getAuthToken());
            GameData game = gameDAO.getGame(action.getGameID());

            if (auth == null) {
                errorCatcher(ctx, "Error: Authentication error");
                return;
            }

            if (game == null) {
                errorCatcher(ctx, "Error: Game not found");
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
            String message = error.getMessage();

            if (message == null || message.isBlank()) {
                message = "Invalid move";
            }

            errorCatcher(ctx, "Error: " + message);
        }
    }

    // actions
    private void connect(WsMessageContext ctx, AuthData auth, GameData game) {
        System.out.println("CONNECT METHOD REACHED");

        connections.add(ctx, auth.username(), game.gameID());

        ServerMessage loadGame = new ServerMessage(ServerMessage.ServerMessageType.LOAD_GAME);
        loadGame.setGame(game.game());

        System.out.println("TYPE: " + loadGame.getServerMessageType());
        System.out.println("JSON: " + gson.toJson(loadGame));

        connections.send(ctx, loadGame);

        String role = "observer";

        if (auth.username().equals(game.whiteUsername())) {
            role = "WHITE";
        } else if (auth.username().equals(game.blackUsername())) {
            role = "BLACK";
        }

        ServerMessage notification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
        notification.setMsg(String.format("%s joined the game as %s", auth.username(), role));

        connections.broadcastAll(game.gameID(), ctx, notification);
    }

    private void makeMove(WsMessageContext ctx, AuthData auth, GameData game, ChessMove move) {

        var chessGame = game.game();

        if (isGameOver(chessGame, game.gameID())) {
            errorCatcher(ctx, "Error: Game already ended");
            return;
        }

        if (move == null) {
            errorCatcher(ctx, "Error: Invalid move");
            return;
        }

        chess.ChessGame.TeamColor playerColor = null;

        if (auth.username().equals(game.whiteUsername())) {
            playerColor = chess.ChessGame.TeamColor.WHITE;
        } else if (auth.username().equals(game.blackUsername())) {
            playerColor = chess.ChessGame.TeamColor.BLACK;
        }

        if (playerColor == null) {
            errorCatcher(ctx, "Error: observers cannot make moves");
            return;
        }

        if (chessGame.getTeamTurn() != playerColor) {
            errorCatcher(ctx, "Error: not your turn");
            return;
        }

        try {
            chessGame.makeMove(move);

            gameDAO.updateGame(new GameData(
                    game.gameID(),
                    game.whiteUsername(),
                    game.blackUsername(),
                    game.gameName(),
                    chessGame
            ));

        } catch (Exception error) {
            String message = error.getMessage();

            if (message == null || message.isBlank()) {
                message = "Invalid move";
            }

            errorCatcher(ctx, "Error: " + message);
            return;
        }

        ServerMessage loadGame = new ServerMessage(ServerMessage.ServerMessageType.LOAD_GAME);
        loadGame.setGame(chessGame);

        connections.broadcastAll(game.gameID(), null, loadGame);

        ServerMessage moveNotification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
        moveNotification.setMsg(String.format("%s moved %s", auth.username(), move));

        connections.broadcastAll(game.gameID(), ctx, moveNotification);

        var opponent = chess.ChessGame.TeamColor.WHITE;

        if (playerColor == chess.ChessGame.TeamColor.WHITE) {
            opponent = chess.ChessGame.TeamColor.BLACK;
        }

        if (chessGame.isInCheckmate(opponent)) {
            ServerMessage statusNotification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
            statusNotification.setMsg(String.format("%s is in checkmate", opponent));

            connections.broadcastAll(game.gameID(), null, statusNotification);

        } else if (chessGame.isInStalemate(opponent)) {
            ServerMessage statusNotification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
            statusNotification.setMsg("Game ended in stalemate");

            connections.broadcastAll(game.gameID(), null, statusNotification);

        } else if (chessGame.isInCheck(opponent)) {
            ServerMessage statusNotification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
            statusNotification.setMsg(String.format("%s is in check", opponent));

            connections.broadcastAll(game.gameID(), null, statusNotification);
        }
    }

    private void leave(WsMessageContext ctx, AuthData auth, GameData game) {

        if (auth.username().equals(game.whiteUsername())) {
            try {
                gameDAO.updateGame(new GameData(
                        game.gameID(),
                        null,
                        game.blackUsername(),
                        game.gameName(),
                        game.game()
                ));

            } catch (DataAccessException error) {
                throw new RuntimeException("Error: Leave failed");
            }

        } else if (auth.username().equals(game.blackUsername())) {
            try {
                gameDAO.updateGame(new GameData(
                        game.gameID(),
                        game.whiteUsername(),
                        null,
                        game.gameName(),
                        game.game()
                ));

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

        if (!auth.username().equals(game.whiteUsername())
                && !auth.username().equals(game.blackUsername())) {
            errorCatcher(ctx, "Error: only players can resign");
            return;
        }

        if (isGameOver(game.game(), game.gameID())) {
            errorCatcher(ctx, "Error: game already ended");
            return;
        }

        resignedGames.add(game.gameID());

        ServerMessage notification = new ServerMessage(ServerMessage.ServerMessageType.NOTIFICATION);
        notification.setMsg(String.format("%s resigned the game", auth.username()));

        connections.broadcastAll(game.gameID(), null, notification);
    }

    // so that games arent saved as resigned
    public void clearResignedGames() {
        resignedGames.clear();
    }
}