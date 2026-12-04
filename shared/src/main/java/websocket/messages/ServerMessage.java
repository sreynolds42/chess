package websocket.messages;

import chess.ChessGame;

import java.util.Objects;

/**
 * Represents a Message the server can send through a WebSocket
 * <p>
 * Note: You can add to this class, but you should not alter the existing
 * methods.
 */
public class ServerMessage {
    private ServerMessageType serverMessageType;

    private ChessGame game;
    private String errorMessage;
    private String message;

    public enum ServerMessageType {
        LOAD_GAME,
        ERROR,
        NOTIFICATION
    }

    public ServerMessage(ServerMessageType type) {
        this.serverMessageType = type;
    }

    public ServerMessageType getServerMessageType() {
        return this.serverMessageType;
    }

    public ChessGame getGame() {
        return game;
    }

    public String getError() {
        return errorMessage;
    }

    public String getMsg() {
        return message;
    }

    public void setGame(ChessGame game) {
        this.game = game;
    }

    public void setError(String error) {
        this.errorMessage = error;
    }

    public void setMsg(String msg) {
        this.message = msg;
    }

    public void setServerMessageType(ServerMessageType type) {
        this.serverMessageType = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServerMessage that)) {
            return false;
        }
        return getServerMessageType() == that.getServerMessageType() &&
                Objects.equals(game, that.game) &&
                Objects.equals(errorMessage, that.errorMessage) &&
                Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getServerMessageType(), game, errorMessage, message);
    }
}