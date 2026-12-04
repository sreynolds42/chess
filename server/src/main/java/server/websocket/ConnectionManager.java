package server.websocket;

import chess.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.javalin.websocket.WsContext;
import websocket.messages.ServerMessage;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 - Tracks which visitor is on each connection and broadcasts notifications to them.
 - Broadcasting is best effort: a failed connection is dropped and never stops the others.
 */
public class ConnectionManager {
    private static final Gson GSON = createGson();
    private final Map<WsContext, String> visitors = new ConcurrentHashMap<>();
    private final Map<WsContext, Integer> games = new ConcurrentHashMap<>();
    private final Map<Integer, Set<WsContext>> gameConnections = new ConcurrentHashMap<>();

    public static Gson createGson() {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(ChessGame.class, (com.google.gson.JsonDeserializer<ChessGame>) (json, type, ctx) ->
                ctx.deserialize(json, ChessGame.class));
        builder.registerTypeAdapter(ChessBoard.class, (com.google.gson.JsonDeserializer<ChessBoard>) (json, type, ctx) ->
                ctx.deserialize(json, ChessBoard.class));
        builder.registerTypeAdapter(ChessPiece.class, (com.google.gson.JsonDeserializer<ChessPiece>) (json, type, ctx) ->
                ctx.deserialize(json, ChessPiece.class));
        return builder.create();
    }

    public void add(WsContext connection, String visitorName, int id) {
        visitors.put(connection, visitorName);
        games.put(connection, id);
        Set<WsContext> set = gameConnections.get(id);
        if (set == null) {
            set = ConcurrentHashMap.newKeySet();
            gameConnections.put(id, set);
        }
        set.add(connection);
    }

    /**
     - @return the visitor's name, or null if the connection never entered
     */
    public String remove(WsContext connection) {
        Integer gameID = games.remove(connection);
        if (gameID != null) {
            Set<WsContext> set = gameConnections.get(gameID);
            if (set != null) {
                set.remove(connection);
                if (set.isEmpty()) {
                    gameConnections.remove(gameID);
                }
            }
        }
        return visitors.remove(connection);
    }

    public void send(WsContext connection, ServerMessage message) {
        if (connection.session.isOpen()) {
            connection.send(GSON.toJson(message));
        }
    }

    public void broadcastAll(int id, ServerMessage message) {
        broadcastAll(id, null, message);
    }

    public void broadcastAll(int id, WsContext excludeConnection, ServerMessage message) {
        Set<WsContext> set = gameConnections.get(id);
        if (set == null) {
            return;
        }
        String msg = GSON.toJson(message);
        for (WsContext connection : set) {
            if (connection.equals(excludeConnection)) {
                continue;
            }
            if (!connection.session.isOpen()) {
                remove(connection);
                continue;
            }
            try {
                connection.send(msg);
            } catch (Exception ex) {
                remove(connection);
            }
        }
    }
}