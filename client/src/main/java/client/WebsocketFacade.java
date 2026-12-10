// FIX THIS


package client;

import chess.ChessMove;
import com.google.gson.Gson;
import websocket.commands.UserGameCommand;
import websocket.messages.ServerMessage;

import java.net.http.WebSocket;

public class WebsocketFacade implements WebSocket.Listener {

    public interface ServerMessageListener {
        void onMessage(ServerMessage message);
    }

    private final WebSocket socket;
    private final ServerMessageListener listener;
    private final Gson gson = new Gson();
    private final StringBuilder messageBuffer = new StringBuilder();

    public WebsocketFacade(String serverUrl, ServerMessageListener listener) throws Exception {

    }

    public void sendCommand(UserGameCommand command) {

    }

    public void connect(String authToken, int gameID) {

    }

    public void makeMove(String authToken, int gameID, ChessMove move) {

    }

    public void leave(String authToken, int gameID) {

    }

    public void resign(String authToken, int gameID) {

    }

    @Override
    public void onOpen(WebSocket webSocket) {

    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {

    }
}