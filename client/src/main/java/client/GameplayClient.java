
package client;

import chess.*;
import websocket.messages.ServerMessage;

import java.util.Scanner;


public class GameplayClient implements WebsocketFacade.ServerMessageListener {

    private final WebsocketFacade ws;
    private final String authToken;
    private final int gameID;
    private final String playerColor;

    private ChessGame currentGame;
    private volatile boolean running = true;
    private volatile boolean resigned = false;

    public GameplayClient(String serverUrl, String authToken, int gameID, String playerColor) throws Exception {
        this.authToken = authToken;
        this.gameID = gameID;
        this.playerColor = playerColor;
        this.ws = new WebsocketFacade(serverUrl, this);
        this.ws.connect(authToken, gameID);
    }

    public void run() {

    }

    public String evaluate(String input) {
        return evaluate(input, null);
    }

    private String evaluate(String input, Scanner scanner) {

    }

    @Override
    public void onMessage(ServerMessage message) {

    }

    private ChessPosition parseSquare(String sq) {

    }

    private ChessPiece.PieceType parsePromotion(String piece) {
        if (piece.equals("Q") || piece.equals("QUEEN")){

        }
        else if (piece.equals("R") || piece.equals("ROOK")){

        }
        else if (piece.equals("K") || piece.equals("KING")){

        }
        else if (piece.equals("N") || piece.equals("KNIGHT")){

        }
        else{

        }
    }
}
