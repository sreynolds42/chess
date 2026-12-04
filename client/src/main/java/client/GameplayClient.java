
package client;

import chess.*;
import websocket.messages.ServerMessage;

import java.util.Collection;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;

public class GameplayClient implements WebsocketFacade.ServerMessageListener {

    private final WebsocketFacade ws;
    private final String authToken;
    private final int gameID;
    private final String playerColor;

    private ChessGame currentGame;
    private volatile boolean running = true;
    private volatile boolean resigned = false;

    // Wait for the initial board before showing the prompt
    private final CountDownLatch initialGameLoaded = new CountDownLatch(1);
    private final CountDownLatch resignationResponse = new CountDownLatch(1);

    public GameplayClient(String serverUrl, String authToken, int gameID, String playerColor) throws Exception {
        this.authToken = authToken;
        this.gameID = gameID;
        this.playerColor = playerColor;
        this.ws = new WebsocketFacade(serverUrl, this);
        this.ws.connect(authToken, gameID);
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);

        // Wait until the server sends the initial board
        try {
            initialGameLoaded.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        while (running) {
            System.out.print("[IN GAME] >>> ");

            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                continue;
            }

            String result = evaluate(line, scanner);

            if (!result.isEmpty()) {
                System.out.println(result);
            }
        }
    }

    public String evaluate(String input) {
        return evaluate(input, null);
    }

    private String evaluate(String input, Scanner scanner) {
        String[] tokens = input.split("\\s+");
        String cmd = tokens[0].toLowerCase();

        String helpText =
                "help - list available commands\n" +
                        "redraw - redraw the chess board\n" +
                        "leave - leave the game and return to menu\n" +
                        "move <FROM> <TO> [PROMOTION] - make a move (e.g. move e2 e4)\n" +
                        "resign - forfeit the game\n" +
                        "highlight <SQUARE> - show legal moves for a piece (e.g. highlight e2)";

        if (cmd.equals("help")) {
            return helpText;

        } else if (cmd.equals("redraw")) {
            if (currentGame != null && currentGame.getBoard() != null) {
                ChessBoardDisplay.printDefaultBoard(currentGame.getBoard(), playerColor, null);
            } else {
                return "No game state loaded yet.";
            }
            return "";

        } else if (cmd.equals("leave")) {
            ws.leave(authToken, gameID);
            running = false;
            return "Left the game.";

        } else if (cmd.equals("resign")) {
            if (scanner == null) {
                return "Confirmation required to resign.";
            }

            System.out.print("Are you sure you want to resign? (yes/no): ");
            String answer = scanner.nextLine().trim().toLowerCase();

            if (answer.equals("yes") || answer.equals("y")) {
                resigned = true;
                ws.resign(authToken, gameID);

                try {
                    resignationResponse.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return "Resignation interrupted.";
                }

                running = false;
                return "Returning to menu.";
            }

            return "Resign cancelled.";

        } else if (cmd.equals("move")) {
            if (tokens.length < 3 || tokens.length > 4) {
                return "Usage: move <FROM> <TO> [QUEEN|ROOK|BISHOP|KNIGHT]";
            }

            ChessPosition start = parseSquare(tokens[1]);
            ChessPosition end = parseSquare(tokens[2]);

            if (start == null || end == null) {
                return "Invalid square. Use algebraic notation like e2 e4.";
            }

            ChessPiece.PieceType promo = null;

            if (tokens.length == 4) {
                promo = parsePromotion(tokens[3]);

                if (promo == null) {
                    return "Invalid promotion piece.";
                }
            }

            ws.makeMove(authToken, gameID, new ChessMove(start, end, promo));
            return "";

        } else if (cmd.equals("highlight")) {
            if (tokens.length != 2) {
                return "Usage: highlight <SQUARE>";
            }

            ChessPosition pos = parseSquare(tokens[1]);

            if (pos == null || currentGame == null) {
                return "Invalid square or no game loaded.";
            }

            Collection<ChessMove> legalMoves = currentGame.validMoves(pos);

            if (currentGame.getBoard() != null) {
                ChessBoardDisplay.printDefaultBoard(currentGame.getBoard(), playerColor, legalMoves);
            }

            return "Legal moves from " + tokens[1].toLowerCase() + ": " +
                    (legalMoves == null || legalMoves.isEmpty() ? "none" : legalMoves);

        } else {
            return "Unknown command.\n" + helpText;
        }
    }

    @Override
    public void onMessage(ServerMessage message) {
        if (message.getServerMessageType() == ServerMessage.ServerMessageType.LOAD_GAME) {

            currentGame = message.getGame();

            if (currentGame != null && currentGame.getBoard() != null) {
                ChessBoardDisplay.printDefaultBoard(
                        currentGame.getBoard(),
                        playerColor,
                        null
                );
            }

            initialGameLoaded.countDown();

        } else if (message.getServerMessageType() == ServerMessage.ServerMessageType.ERROR) {
            String error = message.getError();

            if (error == null) {
                error = "Unknown server error.";
            }

            System.out.println("\n" + error);

            if (resigned) {
                resigned = false;
                resignationResponse.countDown();
            }

        } else if (message.getServerMessageType() == ServerMessage.ServerMessageType.NOTIFICATION) {

            System.out.println("\n" + message.getMsg());

            if (resigned && message.getMsg() != null
                    && message.getMsg().contains("resigned the game")) {
                resignationResponse.countDown();
            } else {
                System.out.print("[IN GAME] >>> ");
            }
        }
    }

    private ChessPosition parseSquare(String sq) {
        if (sq == null || sq.length() != 2) {
            return null;
        }

        int col = sq.toLowerCase().charAt(0) - 'a' + 1;
        int row = sq.charAt(1) - '0';

        if (col < 1 || col > 8 || row < 1 || row > 8) {
            return null;
        }

        return new ChessPosition(row, col);
    }

    private ChessPiece.PieceType parsePromotion(String piece) {
        return switch (piece.toUpperCase()) {
            case "QUEEN", "Q" -> ChessPiece.PieceType.QUEEN;
            case "ROOK", "R" -> ChessPiece.PieceType.ROOK;
            case "BISHOP", "B" -> ChessPiece.PieceType.BISHOP;
            case "KNIGHT", "N" -> ChessPiece.PieceType.KNIGHT;
            default -> null;
        };
    }
}
