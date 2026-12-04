// FIX THIS

package client;

import chess.ChessMove;
import com.google.gson.Gson;
import websocket.commands.UserGameCommand;
import websocket.messages.ServerMessage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;

public class WebsocketFacade implements WebSocket.Listener {

    public interface ServerMessageListener {
        void onMessage(ServerMessage message);
    }

    private final WebSocket socket;
    private final ServerMessageListener listener;
    private final Gson gson = new Gson();
    private final StringBuilder messageBuffer = new StringBuilder();

    public WebsocketFacade(String serverUrl, ServerMessageListener listener) throws Exception {
        this.listener = listener;
        URI wsUri = new URI(serverUrl.replaceFirst("^http", "ws") + "/ws");
        this.socket = HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(wsUri, this)
                .join();
    }

    public void sendCommand(UserGameCommand command) {
        socket.sendText(gson.toJson(command), true);
    }

    public void connect(String authToken, int gameID) {
        sendCommand(new UserGameCommand(UserGameCommand.CommandType.CONNECT, authToken, gameID));
    }

    public void makeMove(String authToken, int gameID, ChessMove move) {
        UserGameCommand command = new UserGameCommand(UserGameCommand.CommandType.MAKE_MOVE, authToken, gameID);
        command.setMove(move);
        sendCommand(command);
    }

    public void leave(String authToken, int gameID) {
        sendCommand(new UserGameCommand(UserGameCommand.CommandType.LEAVE, authToken, gameID));
    }

    public void resign(String authToken, int gameID) {
        sendCommand(new UserGameCommand(UserGameCommand.CommandType.RESIGN, authToken, gameID));
    }

    @Override
    public void onOpen(WebSocket webSocket) {
        WebSocket.Listener.super.onOpen(webSocket);
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        String raw = null;
        synchronized (messageBuffer) {
            messageBuffer.append(data);
            if (last) {
                raw = messageBuffer.toString();
                messageBuffer.setLength(0);
            }
        }
        if (raw != null) {
            System.err.println("RAW WS: " + raw);
            ServerMessage message = gson.fromJson(raw, ServerMessage.class);
            if (listener != null && message != null) {
                listener.onMessage(message);
            }
        }
        return WebSocket.Listener.super.onText(webSocket, data, last);
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        System.err.println("WebSocket error: " + error);
        error.printStackTrace(System.err);
        WebSocket.Listener.super.onError(webSocket, error);
    }
}