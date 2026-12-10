
package server.websocket;

import chess.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.javalin.websocket.WsContext;
import websocket.messages.ServerMessage;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


public class ConnectionManager {
    private static final Gson GSON = createGson();
    private final Map<WsContext, String> people = new ConcurrentHashMap<>();
    private final Map<WsContext, Integer> games = new ConcurrentHashMap<>();
    private final Map<Integer, Set<WsContext>> gameConnections = new ConcurrentHashMap<>();

    public static Gson createGson() {
        return new GsonBuilder().create();
    }

    public void add(WsContext connection, String personName, int id) {

    }

    public String remove(WsContext connection) {

    }

    public void send(WsContext connection, ServerMessage message) {

    }

    public void broadcastAll(int id, ServerMessage message) {
        broadcastAll(id, null, message);
    }

    public void broadcastAll(int id, WsContext excludeConnection, ServerMessage message) {

    }
}
