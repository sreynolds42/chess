package client;

import chess.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class ChessBoardDisplay {
    // colors for the squares
    private static final String RESET = "\u001B[0m";
    private static final String WHITE_SQUARE = "\u001B[47m";
    private static final String BLACK_SQUARE = "\u001B[100m";
    private static final String HE_IS_GREEN_FOR_AN_AMAZING_REASON = "\u001B[48;2;85;214;154m";
    // \u2003 is emspace


    public static void printDefaultBoard(ChessBoard board, String playerColor){
        printDefaultBoard(board, playerColor, null);
    }
    public static void printDefaultBoard(ChessBoard board, String playerColor, Collection<ChessMove> legalMoves){
        //valid move highlighter
        // this is the highlighted board when the player selected a piece to show moves n stuff
        Collection<ChessPosition> validSpots = new HashSet<>();
        if(legalMoves != null){
            for (ChessMove potMove : legalMoves){
                if (potMove != null && potMove.getEndPosition() != null){
                    validSpots.add(potMove.getEndPosition());
                }
            }
        }
        //perspective determiner
        boolean whitePov = true;
        if (playerColor != null && playerColor.toLowerCase().equals("black")){
            whitePov = false;
        }

        // flips coords based on pov
        int scaler;
        if (whitePov){
            scaler = 1;
            System.out.println("  \u2003a \u2003b\u2003 c \u2003d\u2003 e\u2003 f\u2003 g\u2003 h  ");
        }
        else{
            scaler = -1;
            System.out.println("  \u2003h \u2003g\u2003 f \u2003e\u2003 d\u2003 c\u2003 b\u2003 a  ");
        }

        // rows
        // if scaler is 1, r = 8, stops at 0
        // if scaler is -1, r = 1, ends at 9
        for (int r = (9 + 7 * scaler) / 2; r != (9 - 9 * scaler) / 2; r -= scaler){
            System.out.print(r + " ");
            // this makes the black
            boolean isBlack = r % 2 != 0 == whitePov;
            // cols with the same logic as rows
            for (int c = (9 - 7 * scaler) / 2; c != (9 + 9 * scaler) / 2; c += scaler){

                String squareColor;
                if(validSpots.contains(new ChessPosition(r, c))){
                    squareColor = HE_IS_GREEN_FOR_AN_AMAZING_REASON;
                }
                else if(isBlack){
                    squareColor = BLACK_SQUARE;
                }
                else{
                    squareColor = WHITE_SQUARE;
                }
                isBlack = !isBlack;
                // gets the piece at r c
                ChessPiece piece = board.getPiece(new ChessPosition(r, c));
                System.out.print(squareColor + " " + pieceChar(piece) + " " + RESET);
            }
            System.out.println(" " + r);
        }

        if (whitePov){
            System.out.println("  \u2003a \u2003b\u2003 c \u2003d\u2003 e\u2003 f\u2003 g\u2003 h  ");
        }
        else{
            System.out.println("  \u2003h \u2003g\u2003 f \u2003e\u2003 d\u2003 c\u2003 b\u2003 a  ");
        }

    }

    // turns pieces into unicode chars
    private static String pieceChar(ChessPiece piece){
        String character = "\u2003";

        // checks for null for an empty space
        if (piece == null){
            return "\u2003";
        }
        // looks for piece type and color, and sets the according unicode char
        if (piece.getPieceType() == ChessPiece.PieceType.PAWN) {
            if(piece.getTeamColor() == ChessGame.TeamColor.WHITE){
                character = "♙";
            }
            else{
                character = "♟";
            }
        }
        else if (piece.getPieceType() == ChessPiece.PieceType.ROOK) {
            if(piece.getTeamColor() == ChessGame.TeamColor.WHITE){
                character = "♖";
            }
            else{
                character = "♜";
            }
        }
        else if (piece.getPieceType() == ChessPiece.PieceType.KNIGHT) {
            if(piece.getTeamColor() == ChessGame.TeamColor.WHITE){
                character = "♘";
            }
            else{
                character = "♞";
            }
        }
        else if (piece.getPieceType() == ChessPiece.PieceType.BISHOP) {
            if(piece.getTeamColor() == ChessGame.TeamColor.WHITE){
                character = "♗";
            }
            else{
                character = "♝";
            }
        }
        else if (piece.getPieceType() == ChessPiece.PieceType.QUEEN) {
            if(piece.getTeamColor() == ChessGame.TeamColor.WHITE){
                character = "♕";
            }
            else{
                character = "♛";
            }
        }
        else if (piece.getPieceType() == ChessPiece.PieceType.KING) {
            if(piece.getTeamColor() == ChessGame.TeamColor.WHITE){
                character = "♔";
            }
            else{
                character = "♚";
            }
        }
        return character;
    }
}
